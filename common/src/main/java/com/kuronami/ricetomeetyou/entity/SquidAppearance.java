package com.kuronami.ricetomeetyou.entity;

import java.util.function.BooleanSupplier;

public final class SquidAppearance {

    public static final boolean DEFAULT_REPLACE = true;

    private static BooleanSupplier configured = () -> DEFAULT_REPLACE;
    private static Boolean override;

    private SquidAppearance() {
    }

    public static boolean replaceVanillaSquid() {
        return override == null ? configured.getAsBoolean() : override.booleanValue();
    }

    public static void setConfigured(BooleanSupplier source) {
        configured = source;
    }

    public static void setOverride(Boolean value) {
        override = value;
    }
}
