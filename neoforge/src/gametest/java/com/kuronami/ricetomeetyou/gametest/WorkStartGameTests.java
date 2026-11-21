package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import com.kuronami.ricetomeetyou.network.WorkNetwork;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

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

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
