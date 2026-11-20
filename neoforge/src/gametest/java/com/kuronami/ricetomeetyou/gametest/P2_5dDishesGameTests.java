package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.prep.GripRecipes;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.world.ModCrops;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** P2-5d: ネギトロ軍艦とうなぎの握り。作る→出来→寿司下駄に盛る→食べる→器が戻る。 */
@GameTestHolder("rice_to_meet_you")
public class P2_5dDishesGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void negitoroIsMadeByHandNotByKnifeOrGrip(GameTestHelper helper) {
        faceTable(helper);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        ItemStack scallion = new ItemStack(ModCrops.produce("scallion").asItem());
        check(helper, GripRecipes.findAny(helper.getLevel(),
                new ItemStack(ModItems.TUNA_TORO_FILLET.get()), scallion) == null,
                "tuna fatty fillet and scallion should have no grip recipe");

        clearDrops(helper);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, 0.625D, new ItemStack(ModItems.TUNA_TORO_FILLET.get()));
        place(helper, state, abs, 0.875D, scallion);
        Player cook = player(helper);
        check(helper, state.useWithoutItem(helper.getLevel(), cook, secondHit(abs)) == InteractionResult.SUCCESS,
                "bare hand did not make negitoro");
        ItemStack negitoro = drop(helper, ModItems.NEGITORO.get());
        check(helper, negitoro.getItem() == ModItems.NEGITORO.get(), "the hand made no negitoro: " + negitoro);
        check(helper, !hasDrop(helper, ModItems.SASHIMI_PIECE.get())
                        && !hasDrop(helper, ModItems.TUNA_TORO_NIGIRI.get()),
                "toro and scallion became sashimi or a nigiri instead of negitoro");

        clearDrops(helper);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        table.setSecond(ItemStack.EMPTY);
        table.setMaterial(new ItemStack(ModItems.TUNA_TORO_FILLET.get()));
        finish(helper, PrepTableBlock.CUT_RECIPE, HandWorkType.CUT,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT));
        ItemStack piece = drop(helper, ModItems.SASHIMI_PIECE.get());
        check(helper, piece.getItem() == ModItems.SASHIMI_PIECE.get(), "a knife on toro did not make sashimi");
        IngredientListData ingredients = piece.get(ModDataComponents.INGREDIENTS);
        check(helper, ingredients != null && !ingredients.ingredients().isEmpty()
                        && ingredients.ingredients().get(0).id().equals("rice_to_meet_you:tuna_toro"),
                "the sashimi lost its toro source");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void negitoroGunkanIsMadeServedAndEaten(GameTestHelper helper) {
        ItemStack negitoro = makeNegitoro(helper);
        check(helper, negitoro.getItem() == ModItems.NEGITORO.get(), "no negitoro for the gunkan");
        ItemStack gunkan = grip(helper, new ItemStack(ModItems.GUNKAN_BASE.get()), negitoro,
                List.of(CheckOutcome.GOOD, CheckOutcome.GOOD), ModItems.NEGITORO_GUNKAN.get(), Quality.FINE);
        serveAndEat(helper, gunkan, ModItems.NEGITORO_GUNKAN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorGripMakesCrumbledNegitoroGunkan(GameTestHelper helper) {
        ItemStack negitoro = makeNegitoro(helper);
        ItemStack gunkan = grip(helper, new ItemStack(ModItems.GUNKAN_BASE.get()), negitoro,
                List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS),
                ModItems.NEGITORO_GUNKAN_BROKEN.get(), Quality.POOR);
        check(helper, gunkan.getItem() == ModItems.NEGITORO_GUNKAN_BROKEN.get(),
                "a poor grip did not crumble the negitoro gunkan");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void eelNigiriIsMadeServedAndEaten(GameTestHelper helper) {
        ItemStack nigiri = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.KABAYAKI.get()), List.of(CheckOutcome.GOOD, CheckOutcome.GOOD),
                ModItems.EEL_NIGIRI.get(), Quality.FINE);
        serveAndEat(helper, nigiri, ModItems.EEL_NIGIRI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorKabayakiMakesCrumbledEelNigiri(GameTestHelper helper) {
        ItemStack kabayaki = new ItemStack(ModItems.KABAYAKI.get());
        kabayaki.set(ModDataComponents.QUALITY, new QualityData(Quality.POOR));
        ItemStack nigiri = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()), kabayaki,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT),
                ModItems.EEL_NIGIRI_BROKEN.get(), Quality.POOR);
        check(helper, nigiri.getItem() == ModItems.EEL_NIGIRI_BROKEN.get()
                        && ModDataComponents.getQuality(nigiri) == Quality.POOR,
                "poor kabayaki did not make a crumbled eel nigiri");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorGripMakesCrumbledEelNigiri(GameTestHelper helper) {
        ItemStack nigiri = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.KABAYAKI.get()),
                List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS),
                ModItems.EEL_NIGIRI_BROKEN.get(), Quality.POOR);
        check(helper, nigiri.getItem() == ModItems.EEL_NIGIRI_BROKEN.get(),
                "a poor grip did not crumble the eel nigiri");
        helper.succeed();
    }

    private static ItemStack makeNegitoro(GameTestHelper helper) {
        faceTable(helper);
        clearDrops(helper);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, 0.625D, new ItemStack(ModItems.TUNA_TORO_FILLET.get()));
        place(helper, state, abs, 0.875D, new ItemStack(ModCrops.produce("scallion").asItem()));
        check(helper, state.useWithoutItem(helper.getLevel(), player(helper), secondHit(abs))
                        == InteractionResult.SUCCESS,
                "bare hand did not start the negitoro preparation");
        return takeDrop(helper, ModItems.NEGITORO.get());
    }

    private static ItemStack grip(GameTestHelper helper, ItemStack material, ItemStack second,
                                  List<CheckOutcome> outcomes, Item expected, Quality workQuality) {
        faceTable(helper);
        clearDrops(helper);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        table.setMaterial(material);
        table.setSecond(second);
        BlockPos abs = helper.absolutePos(TABLE);
        UUID worker = UUID.randomUUID();
        WorkRecordManager.start(worker, abs, PrepTableBlock.GRIP_RECIPE, table.currentMaterials(),
                HandWorkType.GRIP);
        WorkRecordManager.complete(worker, Vec3.atCenterOf(abs), abs, outcomes, table);
        ItemStack dish = drop(helper, expected);
        check(helper, dish.getItem() == expected, "the grip made " + dish + " instead of " + expected);
        check(helper, ModDataComponents.getQuality(dish) == workQuality,
                "the grip gave " + expected + " the wrong quality: " + ModDataComponents.getQuality(dish));
        check(helper, dish.has(net.minecraft.core.component.DataComponents.FOOD),
                expected + " is not edible");
        return dish;
    }

    private static void serveAndEat(GameTestHelper helper, ItemStack dish, Item expected) {
        helper.setBlock(VESSEL, ModBlocks.SUSHI_GETA.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(VESSEL);
        BlockHitResult target = new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D,
                abs.getZ() + 0.5D), Direction.UP, abs, false);
        Player server = player(helper);
        server.setItemInHand(InteractionHand.MAIN_HAND, dish.copy());
        check(helper, helper.getBlockState(VESSEL).useItemOn(dish, helper.getLevel(), server,
                        InteractionHand.MAIN_HAND, target) == ItemInteractionResult.SUCCESS,
                "the geta refused " + expected);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        check(helper, vessel.contents().count() == 1
                        && vessel.contents().placedItems().get(0).getItem() == expected,
                "the geta did not hold " + expected);
        Player eater = helper.makeMockPlayer(GameType.SURVIVAL);
        check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), eater, target)
                        == InteractionResult.SUCCESS,
                "the geta refused to serve " + expected);
        check(helper, helper.getBlockState(VESSEL).isAir(), "the geta was not returned after " + expected);
        check(helper, holds(eater, ModItems.SUSHI_GETA.get()), "the geta did not come back to the hand");
    }

    private static void finish(GameTestHelper helper, net.minecraft.resources.ResourceLocation recipe,
                               HandWorkType work, List<CheckOutcome> outcomes) {
        clearDrops(helper);
        BlockPos absolute = helper.absolutePos(TABLE);
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        UUID worker = UUID.randomUUID();
        WorkRecordManager.start(worker, absolute, recipe, table.currentMaterials(), work);
        WorkRecordManager.complete(worker, Vec3.atCenterOf(absolute), absolute, outcomes, table);
    }

    private static void place(GameTestHelper helper, BlockState state, BlockPos abs, double z, ItemStack stack) {
        check(helper, state.useItemOn(stack.copy(), helper.getLevel(), player(helper),
                        InteractionHand.MAIN_HAND, new BlockHitResult(
                                new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + z),
                                Direction.UP, abs, false)) == ItemInteractionResult.SUCCESS,
                "the material was not placed at " + z);
    }

    private static BlockHitResult secondHit(BlockPos abs) {
        return new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + 0.875D),
                Direction.UP, abs, false);
    }

    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(TABLE)));
        return player;
    }

    private static void faceTable(GameTestHelper helper) {
        for (int dx = -1; dx <= 1; dx++) {
            helper.setBlock(TABLE.offset(dx, 0, 0), ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
    }

    private static boolean holds(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack drop(GameTestHelper helper, Item... items) {
        for (ItemStack stack : drops(helper)) {
            for (Item item : items) {
                if (stack.getItem() == item) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean hasDrop(GameTestHelper helper, Item item) {
        for (ItemStack stack : drops(helper)) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack takeDrop(GameTestHelper helper, Item expected) {
        for (var entity : new ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            if (entity.getItem().getItem() == expected) {
                ItemStack taken = entity.getItem().copy();
                clearDrops(helper);
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    private static List<ItemStack> drops(GameTestHelper helper) {
        List<ItemStack> result = new ArrayList<>();
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            result.add(entity.getItem());
        }
        return result;
    }

    private static void clearDrops(GameTestHelper helper) {
        for (var entity : new ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            entity.discard();
        }
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
