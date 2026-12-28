package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.action.HandWorkActionRigs;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import net.minecraft.client.Minecraft;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * クライアント側で全 7 所作の 1P/3P 再生状態を {@code entityId} ごとに管理する。
 * ローカルプレイヤーは {@code SkillCheckClient} が更新し、他プレイヤーは S2C {@code WorkPoseSyncPayload} が更新する。
 */
public final class CutWorkState {

    private static final long STALE_NANOS = 65_000_000_000L;

    public static final class ActiveWork {
        private final HandWorkType type;
        private volatile float progress;
        private volatile long workStartNanos;
        private volatile boolean beatSnapActive;
        private volatile long beatSnapStartNanos;

        private ActiveWork(HandWorkType type, float progress, long workStartNanos) {
            this.type = type;
            this.progress = progress;
            this.workStartNanos = workStartNanos;
        }

        public HandWorkType type() {
            return this.type;
        }
    }

    private static final Map<Integer, ActiveWork> ACTIVE = new ConcurrentHashMap<>();
    private static volatile int localEntityId = -1;

    private CutWorkState() {
    }

    public static void set(boolean working, int entityId, float progress) {
        set(working, entityId, HandWorkType.CUT, progress);
    }

    public static void set(boolean working, int entityId, HandWorkType type, float progress) {
        if (!working || entityId < 0 || type == null) {
            if (localEntityId >= 0) {
                ACTIVE.remove(localEntityId);
                localEntityId = -1;
            }
            if (entityId >= 0) {
                ACTIVE.remove(entityId);
            }
            return;
        }
        if (localEntityId >= 0 && localEntityId != entityId) {
            ACTIVE.remove(localEntityId);
        }
        localEntityId = entityId;
        ActiveWork current = ACTIVE.get(entityId);
        if (current != null && current.type == type) {
            current.progress = progress;
        } else {
            ACTIVE.put(entityId, new ActiveWork(type, progress, System.nanoTime()));
        }
    }

    public static void setRemote(int entityId, boolean active, HandWorkType type) {
        if (entityId < 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.getId() == entityId) {
            return;
        }
        if (!active || type == null) {
            ACTIVE.remove(entityId);
            return;
        }
        ActiveWork current = ACTIVE.get(entityId);
        if (current == null || current.type != type) {
            ACTIVE.put(entityId, new ActiveWork(type, 0.0F, System.nanoTime()));
        }
    }

    public static void clearAll() {
        ACTIVE.clear();
        localEntityId = -1;
    }

    public static boolean isWorking(int entityId) {
        return getActive(entityId) != null;
    }

    public static HandWorkType workType(int entityId) {
        ActiveWork work = getActive(entityId);
        return work == null ? null : work.type;
    }

    public static float progress() {
        return progress(localEntityId);
    }

    public static float progress(int entityId) {
        ActiveWork work = getActive(entityId);
        return work == null ? 0.0F : work.progress;
    }

    public static void triggerBeatSnap() {
        triggerBeatSnap(localEntityId);
    }

    public static void triggerBeatSnap(int entityId) {
        ActiveWork work = getActive(entityId);
        if (work == null) {
            return;
        }
        work.beatSnapStartNanos = System.nanoTime();
        work.beatSnapActive = true;
    }

    public static String activeClipName() {
        return activeClipName(localEntityId);
    }

    public static String activeClipName(int entityId) {
        ActiveWork work = getActive(entityId);
        return work != null && beatSnapAgeSeconds(work) >= 0.0F ? "beat_snap" : "work";
    }

    public static float activeClipTimeSeconds() {
        return activeClipTimeSeconds(localEntityId);
    }

    public static float activeClipTimeSeconds(int entityId) {
        ActiveWork work = getActive(entityId);
        if (work == null) {
            return 0.0F;
        }
        float beatAge = beatSnapAgeSeconds(work);
        if (beatAge >= 0.0F) {
            return beatAge;
        }
        if (work.workStartNanos == 0L) {
            return HandWorkActionRigs.clipTime(work.type, work.progress);
        }
        float elapsed = (System.nanoTime() - work.workStartNanos) / 1_000_000_000.0F;
        return Math.max(0.0F, elapsed);
    }

    private static ActiveWork getActive(int entityId) {
        if (entityId < 0) {
            return null;
        }
        ActiveWork work = ACTIVE.get(entityId);
        if (work == null) {
            return null;
        }
        if (entityId != localEntityId && System.nanoTime() - work.workStartNanos > STALE_NANOS) {
            ACTIVE.remove(entityId, work);
            return null;
        }
        return work;
    }

    private static float beatSnapAgeSeconds(ActiveWork work) {
        if (!work.beatSnapActive) {
            return -1.0F;
        }
        float duration = HandWorkActionRigs.beatSnapLength(work.type);
        float age = (System.nanoTime() - work.beatSnapStartNanos) / 1_000_000_000.0F;
        if (age < 0.0F || age >= duration) {
            work.beatSnapActive = false;
            return -1.0F;
        }
        return age;
    }
}
