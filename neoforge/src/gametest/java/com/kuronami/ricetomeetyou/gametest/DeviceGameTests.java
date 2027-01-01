package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceCapabilities;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceTags;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 熱を使う3器具（鍋・揚げ鍋・焼き台）。材料搬入は capability、バケツと手仕事はブロックの右クリック入口から。 */
@GameTestHolder("rice_to_meet_you")
public class DeviceGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potBoilsOnlyOnTaggedHeatSource(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.POT.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, items != null, "no item capability on pot");
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.RICE.get(), 2), false);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        BlockState state = helper.getLevel().getBlockState(abs);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        ItemInteractionResult used = state.useItemOn(bucket, helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hit);
        check(helper, used == ItemInteractionResult.SUCCESS, "water bucket was not accepted by the pot");
        check(helper, device.fluidAmount() == DeviceBlockEntity.BUCKET_AMOUNT,
                "bucket did not fill the pot with water");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Items.BUCKET,
                "bucket was not returned after filling");

        IFluidHandler fluids = helper.getLevel().getCapability(
                Capabilities.FluidHandler.BLOCK, abs, Direction.NORTH);
        check(helper, fluids != null, "no fluid capability on pot");
        int added = fluids.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 500),
                IFluidHandler.FluidAction.EXECUTE);
        check(helper, added == 500 && device.fluidAmount() == 1500,
                "fluid capability did not add water to the pot");
        FluidStack wrongKind = fluids.drain(new FluidStack(net.minecraft.world.level.material.Fluids.LAVA, 500),
                IFluidHandler.FluidAction.EXECUTE);
        check(helper, wrongKind.isEmpty() && device.fluidAmount() == 1500,
                "draining another fluid took water out of the pot");

        check(helper, Blocks.CAMPFIRE.defaultBlockState().is(DeviceTags.HEAT_SOURCES),
                "campfire is not a heat source");
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "pot boiled without a heat source");

            helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
            check(helper, device.hasHeatSource(), "heat source below was not detected");
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.BREAD,
                    "pot did not boil on a tagged heat source");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potLiftWorkBlocksProgressUntilFinished(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.POT.get().defaultBlockState());
        helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        check(helper, device.deviceKind().handWorkType() == HandWorkType.LIFT,
                "pot does not use the lift hand work");
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.POT_INPUT.get(), 1), false);
        fillByBucket(helper, abs, device);

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "lift recipe produced without the hand work");

            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            BlockState state = helper.getLevel().getBlockState(abs);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            state.useWithoutItem(helper.getLevel(), player, hit);
            WorkRecordManager.Outcome bareHand = WorkRecordManager.complete(player.getUUID(),
                    Vec3.atCenterOf(abs), abs, List.of(com.kuronami.ricetomeetyou.skillcheck.CheckOutcome.GREAT),
                    device);
            check(helper, bareHand.result() == WorkResult.DISCARDED, "bare hand started pot lift work");
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "bare hand produced the lift result");
            if (device.stackInSlot(DeviceBlockEntity.INPUT_A).isEmpty()) {
                items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.POT_INPUT.get(), 1), false);
            }

            ItemStack strainer = new ItemStack(ModItems.NOODLE_STRAINER.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, strainer);
            check(helper, state.useItemOn(strainer, helper.getLevel(), player,
                            InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                    "noodle strainer did not start pot lift work");
            check(helper, strainer.getCount() == 1
                            && player.getItemInHand(InteractionHand.MAIN_HAND).getItem()
                            == ModItems.NOODLE_STRAINER.get(),
                    "noodle strainer was consumed");
            WorkRecordManager.Outcome done = WorkRecordManager.complete(player.getUUID(),
                    Vec3.atCenterOf(abs), abs, List.of(com.kuronami.ricetomeetyou.skillcheck.CheckOutcome.GREAT),
                    device);
            check(helper, done.result() == WorkResult.COMPLETED, "lift work was discarded");
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.COOKED_SALMON,
                    "lift work did not finish the recipe");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potLiftAcceptsStrainerFromTagOfAnotherMod(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.POT.get().defaultBlockState());
        helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.POT_INPUT.get(), 1), false);
        fillByBucket(helper, abs, device);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockState state = helper.getLevel().getBlockState(abs);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        ItemStack foreignStrainer = new ItemStack(GametestItems.ALT_STRAINER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, foreignStrainer);
        check(helper, state.useItemOn(foreignStrainer, helper.getLevel(), player,
                        InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "tagged strainer from another mod did not start pot lift work");
        WorkRecordManager.Outcome done = WorkRecordManager.complete(player.getUUID(),
                Vec3.atCenterOf(abs), abs, List.of(com.kuronami.ricetomeetyou.skillcheck.CheckOutcome.GREAT),
                device);
        check(helper, done.result() == WorkResult.COMPLETED, "tagged strainer lift work was discarded");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potAutoWorkNeedsNoTool(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.POT.get().defaultBlockState());
        helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.POT_INPUT.get(), 1), false);
        fillByBucket(helper, abs, device);

        check(helper, device.autoWork(), "pot auto work did not complete without a tool");
        for (int i = 0; i < 60; i++) {
            device.serverTick();
        }
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.COOKED_SALMON,
                "pot auto work did not produce the result");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fryerTakesDataDrivenFluidAndLifts(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.FRYER.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        check(helper, device.deviceKind().handWorkType() == HandWorkType.LIFT,
                "fryer does not use the lift hand work");
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.FRYER_INPUT.get(), 1), false);

        check(helper, DeviceKind.FRYER.defaultFluid().toString().equals("rice_to_meet_you:soybean_oil"),
                "fryer default fluid is not soybean oil");
        check(helper, device.acceptedFluid().toString().equals("minecraft:lava"),
                "fryer accepted fluid is not the recipe fluid");
        IFluidHandler fluids = helper.getLevel().getCapability(
                Capabilities.FluidHandler.BLOCK, abs, Direction.NORTH);
        check(helper, fluids != null, "no fluid capability on fryer");
        int added = fluids.fill(new FluidStack(net.minecraft.world.level.material.Fluids.LAVA, 1000),
                IFluidHandler.FluidAction.EXECUTE);
        check(helper, added == 1000 && device.fluidAmount() == 1000,
                "fluid capability did not add the recipe fluid");
        check(helper, device.fluidId().toString().equals("minecraft:lava"),
                "held fluid id did not follow the recipe data");

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "fryer produced without a heat source");

            helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "fryer produced without the hand work");

            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            BlockState state = helper.getLevel().getBlockState(abs);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
            state.useWithoutItem(helper.getLevel(), player, hit);
            WorkRecordManager.Outcome done = WorkRecordManager.complete(player.getUUID(),
                    Vec3.atCenterOf(abs), abs, List.of(com.kuronami.ricetomeetyou.skillcheck.CheckOutcome.GREAT),
                    device);
            check(helper, done.result() == WorkResult.COMPLETED, "fryer lift work was discarded");
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.COOKED_CHICKEN,
                    "fryer did not finish the recipe");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void grillTurnsOnlyOnHeatWithTurnWork(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.GRILL.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        check(helper, !device.holdsFluid(), "grill unexpectedly holds a fluid");
        check(helper, helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, abs, Direction.NORTH) == null,
                "grill unexpectedly exposes a fluid capability");
        check(helper, device.deviceKind().handWorkType() == HandWorkType.TURN,
                "grill does not use the turn hand work");
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.GRILL_INPUT.get(), 1), false);

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "grill cooked without a heat source");

            helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "grill cooked without the turn work");

            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            BlockState state = helper.getLevel().getBlockState(abs);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
            state.useWithoutItem(helper.getLevel(), player, hit);
            WorkRecordManager.Outcome done = WorkRecordManager.complete(player.getUUID(),
                    Vec3.atCenterOf(abs), abs, List.of(com.kuronami.ricetomeetyou.skillcheck.CheckOutcome.GREAT),
                    device);
            check(helper, done.result() == WorkResult.COMPLETED, "turn work was discarded");
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.BAKED_POTATO,
                    "grill did not finish the recipe");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void heatDevicesHaveBlockItemsAndSyncContents(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        net.minecraft.world.level.block.Block[] blocks = {
                ModBlocks.POT.get(), ModBlocks.FRYER.get(), ModBlocks.GRILL.get()
        };
        net.minecraft.world.item.Item[] items = {
                ModItems.POT.get(), ModItems.FRYER.get(), ModItems.GRILL.get()
        };
        for (int i = 0; i < blocks.length; i++) {
            check(helper, items[i] instanceof BlockItem blockItem && blockItem.getBlock() == blocks[i],
                    "missing BlockItem for " + blocks[i]);
            helper.setBlock(pos, blocks[i].defaultBlockState());
            DeviceBlockEntity device = helper.getBlockEntity(pos);
            IItemHandler port = helper.getLevel().getCapability(
                    Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.NORTH);
            check(helper, port != null, "no item capability on " + blocks[i]);
            port.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.WHEAT, 3), false);
            check(helper, port.extractItem(DeviceBlockEntity.INPUT_A, 1, false).isEmpty()
                    && port.getStackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 3,
                    "item capability let an input be pulled out of " + blocks[i]);

            CompoundTag tag = device.getUpdateTag(helper.getLevel().registryAccess());
            check(helper, tag.contains("Items") && tag.getList("Items", net.minecraft.nbt.Tag.TAG_COMPOUND).size() > 0,
                    "update tag has no contents for " + blocks[i]);
            check(helper, tag.contains("fluid"), "update tag has no fluid id for " + blocks[i]);
            DeviceBlockEntity received = new DeviceBlockEntity(helper.absolutePos(pos), blocks[i].defaultBlockState());
            received.readUpdateTag(tag, helper.getLevel().registryAccess());
            check(helper, received.stackInSlot(DeviceBlockEntity.INPUT_A).getItem() == Items.WHEAT,
                    "update tag did not carry the contents for " + blocks[i]);
            helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingHeatDevicesDropsSelfAndContents(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        net.minecraft.world.level.block.Block[] blocks = {
                ModBlocks.POT.get(), ModBlocks.FRYER.get(), ModBlocks.GRILL.get()
        };
        net.minecraft.world.item.Item[] items = {
                ModItems.POT.get(), ModItems.FRYER.get(), ModItems.GRILL.get()
        };
        for (int i = 0; i < blocks.length; i++) {
            helper.setBlock(pos, blocks[i].defaultBlockState());
            DeviceBlockEntity device = helper.getBlockEntity(pos);
            device.setStackInSlot(DeviceBlockEntity.INPUT_A, new ItemStack(Items.WHEAT, 3));
            helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
            helper.assertItemEntityPresent(items[i], pos, 2.0);
            helper.assertItemEntityPresent(Items.WHEAT, pos, 2.0);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hotWaterScoopsFromHeatedPot(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.POT.get().defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        fillByBucket(helper, abs, device);
        check(helper, device.waterAmount() == 1000, "pot was not filled with water");
        BlockState state = helper.getLevel().getBlockState(abs);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        Player cold = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack coldBottle = new ItemStack(Items.GLASS_BOTTLE);
        cold.setItemInHand(InteractionHand.MAIN_HAND, coldBottle);
        state.useItemOn(coldBottle, helper.getLevel(), cold, InteractionHand.MAIN_HAND, hit);
        check(helper, device.waterAmount() == 1000 && !cold.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.HOT_WATER.get()),
                "unheated pot scooped hot water");
        device.setStackInSlot(DeviceBlockEntity.INPUT_A, ItemStack.EMPTY);

        helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
        device.drainWater(800, false);
        Player shallow = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack shallowBottle = new ItemStack(Items.GLASS_BOTTLE);
        shallow.setItemInHand(InteractionHand.MAIN_HAND, shallowBottle);
        state.useItemOn(shallowBottle, helper.getLevel(), shallow, InteractionHand.MAIN_HAND, hit);
        check(helper, device.waterAmount() == 200 && !shallow.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.HOT_WATER.get()),
                "heated pot with 200mB scooped hot water");
        device.setStackInSlot(DeviceBlockEntity.INPUT_A, ItemStack.EMPTY);

        device.fillWater(800, false);
        device.setStackInSlot(DeviceBlockEntity.INPUT_A, new ItemStack(Items.WHEAT));
        Player blocked = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack blockedBottle = new ItemStack(Items.GLASS_BOTTLE);
        blocked.setItemInHand(InteractionHand.MAIN_HAND, blockedBottle);
        state.useItemOn(blockedBottle, helper.getLevel(), blocked, InteractionHand.MAIN_HAND, hit);
        check(helper, device.waterAmount() == 1000 && !blocked.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.HOT_WATER.get()),
                "pot with an input item scooped hot water");
        device.setStackInSlot(DeviceBlockEntity.INPUT_A, ItemStack.EMPTY);
        device.setStackInSlot(DeviceBlockEntity.INPUT_B, ItemStack.EMPTY);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        player.setItemInHand(InteractionHand.MAIN_HAND, bottle);
        ItemInteractionResult result = state.useItemOn(bottle, helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hit);
        check(helper, result == ItemInteractionResult.SUCCESS,
                "heated pot did not answer a glass bottle");
        check(helper, device.waterAmount() == 750, "scooping hot water did not use 250mB");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.HOT_WATER.get()),
                "glass bottle did not turn into hot water");
        check(helper, bottle.isEmpty(), "glass bottle was not consumed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void waterBottlePoursIntoWaterDevices(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        net.minecraft.world.level.block.Block[] blocks = {
                ModBlocks.KAMA.get(), ModBlocks.SHIKOMI_DARU.get(), ModBlocks.POT.get(),
                ModBlocks.STEAMER.get()
        };
        for (net.minecraft.world.level.block.Block block : blocks) {
            helper.getLevel().destroyBlock(abs, false);
            helper.setBlock(pos, block);
            BlockState state = helper.getLevel().getBlockState(abs);
            DeviceBlockEntity device = helper.getBlockEntity(pos);
            ItemStack bottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, bottle);
            ItemInteractionResult result = state.useItemOn(bottle, helper.getLevel(), player,
                    InteractionHand.MAIN_HAND, hit);
            check(helper, result == ItemInteractionResult.SUCCESS,
                    block + " did not answer a water bottle");
            check(helper, device.waterAmount() == 250,
                    block + " did not receive 250mB from a water bottle");
            check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.GLASS_BOTTLE),
                    block + " did not return an empty glass bottle");
        }

        helper.getLevel().destroyBlock(abs, false);
        helper.setBlock(pos, ModBlocks.POT.get().defaultBlockState());
        BlockState state = helper.getLevel().getBlockState(abs);
        DeviceBlockEntity pot = helper.getBlockEntity(pos);
        ItemStack potion = PotionContents.createItemStack(Items.POTION, Potions.AWKWARD);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, potion);
        ItemInteractionResult result = state.useItemOn(potion, helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hit);
        check(helper, result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION,
                "pot answered a non-water potion");
        check(helper, pot.waterAmount() == 0, "non-water potion added water");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.POTION)
                        && player.getItemInHand(InteractionHand.MAIN_HAND).getCount() == 1,
                "non-water potion was consumed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void handWorkDevicesAllowBareHandRetrievalWhenIdleAndSneakMidCook(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);

        // 1. 揚げ鍋・鍋・フライパンで未開始（progress == 0）時に素手右クリックで投入食材を取り出せる
        Object[][] idleCases = {
                {ModBlocks.FRYER.get(), ModItems.TOFU.get()},
                {ModBlocks.POT.get(), Items.EGG},
                {ModBlocks.PAN.get(), ModItems.RAW_GYOZA.get()}
        };
        for (Object[] c : idleCases) {
            net.minecraft.world.level.block.Block block = (net.minecraft.world.level.block.Block) c[0];
            net.minecraft.world.item.Item ingredient = (net.minecraft.world.item.Item) c[1];
            helper.setBlock(pos.below(), Blocks.AIR.defaultBlockState());
            helper.setBlock(pos, block.defaultBlockState());
            DeviceBlockEntity device = helper.getBlockEntity(pos);
            device.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ingredient), false);
            check(helper, device.progress() == 0 && !device.stackInSlot(DeviceBlockEntity.INPUT_A).isEmpty(),
                    block + " did not hold idle ingredient");

            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.setShiftKeyDown(false);
            net.minecraft.world.InteractionResult res = helper.getLevel().getBlockState(abs)
                    .useWithoutItem(helper.getLevel(), player, hit);
            check(helper, res.consumesAction(),
                    block + " bare-hand click failed to retrieve idle ingredient");
            check(helper, device.stackInSlot(DeviceBlockEntity.INPUT_A).isEmpty(),
                    block + " input slot was not emptied after bare-hand retrieval");
            check(helper, player.getInventory().countItem(ingredient) == 1,
                    block + " did not return idle ingredient to player");
        }

        // 2. 鍋・フライパンで調理進行中（progress > 0）に素手しゃがみ右クリックでキャンセル取り出しできる
        helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
        helper.setBlock(pos, ModBlocks.POT.get().defaultBlockState());
        DeviceBlockEntity pot = helper.getBlockEntity(pos);
        fillByBucket(helper, abs, pot);
        pot.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.EGG), false);
        for (int i = 0; i < 6; i++) {
            pot.serverTick();
        }
        check(helper, pot.progress() > 0, "pot did not start boiling egg");
        Player potPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        potPlayer.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        potPlayer.setShiftKeyDown(true);
        potPlayer.setPose(net.minecraft.world.entity.Pose.CROUCHING);
        check(helper, helper.getLevel().getBlockState(abs)
                .useWithoutItem(helper.getLevel(), potPlayer, hit).consumesAction(),
                "pot sneak bare-hand click failed mid-cook");
        check(helper, pot.stackInSlot(DeviceBlockEntity.INPUT_A).isEmpty()
                && potPlayer.getInventory().countItem(Items.EGG) == 1,
                "pot did not return egg on sneak cancel mid-cook");

        helper.setBlock(pos, ModBlocks.FRYER.get().defaultBlockState());
        DeviceBlockEntity fryer = helper.getBlockEntity(pos);
        Player oilPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack oil = new ItemStack(ModItems.SOYBEAN_OIL.get());
        oilPlayer.setItemInHand(InteractionHand.MAIN_HAND, oil);
        helper.getLevel().getBlockState(abs).useItemOn(oil, helper.getLevel(), oilPlayer, InteractionHand.MAIN_HAND, hit);
        fryer.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.TOFU.get()), false);
        for (int i = 0; i < 6; i++) {
            fryer.serverTick();
        }
        check(helper, fryer.progress() > 0, "fryer did not start frying tofu");
        Player fryerPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        fryerPlayer.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        fryerPlayer.setShiftKeyDown(true);
        fryerPlayer.setPose(net.minecraft.world.entity.Pose.CROUCHING);
        check(helper, helper.getLevel().getBlockState(abs)
                .useWithoutItem(helper.getLevel(), fryerPlayer, hit).consumesAction(),
                "fryer sneak bare-hand click failed mid-cook");
        check(helper, fryer.stackInSlot(DeviceBlockEntity.INPUT_A).isEmpty()
                && fryerPlayer.getInventory().countItem(ModItems.TOFU.get()) == 1,
                "fryer did not return tofu on sneak cancel mid-cook");

        helper.succeed();
    }

    private static void fillByBucket(GameTestHelper helper, BlockPos abs, DeviceBlockEntity device) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        BlockState state = helper.getLevel().getBlockState(abs);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
        check(helper, state.useItemOn(bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit)
                        == ItemInteractionResult.SUCCESS,
                "water bucket was not accepted by " + device.deviceKind());
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
