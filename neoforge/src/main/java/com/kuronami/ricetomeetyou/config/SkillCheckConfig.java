package com.kuronami.ricetomeetyou.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class SkillCheckConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue INPUT_DELAY_COMPENSATION_MILLIS = BUILDER
            .comment("Milliseconds subtracted from the recorded key press time.")
            .defineInRange("inputDelayCompensationMillis", 20, 0, 1000);

    public static final ModConfigSpec.IntValue MISS_ROLLBACK_PERCENT = BUILDER
            .comment("Percent of total work progress lost when the needle is missed.")
            .defineInRange("missRollbackPercent", 10, 0, 100);

    public static final ModConfigSpec.IntValue MISS_FREEZE_MILLIS = BUILDER
            .comment("Milliseconds work is paused after a missed needle.")
            .defineInRange("missFreezeMillis", 3000, 0, 10000);

    public static final ModConfigSpec.IntValue HIT_ADVANCE_PERCENT = BUILDER
            .comment("Percent of total work progress gained when the needle is stopped well.")
            .defineInRange("hitAdvancePercent", 2, 0, 50);

    public static final ModConfigSpec.IntValue WARNING_LEAD_MILLIS = BUILDER
            .comment("Time between the warning cue and the needle.")
            .defineInRange("warningLeadMillis", 600, 0, 10000);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private SkillCheckConfig() {
    }
}
