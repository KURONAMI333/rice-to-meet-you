package com.kuronami.ricetomeetyou.work;

import java.util.ArrayList;
import java.util.List;

public final class WorkProgress {

    public static final long DEFAULT_NEEDLE_INTERVAL_MILLIS = 2000L;
    public static final long DEFAULT_TOTAL_MILLIS = 5000L;

    private final long totalMillis;
    private final long needleIntervalMillis;

    public WorkProgress(long totalMillis, long needleIntervalMillis) {
        this.totalMillis = Math.max(1L, totalMillis);
        this.needleIntervalMillis = Math.max(1L, needleIntervalMillis);
    }

    public static WorkProgress of(long totalMillis) {
        return new WorkProgress(totalMillis, DEFAULT_NEEDLE_INTERVAL_MILLIS);
    }

    public float gaugeAt(long elapsedMillis) {
        if (elapsedMillis <= 0L) {
            return 0.0F;
        }
        if (elapsedMillis >= this.totalMillis) {
            return 1.0F;
        }
        return (float) elapsedMillis / (float) this.totalMillis;
    }

    public int needleCount() {
        return (int) Math.max(1L, (this.totalMillis + this.needleIntervalMillis - 1L) / this.needleIntervalMillis);
    }

    public List<Long> needleTimes() {
        List<Long> times = new ArrayList<>();
        for (int i = 1; i <= needleCount(); i++) {
            times.add(Math.min((long) i * this.needleIntervalMillis, this.totalMillis));
        }
        return times;
    }

    public long afterMiss(long elapsedMillis, long rollbackMillis) {
        return Math.max(0L, elapsedMillis - Math.max(0L, rollbackMillis));
    }

    public List<Float> needleFractions() {
        List<Float> fractions = new ArrayList<>();
        for (long time : needleTimes()) {
            fractions.add((float) time / (float) this.totalMillis);
        }
        return fractions;
    }

    public long afterMissPercent(long elapsedMillis, float fraction) {
        long rollback = Math.round((double) this.totalMillis * Math.max(0.0F, fraction));
        return afterMiss(elapsedMillis, rollback);
    }
}
