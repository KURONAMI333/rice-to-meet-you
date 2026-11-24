package com.kuronami.ricetomeetyou.config;

import com.kuronami.ricetomeetyou.entity.SquidAppearance;

public final class SquidConfig {

    private SquidConfig() {
    }

    public static boolean replaceSquid() {
        return ConfigValues.getBoolean("replaceSquid", SquidAppearance.DEFAULT_REPLACE);
    }
}
