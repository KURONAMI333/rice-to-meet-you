package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.quality.Quality;

/** 捌く作業の結果（切り身の数と、毒が残るか、特上ボーナスか）を決める純粋ロジック。 */
public final class CuttingRules {

    public record Result(int fillets, boolean poison, FishTier tier, boolean superbBonus) {

        public Result(int fillets, boolean poison, FishTier tier) {
            this(fillets, poison, tier, false);
        }

        public Result(int fillets, boolean poison) {
            this(fillets, poison, FishTier.MEDIUM, false);
        }
    }

    private CuttingRules() {
    }

    /**
     * 毒を持つ魚は、作業が不出来の時だけ切り身に毒が残る。
     * 出来が並以上なら毒は消え、毒を持たない魚には決して毒が付かない。
     * 特上で捌いた時は切り身が1枚多く取れる。
     */
    public static Result cut(FishTier tier, Quality quality, boolean toxicFish, FishSizeRules.Params params) {
        boolean superb = quality == Quality.SUPERB;
        int fillets = FishSizeRules.filletCount(tier, params) + (superb ? 1 : 0);
        boolean poison = toxicFish && quality == Quality.POOR;
        return new Result(fillets, poison, FishSizeRules.effective(tier), superb);
    }
}
