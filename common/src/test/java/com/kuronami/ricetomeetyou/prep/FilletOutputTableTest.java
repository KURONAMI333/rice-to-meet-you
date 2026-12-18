package com.kuronami.ricetomeetyou.prep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.quality.Quality;

import com.kuronami.ricetomeetyou.prep.CuttingRules.Result;

/** 捌いた時の出力表（魚の大きさごとの枚数と、タグ受け口・除外の判定）を固定する。 */
class FilletOutputTableTest {

    @Test
    void mediumFishGivesTwoPieces() {
        assertEquals(2, FishSizeRules.DEFAULT.mediumFillets());
        Result cut = CuttingRules.cut(FishTier.MEDIUM, Quality.FINE, false, FishSizeRules.DEFAULT);
        assertEquals(2, cut.fillets());
    }

    @Test
    void cutCountFollowsSmallMediumLarge() {
        FishSizeRules.Params p = FishSizeRules.DEFAULT;
        assertEquals(1, CuttingRules.cut(FishTier.SMALL, Quality.FINE, false, p).fillets());
        assertEquals(2, CuttingRules.cut(FishTier.MEDIUM, Quality.FINE, false, p).fillets());
        assertEquals(3, CuttingRules.cut(FishTier.LARGE, Quality.FINE, false, p).fillets());
    }

    @Test
    void missingTierFallsBackToMediumCount() {
        Result cut = CuttingRules.cut(null, Quality.REGULAR, false, FishSizeRules.DEFAULT);
        assertEquals(FishTier.MEDIUM, cut.tier());
        assertEquals(2, cut.fillets());
    }

    @Test
    void tropicalFishIsNotFilleted() {
        assertTrue(FilletRegistry.isOrnamentalExclusion("minecraft:tropical_fish"));
        assertFalse(FilletRegistry.isOrnamentalExclusion("minecraft:cod"));
        assertFalse(FilletRegistry.isOrnamentalExclusion("minecraft:salmon"));
    }

    @Test
    void foreignCommonRawFishFallsBackToSashimi() {
        assertTrue(FilletRegistry.isForeignRawFishFallback("othermod:mystery_fish", true));
        assertFalse(FilletRegistry.isForeignRawFishFallback("othermod:mystery_fish", false));
        assertFalse(FilletRegistry.isForeignRawFishFallback("rice_to_meet_you:raw_shrimp", true));
    }
}
