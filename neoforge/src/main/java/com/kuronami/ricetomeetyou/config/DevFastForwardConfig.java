package com.kuronami.ricetomeetyou.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class DevFastForwardConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Development only: fast-forward crop growth and fermentation.")
            .define("devFastForward", false);

    public static final ModConfigSpec.IntValue CROP_MULTIPLIER = BUILDER
            .comment("Crop growth multiplier used when dev fast-forward is enabled.")
            .defineInRange("devCropMultiplier", 1, 1, 100);

    public static final ModConfigSpec.IntValue FERMENT_MULTIPLIER = BUILDER
            .comment("Fermentation multiplier used when dev fast-forward is enabled.")
            .defineInRange("devFermentMultiplier", 1, 1, 100);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private DevFastForwardConfig() {
    }

    public static boolean enabled() {
        return ENABLED.get();
    }

    public static int cropMultiplier() {
        return enabled() ? CROP_MULTIPLIER.get() : 1;
    }

    public static int fermentMultiplier() {
        return enabled() ? FERMENT_MULTIPLIER.get() : 1;
    }
}
