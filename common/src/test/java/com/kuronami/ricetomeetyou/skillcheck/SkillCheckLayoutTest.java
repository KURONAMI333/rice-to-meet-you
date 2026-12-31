package com.kuronami.ricetomeetyou.skillcheck;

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
}
