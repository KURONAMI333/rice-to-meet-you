package com.kuronami.ricetomeetyou.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

class WorkRecordManagerTest {

    private static final BlockPos POS = new BlockPos(2, 2, 2);
    private static final Vec3 NEAR = new Vec3(2.5, 2.0, 2.5);
    //? if >=1.21.11 {
    /*private static final Identifier RECIPE =
    *///?} else {
    private static final ResourceLocation RECIPE =
    //?}
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("rice_to_meet_you", "test_grip");
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "test_grip");
            //?}

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    @Test
    void startNotifiesListenerExactlyOnce() {
        AtomicInteger calls = new AtomicInteger();
        WorkRecordManager.setStartListener(info -> calls.incrementAndGet());
        try {
            WorkRecordManager.start(UUID.randomUUID(), POS, RECIPE, List.of(), HandWorkType.GRIP);
            assertEquals(1, calls.get());
        } finally {
            WorkRecordManager.setStartListener(null);
        }
    }

    @Test
    void repeatedStartOfSameWorkDoesNotRestart() {
        AtomicInteger calls = new AtomicInteger();
        WorkRecordManager.setStartListener(info -> calls.incrementAndGet());
        try {
            UUID worker = UUID.randomUUID();
            StubSite site = new StubSite();
            WorkRecordManager.start(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
            WorkRecordManager.start(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
            assertEquals(1, calls.get());
            var outcome = WorkRecordManager.complete(worker, NEAR, POS, List.of(CheckOutcome.GOOD), site);
            assertEquals(WorkResult.COMPLETED, outcome.result());
        } finally {
            WorkRecordManager.setStartListener(null);
        }
    }

    @Test
    void completeProducesQualityItem() {
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.start(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
        var outcome = WorkRecordManager.complete(worker, NEAR, POS,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT), site);
        assertEquals(WorkResult.COMPLETED, outcome.result());
        assertEquals(Quality.SUPERB, outcome.quality());
        assertEquals(Quality.SUPERB, site.quality());
        assertEquals(0, site.currentMaterials().size());
        assertEquals(Items.COOKED_SALMON, site.produced().getItem());
    }

    @Test
    void cancelKeepsMaterialsAndDiscardsLaterPacket() {
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.start(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
        WorkRecordManager.discard(worker, POS);
        var outcome = WorkRecordManager.complete(worker, NEAR, POS,
                List.of(CheckOutcome.GREAT), site);
        assertEquals(WorkResult.DISCARDED, outcome.result());
        assertEquals(1, site.currentMaterials().size());
        assertNull(site.produced());
    }

    @Test
    void removedMaterialsProduceNothing() {
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.start(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
        site.currentMaterials().clear();
        var outcome = WorkRecordManager.complete(worker, NEAR, POS,
                List.of(CheckOutcome.GREAT), site);
        assertEquals(WorkResult.DISCARDED, outcome.result());
        assertNull(site.produced());
    }

    @Test
    void emptyResultsProduceNothing() {
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.start(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
        var outcome = WorkRecordManager.complete(worker, NEAR, POS, List.of(), site);
        assertEquals(WorkResult.DISCARDED, outcome.result());
        assertNull(site.produced());
        assertEquals(1, site.currentMaterials().size());
    }

    @Test
    void outOfRangePacketIsDiscarded() {
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.start(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
        var outcome = WorkRecordManager.complete(worker, new Vec3(100, 100, 100), POS,
                List.of(CheckOutcome.GREAT), site);
        assertEquals(WorkResult.DISCARDED, outcome.result());
        assertNull(site.produced());
    }

    @Test
    void disconnectRemovesRecord() {
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.start(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
        WorkRecordManager.onDisconnect(worker);
        var outcome = WorkRecordManager.complete(worker, NEAR, POS,
                List.of(CheckOutcome.GREAT), site);
        assertEquals(WorkResult.DISCARDED, outcome.result());
    }

    @Test
    void sharedWorkWaitsForBothWorkersAndCombinesTheirResults() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.startShared(first, POS, RECIPE, site.currentMaterials(), HandWorkType.POUND);
        WorkRecordManager.startShared(second, POS, RECIPE, site.currentMaterials(), HandWorkType.POUND);
        assertTrue(WorkRecordManager.sharedRecordCount() >= 1);
        var pending = WorkRecordManager.completeShared(first, NEAR, POS,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), site);
        assertEquals(WorkResult.PENDING, pending.result());
        var combined = WorkRecordManager.completeShared(second, NEAR, POS,
                List.of(CheckOutcome.MISS, CheckOutcome.MISS), site);
        assertEquals(WorkResult.COMPLETED, combined.result());
        assertEquals(Quality.REGULAR, combined.quality());
    }

    @Test
    void resentSharedCompletionIsNotCountedTwice() {
        BlockPos pos = new BlockPos(40, 2, 2);
        Vec3 near = new Vec3(40.5, 2.0, 2.5);
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.startShared(first, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
        WorkRecordManager.startShared(second, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
        assertEquals(WorkResult.PENDING, WorkRecordManager.completeShared(first, near, pos,
                List.of(CheckOutcome.MISS, CheckOutcome.MISS), site).result());
        assertEquals(WorkResult.DISCARDED, WorkRecordManager.completeShared(first, near, pos,
                List.of(CheckOutcome.MISS, CheckOutcome.MISS), site).result());
        var done = WorkRecordManager.completeShared(second, near, pos,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), site);
        // 外2・当2 は並。再送が数えられていれば外4・当2 で不出来になる。
        assertEquals(Quality.REGULAR, done.quality());
    }

    @Test
    void sharedWorkFinishesWhenTheOnlyPendingWorkerDisconnects() {
        BlockPos pos = new BlockPos(44, 2, 2);
        Vec3 near = new Vec3(44.5, 2.0, 2.5);
        UUID stays = UUID.randomUUID();
        UUID leaves = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.startShared(stays, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
        WorkRecordManager.startShared(leaves, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
        assertEquals(WorkResult.PENDING, WorkRecordManager.completeShared(stays, near, pos,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), site).result());
        WorkRecordManager.onDisconnect(leaves);
        assertEquals(Quality.SUPERB, site.quality());
    }

    @Test
    void sharedWorkLetsTheRemainingWorkerFinishAfterAPartnerDisconnects() {
        BlockPos pos = new BlockPos(48, 2, 2);
        Vec3 near = new Vec3(48.5, 2.0, 2.5);
        UUID stays = UUID.randomUUID();
        UUID leaves = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.startShared(stays, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
        WorkRecordManager.startShared(leaves, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
        assertEquals(WorkResult.PENDING, WorkRecordManager.completeShared(leaves, near, pos,
                List.of(CheckOutcome.MISS, CheckOutcome.MISS), site).result());
        WorkRecordManager.onDisconnect(leaves);
        var done = WorkRecordManager.completeShared(stays, near, pos,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), site);
        assertEquals(WorkResult.COMPLETED, done.result());
        // 切断した人の外しは数えない。
        assertEquals(Quality.SUPERB, done.quality());
    }

    @Test
    void sharedWorkWorksWithOneWorker() {
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.startShared(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.POUND);
        var outcome = WorkRecordManager.completeShared(worker, NEAR, POS,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), site);
        assertEquals(WorkResult.COMPLETED, outcome.result());
        assertEquals(Quality.SUPERB, outcome.quality());
    }

    @Test
    void workRecordsAreSeparatedByDimension() {
        BlockPos pos = new BlockPos(60, 2, 2);
        Vec3 near = new Vec3(60.5, 2.0, 2.5);
        UUID worker = UUID.randomUUID();
        StubSite overworldSite = new StubSite();
        StubSite netherSite = new StubSite();
        int before = WorkRecordManager.recordCount();
        WorkRecordManager.start(worker, Level.OVERWORLD, pos, RECIPE, overworldSite.currentMaterials(),
                HandWorkType.GRIP, false);
        WorkRecordManager.start(worker, Level.NETHER, pos, RECIPE, netherSite.currentMaterials(),
                HandWorkType.GRIP, false);
        // 同じ作業者・同じ座標でも次元が違えば別の記録。
        assertEquals(before + 2, WorkRecordManager.recordCount());
        var inNether = WorkRecordManager.complete(worker, near, Level.NETHER, pos,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT), netherSite);
        assertEquals(WorkResult.COMPLETED, inNether.result());
        assertEquals(before + 1, WorkRecordManager.recordCount());
        // 残ったのは別次元の記録で、ネザー側の完了で消えない。
        var inOverworld = WorkRecordManager.complete(worker, near, Level.OVERWORLD, pos,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT), overworldSite);
        assertEquals(WorkResult.COMPLETED, inOverworld.result());
        assertEquals(before, WorkRecordManager.recordCount());
    }

    @Test
    void cancelAfterDimensionChangeStillDropsRecord() {
        BlockPos pos = new BlockPos(68, 2, 2);
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        long[] startedId = {-1L};
        WorkRecordManager.setStartListener(info -> startedId[0] = info.id());
        try {
            int before = WorkRecordManager.recordCount();
            WorkRecordManager.start(worker, Level.OVERWORLD, pos, RECIPE, site.currentMaterials(),
                    HandWorkType.GRIP, false);
            assertEquals(before + 1, WorkRecordManager.recordCount());
            // 次元移動直後の取消は移動先の次元で届く。それでも元の記録が消える。
            WorkRecordManager.cancel(worker, Level.NETHER, pos, startedId[0]);
            assertEquals(before, WorkRecordManager.recordCount());
        } finally {
            WorkRecordManager.setStartListener(null);
        }
    }

    @Test
    void cancelAfterDimensionChangeStillDropsSharedRecord() {
        BlockPos pos = new BlockPos(72, 2, 2);
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        long[] startedId = {-1L};
        WorkRecordManager.setStartListener(info -> startedId[0] = info.id());
        try {
            int before = WorkRecordManager.sharedRecordCount();
            WorkRecordManager.startShared(worker, Level.OVERWORLD, pos, RECIPE, site.currentMaterials(),
                    HandWorkType.POUND);
            assertEquals(before + 1, WorkRecordManager.sharedRecordCount());
            WorkRecordManager.cancel(worker, Level.NETHER, pos, startedId[0]);
            assertEquals(before, WorkRecordManager.sharedRecordCount());
        } finally {
            WorkRecordManager.setStartListener(null);
        }
    }

    @Test
    void impossibleSubmissionIsRejectedAndDropped() {
        BlockPos pos = new BlockPos(64, 2, 2);
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        WorkRecordManager.start(worker, pos, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
        // 針の数と違う申告。
        assertFalse(WorkRecordManager.acceptSubmission(worker, Level.OVERWORLD, pos,
                List.of(CheckOutcome.GREAT)));
        // 記録は捨てられ、その申告では何も出来ない。始め直せる。
        assertEquals(WorkResult.DISCARDED, WorkRecordManager.complete(worker, NEAR, pos,
                List.of(CheckOutcome.GREAT), site).result());
        WorkRecordManager.start(worker, pos, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
        // 数は合っていても、開始直後すぎる申告。
        assertFalse(WorkRecordManager.acceptSubmission(worker, Level.OVERWORLD, pos,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT)));
    }

    @Test
    void stoppingOneWorkKeepsPoseWhileAnotherWorkIsActive() {
        UUID worker = UUID.randomUUID();
        BlockPos other = new BlockPos(80, 2, 2);
        StubSite site = new StubSite();
        List<UUID> stopped = new ArrayList<>();
        WorkRecordManager.setStopListener(stopped::add);
        try {
            WorkRecordManager.start(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
            WorkRecordManager.start(worker, other, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
            WorkRecordManager.discard(worker, POS);
            assertFalse(stopped.contains(worker), "must keep pose while the other work is active");
            WorkRecordManager.discard(worker, other);
            assertTrue(stopped.contains(worker), "must send STOP when no work remains");
        } finally {
            WorkRecordManager.setStopListener(null);
        }
    }

    @Test
    void expirySendsStopAndClearsStuckPose() {
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        List<UUID> stopped = new ArrayList<>();
        WorkRecordManager.setStopListener(stopped::add);
        try {
            WorkRecordManager.start(worker, POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP);
            WorkRecordManager.purgeExpired(System.currentTimeMillis() + WorkRecordManager.RECORD_TIMEOUT_MILLIS + 1L);
            assertTrue(stopped.contains(worker), "expired work must send STOP");
        } finally {
            WorkRecordManager.setStopListener(null);
        }
    }

    @Test
    void sharedCompletionSendsStopToTheOnlyWorker() {
        BlockPos pos = new BlockPos(84, 2, 2);
        Vec3 near = new Vec3(84.5, 2.0, 2.5);
        UUID worker = UUID.randomUUID();
        StubSite site = new StubSite();
        List<UUID> stopped = new ArrayList<>();
        WorkRecordManager.setStopListener(stopped::add);
        try {
            WorkRecordManager.startShared(worker, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
            var outcome = WorkRecordManager.completeShared(worker, near, pos,
                    List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), site);
            assertEquals(WorkResult.COMPLETED, outcome.result());
            assertTrue(stopped.contains(worker), "shared completion must send STOP");
        } finally {
            WorkRecordManager.setStopListener(null);
        }
    }

    @Test
    void sharedCompletionSendsStopToBothWorkers() {
        BlockPos pos = new BlockPos(88, 2, 2);
        Vec3 near = new Vec3(88.5, 2.0, 2.5);
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        StubSite site = new StubSite();
        List<UUID> stopped = new ArrayList<>();
        WorkRecordManager.setStopListener(stopped::add);
        try {
            WorkRecordManager.startShared(first, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
            WorkRecordManager.startShared(second, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
            var pending = WorkRecordManager.completeShared(first, near, pos,
                    List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), site);
            assertEquals(WorkResult.PENDING, pending.result());
            assertTrue(stopped.contains(first), "finished worker must get STOP while waiting for the other");
            var done = WorkRecordManager.completeShared(second, near, pos,
                    List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), site);
            assertEquals(WorkResult.COMPLETED, done.result());
            assertTrue(stopped.contains(first), "finished worker must have STOP");
            assertTrue(stopped.contains(second), "last worker must get STOP");
        } finally {
            WorkRecordManager.setStopListener(null);
        }
    }

    @Test
    void sharedCompletionAfterPartnerLeavesSendsStopToRemainingWorker() {
        BlockPos pos = new BlockPos(92, 2, 2);
        Vec3 near = new Vec3(92.5, 2.0, 2.5);
        UUID stays = UUID.randomUUID();
        UUID leaves = UUID.randomUUID();
        StubSite site = new StubSite();
        List<UUID> stopped = new ArrayList<>();
        WorkRecordManager.setStopListener(stopped::add);
        try {
            WorkRecordManager.startShared(stays, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
            WorkRecordManager.startShared(leaves, pos, RECIPE, site.currentMaterials(), HandWorkType.POUND);
            WorkRecordManager.onDisconnect(leaves);
            assertTrue(stopped.contains(leaves), "leaving worker must get STOP");
            var done = WorkRecordManager.completeShared(stays, near, pos,
                    List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), site);
            assertEquals(WorkResult.COMPLETED, done.result());
            assertTrue(stopped.contains(stays), "remaining worker must get STOP");
        } finally {
            WorkRecordManager.setStopListener(null);
        }
    }

    @Test
    void autoPathProducesRegular() {
        StubSite site = new StubSite();
        var outcome = WorkRecordManager.auto(POS, RECIPE, site.currentMaterials(), HandWorkType.GRIP, site);
        assertEquals(WorkResult.COMPLETED, outcome.result());
        assertEquals(Quality.REGULAR, outcome.quality());
        assertEquals(Quality.REGULAR, site.quality());
        assertEquals(0, site.currentMaterials().size());
        assertEquals(Items.COOKED_SALMON, site.produced().getItem());
    }

    private static final class StubSite implements WorkSite {

        private final List<ItemStack> materials = new ArrayList<>(List.of(new ItemStack(Items.WHEAT, 2)));
        private ItemStack produced;
        private Quality quality;

        @Override
        public List<ItemStack> currentMaterials() {
            return this.materials;
        }

        @Override
        public boolean isWithinReach(Vec3 workerPosition, BlockPos pos) {
            return workerPosition.distanceToSqr(Vec3.atCenterOf(pos)) <= 16.0;
        }

        @Override
        public void finish(Quality quality) {
            this.materials.clear();
            this.quality = quality;
            this.produced = new ItemStack(Items.COOKED_SALMON);
        }

        ItemStack produced() {
            return this.produced;
        }

        Quality quality() {
            return this.quality;
        }
    }
}
