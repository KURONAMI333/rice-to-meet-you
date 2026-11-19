package com.kuronami.ricetomeetyou.effect;

import net.minecraft.util.RandomSource;

/** Pure rules for the 0.1.0 dish effects. No Minecraft world state is stored here. */
public final class EffectRules {

    public static final double STOUT_ARMOR = 10.0D;
    public static final double TIPSY_ATTACK_DAMAGE = 5.0D;
    public static final float TIPSY_SHAKE_AMPLITUDE = 0.012F;

    public static final int MIGRATION_MAX_STAGE = 4;
    public static final int MIGRATION_TICKS_PER_STAGE = 40;
    public static final double MIGRATION_BONUS_PER_STAGE = 0.25D;

    public static final int DAIFUKU_BONUS_PER_LEVEL = 2;

    public static final int INK_RADIUS = 8;
    public static final int INK_BLINDNESS_TICKS = 200;

    public static final double CLEANSING_MULTIPLIER = 3.0D;

    public static final int HANAMI_SCAN_INTERVAL = 40;
    public static final int HANAMI_RADIUS = 8;
    public static final int HANAMI_REGENERATION_TICKS = 60;

    public static final float SNOWLAND_GROUND_FRICTION = 0.6F;
    public static final float SNOWLAND_SPEED_MULTIPLIER = 1.35F;

    private EffectRules() {
    }

    public static int migrationNextStage(int stage, int ticksInWater, boolean inWater) {
        if (!inWater) {
            return 0;
        }
        int earned = ticksInWater / MIGRATION_TICKS_PER_STAGE;
        return Math.min(MIGRATION_MAX_STAGE, Math.max(stage, earned));
    }

    public static double migrationSpeedBonus(int stage) {
        return Math.min(MIGRATION_MAX_STAGE, Math.max(0, stage)) * MIGRATION_BONUS_PER_STAGE;
    }

    public static float snowlandSpeed(float baseSpeed) {
        float f = SNOWLAND_GROUND_FRICTION;
        return (float) (baseSpeed * (0.216D / (f * f * f))) * SNOWLAND_SPEED_MULTIPLIER;
    }

    public static int daifukuBonusLevel(int amplifier) {
        return DAIFUKU_BONUS_PER_LEVEL + Math.max(0, amplifier);
    }

    /** Fortune-style extra drops: never below the original count. */
    public static int daifukuBonusCount(int baseCount, int bonusLevel, RandomSource random) {
        if (baseCount <= 0) {
            return baseCount;
        }
        int extra = random.nextInt(bonusLevel + 1);
        return baseCount * (1 + extra);
    }
}
