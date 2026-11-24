package com.kuronami.ricetomeetyou.config;

public final class SkillCheckConfig {

    public static final ConfigValues.IntValue INPUT_DELAY_COMPENSATION_MILLIS =
            new ConfigValues.IntValue("inputDelayCompensationMillis", 20);
    public static final ConfigValues.IntValue MISS_FREEZE_MILLIS =
            new ConfigValues.IntValue("missFreezeMillis", 3000);
    public static final ConfigValues.IntValue WARNING_LEAD_MILLIS =
            new ConfigValues.IntValue("warningLeadMillis", 600);

    private SkillCheckConfig() {
    }
}
