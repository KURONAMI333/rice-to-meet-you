package com.kuronami.ricetomeetyou.prep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.quality.Quality;

import com.kuronami.ricetomeetyou.prep.CuttingRules.Result;

class CuttingRulesTest {

    @Test
    void filletsFollowTheTier() {
        FishSizeRules.Params p = FishSizeRules.DEFAULT;
        assertEquals(new Result(1, false, FishTier.SMALL), CuttingRules.cut(FishTier.SMALL, Quality.FINE, false, p));
        assertEquals(new Result(2, false, FishTier.MEDIUM), CuttingRules.cut(FishTier.MEDIUM, Quality.FINE, false, p));
        assertEquals(new Result(3, false, FishTier.LARGE), CuttingRules.cut(FishTier.LARGE, Quality.FINE, false, p));
    }

    @Test
    void poisonOnlyWhenPoorAndToxic() {
        FishSizeRules.Params p = FishSizeRules.DEFAULT;
        assertTrue(CuttingRules.cut(FishTier.MEDIUM, Quality.POOR, true, p).poison());
        assertFalse(CuttingRules.cut(FishTier.MEDIUM, Quality.REGULAR, true, p).poison());
        assertFalse(CuttingRules.cut(FishTier.MEDIUM, Quality.FINE, true, p).poison());
        assertFalse(CuttingRules.cut(FishTier.MEDIUM, Quality.SUPERB, true, p).poison());
        assertFalse(CuttingRules.cut(FishTier.MEDIUM, Quality.POOR, false, p).poison());
    }

    @Test
    void superbCutGrantsOneBonusFilletAndTunaToro() {
        FishSizeRules.Params p = FishSizeRules.DEFAULT;
        assertEquals(new Result(2, false, FishTier.SMALL, true),
                CuttingRules.cut(FishTier.SMALL, Quality.SUPERB, false, p));
        assertEquals(new Result(3, false, FishTier.MEDIUM, true),
                CuttingRules.cut(FishTier.MEDIUM, Quality.SUPERB, false, p));
        assertEquals(new Result(4, false, FishTier.LARGE, true),
                CuttingRules.cut(FishTier.LARGE, Quality.SUPERB, false, p));
        assertEquals(new TunaCutRules.Split(3, 2), TunaCutRules.split(FishTier.MEDIUM, true));
        assertEquals(new TunaCutRules.Split(4, 3), TunaCutRules.split(FishTier.LARGE, true));
    }
}
