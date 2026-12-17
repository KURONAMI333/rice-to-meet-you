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
    }

    @Test
    void aquaticInWaterDwarfsTheLandHit() {
        assertTrue(GatherRules.harpoonDamage(true, true) >= GatherRules.harpoonDamage(false, false) * 5.0F);
    }

    @Test
    void chargeCompletesInHalfASecond() {
        assertEquals(10, GatherRules.HARPOON_CHARGE_TICKS);
    }
}
