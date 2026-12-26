package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.config.DevFastForwardConfig;
import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.fish.FishBucket;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import com.kuronami.ricetomeetyou.device.DeviceBlock;
import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceCapabilities;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceTags;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder("rice_to_meet_you")
public class RiceToMeetYouGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void skeletonIsRunning(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.DIAMOND_BLOCK);
        helper.assertBlockPresent(Blocks.DIAMOND_BLOCK, pos);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void completeWorkProducesQualityItem(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        UUID worker = UUID.randomUUID();
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        WorkRecordManager.start(worker, pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP);
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(pos), pos,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT), site);
        check(helper, outcome.result() == WorkResult.COMPLETED, "work was not completed");
        check(helper, outcome.quality() == Quality.SUPERB, "quality is not superb");
        check(helper, site.produced() != null && !site.produced().isEmpty(), "no output produced");
        check(helper, site.produced().getItem() == Items.COOKED_SALMON, "wrong output item");
        check(helper, ModDataComponents.getQuality(site.produced()) == Quality.SUPERB,
                "output does not carry quality");
        check(helper, site.currentMaterials().isEmpty(), "materials were not consumed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cancelKeepsMaterials(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        UUID worker = UUID.randomUUID();
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        WorkRecordManager.start(worker, pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP);
        WorkRecordManager.discard(worker, pos);
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(pos), pos,
                List.of(CheckOutcome.GREAT), site);
        check(helper, outcome.result() == WorkResult.DISCARDED, "cancelled work was not discarded");
        check(helper, site.currentMaterials().size() == 1, "cancel consumed materials");
        check(helper, site.produced() == null, "cancel produced an item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void removedMaterialsProduceNothing(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        UUID worker = UUID.randomUUID();
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        WorkRecordManager.start(worker, pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP);
        site.pullOneMaterial();
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(pos), pos,
                List.of(CheckOutcome.GREAT), site);
        check(helper, outcome.result() == WorkResult.DISCARDED, "missing materials were not detected");
        check(helper, site.produced() == null, "missing materials still produced an item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void emptyResultsProduceNothing(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        UUID worker = UUID.randomUUID();
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        WorkRecordManager.start(worker, pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP);
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(pos), pos, List.of(), site);
        check(helper, outcome.result() == WorkResult.DISCARDED, "empty results were not discarded");
        check(helper, site.currentMaterials().size() == 1, "empty results consumed materials");
        check(helper, site.produced() == null, "empty results produced an item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void autoPathProducesRegular(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        var outcome = WorkRecordManager.auto(pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP, site);
        check(helper, outcome.result() == WorkResult.COMPLETED, "auto path did not complete");
        check(helper, outcome.quality() == Quality.REGULAR, "auto path quality is not regular");
        check(helper, site.produced() != null
                && ModDataComponents.getQuality(site.produced()) == Quality.REGULAR,
                "auto path did not produce a regular item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselPlaceEatAndReturn(GameTestHelper helper) {
        var contents = DummyVessel.contents();
        check(helper, contents.place(0.1f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.SALMON)),
                "first dish was not placed");
        check(helper, contents.place(0.4f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.COD)),
                "second dish was not placed");
        check(helper, contents.count() == 2, "vessel does not hold two dishes");
        check(helper, contents.eatNext().getItem() == net.minecraft.world.item.Items.SALMON,
                "first eaten dish is wrong");
        check(helper, !contents.isEmpty(), "vessel emptied after one dish");
        check(helper, contents.eatNext().getItem() == net.minecraft.world.item.Items.COD,
                "second eaten dish is wrong");
        check(helper, contents.isEmpty(), "vessel is not empty after all dishes");
        check(helper, contents.returnVessel(new ItemStack(net.minecraft.world.item.Items.PAPER))
                .getItem() == net.minecraft.world.item.Items.PAPER, "vessel was not returned when empty");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselCapacityRejects(GameTestHelper helper) {
        var contents = DummyVessel.contents();
        check(helper, contents.place(0.1f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.SALMON)),
                "first dish was not placed");
        check(helper, contents.place(0.4f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.COD)),
                "second dish was not placed");
        check(helper, !contents.place(0.7f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.COD)),
                "vessel accepted a dish beyond capacity");
        check(helper, contents.count() == 2, "capacity changed the placed count");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselShadowMatchesPlacedIngredients(GameTestHelper helper) {
        var contents = DummyVessel.contents();
        contents.place(0.1f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.COD));
        contents.place(0.4f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.SALMON));
        check(helper, DummyVessel.matchesShadow(contents), "placed ingredients do not match the shadow");
        var wrong = DummyVessel.contents();
        wrong.place(0.1f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.SALMON));
        wrong.place(0.4f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.SALMON));
        check(helper, !DummyVessel.matchesShadow(wrong), "wrong ingredients matched the shadow");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sashimiWithTwoIngredientsAppliesTwoEffects(GameTestHelper helper) {
        var eater = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        DummyDishes.eat(DummyDishes.sashimi("tuna", "salmon"), eater);
        check(helper, eater.hasEffect(MobEffects.MOVEMENT_SPEED), "speed effect is missing");
        check(helper, eater.hasEffect(MobEffects.LUCK), "luck effect is missing");
        check(helper, eater.getEffect(MobEffects.MOVEMENT_SPEED).getDuration() == EffectDurations.REGULAR_TICKS / 2,
                "two ingredients did not share the base duration");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unknownIngredientHasNoEffect(GameTestHelper helper) {
        var eater = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        DummyDishes.eat(DummyDishes.sashimi("tuna", "other_mod_fish"), eater);
        check(helper, eater.hasEffect(MobEffects.MOVEMENT_SPEED), "known ingredient effect is missing");
        check(helper, !eater.hasEffect(MobEffects.LUCK), "unknown ingredient produced an effect");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bucketKeepsFishSizeOnRelease(GameTestHelper helper) {
        ItemStack bucket = new ItemStack(Items.BUCKET);
        FishBucket.capture(bucket, new FishSizeData(1.9f, FishTier.LARGE));
        ItemStack fish = FishBucket.release(bucket, new ItemStack(Items.SALMON));
        check(helper, FishSizes.data(fish).size() == 1.9f, "bucket did not keep the individual size");
        check(helper, FishSizes.tier(fish) == FishTier.LARGE, "released fish lost its tier");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeRoundsFishToTier(GameTestHelper helper) {
        ItemStack fish = new ItemStack(Items.SALMON);
        FishSizes.attach(fish, new FishSizeData(1.8f, FishTier.NONE));
        FishSizes.snap(fish, FishSizeRules.DEFAULT);
        check(helper, FishSizes.tier(fish) == FishTier.LARGE, "ikejime did not round the size to a tier");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void untieredFishIsMedium(GameTestHelper helper) {
        ItemStack fish = new ItemStack(Items.COD);
        check(helper, FishSizes.tier(fish) == FishTier.NONE, "untiered fish unexpectedly has a tier");
        check(helper, FishSizes.effectiveTier(fish) == FishTier.MEDIUM,
                "untiered fish was not treated as medium");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vanillaSalmonDropGetsTier(GameTestHelper helper) {
        var salmon = helper.spawn(EntityType.SALMON, new BlockPos(1, 1, 1));
        salmon.kill();
        ItemStack found = ItemStack.EMPTY;
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == Items.SALMON) {
                found = drop.getItem();
                break;
            }
        }
        check(helper, !found.isEmpty(), "vanilla salmon dropped no salmon item");
        check(helper, FishSizes.tier(found) == FishTier.NONE,
                "vanilla salmon drop must stay untiered so it stacks cleanly");
        check(helper, FishSizes.effectiveTier(found) == FishTier.MEDIUM,
                "vanilla salmon drop must still default to medium when cut");
        check(helper, ItemStack.isSameItemSameComponents(found, new ItemStack(Items.SALMON)),
                "vanilla salmon drop must stack with plain vanilla salmon");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void devFastForwardIsOffByDefault(GameTestHelper helper) {
        check(helper, !DevFastForwardConfig.enabled(), "dev fast-forward is on by default");
        check(helper, DevFastForwardConfig.cropMultiplier() == 1, "crop multiplier is not neutral by default");
        check(helper, DevFastForwardConfig.fermentMultiplier() == 1, "ferment multiplier is not neutral by default");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kamaCooksOnlyOnTaggedHeatSource(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.KAMA.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IItemHandler handler = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, handler != null, "no item capability on kama");
        handler.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.RICE.get(), 4), false);
        check(helper, device.fillFromBucket(), "water did not enter kama");
        check(helper, Blocks.CAMPFIRE.defaultBlockState().is(DeviceTags.HEAT_SOURCES),
                "campfire is not in heat_sources tag");

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "rice cooked without a heat source");

            helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
            check(helper, device.hasHeatSource(), "heat source below was not detected");
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.COOKED_RICE.get(),
                    "rice did not cook on a tagged heat source");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void waterEntersByBucketAndFluidCapability(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.KAMA.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);

        ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        ItemInteractionResult result = ((DeviceBlock) ModBlocks.KAMA.get()).useItemOn(
                bucket, helper.getLevel().getBlockState(abs), helper.getLevel(), abs,
                player, InteractionHand.MAIN_HAND, hit);
        check(helper, result == ItemInteractionResult.SUCCESS,
                "water bucket was not accepted (result=" + result + ", holdsWater=" + device.holdsWater()
                        + ", water=" + device.waterAmount() + ")");
        check(helper, device.waterAmount() == DeviceBlockEntity.BUCKET_AMOUNT,
                "bucket did not fill the device with water");

        IFluidHandler fluids = helper.getLevel().getCapability(
                Capabilities.FluidHandler.BLOCK, abs, Direction.NORTH);
        check(helper, fluids != null, "no fluid capability on kama");
        int added = fluids.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 500),
                IFluidHandler.FluidAction.EXECUTE);
        check(helper, added == 500 && device.waterAmount() == 1500,
                "fluid capability did not add water");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fermentationRunsSakeThenVinegarWithFastForward(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.SHIKOMI_DARU.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IItemHandler handler = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, handler != null, "no item capability on shikomi barrel");
        handler.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.RICE.get(), 2), false);
        check(helper, device.fillFromBucket(), "water did not enter shikomi barrel");

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 100; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "sake fermented without the paddle work");

            check(helper, device.autoWork(), "auto work did not start the sake fermentation");
            for (int i = 0; i < 100; i++) {
                device.serverTick();
            }
            ItemStack sake = device.extractItem(DeviceBlockEntity.OUTPUT, 1, false);
            check(helper, sake.getItem() == ModItems.SAKE.get(),
                    "first fermentation did not produce sake");
            check(helper, sake.getItem() != ModItems.VINEGAR.get(),
                    "vinegar appeared before sake");
            check(helper, ModDataComponents.getQuality(sake) == Quality.REGULAR,
                    "auto sake is not regular");

            device.setStackInSlot(DeviceBlockEntity.INPUT_A, ItemStack.EMPTY);
            handler.insertItem(DeviceBlockEntity.INPUT_A, sake, false);
            for (int i = 0; i < 100; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.VINEGAR.get(),
                    "second fermentation did not produce vinegar");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void riceAndWaterAloneDoNotFerment(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.SHIKOMI_DARU.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IItemHandler handler = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, handler != null, "no item capability on shikomi barrel");
        handler.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.RICE.get(), 2), false);
        check(helper, device.fillFromBucket(), "water did not enter shikomi barrel");

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 200; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "rice and water fermented without the paddle");
            check(helper, device.progress() == 0, "fermentation started without the paddle");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void paddleMakesSakeWithFineQuality(GameTestHelper helper) {
        assertPaddledSake(helper, List.of(CheckOutcome.GOOD, CheckOutcome.GOOD), Quality.FINE);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void paddleMakesSakeWithPoorQuality(GameTestHelper helper) {
        assertPaddledSake(helper,
                List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS), Quality.POOR);
        helper.succeed();
    }

    private static void assertPaddledSake(GameTestHelper helper, List<CheckOutcome> outcomes,
                                          Quality expected) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.SHIKOMI_DARU.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IItemHandler handler = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, handler != null, "no item capability on shikomi barrel");
        handler.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.RICE.get(), 2), false);
        check(helper, device.fillFromBucket(), "water did not enter shikomi barrel");

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            UUID worker = UUID.randomUUID();
            check(helper, device.startHandWork(worker), "paddle work did not start");
            WorkRecordManager.Outcome completed = WorkRecordManager.complete(worker,
                    Vec3.atCenterOf(abs), abs, outcomes, device);
            check(helper, completed.result() == WorkResult.COMPLETED, "paddle work was discarded");
            check(helper, completed.quality() == expected, "paddle quality is wrong");

            for (int i = 0; i < 100; i++) {
                device.serverTick();
            }
            ItemStack sake = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, sake.getItem() == ModItems.SAKE.get(), "paddle did not produce sake");
            check(helper, sake.has(ModDataComponents.QUALITY), "sake has no quality component");
            check(helper, ModDataComponents.getQuality(sake) == expected,
                    "sake does not carry the paddle quality " + expected);
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vinegarAcceptsAnySakeQualityAndCarriesNoQuality(GameTestHelper helper) {
        for (Quality quality : new Quality[] {Quality.SUPERB, Quality.POOR}) {
            BlockPos pos = new BlockPos(1, 2, 1);
            BlockPos abs = helper.absolutePos(pos);
            helper.setBlock(pos, ModBlocks.SHIKOMI_DARU.get().defaultBlockState());
            DeviceBlockEntity device = helper.getBlockEntity(pos);
            IItemHandler handler = helper.getLevel().getCapability(
                    Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
            check(helper, handler != null, "no item capability on shikomi barrel");
            ItemStack sake = new ItemStack(ModItems.SAKE.get());
            sake.set(ModDataComponents.QUALITY, new QualityData(quality));
            handler.insertItem(DeviceBlockEntity.INPUT_A, sake, false);

            WaitTime.setSpeedMultiplierOverride(20.0D);
            try {
                for (int i = 0; i < 100; i++) {
                    device.serverTick();
                }
                ItemStack vinegar = device.stackInSlot(DeviceBlockEntity.OUTPUT);
                check(helper, vinegar.getItem() == ModItems.VINEGAR.get(),
                        "sake of quality " + quality + " did not become vinegar");
                check(helper, !vinegar.has(ModDataComponents.QUALITY), "vinegar carries quality");
            } finally {
                WaitTime.setSpeedMultiplierOverride(null);
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mixingWorkMakesSushiRiceAndCancelKeepsMaterials(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.SUSHI_OKE.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IItemHandler handler = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, handler != null, "no item capability on sushi tub");
        handler.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.COOKED_RICE.get(), 1), false);
        handler.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.VINEGAR.get(), 1), false);

        UUID worker = UUID.randomUUID();
        WorkRecordManager.start(worker, abs, DeviceKind.SUSHI_OKE.recipeTypeId(),
                device.currentMaterials(), HandWorkType.MIX);
        WorkRecordManager.discard(worker, abs);
        WorkRecordManager.Outcome cancelled = WorkRecordManager.complete(worker,
                Vec3.atCenterOf(abs), abs, List.of(CheckOutcome.GREAT), device);
        check(helper, cancelled.result() == WorkResult.DISCARDED, "cancelled mix was not discarded");
        check(helper, device.currentMaterials().size() == 2, "cancel removed materials");
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(), "cancel produced sushi rice");

        WorkRecordManager.start(worker, abs, DeviceKind.SUSHI_OKE.recipeTypeId(),
                device.currentMaterials(), HandWorkType.MIX);
        WorkRecordManager.Outcome completed = WorkRecordManager.complete(worker,
                Vec3.atCenterOf(abs), abs, List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), device);
        check(helper, completed.result() == WorkResult.COMPLETED, "mix did not complete");
        ItemStack result = device.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, result.getItem() == ModItems.SUSHI_RICE.get(), "mix did not produce sushi rice");
        check(helper, !result.has(ModDataComponents.QUALITY), "sushi rice should not carry quality");
        check(helper, device.currentMaterials().stream().allMatch(ItemStack::isEmpty),
                "mix did not consume materials");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void itemCapabilityInsertsAndExtracts(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.SUSHI_OKE.get().defaultBlockState());
        IItemHandler handler = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, handler != null, "no item capability on sushi tub");

        ItemStack stack = new ItemStack(ModItems.COOKED_RICE.get(), 3);
        ItemStack remainder = handler.insertItem(DeviceBlockEntity.INPUT_A, stack, true);
        check(helper, remainder.isEmpty() && stack.getCount() == 3,
                "simulated insertion must report the same remainder as the real one without changing the stack");
        check(helper, handler.getStackInSlot(DeviceBlockEntity.INPUT_A).isEmpty(),
                "simulated insertion changed the device");

        remainder = handler.insertItem(DeviceBlockEntity.INPUT_A, stack, false);
        check(helper, remainder.isEmpty(), "insertion did not take the stack");
        check(helper, handler.getStackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 3,
                "inserted stack was not stored");

        ItemStack taken = handler.extractItem(DeviceBlockEntity.INPUT_A, 2, false);
        check(helper, taken.isEmpty() && handler.getStackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 3,
                "an input was pulled out through the item port");
        helper.succeed();
    }

}
