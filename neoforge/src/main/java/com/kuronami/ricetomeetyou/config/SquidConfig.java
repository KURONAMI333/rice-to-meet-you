package com.kuronami.ricetomeetyou.config;

import com.kuronami.ricetomeetyou.entity.SquidAppearance;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class SquidConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue REPLACE_SQUID = BUILDER
            .define("replaceSquid", SquidAppearance.DEFAULT_REPLACE);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private SquidConfig() {
    }

    public static boolean replaceSquid() {
        return !SPEC.isLoaded() || REPLACE_SQUID.get();
    }
}
