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
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class WorkRecordManager {

    public static final long RECORD_TIMEOUT_MILLIS = 60000L;

    /** 次元を渡さない呼び出し（試験・旧経路）の次元。キーは次元込みなので、本番は必ず実の次元を渡す。 */
    private static final ResourceKey<Level> DEFAULT_DIMENSION = Level.OVERWORLD;

    private static final Map<Key, WorkRecord> RECORDS = new HashMap<>();
    private static final Map<SiteKey, SharedWork> SHARED = new HashMap<>();
    private static final AtomicLong NEXT_ID = new AtomicLong();

    public interface StartListener {
        void onWorkStarted(WorkStartInfo info);
    }

    public interface StopListener {
        void onWorkStopped(UUID worker);
    }

    private static StartListener startListener = info -> {
    };

    private static StopListener stopListener = worker -> {
    };

    private WorkRecordManager() {
    }

    public static synchronized void setStartListener(StartListener listener) {
        startListener = listener == null ? info -> {
        } : listener;
    }

    public static synchronized void setStopListener(StopListener listener) {
        stopListener = listener == null ? worker -> {
        } : listener;
    }

    public static synchronized StartListener getStartListener() {
        return startListener;
    }

    /** この作業で出す針の計画を作る。数と配置はサーバーだけが決め、完了申告の検査にも使う。 */
    private static WorkStartInfo planStarted(UUID worker, long id, BlockPos pos, HandWorkType type,
                                             boolean withCheck) {
        return WorkStartPlanner.plan(worker, id, pos, type,
                WorkProgress.DEFAULT_TOTAL_MILLIS,
                new Random(System.nanoTime() ^ worker.getLeastSignificantBits()),
                SkillCheckSpec.DEFAULT, withCheck);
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

    private record Key(UUID worker, ResourceKey<Level> dimension, BlockPos pos) {
    }

    private record SiteKey(ResourceKey<Level> dimension, BlockPos pos) {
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
        /** 作業者ごとの開始時刻。後から加わった人の針の所要時間を、先に始めた人と混ぜない。 */
        private final Map<UUID, Long> workerStartedMillis = new HashMap<>();
        private final int needleCount;
        private final long totalMillis;
        private final long startedMillis;
        private final long id;
        /** The site seen at the last submission, so a record can finish when a remaining worker leaves. */
        private WorkSite lastSite;

        //? if >=1.21.11 {
        /*private SharedWork(Identifier recipe, List<ItemStack> materials, HandWorkType type, int needleCount, long totalMillis) {
        *///?} else {
        private SharedWork(ResourceLocation recipe, List<ItemStack> materials, HandWorkType type, int needleCount, long totalMillis) {
        //?}
            this.recipe = recipe;
            this.materials = materials;
            this.type = type;
            this.needleCount = needleCount;
            this.totalMillis = totalMillis;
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
        start(worker, DEFAULT_DIMENSION, pos, recipe, materials, type, withCheck);
    }

    /** 次元込みで始める。同じ座標でも別次元なら別の記録になる（本番の呼び出しはこちら）。 */
    //? if >=1.21.11 {
    /*public static synchronized void start(UUID worker, ResourceKey<Level> dimension, BlockPos pos, Identifier recipe,
    *///?} else {
    public static synchronized void start(UUID worker, ResourceKey<Level> dimension, BlockPos pos, ResourceLocation recipe,
    //?}
                                          List<ItemStack> materials, HandWorkType type) {
        start(worker, dimension, pos, recipe, materials, type, false);
    }

    //? if >=1.21.11 {
    /*public static synchronized void start(UUID worker, ResourceKey<Level> dimension, BlockPos pos, Identifier recipe,
    *///?} else {
    public static synchronized void start(UUID worker, ResourceKey<Level> dimension, BlockPos pos, ResourceLocation recipe,
    //?}
                                          List<ItemStack> materials, HandWorkType type, boolean withCheck) {
        purgeExpired(System.currentTimeMillis());
        List<ItemStack> snapshot = new ArrayList<>();
        for (ItemStack stack : materials) {
            snapshot.add(stack.copy());
        }
        BlockPos keyPos = pos.immutable();
        Key key = new Key(worker, dimension, keyPos);
        WorkRecord existing = RECORDS.get(key);
        if (existing != null && existing.type() == type && existing.recipe().equals(recipe)
                && sameMaterials(existing.materials(), snapshot)) {
            // 同じ作業の開き直し（右クリックの送り直し）。記録とクライアントの進行をそのまま保つ。
            return;
        }
        long id = nextId();
        WorkStartInfo info = planStarted(worker, id, keyPos, type, withCheck);
        RECORDS.put(key, new WorkRecord(worker, keyPos, recipe, snapshot, type,
                System.currentTimeMillis(), id, info.needleFractions().size(), info.totalMillis()));
        startListener.onWorkStarted(info);
    }

    public static synchronized Outcome complete(UUID worker, Vec3 workerPosition, BlockPos pos,
                                                 List<CheckOutcome> outcomes, WorkSite site) {
        return complete(worker, workerPosition, DEFAULT_DIMENSION, pos, outcomes, site);
    }

    public static synchronized Outcome complete(UUID worker, Vec3 workerPosition, ResourceKey<Level> dimension,
                                                 BlockPos pos, List<CheckOutcome> outcomes, WorkSite site) {
        purgeExpired(System.currentTimeMillis());
        Key key = new Key(worker, dimension, pos.immutable());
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
        notifyStopped(worker);
        site.finish(quality);
        return Outcome.completed(quality);
    }

    public static synchronized void cancel(UUID worker, BlockPos pos, long id) {
        cancel(worker, DEFAULT_DIMENSION, pos, id);
    }

    public static synchronized void cancel(UUID worker, ResourceKey<Level> dimension, BlockPos pos, long id) {
        // 次元移動直後の取消は受信時点の次元で届くため、次元（と座標）で引くと元の記録を消せない。
        // id は NEXT_ID で一意なので、worker と id が一致する記録を次元によらず消す。
        boolean removed = RECORDS.entrySet().removeIf(entry ->
                entry.getKey().worker().equals(worker) && entry.getValue().id() == id);
        for (SiteKey siteKey : new ArrayList<>(SHARED.keySet())) {
            SharedWork shared = SHARED.get(siteKey);
            if (shared != null && shared.id == id && shared.workers.contains(worker)) {
                leaveShared(siteKey, shared, worker);
                removed = true;
            }
        }
        if (removed) {
            notifyStopped(worker);
        }
    }

    /** Drops whatever record is at the position, whatever its id. For test cleanup and server-side resets. */
    public static synchronized void discard(UUID worker, BlockPos pos) {
        discard(worker, DEFAULT_DIMENSION, pos);
    }

    public static synchronized void discard(UUID worker, ResourceKey<Level> dimension, BlockPos pos) {
        boolean removed = RECORDS.remove(new Key(worker, dimension, pos.immutable())) != null;
        SiteKey siteKey = new SiteKey(dimension, pos.immutable());
        SharedWork shared = SHARED.get(siteKey);
        if (shared != null && shared.workers.contains(worker)) {
            leaveShared(siteKey, shared, worker);
            removed = true;
        }
        if (removed) {
            notifyStopped(worker);
        }
    }

    public static synchronized void onDisconnect(UUID worker) {
        boolean removed = RECORDS.keySet().removeIf(key -> key.worker().equals(worker));
        for (SiteKey key : new ArrayList<>(SHARED.keySet())) {
            SharedWork shared = SHARED.get(key);
            if (shared != null && shared.workers.contains(worker)) {
                leaveShared(key, shared, worker);
                removed = true;
            }
        }
        if (removed) {
            notifyStopped(worker);
        }
    }

    /**
     * クライアントが申告した針の結果が、サーバーが知る針の数と経過時間からあり得るかを検査する。
     * あり得ない申告は記録を捨てて false（作業をやり直させる）。記録が無い時は true を返し、
     * 後段の {@link #complete} に判断を任せる。
     */
    public static synchronized boolean acceptSubmission(UUID worker, ResourceKey<Level> dimension, BlockPos pos,
                                                         List<CheckOutcome> outcomes) {
        Key key = new Key(worker, dimension, pos.immutable());
        WorkRecord record = RECORDS.get(key);
        if (record == null) {
            return true;
        }
        if (WorkSubmissionCheck.plausible(record.needleCount(), record.totalMillis(),
                record.startedMillis(), outcomes, System.currentTimeMillis())) {
            return true;
        }
        RECORDS.remove(key);
        notifyStopped(worker);
        return false;
    }

    /** 共有作業の申告についての同じ検査。あり得ない申告は共有の記録から外す。 */
    public static synchronized boolean acceptSharedSubmission(UUID worker, ResourceKey<Level> dimension,
                                                               BlockPos pos, List<CheckOutcome> outcomes) {
        SiteKey key = new SiteKey(dimension, pos.immutable());
        SharedWork shared = SHARED.get(key);
        if (shared == null) {
            return true;
        }
        Long started = shared.workerStartedMillis.get(worker);
        if (started == null) {
            return true;
        }
        if (WorkSubmissionCheck.plausible(shared.needleCount, shared.totalMillis,
                started, outcomes, System.currentTimeMillis())) {
            return true;
        }
        leaveShared(key, shared, worker);
        notifyStopped(worker);
        return false;
    }

    /**
     * Takes a worker out of a shared record (cancel or disconnect). Their outcomes are dropped. If nobody is
     * left the record goes away (materials stay on the site); if everyone left has already submitted, the work
     * finishes now with their outcomes instead of waiting for a submission that will never come.
     */
    private static void leaveShared(SiteKey key, SharedWork shared, UUID worker) {
        if (!shared.workers.remove(worker)) {
            return;
        }
        shared.outcomes.remove(worker);
        shared.workerStartedMillis.remove(worker);
        if (shared.workers.isEmpty()) {
            removeShared(key);
            return;
        }
        if (shared.outcomes.keySet().containsAll(shared.workers) && shared.lastSite != null) {
            if (sameMaterials(shared.materials, shared.lastSite.currentMaterials())) {
                finishShared(key, shared, shared.lastSite);
            } else {
                removeShared(key);
            }
        }
    }

    public static synchronized void purgeExpired(long nowMillis) {
        Set<UUID> expiredWorkers = new HashSet<>();
        var iterator = RECORDS.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            if (nowMillis - entry.getValue().startedMillis() > RECORD_TIMEOUT_MILLIS) {
                expiredWorkers.add(entry.getKey().worker());
                iterator.remove();
            }
        }
        for (UUID worker : expiredWorkers) {
            notifyStopped(worker);
        }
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
        return completeHold(worker, workerPosition, DEFAULT_DIMENSION, pos, materials, type, site);
    }

    public static synchronized Outcome completeHold(UUID worker, Vec3 workerPosition, ResourceKey<Level> dimension,
                                                     BlockPos pos, List<ItemStack> materials, HandWorkType type,
                                                     WorkSite site) {
        purgeExpired(System.currentTimeMillis());
        Key key = new Key(worker, dimension, pos.immutable());
        WorkRecord record = RECORDS.get(key);
        if (record == null || record.type() != type || !sameMaterials(record.materials(), materials)) {
            return Outcome.discarded();
        }
        if (!site.isWithinReach(workerPosition, pos)) {
            return Outcome.discarded();
        }
        RECORDS.remove(key);
        notifyStopped(worker);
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
        startShared(worker, DEFAULT_DIMENSION, pos, recipe, materials, type);
    }

    //? if >=1.21.11 {
    /*public static synchronized void startShared(UUID worker, ResourceKey<Level> dimension, BlockPos pos, Identifier recipe,
    *///?} else {
    public static synchronized void startShared(UUID worker, ResourceKey<Level> dimension, BlockPos pos, ResourceLocation recipe,
    //?}
                                                 List<ItemStack> materials, HandWorkType type) {
        purgeSharedExpired(System.currentTimeMillis());
        BlockPos keyPos = pos.immutable();
        SiteKey key = new SiteKey(dimension, keyPos);
        SharedWork shared = SHARED.get(key);
        if (shared == null || !shared.recipe.equals(recipe) || !sameMaterials(shared.materials, materials)) {
            long sharedTotal = WorkProgress.DEFAULT_TOTAL_MILLIS;
            shared = new SharedWork(recipe, copyMaterials(materials), type,
                    WorkStartPlanner.needleCount(type, sharedTotal, false), sharedTotal);
            SHARED.put(key, shared);
        } else if (shared.workers.contains(worker)) {
            // 同じ共有作業を既に始めている作業者の再送。記録とクライアントの進行をそのまま保つ。
            return;
        }
        shared.workers.add(worker);
        shared.workerStartedMillis.put(worker, System.currentTimeMillis());
        startListener.onWorkStarted(planStarted(worker, shared.id, keyPos, type, false));
    }

    /** Adds one worker's outcomes to the shared record; the last worker to submit finishes the work once. */
    public static synchronized Outcome completeShared(UUID worker, Vec3 workerPosition, BlockPos pos,
                                                       List<CheckOutcome> outcomes, WorkSite site) {
        return completeShared(worker, workerPosition, DEFAULT_DIMENSION, pos, outcomes, site);
    }

    public static synchronized Outcome completeShared(UUID worker, Vec3 workerPosition,
                                                       ResourceKey<Level> dimension, BlockPos pos,
                                                       List<CheckOutcome> outcomes, WorkSite site) {
        purgeSharedExpired(System.currentTimeMillis());
        SiteKey key = new SiteKey(dimension, pos.immutable());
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
            notifyStopped(worker);
            return Outcome.pending();
        }
        return Outcome.completed(finishShared(key, shared, site));
    }

    private static Quality finishShared(SiteKey key, SharedWork shared, WorkSite site) {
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
        removeShared(key);
        site.finish(quality);
        return quality;
    }

    /** Removes a shared record and notifies every worker who was on it after it is gone from the map. */
    private static void removeShared(SiteKey key) {
        SharedWork removed = SHARED.remove(key);
        if (removed == null) {
            return;
        }
        for (UUID worker : Set.copyOf(removed.workers)) {
            notifyStopped(worker);
        }
    }

    public static synchronized int sharedRecordCount() {
        return SHARED.size();
    }

    private static void purgeSharedExpired(long nowMillis) {
        List<SiteKey> expiredKeys = new ArrayList<>();
        for (Map.Entry<SiteKey, SharedWork> entry : SHARED.entrySet()) {
            if (nowMillis - entry.getValue().startedMillis > RECORD_TIMEOUT_MILLIS) {
                expiredKeys.add(entry.getKey());
            }
        }
        for (SiteKey key : expiredKeys) {
            removeShared(key);
        }
    }

    /**
     * 作業の記録を消した後に呼ぶ唯一の停止通知。同じ作業者が別の作業記録をまだ持っている間は
     * 姿勢を消す STOP を送らない（別の作業へ移った時に新しい姿勢が消えないようにする）。
     */
    private static void notifyStopped(UUID worker) {
        if (!hasActiveWork(worker)) {
            stopListener.onWorkStopped(worker);
        }
    }

    private static boolean hasActiveWork(UUID worker) {
        for (Key key : RECORDS.keySet()) {
            if (key.worker().equals(worker)) {
                return true;
            }
        }
        for (SharedWork shared : SHARED.values()) {
            if (shared.workers.contains(worker) && !shared.outcomes.containsKey(worker)) {
                return true;
            }
        }
        return false;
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
