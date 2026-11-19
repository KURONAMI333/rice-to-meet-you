package com.kuronami.ricetomeetyou.device;

public final class WaitTime {

    private static Double override;

    private WaitTime() {
    }

    public static double speedMultiplier() {
        return override == null ? 1.0D : override;
    }

    public static void setSpeedMultiplierOverride(Double value) {
        override = value;
    }

    public static long requiredTicks(long durationTicks) {
        double multiplier = speedMultiplier();
        if (!(multiplier > 0.0D) || Double.isNaN(multiplier)) {
            multiplier = 1.0D;
        }
        return Math.max(1L, Math.round((double) Math.max(1L, durationTicks) / multiplier));
    }

    public static float progress(long elapsedTicks, long durationTicks) {
        long required = requiredTicks(durationTicks);
        if (elapsedTicks <= 0L) {
            return 0.0F;
        }
        if (elapsedTicks >= required) {
            return 1.0F;
        }
        return (float) elapsedTicks / (float) required;
    }
}
