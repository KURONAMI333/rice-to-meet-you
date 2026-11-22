package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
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

@GameTestHolder("rice_to_meet_you")
public class MillDryingSteamPoundGameTests {

    private static final BlockPos POS = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stoneMillGrindsWithoutNeedle(GameTestHelper helper) {
        BlockPos pos = POS;
        BlockPos abs = helper.absolutePos(pos);
        DeviceBlockEntity device = place(helper, pos, ModBlocks.STONE_MILL.get());
        check(helper, device.deviceKind().handWorkType() == HandWorkType.SPIN,
                "stone mill does not use the spin hand-work type");
        IItemHandler items = itemHandler(helper, abs);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.STONE_MILL_INPUT.get(), 1), false);

        Player player = nearPlayer(helper, abs);
        InteractionResult clicked = rightClickEmpty(helper, abs, player);
        check(helper, clicked == InteractionResult.SUCCESS, "stone mill did not start spin work on right click");

        for (int i = 0; i < 10; i++) {
            device.serverTick();
        }
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                "stone mill ground without finishing the work");
        check(helper, device.completeHoldWork(player.getUUID(), player.position()),
                "hold work did not complete without a needle");
        for (int i = 0; i < 5; i++) {
            device.serverTick();
        }
        ItemStack flour = device.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, flour.getItem() == Items.HAY_BLOCK, "stone mill did not produce its result");
        check(helper, ModDataComponents.getQuality(flour) == Quality.REGULAR,
                "no-check stone mill work did not produce regular quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stoneMillFinishesAtTheRequiredTimeAndNotBefore(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.STONE_MILL.get());
        itemHandler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(GametestItems.STONE_MILL_INPUT.get(), 1), false);
        DeviceRecipe recipe = device.currentRecipe();
        check(helper, recipe != null, "stone mill has no matching grinding recipe");

        WaitTime.setSpeedMultiplierOverride(1.0D);
        try {
            long required = Math.max(1L, recipe.durationTicks());
            check(helper, required >= 2, "the grinding recipe is too short to check early completion");

            Player player = nearPlayer(helper, abs);
            check(helper, rightClickEmpty(helper, abs, player) == InteractionResult.SUCCESS,
                    "stone mill did not start spin work on right click");
            check(helper, device.completeHoldWork(player.getUUID(), player.position()),
                    "hold work did not complete without a needle");

            for (int i = 0; i < required - 1; i++) {
                device.serverTick();
            }
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "stone mill ground before the required " + required + " ticks");
            check(helper, device.progress() == required - 1,
                    "progress does not advance one tick at a time");

            device.serverTick();
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.HAY_BLOCK,
                    "stone mill did not grind after the required " + required + " ticks");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stoneMillCompletionOutOfReachIsDiscarded(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.STONE_MILL.get());
        IItemHandler items = itemHandler(helper, abs);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(GametestItems.STONE_MILL_INPUT.get(), 1), false);

        Player player = nearPlayer(helper, abs);
        check(helper, rightClickEmpty(helper, abs, player) == InteractionResult.SUCCESS,
                "stone mill did not start spin work on right click");

        player.setPos(Vec3.atCenterOf(abs).add(20.0D, 0.0D, 0.0D));
        check(helper, !device.completeHoldWork(player.getUUID(), player.position()),
                "out-of-reach stone mill completion was accepted");
        tick(device, 5);
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                "out-of-reach completion produced flour");

        // 中心から 4.8（右クリックが届く距離）でも完了を受け付ける。前は中心から 4.0 で切っていた。
        Vec3 edgeOfReach = Vec3.atCenterOf(abs).add(4.8D, 0.0D, 0.0D);
        check(helper, device.completeHoldWork(player.getUUID(), edgeOfReach),
                "completion within right-click reach was discarded");
        tick(device, 5);
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.HAY_BLOCK,
                "stone mill did not grind after the player came back into reach");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stoneMillAutoPathProducesRegular(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.STONE_MILL.get());
        itemHandler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(GametestItems.STONE_MILL_INPUT.get(), 1), false);
        check(helper, device.autoWork(), "stone mill auto path did not run");
        tick(device, 5);
        ItemStack result = device.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, result.getItem() == Items.HAY_BLOCK, "auto path did not produce the result");
        check(helper, ModDataComponents.getQuality(result) == Quality.REGULAR,
                "auto path did not produce regular quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void deviceItemsAreExposedByCapabilityAndUpdateTag(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.STONE_MILL.get());
        IItemHandler items = itemHandler(helper, abs);
        ItemStack stack = new ItemStack(Items.WHEAT, 3);
        check(helper, items.insertItem(DeviceBlockEntity.INPUT_A, stack, true).isEmpty(),
                "simulated insertion did not report that the stack fits");
        check(helper, stack.getCount() == 3 && items.getStackInSlot(DeviceBlockEntity.INPUT_A).isEmpty(),
                "simulated insertion changed the stack or the device");
        check(helper, items.insertItem(DeviceBlockEntity.INPUT_A, stack, false).isEmpty(),
                "item capability did not insert");
        check(helper, items.extractItem(DeviceBlockEntity.INPUT_A, 2, false).isEmpty(),
                "item capability let an input be pulled out");

        CompoundTag tag = device.getUpdateTag(helper.getLevel().registryAccess());
        ListTag saved = tag.getList("Items", Tag.TAG_COMPOUND);
        check(helper, saved.size() == DeviceBlockEntity.SLOTS, "update tag has no item slots");
        check(helper, !saved.getCompound(DeviceBlockEntity.INPUT_A).isEmpty(),
                "update tag does not carry the device contents");

        device.setStackInSlot(DeviceBlockEntity.OUTPUT, new ItemStack(Items.BREAD, 2));
        check(helper, items.extractItem(DeviceBlockEntity.OUTPUT, 1, false).getItem() == Items.BREAD
                && items.getStackInSlot(DeviceBlockEntity.OUTPUT).getCount() == 1,
                "item capability did not extract the output");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dryingBasketOnlyWorksUnderOpenSky(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.DRYING_BASKET.get());
        itemHandler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.WHEAT, 1), false);

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            helper.setBlock(POS.above(), Blocks.STONE);
            check(helper, !device.hasSkyAccess(), "a block above did not hide the sky");
            tick(device, 20);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "drying basket dried without open sky");
            check(helper, device.progress() == 0, "drying started without open sky");

            helper.setBlock(POS.above(), Blocks.AIR);
            // GameTest の区画は天井にバリアがあるので、干し籠の真上の柱だけ空ける
            for (BlockPos up = abs.above(); up.getY() < helper.getLevel().getMaxBuildHeight(); up = up.above()) {
                if (!helper.getLevel().getBlockState(up).isAir()) {
                    helper.getLevel().setBlock(up, Blocks.AIR.defaultBlockState(), 3);
                }
                if (up.getY() > abs.getY() + 8) {
                    break;
                }
            }
            check(helper, device.hasSkyAccess(), "open sky was not detected");
            tick(device, 3);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.HAY_BLOCK,
                    "drying basket did not dry under open sky");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void steamerNeedsHeatAndWater(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.STEAMER.get());
        check(helper, device.holdsWater(), "steamer has no water tank");
        IItemHandler items = itemHandler(helper, abs);
        items.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.WHEAT, 1), false);

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            tick(device, 20);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "steamer ran with no heat and no water");

            helper.setBlock(POS.below(), Blocks.CAMPFIRE);
            check(helper, device.hasHeatSource(), "heat source below was not detected");
            tick(device, 20);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                    "steamer ran with heat but no water");

            Player player = nearPlayer(helper, abs);
            ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
            BlockHitResult hit = hit(abs);
            ItemInteractionResult result = helper.getLevel().getBlockState(abs).useItemOn(
                    bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            check(helper, result == ItemInteractionResult.SUCCESS, "water bucket was not accepted by the steamer");
            check(helper, device.waterAmount() == DeviceBlockEntity.BUCKET_AMOUNT,
                    "right-click bucket did not fill the steamer");
            check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Items.BUCKET,
                    "bucket was not emptied");

            IFluidHandler fluids = helper.getLevel().getCapability(
                    Capabilities.FluidHandler.BLOCK, abs, Direction.NORTH);
            check(helper, fluids != null, "steamer has no fluid capability");
            check(helper, fluids.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 200),
                    IFluidHandler.FluidAction.EXECUTE) == 200, "fluid capability did not add water");

            tick(device, 3);
            check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.BREAD,
                    "steamer did not steam with heat and water");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mortarCombinesTwoPlayersIntoOneWork(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.MORTAR.get());
        check(helper, device.deviceKind().handWorkType() == HandWorkType.POUND,
                "mortar does not use the pound hand-work type");
        itemHandler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.WHEAT, 1), false);

        int before = WorkRecordManager.sharedRecordCount();
        Player first = nearPlayer(helper, abs);
        Player second = nearPlayer(helper, abs);
        check(helper, rightClickEmpty(helper, abs, first) == InteractionResult.SUCCESS,
                "first player could not start pounding");
        check(helper, rightClickEmpty(helper, abs, second) == InteractionResult.SUCCESS,
                "second player could not start pounding");
        check(helper, WorkRecordManager.sharedRecordCount() == before + 1,
                "two players did not share one work record");

        tick(device, 10);
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                "mortar pounded before the work was finished");
        check(helper, !device.completeSharedWork(first.getUUID(), Vec3.atCenterOf(abs),
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT)), "first player finished the shared work alone");
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                "first player's submission produced the result early");
        check(helper, device.completeSharedWork(second.getUUID(), Vec3.atCenterOf(abs),
                List.of(CheckOutcome.MISS, CheckOutcome.MISS)), "second player did not finish the shared work");
        // 搗き終えて出来上がりを待つ間に右クリックしても、2回目の作業は始まらない（出来の引き直しにならない）
        check(helper, rightClickEmpty(helper, abs, first) != InteractionResult.SUCCESS
                        && WorkRecordManager.sharedRecordCount() == before,
                "a finished pounding could be started again while waiting for the result");
        tick(device, 5);
        ItemStack mochi = device.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, mochi.getItem() == Items.HAY_BLOCK, "mortar did not produce its result");
        check(helper, ModDataComponents.getQuality(mochi) == Quality.REGULAR,
                "two players' results were not combined into one record");
        check(helper, WorkRecordManager.sharedRecordCount() == before, "shared work record was not cleared");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mortarWorksWithOnePlayer(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.MORTAR.get());
        itemHandler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.WHEAT, 1), false);
        Player player = nearPlayer(helper, abs);
        check(helper, rightClickEmpty(helper, abs, player) == InteractionResult.SUCCESS,
                "one player could not start pounding");
        check(helper, device.completeSharedWork(player.getUUID(), Vec3.atCenterOf(abs),
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT)), "solo pounding did not finish");
        tick(device, 5);
        check(helper, ModDataComponents.getQuality(device.stackInSlot(DeviceBlockEntity.OUTPUT))
                == Quality.SUPERB, "solo pounding did not carry its quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mortarAutoPathProducesRegular(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        DeviceBlockEntity device = place(helper, POS, ModBlocks.MORTAR.get());
        itemHandler(helper, abs).insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.WHEAT, 1), false);
        check(helper, device.autoWork(), "mortar auto path did not run");
        tick(device, 5);
        check(helper, ModDataComponents.getQuality(device.stackInSlot(DeviceBlockEntity.OUTPUT))
                == Quality.REGULAR, "mortar auto path did not produce regular quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void devicesDropThemselvesAndContents(GameTestHelper helper) {
        Block[] blocks = {ModBlocks.STONE_MILL.get(), ModBlocks.DRYING_BASKET.get(),
                ModBlocks.STEAMER.get(), ModBlocks.MORTAR.get()};
        net.minecraft.world.item.Item[] items = {ModItems.STONE_MILL.get(), ModItems.DRYING_BASKET.get(),
                ModItems.STEAMER.get(), ModItems.MORTAR.get()};
        for (int i = 0; i < blocks.length; i++) {
            for (var dropped : helper.getEntities(net.minecraft.world.entity.EntityType.ITEM)) {
                dropped.discard();
            }
            DeviceBlockEntity device = place(helper, POS, blocks[i]);
            device.setStackInSlot(DeviceBlockEntity.INPUT_A, new ItemStack(Items.WHEAT, 2));
            helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
            check(helper, countItem(helper, items[i]) > 0, "device itself did not drop: " + blocks[i]);
            check(helper, countItem(helper, Items.WHEAT) > 0, "device contents did not drop: " + blocks[i]);
        }
        helper.succeed();
    }

    private static int countItem(GameTestHelper helper, net.minecraft.world.item.Item item) {
        int count = 0;
        for (var entity : helper.getEntities(net.minecraft.world.entity.EntityType.ITEM)) {
            if (entity.getItem().getItem() == item) {
                count += entity.getItem().getCount();
            }
        }
        return count;
    }

    private static DeviceBlockEntity place(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, block.defaultBlockState());
        return helper.getBlockEntity(pos);
    }

    private static IItemHandler itemHandler(GameTestHelper helper, BlockPos abs) {
        IItemHandler handler = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, handler != null, "no item capability on device");
        return handler;
    }

    private static BlockHitResult hit(BlockPos abs) {
        return new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
    }

    private static Player nearPlayer(GameTestHelper helper, BlockPos abs) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(abs));
        return player;
    }

    private static InteractionResult rightClickEmpty(GameTestHelper helper, BlockPos abs, Player player) {
        BlockState state = helper.getLevel().getBlockState(abs);
        return state.useWithoutItem(helper.getLevel(), player, hit(abs));
    }

    private static void tick(DeviceBlockEntity device, int times) {
        for (int i = 0; i < times; i++) {
            device.serverTick();
        }
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
