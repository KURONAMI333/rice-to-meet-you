package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.P4dDishes;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** P4-D: 上げるの族7品（いか天・かぼちゃ天・かき揚げ・とんかつ・牛カツ・揚げ出し豆腐・湯葉刺し）。 */
@GameTestHolder("rice_to_meet_you")
public class P4dGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);
    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);
    private static final ResourceLocation OIL = ResourceLocation.fromNamespaceAndPath(MOD, "soybean_oil");

    private static final List<String> PREP_RECIPES = List.of("kakiage_vegetables", "battered_kakiage",
            "shredded_cabbage", "breaded_pork", "breaded_beef", "dusted_tofu");
    private static final List<String> FRYER_RECIPES = List.of("kakiage", "tonkatsu", "gyukatsu",
            "agedashi_tofu");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyP4dRecipeLoads(GameTestHelper helper) {
        for (String path : PREP_RECIPES) {
            PrepTableRecipe recipe = prep(helper, path);
            check(helper, recipe.result().getItem() != Items.AIR, "prep table recipe has no result: " + path);
        }
        check(helper, !prep(helper, "shredded_cabbage").needsSecond(),
                "shredded cabbage should need only the cabbage");
        check(helper, prep(helper, "breaded_pork").needsSecond()
                && prep(helper, "breaded_beef").needsSecond(),
                "breaded meat needs panko as the second material");
        Item[] fryerResults = { ModItems.KAKIAGE.get(), ModItems.FRIED_TONKATSU.get(),
                ModItems.FRIED_GYUKATSU.get(), ModItems.FRIED_AGEDASHI_TOFU.get() };
        for (int i = 0; i < FRYER_RECIPES.size(); i++) {
            String path = FRYER_RECIPES.get(i);
            DeviceRecipe recipe = deviceRecipe(helper, "fryer/" + path);
            check(helper, recipe.result().getItem() == fryerResults[i],
                    path + " did not make " + fryerResults[i]);
            check(helper, recipe.requiresHandWork() && recipe.resultCarriesQuality(),
                    path + " does not carry the lift work quality");
        }
        DeviceRecipe kakiage = deviceRecipe(helper, "fryer/kakiage");
        check(helper, !kakiage.byproduct().isEmpty()
                && kakiage.byproduct().getItem() == ModItems.TEMPURA_CRUMBS.get(),
                "kakiage did not give tempura crumbs");
        for (String path : List.of("tonkatsu", "gyukatsu", "agedashi_tofu")) {
            check(helper, deviceRecipe(helper, "fryer/" + path).byproduct().isEmpty(),
                    path + " should not give tempura crumbs");
        }
        check(helper, P4dDishes.ALL.size() == 7, "the seven P4-D dishes are not all defined");
        for (FixedDish dish : P4dDishes.ALL) {
            check(helper, DishCatalog.FIXED.contains(dish), dish.id() + " is not in the dish catalog");
            check(helper, dish.workType() == HandWorkType.LIFT, dish.id() + " does not use lift work");
            check(helper, !dish.effects().isEmpty(), dish.id() + " has no effect assigned");
        }
        check(helper, BowlAssembly.BOWL_DISH_IDS.contains(P4dDishes.YUBA_SASHI.id()),
                "yuba sashi is not assembled from parts on the plate");
        for (FixedDish dish : List.of(P4dDishes.SQUID_TEMPURA, P4dDishes.PUMPKIN_TEMPURA, P4dDishes.KAKIAGE)) {
            check(helper, !BowlAssembly.BOWL_DISH_IDS.contains(dish.id()),
                    dish.id() + " should be served as the fried item, not assembled");
        }
        for (FixedDish dish : List.of(P4dDishes.TONKATSU, P4dDishes.GYUKATSU, P4dDishes.AGEDASHI_TOFU)) {
            check(helper, BowlAssembly.BOWL_DISH_IDS.contains(dish.id()),
                    dish.id() + " is not assembled from the fried intermediate on the vessel");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTableMakesEveryP4dIntermediate(GameTestHelper helper) {
        Item[] inputs = { ModCrops.produce("onion").asItem(), ModItems.KAKIAGE_VEGETABLES.get(),
                ModCrops.produce("cabbage").asItem(), Items.PORKCHOP, Items.BEEF, ModItems.TOFU.get() };
        Item[] seconds = { Items.CARROT, ModItems.TEMPURA_BATTER.get(), null,
                ModItems.PANKO.get(), ModItems.PANKO.get(), ModItems.WHEAT_FLOUR.get() };
        Item[] results = { ModItems.KAKIAGE_VEGETABLES.get(), ModItems.BATTERED_KAKIAGE.get(),
                ModItems.SHREDDED_CABBAGE.get(), ModItems.BREADED_PORK.get(),
                ModItems.BREADED_BEEF.get(), ModItems.DUSTED_TOFU.get() };
        for (int i = 0; i < inputs.length; i++) {
            clearDrops(helper);
            helper.getLevel().destroyBlock(helper.absolutePos(TABLE), false);
            faceTable(helper);
            PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
            table.setTool(new ItemStack(ModItems.KNIFE.get()));
            placeOnTable(helper, new ItemStack(inputs[i]), false);
            if (seconds[i] != null) {
                placeOnTable(helper, new ItemStack(seconds[i]), true);
            }
            takeBare(helper);
            ItemStack made = takeDrop(helper, results[i]);
            check(helper, made.getItem() == results[i], "the prep table did not make " + results[i]);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fryerMakesFourFriedDishesWithLiftWorkQuality(GameTestHelper helper) {
        Item[] inputs = { ModItems.BATTERED_KAKIAGE.get(), ModItems.BREADED_PORK.get(),
                ModItems.BREADED_BEEF.get(), ModItems.DUSTED_TOFU.get() };
        Item[] results = { ModItems.KAKIAGE.get(), ModItems.FRIED_TONKATSU.get(),
                ModItems.FRIED_GYUKATSU.get(), ModItems.FRIED_AGEDASHI_TOFU.get() };
        boolean[] crumbs = { true, false, false, false };
        for (int i = 0; i < inputs.length; i++) {
            clearDrops(helper);
            DeviceBlockEntity device = heatFryer(helper);
            port(helper).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(inputs[i]), false);
            device.fillFluid(OIL, 1000, false);
            Player cook = player(helper);
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), cook, hit(helper))
                            .consumesAction(),
                    results[i] + ": the bare hand did not start the lift work");
            finish(device, cook, CheckOutcome.GREAT);
            ItemStack output = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, output.getItem() == results[i], "the fryer did not make " + results[i]);
            check(helper, ModDataComponents.getQuality(output) == Quality.SUPERB,
                    results[i] + " did not carry the lift work quality");
            boolean found = hasDrop(helper, ModItems.TEMPURA_CRUMBS.get());
            check(helper, found == crumbs[i], results[i] + " gave the wrong tempura crumbs");
            cleanup(helper);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void existingTempuraStillGivesCrumbs(GameTestHelper helper) {
        DeviceBlockEntity device = heatFryer(helper);
        port(helper).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.BATTERED_SQUID.get()), false);
        device.fillFluid(OIL, 1000, false);
        Player cook = player(helper);
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), cook, hit(helper));
        finish(device, cook, CheckOutcome.GREAT);
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.SQUID_TEMPURA.get(),
                "the fryer did not make squid tempura");
        check(helper, hasDrop(helper, ModItems.TEMPURA_CRUMBS.get()), "squid tempura gave no crumbs");
        cleanup(helper);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorLiftWorkMakesPoorTonkatsu(GameTestHelper helper) {
        DeviceBlockEntity device = heatFryer(helper);
        port(helper).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.BREADED_PORK.get()), false);
        device.fillFluid(OIL, 1000, false);
        Player cook = player(helper);
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), cook, hit(helper));
        finish(device, cook, CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS);
        ItemStack output = device.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, output.getItem() == ModItems.FRIED_TONKATSU.get(), "a poor batch made no fried tonkatsu");
        check(helper, ModDataComponents.getQuality(output) == Quality.POOR,
                "a poor batch did not carry poor quality");
        cleanup(helper);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyP4dDishIsServedFromItsVesselAndTheVesselReturns(GameTestHelper helper) {
        Block[] vessels = { ModBlocks.PLATE.get(), ModBlocks.PLATE.get(), ModBlocks.PLATE.get(),
                ModBlocks.PLATE.get(), ModBlocks.PLATE.get(), ModBlocks.CHAWAN.get(), ModBlocks.PLATE.get() };
        for (int i = 0; i < P4dDishes.ALL.size(); i++) {
            FixedDish definition = P4dDishes.ALL.get(i);
            helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
            helper.setBlock(VESSEL, vessels[i].defaultBlockState());
            Player server = player(helper);
            Item expected = item(definition.id());
            ItemStack served = quality(expected, Quality.FINE);
            server.setItemInHand(InteractionHand.MAIN_HAND, served);
            check(helper, helper.getBlockState(VESSEL).useItemOn(served, helper.getLevel(), server,
                            InteractionHand.MAIN_HAND, hitFor(helper, VESSEL, 0)) == ItemInteractionResult.SUCCESS,
                    definition.id() + " was refused by its vessel");
            VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
            check(helper, vessel.contents().count() == 1
                            && vessel.contents().placedItems().get(0).getItem() == expected,
                    definition.id() + " was not placed on the vessel: " + vessel.contents().placedItems());
            check(helper, vessel.contents().placedItems().get(0).has(DataComponents.FOOD),
                    definition.id() + " is not edible");
            check(helper, ModDataComponents.getQuality(vessel.contents().placedItems().get(0)) == Quality.FINE,
                    definition.id() + " lost its quality");
            Player eater = helper.makeMockPlayer(GameType.SURVIVAL);
            check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), eater,
                            hitFor(helper, VESSEL, 0)) == InteractionResult.SUCCESS,
                    definition.id() + " was not served");
            check(helper, helper.getBlockState(VESSEL).is(vessels[i]),
                    definition.id() + " removed its vessel");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void yubaSashiIsAssembledFromPartsOnThePlate(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
        Item[] parts = { ModItems.YUBA.get(), ModItems.SOY_SAUCE.get(), ModCrops.produce("wasabi").asItem() };
        int[] cells = { 0, 2, 6 };
        for (int i = 0; i < parts.length; i++) {
            Player cook = player(helper);
            ItemStack part = i == 0 ? quality(parts[i], Quality.FINE) : new ItemStack(parts[i]);
            cook.setItemInHand(InteractionHand.MAIN_HAND, part.copy());
            check(helper, helper.getBlockState(VESSEL).useItemOn(part, helper.getLevel(), cook,
                            InteractionHand.MAIN_HAND, hitFor(helper, VESSEL, cells[i]))
                            == ItemInteractionResult.SUCCESS,
                    "the plate refused " + parts[i]);
        }
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        check(helper, vessel.contents().count() == 1
                        && vessel.contents().placedItems().get(0).getItem() == ModItems.YUBA_SASHI.get(),
                "the parts did not become yuba sashi: " + vessel.contents().placedItems());
        check(helper, ModDataComponents.getQuality(vessel.contents().placedItems().get(0)) == Quality.FINE,
                "yuba sashi did not keep the yuba quality");
        Player eater = helper.makeMockPlayer(GameType.SURVIVAL);
        check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), eater,
                        hitFor(helper, VESSEL, 0)) == InteractionResult.SUCCESS,
                "the plate did not serve yuba sashi");
        check(helper, helper.getBlockState(VESSEL).is(ModBlocks.PLATE.get()), "the plate was removed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void friedDishesAreAssembledFromPartsOnTheVessel(GameTestHelper helper) {
        Item[][] allParts = {
                { ModItems.FRIED_TONKATSU.get(), ModItems.SHREDDED_CABBAGE.get(), ModItems.OKONOMI_SAUCE.get() },
                { ModItems.FRIED_GYUKATSU.get(), ModItems.SHREDDED_CABBAGE.get(), ModItems.OKONOMI_SAUCE.get() },
                { ModItems.FRIED_AGEDASHI_TOFU.get(), ModItems.TSUYU.get(), ModItems.GRATED_DAIKON.get() }
        };
        FixedDish[] dishes = { P4dDishes.TONKATSU, P4dDishes.GYUKATSU, P4dDishes.AGEDASHI_TOFU };
        Block[] vessels = { ModBlocks.PLATE.get(), ModBlocks.PLATE.get(), ModBlocks.CHAWAN.get() };
        int[][] cells = { { 0, 2, 6 }, { 0, 2, 6 }, { 0, 1, 2 } };
        for (int d = 0; d < dishes.length; d++) {
            helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
            helper.setBlock(VESSEL, vessels[d].defaultBlockState());
            int columns = vessels[d] == ModBlocks.CHAWAN.get() ? 2 : 3;
            for (int i = 0; i < allParts[d].length; i++) {
                Player cook = player(helper);
                ItemStack part = i == 0 ? quality(allParts[d][i], Quality.FINE) : new ItemStack(allParts[d][i]);
                cook.setItemInHand(InteractionHand.MAIN_HAND, part.copy());
                check(helper, helper.getBlockState(VESSEL).useItemOn(part, helper.getLevel(), cook,
                                InteractionHand.MAIN_HAND, hitForCell(helper, VESSEL, cells[d][i], columns))
                                == ItemInteractionResult.SUCCESS,
                        dishes[d].id() + ": the vessel refused " + allParts[d][i]);
            }
            VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
            check(helper, vessel.contents().count() == 1
                            && vessel.contents().placedItems().get(0).getItem() == item(dishes[d].id()),
                    dishes[d].id() + " did not assemble from parts: " + vessel.contents().placedItems());
            check(helper, ModDataComponents.getQuality(vessel.contents().placedItems().get(0)) == Quality.FINE,
                    dishes[d].id() + " did not keep the fried part quality");
        }
        helper.succeed();
    }

    private static Item item(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    private static ItemStack quality(Item item, Quality value) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.QUALITY, new QualityData(value));
        return stack;
    }

    private static PrepTableRecipe prep(GameTestHelper helper, String path) {
        return (PrepTableRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, "prep_table/" + path))
                .orElseThrow().value();
    }

    private static DeviceRecipe deviceRecipe(GameTestHelper helper, String path) {
        return (DeviceRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, path)).orElseThrow().value();
    }

    private static DeviceBlockEntity heatFryer(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FRYER.get().defaultBlockState());
        helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
        return helper.getBlockEntity(POS);
    }

    private static IItemHandler port(GameTestHelper helper) {
        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(POS), Direction.NORTH);
        check(helper, items != null, "no item port on the fryer");
        return items;
    }

    private static void finish(DeviceBlockEntity device, Player player, CheckOutcome... outcomes) {
        WorkRecordManager.complete(player.getUUID(), Vec3.atCenterOf(device.getBlockPos()),
                device.getBlockPos(), List.of(outcomes), device);
        for (int i = 0; i < 60; i++) {
            device.serverTick();
        }
    }

    private static void cleanup(GameTestHelper helper) {
        WaitTime.setSpeedMultiplierOverride(null);
        WorkRecordManager.discard(UUID.fromString("00000000-0000-0000-0000-000000000001"), POS);
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
    }

    private static void faceTable(GameTestHelper helper) {
        helper.setBlock(TABLE, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
    }

    private static void placeOnTable(GameTestHelper helper, ItemStack stack, boolean secondRow) {
        BlockState state = helper.getBlockState(TABLE);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockHitResult hit = new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D,
                abs.getZ() + (secondRow ? 0.875D : 0.625D)), Direction.UP, abs, false);
        check(helper, state.useItemOn(stack, helper.getLevel(), player(helper), InteractionHand.MAIN_HAND, hit)
                        == ItemInteractionResult.SUCCESS,
                "the material was not placed on the prep table");
    }

    private static void takeBare(GameTestHelper helper) {
        BlockState state = helper.getBlockState(TABLE);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockHitResult hit = new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D,
                abs.getZ() + 0.625D), Direction.UP, abs, false);
        check(helper, state.useWithoutItem(helper.getLevel(), player(helper), hit)
                        == InteractionResult.SUCCESS,
                "the bare hand did not take the prepared material");
    }

    private static boolean hasDrop(GameTestHelper helper, Item item) {
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack takeDrop(GameTestHelper helper, Item item) {
        for (var entity : new ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            if (entity.getItem().getItem() == item) {
                ItemStack taken = entity.getItem().copy();
                clearDrops(helper);
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void clearDrops(GameTestHelper helper) {
        for (var entity : new ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            entity.discard();
        }
    }

    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(POS)));
        return player;
    }

    private static BlockHitResult hit(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        return new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
    }

    private static BlockHitResult hitFor(GameTestHelper helper, BlockPos local, int cell) {
        return hitForCell(helper, local, cell, 3);
    }

    private static BlockHitResult hitForCell(GameTestHelper helper, BlockPos local, int cell, int columns) {
        BlockPos abs = helper.absolutePos(local);
        int column = cell % columns;
        int row = cell / columns;
        return new BlockHitResult(new Vec3(abs.getX() + (column + 0.5D) / columns,
                abs.getY() + 1.0D, abs.getZ() + (row + 0.5D) / columns), Direction.UP, abs, false);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
