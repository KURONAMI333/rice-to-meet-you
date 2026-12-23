package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishTier;

/** マグロを捌いた時の赤身とトロの取り数。段が大きいほど両方多く、赤身がトロより多い。 */
public final class TunaCutRules {

    public record Split(int akami, int toro) {
    }

    private static final Split SMALL = new Split(2, 1);
    private static final Split MEDIUM = new Split(3, 1);
    private static final Split LARGE = new Split(4, 2);

    private TunaCutRules() {
    }

    public static Split split(FishTier tier) {
        return split(tier, false);
    }

    /** 特上で捌いた時はトロが1枚多く取れる。 */
    public static Split split(FishTier tier, boolean superbBonus) {
        Split base = switch (FishSizeRules.effective(tier)) {
            case SMALL -> SMALL;
            case LARGE -> LARGE;
            default -> MEDIUM;
        };
        return superbBonus ? new Split(base.akami(), base.toro() + 1) : base;
    }
}
