package com.kuronami.ricetomeetyou.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SkillCheckConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue INPUT_DELAY_COMPENSATION_MILLIS = BUILDER
            .comment("Milliseconds subtracted from the recorded key press time.")
            .defineInRange("inputDelayCompensationMillis", 20, 0, 1000);

    public static final ForgeConfigSpec.IntValue MISS_FREEZE_MILLIS = BUILDER
            .comment("Milliseconds work is paused after a missed needle.")
            .defineInRange("missFreezeMillis", 3000, 0, 10000);

    public static final ForgeConfigSpec.IntValue WARNING_LEAD_MILLIS = BUILDER
            .comment("Time between the warning cue and the needle.")
            .defineInRange("warningLeadMillis", 600, 0, 10000);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private SkillCheckConfig() {
    }
}
