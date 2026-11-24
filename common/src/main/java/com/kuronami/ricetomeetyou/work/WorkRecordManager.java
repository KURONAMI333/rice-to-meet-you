package com.kuronami.ricetomeetyou.work;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.skillcheck.SkillCheckSpec;

import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class WorkRecordManager {

    public static final long RECORD_TIMEOUT_MILLIS = 60000L;

    private static final Map<Key, WorkRecord> RECORDS = new HashMap<>();
    private static final Map<BlockPos, SharedWork> SHARED = new HashMap<>();
    private static final AtomicLong NEXT_ID = new AtomicLong();

    public interface StartListener {
        void onWorkStarted(WorkStartInfo info);
    }

    private static StartListener startListener = info -> {
    };

    private WorkRecordManager() {
    }

    public static synchronized void setStartListener(StartListener listener) {
        startListener = listener == null ? info -> {
        } : listener;
    }

    public static synchronized StartListener getStartListener() {
        return startListener;
    }

    private static void notifyStarted(UUID worker, long id, BlockPos pos, HandWorkType type) {
        notifyStarted(worker, id, pos, type, false);
    }

    private static void notifyStarted(UUID worker, long id, BlockPos pos, HandWorkType type, boolean withCheck) {
        startListener.onWorkStarted(WorkStartPlanner.plan(worker, id, pos, type,
                WorkProgress.DEFAULT_TOTAL_MILLIS,
                new Random(System.nanoTime() ^ worker.getLeastSignificantBits()),
                SkillCheckSpec.DEFAULT, withCheck));
    }

    private static long nextId() {
        return NEXT_ID.incrementAndGet();
    }

    public record Outcome(WorkResult result, Quality quality) {

        static Outcome discarded() {
            return new Outcome(WorkResult.DISCARDED, null);
        }

        static Outcome completed(Quality quality) {
            return new Outcome(WorkResult.COMPLETED, quality);
        }

        static Outcome pending() {
            return new Outcome(WorkResult.PENDING, null);
        }
    }

    private record Key(UUID worker, BlockPos pos) {
    }

    private static final class SharedWork {
        //? if >=1.21.11 {
        /*private final Identifier recipe;
        *///?} else {
        private final ResourceLocation recipe;
        //?}
        private final List<ItemStack> materials;
        private final HandWorkType type;
        private final Set<UUID> workers = new HashSet<>();
        private final Map<UUID, List<CheckOutcome>> outcomes = new HashMap<>();
        private final long startedMillis;
        private final long id;
        /** The site seen at the last submission, so a record can finish when a remaining worker leaves. */
        private WorkSite lastSite;

        //? if >=1.21.11 {
        /*private SharedWork(Identifier recipe, List<ItemStack> materials, HandWorkType type) {
        *///?} else {
        private SharedWork(ResourceLocation recipe, List<ItemStack> materials, HandWorkType type) {
        //?}
            this.recipe = recipe;
            this.materials = materials;
            this.type = type;
            this.startedMillis = System.currentTimeMillis();
            this.id = nextId();
        }
    }

    //? if >=1.21.11 {
    /*public static synchronized void start(UUID worker, BlockPos pos, Identifier recipe,
    *///?} else {
    public static synchronized void start(UUID worker, BlockPos pos, ResourceLocation recipe,
    //?}
                                          List<ItemStack> materials, HandWorkType type) {
        start(worker, pos, recipe, materials, type, false);
    }

    /** 回すの型にスキルチェックを付けて始める（かき氷の削り作業専用）。 */
    //? if >=1.21.11 {
    /*public static synchronized void start(UUID worker, BlockPos pos, Identifier recipe,
    *///?} else {
    public static synchronized void start(UUID worker, BlockPos pos, ResourceLocation recipe,
    //?}
                                          List<ItemStack> materials, HandWorkType type, boolean withCheck) {
        purgeExpired(System.currentTimeMillis());
        List<ItemStack> snapshot = new ArrayList<>();
        for (ItemStack stack : materials) {
            snapshot.add(stack.copy());
        }
        Key key = new Key(worker, pos.immutable());
        WorkRecord existing = RECORDS.get(key);
        if (existing != null && existing.type() == type && existing.recipe().equals(recipe)
                && sameMaterials(existing.materials(), snapshot)) {
            // 同じ作業の開き直し（右クリックの送り直し）。記録とクライアントの進行をそのまま保つ。
            return;
        }
        RECORDS.put(key,
                new WorkRecord(worker, pos.immutable(), recipe, snapshot, type, System.currentTimeMillis(),
                        nextId()));
        notifyStarted(worker, RECORDS.get(key).id(), pos, type, withCheck);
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

    public static synchronized void cancel(UUID worker, BlockPos pos, long id) {
        Key key = new Key(worker, pos.immutable());
        WorkRecord record = RECORDS.get(key);
        if (record != null && record.id() == id) {
            RECORDS.remove(key);
        }
        SharedWork shared = SHARED.get(pos.immutable());
        if (shared != null && shared.id == id) {
            leaveShared(pos.immutable(), shared, worker);
        }
    }

    /** Drops whatever record is at the position, whatever its id. For test cleanup and server-side resets. */
    public static synchronized void discard(UUID worker, BlockPos pos) {
        RECORDS.remove(new Key(worker, pos.immutable()));
        SharedWork shared = SHARED.get(pos.immutable());
        if (shared != null) {
            leaveShared(pos.immutable(), shared, worker);
        }
    }

    public static synchronized void onDisconnect(UUID worker) {
        RECORDS.keySet().removeIf(key -> key.worker().equals(worker));
        for (BlockPos key : new ArrayList<>(SHARED.keySet())) {
            leaveShared(key, SHARED.get(key), worker);
        }
    }

    /**
     * Takes a worker out of a shared record (cancel or disconnect). Their outcomes are dropped. If nobody is
     * left the record goes away (materials stay on the site); if everyone left has already submitted, the work
     * finishes now with their outcomes instead of waiting for a submission that will never come.
     */
    private static void leaveShared(BlockPos key, SharedWork shared, UUID worker) {
        if (!shared.workers.remove(worker)) {
            return;
        }
        shared.outcomes.remove(worker);
        if (shared.workers.isEmpty()) {
            SHARED.remove(key);
            return;
        }
        if (shared.outcomes.keySet().containsAll(shared.workers) && shared.lastSite != null) {
            if (sameMaterials(shared.materials, shared.lastSite.currentMaterials())) {
                finishShared(key, shared, shared.lastSite);
            } else {
                SHARED.remove(key);
            }
        }
    }

    public static synchronized void purgeExpired(long nowMillis) {
        RECORDS.entrySet().removeIf(entry ->
                nowMillis - entry.getValue().startedMillis() > RECORD_TIMEOUT_MILLIS);
    }

    public static synchronized int recordCount() {
        return RECORDS.size();
    }

    //? if >=1.21.11 {
    /*public static synchronized Outcome auto(BlockPos pos, Identifier recipe,
    *///?} else {
    public static synchronized Outcome auto(BlockPos pos, ResourceLocation recipe,
    //?}
                                              List<ItemStack> materials, HandWorkType type, WorkSite site) {
        if (materials == null || materials.isEmpty() || !sameMaterials(materials, site.currentMaterials())) {
            return Outcome.discarded();
        }
        QualityRules.runAuto(() -> site.finish(Quality.REGULAR));
        return Outcome.completed(Quality.REGULAR);
    }

    /** Completes a started hold-to-work record without any needle outcomes (no skill check). */
    public static synchronized Outcome completeHold(UUID worker, Vec3 workerPosition, BlockPos pos,
                                                     List<ItemStack> materials, HandWorkType type, WorkSite site) {
        purgeExpired(System.currentTimeMillis());
        Key key = new Key(worker, pos.immutable());
        WorkRecord record = RECORDS.get(key);
        if (record == null || record.type() != type || !sameMaterials(record.materials(), materials)) {
            return Outcome.discarded();
        }
        if (!site.isWithinReach(workerPosition, pos)) {
            return Outcome.discarded();
        }
        RECORDS.remove(key);
        site.finish(Quality.REGULAR);
        return Outcome.completed(Quality.REGULAR);
    }

    /** Registers a worker on the shared work record at a position (several workers may share one record). */
    //? if >=1.21.11 {
    /*public static synchronized void startShared(UUID worker, BlockPos pos, Identifier recipe,
    *///?} else {
    public static synchronized void startShared(UUID worker, BlockPos pos, ResourceLocation recipe,
    //?}
                                                 List<ItemStack> materials, HandWorkType type) {
        purgeSharedExpired(System.currentTimeMillis());
        BlockPos key = pos.immutable();
        SharedWork shared = SHARED.get(key);
        if (shared == null || !shared.recipe.equals(recipe) || !sameMaterials(shared.materials, materials)) {
            shared = new SharedWork(recipe, copyMaterials(materials), type);
            SHARED.put(key, shared);
        } else if (shared.workers.contains(worker)) {
            // 同じ共有作業を既に始めている作業者の再送。記録とクライアントの進行をそのまま保つ。
            return;
        }
        shared.workers.add(worker);
        notifyStarted(worker, shared.id, key, type);
    }

    /** Adds one worker's outcomes to the shared record; the last worker to submit finishes the work once. */
    public static synchronized Outcome completeShared(UUID worker, Vec3 workerPosition, BlockPos pos,
                                                       List<CheckOutcome> outcomes, WorkSite site) {
        purgeSharedExpired(System.currentTimeMillis());
        BlockPos key = pos.immutable();
        SharedWork shared = SHARED.get(key);
        if (shared == null || !shared.workers.contains(worker)
                || !sameMaterials(shared.materials, site.currentMaterials())
                || !site.isWithinReach(workerPosition, pos)
                || outcomes == null || outcomes.isEmpty()) {
            return Outcome.discarded();
        }
        if (shared.outcomes.containsKey(worker)) {
            // One completion per worker: a resent packet must not count the same needles twice.
            return Outcome.discarded();
        }
        shared.outcomes.put(worker, new ArrayList<>(outcomes));
        shared.lastSite = site;
        if (!shared.outcomes.keySet().containsAll(shared.workers)) {
            return Outcome.pending();
        }
        return Outcome.completed(finishShared(key, shared, site));
    }

    private static Quality finishShared(BlockPos key, SharedWork shared, WorkSite site) {
        int great = 0;
        int good = 0;
        int miss = 0;
        for (List<CheckOutcome> part : shared.outcomes.values()) {
            for (CheckOutcome outcome : part) {
                switch (outcome) {
                    case GREAT -> great++;
                    case GOOD -> good++;
                    case MISS -> miss++;
                }
            }
        }
        Quality quality = QualityRules.fromResults(great, good, miss);
        SHARED.remove(key);
        site.finish(quality);
        return quality;
    }

    public static synchronized int sharedRecordCount() {
        return SHARED.size();
    }

    private static void purgeSharedExpired(long nowMillis) {
        SHARED.entrySet().removeIf(entry -> nowMillis - entry.getValue().startedMillis > RECORD_TIMEOUT_MILLIS);
    }

    private static List<ItemStack> copyMaterials(List<ItemStack> materials) {
        List<ItemStack> copy = new ArrayList<>();
        if (materials != null) {
            for (ItemStack stack : materials) {
                copy.add(stack.copy());
            }
        }
        return copy;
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
