package com.kuronami.ricetomeetyou.fish;

import java.util.function.Supplier;

/** 段の境界・切り身数・台の長さの参数を、ローダー側の config から受け取る小さな継ぎ目。 */
public final class FishParams {

    private static Supplier<FishSizeRules.Params> supplier = () -> FishSizeRules.DEFAULT;

    private FishParams() {
    }

    public static void set(Supplier<FishSizeRules.Params> next) {
        supplier = next;
    }

    public static FishSizeRules.Params get() {
        return supplier.get();
    }
}
