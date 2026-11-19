package com.kuronami.ricetomeetyou.config;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FishConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue SMALL_MAX = BUILDER
            .comment("Individual fish size below this is small.")
            .defineInRange("smallMax", 0.5, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue LARGE_MIN = BUILDER
            .comment("Individual fish size at or above this is large.")
            .defineInRange("largeMin", 1.5, 0.0, 10.0);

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
                SMALL_MAX.get().floatValue(), LARGE_MIN.get().floatValue(),
                SMALL_FILLETS.get(), MEDIUM_FILLETS.get(), LARGE_FILLETS.get(),
                SMALL_BOARD.get(), MEDIUM_BOARD.get(), LARGE_BOARD.get());
    }
}
