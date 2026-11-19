package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlock;
import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceCapabilities;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceTags;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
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
        WorkRecordManager.cancel(worker, pos);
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
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == ModItems.SAKE.get(),
                    "first fermentation did not produce sake");
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() != ModItems.VINEGAR.get(),
                    "vinegar appeared before sake");

            ItemStack sake = device.extractItem(DeviceBlockEntity.OUTPUT, 1, false);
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
        WorkRecordManager.cancel(worker, abs);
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
        check(helper, remainder.getCount() == 3 && stack.getCount() == 3,
                "simulated insertion changed the stack");
        check(helper, handler.getStackInSlot(DeviceBlockEntity.INPUT_A).isEmpty(),
                "simulated insertion changed the device");

        remainder = handler.insertItem(DeviceBlockEntity.INPUT_A, stack, false);
        check(helper, remainder.isEmpty(), "insertion did not take the stack");
        check(helper, handler.getStackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 3,
                "inserted stack was not stored");

        ItemStack taken = handler.extractItem(DeviceBlockEntity.INPUT_A, 2, false);
        check(helper, taken.getCount() == 2 && handler.getStackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 1,
                "extraction did not return the requested amount");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
