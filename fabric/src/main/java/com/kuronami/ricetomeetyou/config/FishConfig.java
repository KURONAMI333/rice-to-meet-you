package com.kuronami.ricetomeetyou.config;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;

public final class FishConfig {

    private static final float SMALL_MAX = 0.5F;
    private static final float LARGE_MIN = 1.5F;

    public static final ConfigValues.IntValue SMALL_FILLETS = new ConfigValues.IntValue("smallFillets", 1);
    public static final ConfigValues.IntValue MEDIUM_FILLETS = new ConfigValues.IntValue("mediumFillets", 2);
    public static final ConfigValues.IntValue LARGE_FILLETS = new ConfigValues.IntValue("largeFillets", 3);
    public static final ConfigValues.IntValue SMALL_BOARD = new ConfigValues.IntValue("smallBoard", 2);
    public static final ConfigValues.IntValue MEDIUM_BOARD = new ConfigValues.IntValue("mediumBoard", 3);
    public static final ConfigValues.IntValue LARGE_BOARD = new ConfigValues.IntValue("largeBoard", 4);

    private FishConfig() {
    }

    public static FishSizeRules.Params params() {
        return new FishSizeRules.Params(
                SMALL_MAX, LARGE_MIN,
                SMALL_FILLETS.get(), MEDIUM_FILLETS.get(), LARGE_FILLETS.get(),
                SMALL_BOARD.get(), MEDIUM_BOARD.get(), LARGE_BOARD.get());
    }
}
