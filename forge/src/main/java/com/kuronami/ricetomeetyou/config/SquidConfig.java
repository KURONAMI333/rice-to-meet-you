package com.kuronami.ricetomeetyou.config;

import com.kuronami.ricetomeetyou.entity.SquidAppearance;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SquidConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue REPLACE_SQUID = BUILDER
            .define("replaceSquid", SquidAppearance.DEFAULT_REPLACE);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private SquidConfig() {
    }

    public static boolean replaceSquid() {
        return !SPEC.isLoaded() || REPLACE_SQUID.get();
    }
}
