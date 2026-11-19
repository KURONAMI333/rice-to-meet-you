package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.quality.Quality;

/** 捌く作業の結果（切り身の数と、毒が残るか）を決める純粋ロジック。 */
public final class CuttingRules {

    public record Result(int fillets, boolean poison, FishTier tier) {

        public Result(int fillets, boolean poison) {
            this(fillets, poison, FishTier.MEDIUM);
        }
    }

    private CuttingRules() {
    }

    /**
     * 毒を持つ魚は、作業が不出来の時だけ切り身に毒が残る。
     * 出来が並以上なら毒は消え、毒を持たない魚には決して毒が付かない。
     */
    public static Result cut(FishTier tier, Quality quality, boolean toxicFish, FishSizeRules.Params params) {
        int fillets = FishSizeRules.filletCount(tier, params);
        boolean poison = toxicFish && quality == Quality.POOR;
        return new Result(fillets, poison, FishSizeRules.effective(tier));
    }
}
