package com.kuronami.ricetomeetyou.gather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HarpoonRulesTest {

    @Test
    void aquaticInWaterIsTheStrongest() {
        assertEquals(GatherRules.HARPOON_AQUATIC_DAMAGE,
                GatherRules.harpoonDamage(true, true), 0.001F);
        assertEquals(GatherRules.HARPOON_WATER_DAMAGE,
                GatherRules.harpoonDamage(true, false), 0.001F);
        assertEquals(GatherRules.HARPOON_LAND_DAMAGE,
                GatherRules.harpoonDamage(false, true), 0.001F);
        assertEquals(GatherRules.HARPOON_LAND_DAMAGE,
                GatherRules.harpoonDamage(false, false), 0.001F);
        assertEquals(2.0F, GatherRules.HARPOON_LAND_DAMAGE, 0.001F);
    }

    @Test
    void aquaticInWaterDwarfsTheLandHit() {
        assertTrue(GatherRules.harpoonDamage(true, true) >= GatherRules.harpoonDamage(false, false) * 5.0F);
    }

    @Test
    void landThrowIsShortAndWaterThrowIsFast() {
        assertEquals(0.65F, GatherRules.harpoonVelocity(false), 0.001F);
        assertEquals(2.8F, GatherRules.harpoonVelocity(true), 0.001F);
        assertTrue(GatherRules.harpoonVelocity(false) < GatherRules.harpoonVelocity(true) * 0.3F);
        assertTrue(GatherRules.HARPOON_LAND_EXTRA_GRAVITY > 0.0D);
    }

    @Test
    void onlyWaterHitsPullAndAutoReturn() {
        assertTrue(GatherRules.harpoonPulls(true));
        assertTrue(!GatherRules.harpoonPulls(false));
        assertTrue(GatherRules.harpoonAutoReturns(true));
        assertTrue(!GatherRules.harpoonAutoReturns(false));
    }

    @Test
    void chargeCompletesInHalfASecond() {
        assertEquals(10, GatherRules.HARPOON_CHARGE_TICKS);
    }
}
