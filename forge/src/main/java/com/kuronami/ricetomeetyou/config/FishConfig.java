package com.kuronami.ricetomeetyou.config;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;

import net.minecraftforge.common.ForgeConfigSpec;

public final class FishConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final float SMALL_MAX = 0.5F; // 本人の実プレイ値で決める予定の仮値
    private static final float LARGE_MIN = 1.5F; // 本人の実プレイ値で決める予定の仮値

    public static final ForgeConfigSpec.IntValue SMALL_FILLETS = BUILDER
            .comment("Fillets cut from a small fish.")
            .defineInRange("smallFillets", 1, 1, 16);

    public static final ForgeConfigSpec.IntValue MEDIUM_FILLETS = BUILDER
            .comment("Fillets cut from a medium fish.")
            .defineInRange("mediumFillets", 2, 1, 16);

    public static final ForgeConfigSpec.IntValue LARGE_FILLETS = BUILDER
            .comment("Fillets cut from a large fish.")
            .defineInRange("largeFillets", 3, 1, 16);

    public static final ForgeConfigSpec.IntValue SMALL_BOARD = BUILDER
            .comment("Board length needed for a small fish.")
            .defineInRange("smallBoard", 1, 1, 32);

    public static final ForgeConfigSpec.IntValue MEDIUM_BOARD = BUILDER
            .comment("Board length needed for a medium fish.")
            .defineInRange("mediumBoard", 1, 1, 32);

    public static final ForgeConfigSpec.IntValue LARGE_BOARD = BUILDER
            .comment("Board length needed for a large fish.")
            .defineInRange("largeBoard", 2, 1, 32);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private FishConfig() {
    }

    public static FishSizeRules.Params params() {
        return new FishSizeRules.Params(
                SMALL_MAX, LARGE_MIN,
                SMALL_FILLETS.get(), MEDIUM_FILLETS.get(), LARGE_FILLETS.get(),
                SMALL_BOARD.get(), MEDIUM_BOARD.get(), LARGE_BOARD.get());
    }
}
