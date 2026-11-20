package com.kuronami.ricetomeetyou.config;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FishConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue SMALL_MAX_PERCENT = BUILDER
            .comment("Maximum small fish size as a percent of the standard size.")
            .defineInRange("smallMaxPercent", 50, 0, 1000);

    public static final ModConfigSpec.IntValue LARGE_MIN_PERCENT = BUILDER
            .comment("Minimum large fish size as a percent of the standard size.")
            .defineInRange("largeMinPercent", 150, 0, 1000);

    public static final ModConfigSpec.IntValue SMALL_FILLETS = BUILDER
            .comment("Fillets cut from a small fish.")
            .defineInRange("smallFillets", 1, 1, 16);

    public static final ModConfigSpec.IntValue MEDIUM_FILLETS = BUILDER
            .comment("Fillets cut from a medium fish.")
            .defineInRange("mediumFillets", 2, 1, 16);

    public static final ModConfigSpec.IntValue LARGE_FILLETS = BUILDER
            .comment("Fillets cut from a large fish.")
            .defineInRange("largeFillets", 3, 1, 16);

    public static final ModConfigSpec.IntValue SMALL_BOARD = BUILDER
            .comment("Board length needed for a small fish.")
            .defineInRange("smallBoard", 2, 1, 32);

    public static final ModConfigSpec.IntValue MEDIUM_BOARD = BUILDER
            .comment("Board length needed for a medium fish.")
            .defineInRange("mediumBoard", 3, 1, 32);

    public static final ModConfigSpec.IntValue LARGE_BOARD = BUILDER
            .comment("Board length needed for a large fish.")
            .defineInRange("largeBoard", 4, 1, 32);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FishConfig() {
    }

    public static FishSizeRules.Params params() {
        return new FishSizeRules.Params(
                SMALL_MAX_PERCENT.get() / 100.0F, LARGE_MIN_PERCENT.get() / 100.0F,
                SMALL_FILLETS.get(), MEDIUM_FILLETS.get(), LARGE_FILLETS.get(),
                SMALL_BOARD.get(), MEDIUM_BOARD.get(), LARGE_BOARD.get());
    }
}
