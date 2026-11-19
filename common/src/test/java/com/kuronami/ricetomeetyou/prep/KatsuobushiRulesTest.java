package com.kuronami.ricetomeetyou.prep;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.fish.FishTier;

class KatsuobushiRulesTest {

    @Test
    void countFollowsTheFishSizeTier() {
        assertEquals(4, KatsuobushiRules.count(FishTier.SMALL));
        assertEquals(6, KatsuobushiRules.count(FishTier.MEDIUM));
        assertEquals(8, KatsuobushiRules.count(FishTier.LARGE));
    }

    @Test
    void untaggedFishUsesTheMediumCount() {
        assertEquals(6, KatsuobushiRules.count(FishTier.NONE));
        assertEquals(6, KatsuobushiRules.count(null));
    }
}
