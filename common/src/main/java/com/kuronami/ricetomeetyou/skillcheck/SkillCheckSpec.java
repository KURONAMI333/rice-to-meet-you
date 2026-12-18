package com.kuronami.ricetomeetyou.skillcheck;

import java.util.Random;

public record SkillCheckSpec(long periodMillis, double greatHalfWidthDegrees, double goodHalfWidthDegrees,
                             double bandMinDegrees, double bandMaxDegrees, boolean clockwise) {

    public static final long MIN_PERIOD_MILLIS = 800L;
    public static final long MAX_PERIOD_MILLIS = 1450L;

    public static final SkillCheckSpec DEFAULT = new SkillCheckSpec(
            1100L,
            360.0 * 0.03 / 2.0,
            360.0 * 0.13 / 2.0,
            120.0,
            330.0,
            true);

    public SkillCheckSpec(long periodMillis, double greatHalfWidthDegrees, double goodHalfWidthDegrees,
                          double bandMinDegrees, double bandMaxDegrees) {
        this(periodMillis, greatHalfWidthDegrees, goodHalfWidthDegrees, bandMinDegrees, bandMaxDegrees, true);
    }

    public SkillCheckSpec withMotion(long periodMillis, boolean clockwise) {
        long clamped = Math.max(MIN_PERIOD_MILLIS, Math.min(MAX_PERIOD_MILLIS, periodMillis));
        return new SkillCheckSpec(clamped, greatHalfWidthDegrees, goodHalfWidthDegrees,
                bandMinDegrees, bandMaxDegrees, clockwise);
    }

    /**
     * DbD 的な緩急と回転方向を針ごとに生成する。
     * 周期は 800ms〜1450ms のレンジで変動し、反時計回りも織り交ぜる。
     */
    public static SkillCheckSpec forNeedle(Random random, int needleIndex) {
        int tier = random.nextInt(3);
        long base;
        long span;
        if (tier == 0) {
            base = 1200L;
            span = 250L;
        } else if (tier == 1) {
            base = 980L;
            span = 220L;
        } else {
            base = 800L;
            span = 180L;
        }
        long period = base + (long) Math.floor(random.nextDouble() * (span + 1L));
        long accel = Math.min(70L, Math.max(0, needleIndex) * 25L);
        period = Math.max(MIN_PERIOD_MILLIS, Math.min(MAX_PERIOD_MILLIS, period - accel));
        boolean clockwise = random.nextDouble() >= 0.45D;
        return DEFAULT.withMotion(period, clockwise);
    }
}
