package com.kuronami.ricetomeetyou.fish;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FishSizeRulesTest {

    @Test
    void sizeBoundariesProduceTiers() {
        FishSizeRules.Params p = FishSizeRules.DEFAULT;
        assertEquals(FishTier.SMALL, FishSizeRules.tierFor(0.4f, p));
        assertEquals(FishTier.MEDIUM, FishSizeRules.tierFor(0.5f, p));
        assertEquals(FishTier.MEDIUM, FishSizeRules.tierFor(1.49f, p));
        assertEquals(FishTier.LARGE, FishSizeRules.tierFor(1.5f, p));
    }

    @Test
    void boundariesComeFromParams() {
        FishSizeRules.Params p = new FishSizeRules.Params(0.8f, 1.2f, 1, 2, 3, 2, 3, 4);
        assertEquals(FishTier.SMALL, FishSizeRules.tierFor(0.7f, p));
        assertEquals(FishTier.MEDIUM, FishSizeRules.tierFor(1.0f, p));
        assertEquals(FishTier.LARGE, FishSizeRules.tierFor(1.2f, p));
    }

    @Test
    void rollProducesTiersForVanillaFish() {
        FishSizeRules.Params p = FishSizeRules.DEFAULT;
        assertEquals(FishTier.SMALL, FishSizeRules.tierFromRoll(0.1f, p));
        assertEquals(FishTier.MEDIUM, FishSizeRules.tierFromRoll(0.5f, p));
        assertEquals(FishTier.LARGE, FishSizeRules.tierFromRoll(0.9f, p));
    }

    @Test
    void tierlessFishCountsAsMedium() {
        assertEquals(FishTier.MEDIUM, FishSizeRules.effective(FishTier.NONE));
        assertEquals(FishTier.MEDIUM, FishSizeRules.effective(null));
        assertEquals(FishTier.SMALL, FishSizeRules.effective(FishTier.SMALL));
    }

    @Test
    void filletsAndBoardFollowTier() {
        FishSizeRules.Params p = FishSizeRules.DEFAULT;
        assertEquals(1, FishSizeRules.filletCount(FishTier.SMALL, p));
        assertEquals(2, FishSizeRules.filletCount(FishTier.MEDIUM, p));
        assertEquals(3, FishSizeRules.filletCount(FishTier.LARGE, p));
        assertEquals(1, FishSizeRules.boardLength(FishTier.SMALL, p));
        assertEquals(1, FishSizeRules.boardLength(FishTier.MEDIUM, p));
        assertEquals(2, FishSizeRules.boardLength(FishTier.LARGE, p));
    }

    @Test
    void tierlessFishUsesMediumCounts() {
        assertEquals(2, FishSizeRules.filletCount(FishTier.NONE, FishSizeRules.DEFAULT));
        assertEquals(1, FishSizeRules.boardLength(FishTier.NONE, FishSizeRules.DEFAULT));
    }

    @Test
    void snapRoundsSizeToTier() {
        assertEquals(FishTier.LARGE, FishSizeRules.snap(1.9f, FishSizeRules.DEFAULT));
    }

    @Test
    void canonicalSizeMapsEachTierToAStableValueInsideItsTier() {
        FishSizeRules.Params p = FishSizeRules.DEFAULT;
        for (FishTier tier : new FishTier[]{FishTier.SMALL, FishTier.MEDIUM, FishTier.LARGE}) {
            FishSizeData data = FishSizeRules.canonical(tier, p);
            assertEquals(tier, data.tier());
            assertEquals(tier, FishSizeRules.tierFor(data.size(), p));
        }
        assertEquals(FishSizeRules.canonical(FishTier.MEDIUM, p), FishSizeRules.canonical(FishTier.NONE, p));
    }
}
