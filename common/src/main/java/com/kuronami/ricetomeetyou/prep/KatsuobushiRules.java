package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishTier;

/**
 * 鰹節の取り数。カツオの大きさの段だけから決まり、出来や活け締めの成分は見ない。
 * 中間の品は出来を持たない（DESIGN 913）。
 */
public final class KatsuobushiRules {

    public static final int SMALL = 4;
    public static final int MEDIUM = 6;
    public static final int LARGE = 8;

    private KatsuobushiRules() {
    }

    public static int count(FishTier tier) {
        return switch (FishSizeRules.effective(tier)) {
            case SMALL -> SMALL;
            case LARGE -> LARGE;
            default -> MEDIUM;
        };
    }
}
