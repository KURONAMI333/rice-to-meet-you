package com.kuronami.ricetomeetyou.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HandWorkMotionTest {

    @Test
    void cutHasPureVerticalChopWithoutHorizontalSlideOrYawWobble() {
        boolean sawLift = false;
        boolean sawImpactPause = false;
        for (int i = 0; i <= 120; i++) {
            float p = i / 120.0F;
            HandWorkMotion.Pose pose = HandWorkMotion.pose(HandWorkType.CUT, p);
            assertEquals(0.0F, pose.slide(), 1e-6F, "CUT must not slide horizontally");
            assertEquals(0.0F, pose.yawDeg(), 1e-6F, "CUT must not wobble yaw");
            assertTrue(pose.lift() >= -1e-6F, "CUT lift must not sink below cutting board");
            if (pose.lift() > 0.10F) {
                sawLift = true;
            }
            double f = HandWorkMotion.cycleFraction(HandWorkMotion.CUT_CYCLES, p);
            if (f > 0.80D && f < 0.98D && pose.lift() == 0.0F) {
                sawImpactPause = true;
            }
        }
        assertTrue(sawLift, "CUT must raise cleanly before chopping down");
        assertTrue(sawImpactPause, "CUT must briefly contact the board for crisp rhythm");
    }

    @Test
    void poundWindsUpSlowlyAndStrikesDownSharply() {
        // 振り上げ頂点は 0.62 付近、0.82 で着地（振り下ろし区間 0.20 < 振り上げ区間 0.62）
        double apex = HandWorkMotion.poundRaise(0.62D);
        double midStrike = HandWorkMotion.poundRaise(0.76D);
        double landed = HandWorkMotion.poundRaise(0.82D);
        assertTrue(apex > 0.99D, "POUND apex should reach 1.0");
        assertTrue(midStrike < 0.70D, "POUND strike should accelerate downward");
        assertEquals(0.0D, landed, 1e-6D, "POUND should strike all the way down");
    }

    @Test
    void liftHasDipFollowedByTwoStageYukiriLift() {
        double dip = HandWorkMotion.yukiriWave(0.16D);
        double firstPeak = HandWorkMotion.yukiriWave(0.32D + 0.68D * 0.25D);
        double midValley = HandWorkMotion.yukiriWave(0.32D + 0.68D * 0.50D);
        double secondPeak = HandWorkMotion.yukiriWave(0.32D + 0.68D * 0.75D);
        assertTrue(dip < -0.25D, "LIFT should dip first");
        assertTrue(firstPeak > midValley, "LIFT first yukiri flick should peak above valley");
        assertTrue(secondPeak > midValley, "LIFT second yukiri flick should peak above valley");
        assertTrue(midValley > 0.45D, "LIFT should stay raised between the two drain shakes");
    }
}
