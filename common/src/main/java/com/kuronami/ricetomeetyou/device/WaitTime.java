package com.kuronami.ricetomeetyou.device;

public final class WaitTime {

    private static Double override;
    private static java.util.function.DoubleSupplier configured = () -> 1.0D;

    private WaitTime() {
    }

    public static double speedMultiplier() {
        return override == null ? configured.getAsDouble() : override;
    }

    /** Sets where the configured multiplier comes from (the loader's dev fast-forward config). */
    public static void setConfiguredMultiplier(java.util.function.DoubleSupplier source) {
        configured = source;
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
