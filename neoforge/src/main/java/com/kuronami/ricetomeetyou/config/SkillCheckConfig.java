package com.kuronami.ricetomeetyou.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class SkillCheckConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue INPUT_DELAY_COMPENSATION_MILLIS = BUILDER
            .comment("Milliseconds subtracted from the recorded key press time.")
            .defineInRange("inputDelayCompensationMillis", 20, 0, 1000);

    public static final ModConfigSpec.DoubleValue MISS_ROLLBACK_FRACTION = BUILDER
            .comment("Fraction of total work progress lost when a needle is missed.")
            .defineInRange("missRollbackFraction", 0.10D, 0.0D, 1.0D);

    public static final ModConfigSpec.IntValue MISS_FREEZE_MILLIS = BUILDER
            .comment("Milliseconds work is paused after a missed needle.")
            .defineInRange("missFreezeMillis", 3000, 0, 10000);

    public static final ModConfigSpec.DoubleValue HIT_ADVANCE_FRACTION = BUILDER
            .comment("Fraction of total work progress gained when a needle is stopped well.")
            .defineInRange("hitAdvanceFraction", 0.02D, 0.0D, 0.5D);

    public static final ModConfigSpec.IntValue WARNING_LEAD_MILLIS = BUILDER
            .comment("Time between the warning cue and the needle.")
            .defineInRange("warningLeadMillis", 600, 0, 10000);

    public static final ModConfigSpec.IntValue HUD_NEEDLE_COLOR = BUILDER
            .comment("ARGB color of the skill-check needle.")
            .defineInRange("hudNeedleColor", 0xFFFFFFFF, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue HUD_BAND_COLOR = BUILDER
            .comment("ARGB color of the good judgment band.")
            .defineInRange("hudBandColor", 0xFFE0E000, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue HUD_GREAT_COLOR = BUILDER
            .comment("ARGB color of the great judgment band.")
            .defineInRange("hudGreatColor", 0xFF60E060, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue HUD_GAUGE_COLOR = BUILDER
            .comment("ARGB color of the work gauge.")
            .defineInRange("hudGaugeColor", 0xFF60A0FF, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue HUD_BACKGROUND_COLOR = BUILDER
            .comment("ARGB color of the HUD background ring.")
            .defineInRange("hudBackgroundColor", 0x88000000, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private SkillCheckConfig() {
    }
}
