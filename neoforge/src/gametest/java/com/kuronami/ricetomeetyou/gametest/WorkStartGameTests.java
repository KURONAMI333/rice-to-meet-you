package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.network.WorkNetwork;
import com.kuronami.ricetomeetyou.register.ModBlocks;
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
import net.minecraft.world.InteractionResult;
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
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder("rice_to_meet_you")
public class WorkStartGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void startNotifiesListenerExactlyOnce(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        WorkRecordManager.StartListener previous = WorkRecordManager.getStartListener();
        AtomicInteger calls = new AtomicInteger();
        WorkRecordManager.setStartListener(info -> calls.incrementAndGet());
        try {
            WorkRecordManager.start(UUID.randomUUID(), pos, GametestWorkRecipes.GRIP,
                    List.of(new ItemStack(Items.WHEAT, 1)), HandWorkType.GRIP);
            check(helper, calls.get() == 1, "start did not notify the listener exactly once");
        } finally {
            WorkRecordManager.setStartListener(previous);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cancelC2SEquivalentRemovesRecordAndKeepsMaterials(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        UUID worker = UUID.randomUUID();
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        int materialsBefore = site.currentMaterials().size();
        WorkRecordManager.start(worker, pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP);

        WorkNetwork.handleCancelFor(worker, pos);

        check(helper, site.currentMaterials().size() == materialsBefore, "cancel consumed materials");
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(pos), pos,
                List.of(CheckOutcome.GREAT), site);
        check(helper, outcome.result() == WorkResult.DISCARDED, "cancelled record was not removed");
        check(helper, site.produced() == null, "cancel produced an item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void repeatedStartSharedKeepsWorkerAndCompletes(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        UUID worker = UUID.randomUUID();
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        WorkRecordManager.StartListener previous = WorkRecordManager.getStartListener();
        AtomicInteger starts = new AtomicInteger();
        WorkRecordManager.setStartListener(info -> {
            // 2度目の start はクライアントの cancelActive と同じ経路で作業者を共有記録から外す。
            if (starts.incrementAndGet() > 1) {
                WorkNetwork.handleCancelFor(worker, pos);
            }
        });
        try {
            WorkRecordManager.startShared(worker, pos, GametestWorkRecipes.GRIP,
                    site.currentMaterials(), HandWorkType.POUND);
            WorkRecordManager.startShared(worker, pos, GametestWorkRecipes.GRIP,
                    site.currentMaterials(), HandWorkType.POUND);
            check(helper, starts.get() == 1, "repeated startShared notified the client twice");
            var outcome = WorkRecordManager.completeShared(worker, Vec3.atCenterOf(pos), pos,
                    List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), site);
            check(helper, outcome.result() == WorkResult.COMPLETED,
                    "worker left the shared record after a repeated startShared");
            check(helper, site.produced() != null, "shared work did not produce an item");
        } finally {
            WorkRecordManager.setStartListener(previous);
        }
        helper.succeed();
    }

    /** 低い器具でも、外形の内側を右クリックすれば作業が始まること。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void lowDevicesStartHandWorkFromHitInsideTheirShape(GameTestHelper helper) {
        assertStartsFromShape(helper, new BlockPos(1, 1, 1), ModBlocks.SUSHI_OKE.get(),
                DeviceKind.SUSHI_OKE, new ItemStack(ModItems.COOKED_RICE.get()),
                new ItemStack(ModItems.VINEGAR.get()), false);
        assertStartsFromShape(helper, new BlockPos(2, 1, 1), ModBlocks.GRILL.get(),
                DeviceKind.GRILL, new ItemStack(GametestItems.GRILL_INPUT.get()),
                ItemStack.EMPTY, true);
        helper.succeed();
    }

    private static void assertStartsFromShape(GameTestHelper helper, BlockPos pos, Block block,
                                              DeviceKind kind, ItemStack first, ItemStack second,
                                              boolean heat) {
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, block.defaultBlockState());
        if (heat) {
            helper.setBlock(pos.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
        }
        IItemHandler items = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, items != null, kind + " has no item capability");
        items.insertItem(DeviceBlockEntity.INPUT_A, first, false);
        if (!second.isEmpty()) {
            items.insertItem(DeviceBlockEntity.INPUT_B, second, false);
        }

        var placement = kind.placement();
        Vec3 point = new Vec3(abs.getX() + (placement.minX() + placement.maxX()) / 32.0D,
                abs.getY() + placement.maxY() / 16.0D - 0.01D,
                abs.getZ() + (placement.minZ() + placement.maxZ()) / 32.0D);
        BlockState state = helper.getLevel().getBlockState(abs);
        check(helper, state.getShape(helper.getLevel(), abs).bounds()
                        .contains(point.subtract(Vec3.atLowerCornerOf(abs))),
                kind + " aim point is outside the reduced shape");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        BlockHitResult hit = new BlockHitResult(point, Direction.UP, abs, false);
        WorkRecordManager.StartListener previous = WorkRecordManager.getStartListener();
        AtomicInteger starts = new AtomicInteger();
        WorkRecordManager.setStartListener(info -> {
            if (info.pos().equals(abs) && info.worker().equals(player.getUUID())) {
                starts.incrementAndGet();
            }
        });
        try {
            check(helper, state.useWithoutItem(helper.getLevel(), player, hit) == InteractionResult.SUCCESS,
                    kind + " did not start hand work from a hit inside its shape");
            check(helper, starts.get() == 1, kind + " start listener did not fire exactly once");
            WorkRecordManager.cancel(player.getUUID(), abs);
        } finally {
            WorkRecordManager.setStartListener(previous);
        }
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
