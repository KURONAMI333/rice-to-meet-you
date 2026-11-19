package com.kuronami.ricetomeetyou.work;

public final class WorkMissRules {

    private WorkMissRules() {
    }

    public record Penalty(long elapsedAfterRollback, long frozenUntilMillis) {
    }

    public static Penalty apply(long elapsedMillis, long totalMillis, float rollbackFraction,
                                long nowMillis, long freezeMillis) {
        long rollback = Math.round((double) Math.max(0L, totalMillis) * Math.max(0.0F, rollbackFraction));
        long rolled = Math.max(0L, elapsedMillis - rollback);
        return new Penalty(rolled, nowMillis + Math.max(0L, freezeMillis));
    }

    public static long remainingFreeze(long frozenUntilMillis, long nowMillis) {
        return Math.max(0L, frozenUntilMillis - nowMillis);
    }
}
