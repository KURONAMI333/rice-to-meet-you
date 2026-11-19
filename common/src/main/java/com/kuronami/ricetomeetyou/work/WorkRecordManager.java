package com.kuronami.ricetomeetyou.work;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class WorkRecordManager {

    public static final long RECORD_TIMEOUT_MILLIS = 60000L;

    private static final Map<Key, WorkRecord> RECORDS = new HashMap<>();

    private WorkRecordManager() {
    }

    public record Outcome(WorkResult result, Quality quality) {

        static Outcome discarded() {
            return new Outcome(WorkResult.DISCARDED, null);
        }

        static Outcome completed(Quality quality) {
            return new Outcome(WorkResult.COMPLETED, quality);
        }
    }

    private record Key(UUID worker, BlockPos pos) {
    }

    public static synchronized void start(UUID worker, BlockPos pos, ResourceLocation recipe,
                                          List<ItemStack> materials, HandWorkType type) {
        purgeExpired(System.currentTimeMillis());
        List<ItemStack> snapshot = new ArrayList<>();
        for (ItemStack stack : materials) {
            snapshot.add(stack.copy());
        }
        RECORDS.put(new Key(worker, pos.immutable()),
                new WorkRecord(worker, pos.immutable(), recipe, snapshot, type, System.currentTimeMillis()));
    }

    public static synchronized Outcome complete(UUID worker, Vec3 workerPosition, BlockPos pos,
                                                 List<CheckOutcome> outcomes, WorkSite site) {
        purgeExpired(System.currentTimeMillis());
        Key key = new Key(worker, pos.immutable());
        WorkRecord record = RECORDS.get(key);
        if (record == null) {
            return Outcome.discarded();
        }
        if (!sameMaterials(record.materials(), site.currentMaterials())) {
            return Outcome.discarded();
        }
        if (!site.isWithinReach(workerPosition, pos)) {
            return Outcome.discarded();
        }
        if (outcomes == null || outcomes.isEmpty()) {
            return Outcome.discarded();
        }
        int great = 0;
        int good = 0;
        int miss = 0;
        for (CheckOutcome outcome : outcomes) {
            switch (outcome) {
                case GREAT -> great++;
                case GOOD -> good++;
                case MISS -> miss++;
            }
        }
        Quality quality = QualityRules.fromResults(great, good, miss);
        RECORDS.remove(key);
        site.finish(quality);
        return Outcome.completed(quality);
    }

    public static synchronized void cancel(UUID worker, BlockPos pos) {
        RECORDS.remove(new Key(worker, pos.immutable()));
    }

    public static synchronized void onDisconnect(UUID worker) {
        RECORDS.keySet().removeIf(key -> key.worker().equals(worker));
    }

    public static synchronized void purgeExpired(long nowMillis) {
        RECORDS.entrySet().removeIf(entry ->
                nowMillis - entry.getValue().startedMillis() > RECORD_TIMEOUT_MILLIS);
    }

    public static synchronized int recordCount() {
        return RECORDS.size();
    }

    public static synchronized Outcome auto(BlockPos pos, ResourceLocation recipe,
                                             List<ItemStack> materials, HandWorkType type, WorkSite site) {
        if (materials == null || materials.isEmpty() || !sameMaterials(materials, site.currentMaterials())) {
            return Outcome.discarded();
        }
        site.finish(Quality.REGULAR);
        return Outcome.completed(Quality.REGULAR);
    }

    private static boolean sameMaterials(List<ItemStack> expected, List<ItemStack> actual) {
        if (expected == null || actual == null || expected.size() != actual.size()) {
            return false;
        }
        for (int i = 0; i < expected.size(); i++) {
            ItemStack a = expected.get(i);
            ItemStack b = actual.get(i);
            if (a.isEmpty() || b.isEmpty() || !a.is(b.getItem()) || a.getCount() != b.getCount()) {
                return false;
            }
        }
        return true;
    }
}
