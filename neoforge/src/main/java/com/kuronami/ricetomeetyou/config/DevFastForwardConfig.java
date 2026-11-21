package com.kuronami.ricetomeetyou.config;

public final class DevFastForwardConfig {

    private static final String PREFIX = "rice_to_meet_you.dev.";

    private DevFastForwardConfig() {
    }

    public static boolean enabled() {
        return Boolean.getBoolean(PREFIX + "fastForward");
    }

    public static int cropMultiplier() {
        return enabled() ? Integer.getInteger(PREFIX + "cropMultiplier", 1) : 1;
    }

    public static int fermentMultiplier() {
        return enabled() ? Integer.getInteger(PREFIX + "fermentMultiplier", 1) : 1;
    }
}
