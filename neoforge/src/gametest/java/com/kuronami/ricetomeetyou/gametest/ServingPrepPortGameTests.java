package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 器と調理台の item 口。右クリックと同じ経路で盛り付け・取出しができること（P6-1c・P6-1d）。 */
@GameTestHolder("rice_to_meet_you")
public class ServingPrepPortGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselAndPrepPortsAreVisibleFromAllSixFaces(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        for (Block block : List.of(ModBlocks.SUSHI_GETA.get(), ModBlocks.PLATE.get(),
                ModBlocks.DONBURI.get(), ModBlocks.CHAWAN.get(), ModBlocks.ISSHOBIN.get(),
                ModBlocks.SANPOU.get(), ModBlocks.PREP_TABLE.get())) {
            helper.setBlock(pos, block.defaultBlockState());
            for (Direction side : Direction.values()) {
                IItemHandler port = itemPort(helper, pos, side);
                check(helper, port != null && port.getSlots() > 0,
                        "no item port on " + block + " from " + side);
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselPortAssemblesTheSameFixedDishAsRightClick(GameTestHelper helper) {
        BlockPos portPos = new BlockPos(1, 2, 1);
        BlockPos clickPos = new BlockPos(2, 2, 1);
        helper.setBlock(portPos, ModBlocks.DONBURI.get().defaultBlockState());
        helper.setBlock(clickPos, ModBlocks.DONBURI.get().defaultBlockState());
        VesselBlockEntity ported = helper.getBlockEntity(portPos);
        IItemHandler port = itemPort(helper, portPos, Direction.NORTH);
        check(helper, port != null, "the vessel has no item capability");

        ItemStack rice = new ItemStack(ModItems.COOKED_RICE.get());
        ItemStack egg = new ItemStack(ModItems.KATSU_TOJI.get());
        check(helper, port.insertItem(0, rice.copy(), true).isEmpty(), "simulate refused the first part");
        check(helper, ported.contents().count() == 0, "simulate placed a part in the vessel");
        check(helper, port.insertItem(0, rice.copy(), false).isEmpty(), "the port refused the first part");
        check(helper, port.insertItem(0, egg.copy(), false).isEmpty(), "the port refused the second part");
        check(helper, ported.contents().count() == 1, "the parts did not assemble into one dish");
        ItemStack dish = ported.contents().placedItems().get(0);
        check(helper, dish.getItem() == ModItems.KATSUDON.get(), "the port made the wrong dish");
        check(helper, ModDataComponents.getQuality(dish) == Quality.REGULAR, "the port used a quality other than regular");

        BlockState state = helper.getBlockState(clickPos);
        VesselBlockEntity clicked = helper.getBlockEntity(clickPos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack first = rice.copy();
        player.setItemInHand(InteractionHand.MAIN_HAND, first);
        check(helper, state.useItemOn(first, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                hit(helper, clickPos, 0.17F, 0.17F)) == ItemInteractionResult.SUCCESS, "right click refused the first part");
        ItemStack second = egg.copy();
        player.setItemInHand(InteractionHand.MAIN_HAND, second);
        check(helper, state.useItemOn(second, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                hit(helper, clickPos, 0.5F, 0.17F)) == ItemInteractionResult.SUCCESS,
                "right click refused the second part");
        check(helper, clicked.contents().count() == 1, "right click did not assemble one dish");
        check(helper, ItemStack.isSameItemSameComponents(dish, clicked.contents().placedItems().get(0)),
                "the port made a different dish than right click");

        ItemStack shown = port.getStackInSlot(0).copy();
        check(helper, ItemStack.isSameItemSameComponents(shown, dish), "the port showed a different dish");
        check(helper, ItemStack.isSameItemSameComponents(port.extractItem(0, 1, true), dish),
                "simulate did not see the finished dish");
        check(helper, ported.contents().count() == 1, "simulate removed the dish");
        ItemStack taken = port.extractItem(0, 64, false);
        check(helper, ItemStack.isSameItemSameComponents(taken, shown), "the port gave a different dish than shown");
        check(helper, ported.contents().isEmpty(), "the dish was not taken out of the vessel");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselPortDoesNotGivePartsAndKeepsThemWhenEmptied(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.DONBURI.get().defaultBlockState());
        VesselBlockEntity vessel = helper.getBlockEntity(pos);
        IItemHandler port = itemPort(helper, pos, Direction.NORTH);
        check(helper, port != null, "the vessel has no item capability");
        check(helper, port.insertItem(0, new ItemStack(ModItems.COOKED_RICE.get()), false).isEmpty(),
                "the port refused a part");
        check(helper, port.getStackInSlot(0).isEmpty(), "a part was shown as a finished dish");
        check(helper, port.extractItem(0, 64, false).isEmpty(), "a part was taken out of the vessel");
        check(helper, vessel.contents().count() == 1, "a part was lost");
        check(helper, port.insertItem(0, new ItemStack(ModItems.KATSU_TOJI.get()), false).isEmpty(),
                "the port refused the last part");
        ItemStack taken = port.extractItem(0, 64, false);
        check(helper, taken.getItem() == ModItems.KATSUDON.get() && taken.getCount() == 1,
                "emptying the port slot lost the finished dish");
        check(helper, vessel.contents().isEmpty(), "the vessel still holds the dish after taking it");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselPortUsesTheDishSelectedInTheVesselMenu(GameTestHelper helper) {
        BlockPos selectedPos = new BlockPos(1, 2, 1);
        BlockPos plainPos = new BlockPos(2, 2, 1);
        helper.setBlock(selectedPos, ModBlocks.DONBURI.get().defaultBlockState());
        helper.setBlock(plainPos, ModBlocks.DONBURI.get().defaultBlockState());
        VesselBlockEntity selected = helper.getBlockEntity(selectedPos);
        selected.select(DishCatalog.CHIRASHI.id());
        IItemHandler port = itemPort(helper, selectedPos, Direction.NORTH);
        IItemHandler plainPort = itemPort(helper, plainPos, Direction.NORTH);
        check(helper, port != null && plainPort != null, "the vessel has no item capability");

        check(helper, port.insertItem(0, new ItemStack(ModItems.SUSHI_RICE.get()), false).isEmpty(),
                "the port refused the sushi rice");
        check(helper, port.insertItem(0, sashimiPiece(), false).isEmpty(),
                "the port refused the topping");
        ItemStack dish = port.getStackInSlot(0).copy();
        check(helper, dish.getItem() == ModItems.CHIRASHI.get(), "the selected chirashi was not assembled");
        check(helper, !ModDataComponents.getIngredients(dish).isEmpty(), "the assembled chirashi lost its topping");
        check(helper, port.extractItem(0, 1, false).getItem() == ModItems.CHIRASHI.get(),
                "the selected chirashi could not be taken out");

        check(helper, plainPort.insertItem(0, new ItemStack(ModItems.SUSHI_RICE.get()), false).isEmpty(),
                "the plain vessel refused the sushi rice");
        check(helper, plainPort.insertItem(0, sashimiPiece(), false).isEmpty(),
                "the plain vessel refused the topping");
        ItemStack plain = plainPort.getStackInSlot(0).copy();
        check(helper, plain.getItem() == ModItems.KAISENDON.get(),
                "an unselected vessel did not use the default kaisendon: " + plain.getItem());
        check(helper, helper.<VesselBlockEntity>getBlockEntity(plainPos).contents().count() == 1,
                "the unselected vessel did not assemble its default dish");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTablePortFillsAndEmptiesAllThreeSlots(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.PREP_TABLE.get().defaultBlockState());
        PrepTableBlockEntity table = helper.getBlockEntity(pos);
        IItemHandler port = itemPort(helper, pos, Direction.NORTH);
        check(helper, port != null, "the prep table has no item capability");
        check(helper, port.getSlots() == PrepTableBlockEntity.PORT_SLOTS, "the prep table port has the wrong slot count");

        ItemStack material = new ItemStack(ModItems.SUSHI_RICE.get());
        ItemStack second = new ItemStack(Items.CARROT);
        ItemStack tool = new ItemStack(ModItems.KNIFE.get());
        check(helper, port.insertItem(0, material.copy(), true).isEmpty(), "simulate refused the material");
        check(helper, table.material().isEmpty(), "simulate placed the material");
        check(helper, port.insertItem(0, material.copy(), false).isEmpty(), "the port refused the material");
        check(helper, port.insertItem(1, second.copy(), false).isEmpty(), "the port refused the second slot");
        check(helper, port.insertItem(2, tool.copy(), false).isEmpty(), "the port refused the tool");
        check(helper, table.material().getItem() == ModItems.SUSHI_RICE.get(), "material reached the wrong slot");
        check(helper, table.second().getItem() == Items.CARROT, "second reached the wrong slot");
        check(helper, table.tool().getItem() == ModItems.KNIFE.get(), "tool reached the wrong slot");

        check(helper, port.insertItem(0, new ItemStack(Items.APPLE), false).getCount() == 1,
                "a filled prep slot accepted another item");
        List<ItemStack> expected = List.of(material, second, tool);
        for (int slot = 0; slot < 3; slot++) {
            ItemStack shown = port.getStackInSlot(slot).copy();
            check(helper, ItemStack.isSameItemSameComponents(shown, expected.get(slot)),
                    "slot " + slot + " showed the wrong item");
            check(helper, ItemStack.isSameItemSameComponents(port.extractItem(slot, 1, true), shown),
                    "simulate did not see slot " + slot);
        }
        check(helper, table.material().getCount() == 1 && table.second().getCount() == 1
                && table.tool().getCount() == 1, "simulate took something off the prep table");
        for (int slot = 0; slot < 3; slot++) {
            ItemStack shown = port.getStackInSlot(slot).copy();
            ItemStack taken = port.extractItem(slot, 64, false);
            check(helper, !taken.isEmpty() && ItemStack.isSameItemSameComponents(taken, shown),
                    "emptying slot " + slot + " lost its item");
            check(helper, port.getStackInSlot(slot).isEmpty(), "slot " + slot + " still shows after taking");
        }
        check(helper, table.material().isEmpty() && table.second().isEmpty() && table.tool().isEmpty(),
                "the prep table was not emptied through the port");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTablePortTakesThePreparedResult(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.PREP_TABLE.get().defaultBlockState());
        PrepTableBlockEntity table = helper.getBlockEntity(pos);
        IItemHandler port = itemPort(helper, pos, Direction.NORTH);
        check(helper, port != null, "the prep table has no item capability");

        ItemStack ingredient = null;
        int strokes = 0;
        for (RecipeHolder<PrepTableRecipe> holder
                : helper.getLevel().getRecipeManager().getAllRecipesFor(ModRecipes.PREP_TABLE_TYPE.get())) {
            PrepTableRecipe recipe = holder.value();
            if (recipe.strokes() > 1 && !recipe.needsSecond()) {
                for (ItemStack candidate : recipe.input().getItems()) {
                    if (!candidate.isEmpty()) {
                        ingredient = candidate.copy();
                        strokes = recipe.strokes();
                        break;
                    }
                }
            }
            if (ingredient != null) {
                break;
            }
        }
        check(helper, ingredient != null, "no stroke recipe without a second ingredient");
        ItemStack advanced = ingredient.copy();
        advanced.set(ModDataComponents.PREP_STROKES, strokes);
        check(helper, port.insertItem(0, advanced, false).isEmpty(), "the port refused the prepared material");
        ItemStack expected = PrepTableBlock.preparedResult(helper.getLevel(), table.material(), ItemStack.EMPTY);
        check(helper, !expected.isEmpty(), "the prepared material has no result");
        ItemStack shown = port.getStackInSlot(0).copy();
        check(helper, ItemStack.isSameItemSameComponents(shown, expected),
                "the port showed a different result than right click");
        ItemStack taken = port.extractItem(0, 64, false);
        check(helper, ItemStack.isSameItemSameComponents(taken, shown), "the port gave a different result than shown");
        check(helper, table.material().isEmpty(), "the prepared material stayed on the table");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void rightClickStillPlacesAndTakesFromVesselAndPrepTable(GameTestHelper helper) {
        BlockPos vesselPos = new BlockPos(1, 2, 1);
        helper.setBlock(vesselPos, ModBlocks.SUSHI_GETA.get().defaultBlockState());
        VesselBlockEntity vessel = helper.getBlockEntity(vesselPos);
        BlockState vesselState = helper.getBlockState(vesselPos);
        Player server = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack nigiri = new ItemStack(ModItems.SALMON_NIGIRI.get());
        server.setItemInHand(InteractionHand.MAIN_HAND, nigiri.copy());
        check(helper, vesselState.useItemOn(nigiri, helper.getLevel(), server, InteractionHand.MAIN_HAND,
                hit(helper, vesselPos, 0.5F, 0.5F)) == ItemInteractionResult.SUCCESS, "right click no longer places on a vessel");
        check(helper, vessel.contents().count() == 1, "right click did not place a dish on the vessel");
        Player sneaking = helper.makeMockPlayer(GameType.SURVIVAL);
        sneaking.setPose(Pose.CROUCHING);
        check(helper, vesselState.useWithoutItem(helper.getLevel(), sneaking, hit(helper, vesselPos, 0.5F, 0.5F))
                == InteractionResult.SUCCESS, "sneaking no longer takes a dish from the vessel");
        check(helper, vessel.contents().isEmpty(), "right click did not take the dish off the vessel");

        BlockPos tablePos = new BlockPos(2, 2, 1);
        helper.setBlock(tablePos, ModBlocks.PREP_TABLE.get().defaultBlockState());
        PrepTableBlockEntity table = helper.getBlockEntity(tablePos);
        BlockState tableState = helper.getBlockState(tablePos);
        Player worker = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack rice = new ItemStack(ModItems.SUSHI_RICE.get());
        worker.setItemInHand(InteractionHand.MAIN_HAND, rice.copy());
        check(helper, tableState.useItemOn(rice, helper.getLevel(), worker, InteractionHand.MAIN_HAND,
                hit(helper, tablePos, 0.5F, 0.5F)) == ItemInteractionResult.SUCCESS,
                "right click no longer places material on the prep table");
        check(helper, table.material().getItem() == ModItems.SUSHI_RICE.get(), "right click lost the material");
        Player crouched = helper.makeMockPlayer(GameType.SURVIVAL);
        crouched.setPose(Pose.CROUCHING);
        ItemStack knife = new ItemStack(ModItems.KNIFE.get());
        crouched.setItemInHand(InteractionHand.MAIN_HAND, knife.copy());
        check(helper, tableState.useItemOn(knife, helper.getLevel(), crouched, InteractionHand.MAIN_HAND,
                hit(helper, tablePos, 0.5F, 0.9F)) == ItemInteractionResult.SUCCESS,
                "right click no longer places a tool on the prep table");
        check(helper, table.tool().getItem() == ModItems.KNIFE.get(), "right click lost the tool");
        Player taker = helper.makeMockPlayer(GameType.SURVIVAL);
        taker.setPose(Pose.CROUCHING);
        check(helper, tableState.useWithoutItem(helper.getLevel(), taker, hit(helper, tablePos, 0.5F, 0.5F))
                == InteractionResult.SUCCESS, "sneaking no longer takes material from the prep table");
        check(helper, table.material().isEmpty(), "right click did not take the material off the prep table");
        helper.succeed();
    }

    private static ItemStack sashimiPiece() {
        ItemStack piece = new ItemStack(ModItems.SASHIMI_PIECE.get());
        piece.set(ModDataComponents.INGREDIENTS,
                new IngredientListData(List.of(new Ingredient("minecraft:salmon"))));
        return piece;
    }

    private static IItemHandler itemPort(GameTestHelper helper, BlockPos pos, Direction side) {
        return helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), side);
    }

    private static BlockHitResult hit(GameTestHelper helper, BlockPos pos, float u, float v) {
        BlockPos abs = helper.absolutePos(pos);
        return new BlockHitResult(new Vec3(abs.getX() + (double) u, abs.getY() + 1.0D, abs.getZ() + (double) v),
                Direction.UP, abs, false);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
