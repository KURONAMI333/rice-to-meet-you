package com.kuronami.ricetomeetyou.effect;

import com.kuronami.ricetomeetyou.quality.Quality;

public final class EffectDurations {

    public static final int REGULAR_TICKS = 4800;
    public static final int FINE_TICKS = 7200;
    public static final int SUPERB_TICKS = 9600;

    public static int forQuality(Quality quality) {
        return switch (quality) {
            case FINE -> FINE_TICKS;
            case SUPERB -> SUPERB_TICKS;
            default -> REGULAR_TICKS;
        };
    }

    public static String format(int ticks) {
        int seconds = Math.max(0, ticks) / 20;
        return (seconds / 60) + ":" + String.format(java.util.Locale.ROOT, "%02d", seconds % 60);
    }

    private EffectDurations() {
    }
}
