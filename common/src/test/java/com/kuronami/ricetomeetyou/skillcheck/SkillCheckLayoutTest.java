package com.kuronami.ricetomeetyou.skillcheck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SkillCheckLayoutTest {

    @Test
    void plateClearsCrosshairAndSurvivalHudAcrossStandardHeights() {
        for (int guiH : new int[]{ 240, 360, 540 }) {
            int cy = guiH / 2;
            int plateY = SkillCheckLayout.plateY(guiH);
            int bottomY = plateY + SkillCheckLayout.HUD_TOTAL_H;
            assertTrue(plateY >= cy + 8,
                    "guiH=" + guiH + ": plateY=" + plateY + " must sit below crosshair (cy+8=" + (cy + 8) + ")");
            assertTrue(bottomY <= guiH - SkillCheckLayout.SURVIVAL_BOTTOM_CLEARANCE,
                    "guiH=" + guiH + ": bottomY=" + bottomY + " must stay above survival HUD ("
                            + (guiH - SkillCheckLayout.SURVIVAL_BOTTOM_CLEARANCE) + ")");
        }
    }

    @Test
    void survivalClearanceScalesForMultiRowHeartsArmorAbsorptionAirAndMount() {
        // Creative / spectator: hotbar only (22 + 6 = 28)
        assertEquals(28, SkillCheckLayout.survivalBottomClearance(false, 20.0F, 20.0F, 0.0F, 20, true, 20));

        // 1-row hearts (20 HP), no armor, no air, no mount -> 39 + 6 = 45
        assertEquals(45, SkillCheckLayout.survivalBottomClearance(true, 20.0F, 20.0F, 0.0F, 0, false, 0));

        // 1-row hearts + armor -> 49 + 6 = 55
        assertEquals(55, SkillCheckLayout.survivalBottomClearance(true, 20.0F, 20.0F, 0.0F, 15, false, 0));

        // 2-row hearts (26 HP, e.g. Shimofuri+) + armor -> leftTop=59, clearance=65, plateY(240)=117 (bottom 175 <= 181-6)
        int c2RowArmor = SkillCheckLayout.survivalBottomClearance(true, 26.0F, 26.0F, 0.0F, 15, false, 0);
        assertEquals(65, c2RowArmor);
        int y2RowArmor = SkillCheckLayout.plateY(240, c2RowArmor);
        assertEquals(117, y2RowArmor);
        assertTrue(y2RowArmor + SkillCheckLayout.HUD_TOTAL_H <= 240 - 59 - 6);

        // 2-row hearts without armor -> leftTop=49, clearance=55
        assertEquals(55, SkillCheckLayout.survivalBottomClearance(true, 26.0F, 26.0F, 0.0F, 0, false, 0));

        // 3-row hearts (44 HP) + armor -> rowHeight=9, leftTop=39+18+10=67, clearance=73, plateY(240)=109
        int c3RowArmor = SkillCheckLayout.survivalBottomClearance(true, 44.0F, 44.0F, 0.0F, 20, false, 0);
        assertEquals(73, c3RowArmor);
        assertEquals(109, SkillCheckLayout.plateY(240, c3RowArmor));

        // 1-row base + 4 absorption hearts (8.0) -> 2 rows + armor -> clearance=65
        assertEquals(65, SkillCheckLayout.survivalBottomClearance(true, 20.0F, 20.0F, 8.0F, 10, false, 0));

        // Underwater air bubbles without armor -> rightTop=49, clearance=55
        assertEquals(55, SkillCheckLayout.survivalBottomClearance(true, 20.0F, 20.0F, 0.0F, 0, true, 0));

        // Mounted horse with 2 rows of mount hearts (15 hearts) + air -> rightTop=39+10+10=59, clearance=65
        assertEquals(65, SkillCheckLayout.survivalBottomClearance(true, 20.0F, 20.0F, 0.0F, 0, true, 15));
    }
}
