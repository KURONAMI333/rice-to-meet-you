package com.kuronami.ricetomeetyou.skillcheck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

class SkillCheckSpecTest {

    @Test
    void defaultsUseTheInitialValues() {
        SkillCheckSpec spec = SkillCheckSpec.DEFAULT;
        assertEquals(1100L, spec.periodMillis());
        assertEquals(5.4, spec.greatHalfWidthDegrees(), 1e-9);
        assertEquals(23.4, spec.goodHalfWidthDegrees(), 1e-9);
        assertEquals(120.0, spec.bandMinDegrees(), 1e-9);
        assertEquals(330.0, spec.bandMaxDegrees(), 1e-9);
        assertTrue(spec.clockwise());
    }

    @Test
    void widthsAreThreeAndThirteenPercentOfTheCircle() {
        SkillCheckSpec spec = SkillCheckSpec.DEFAULT;
        assertEquals(360.0 * 0.03 / 2.0, spec.greatHalfWidthDegrees(), 1e-9);
        assertEquals(360.0 * 0.13 / 2.0, spec.goodHalfWidthDegrees(), 1e-9);
    }

    @Test
    void withMotionClampsPeriodAndSetsDirection() {
        SkillCheckSpec fast = SkillCheckSpec.DEFAULT.withMotion(400L, false);
        assertEquals(SkillCheckSpec.MIN_PERIOD_MILLIS, fast.periodMillis());
        assertFalse(fast.clockwise());

        SkillCheckSpec slow = SkillCheckSpec.DEFAULT.withMotion(3000L, true);
        assertEquals(SkillCheckSpec.MAX_PERIOD_MILLIS, slow.periodMillis());
        assertTrue(slow.clockwise());
    }

    @Test
    void forNeedleVariesSpeedAndDirectionWithinBounds() {
        Random random = new Random(42L);
        boolean sawClockwise = false;
        boolean sawCounterClockwise = false;
        long minSeen = Long.MAX_VALUE;
        long maxSeen = Long.MIN_VALUE;
        for (int i = 0; i < 200; i++) {
            SkillCheckSpec spec = SkillCheckSpec.forNeedle(random, i % 4);
            assertTrue(spec.periodMillis() >= SkillCheckSpec.MIN_PERIOD_MILLIS);
            assertTrue(spec.periodMillis() <= SkillCheckSpec.MAX_PERIOD_MILLIS);
            minSeen = Math.min(minSeen, spec.periodMillis());
            maxSeen = Math.max(maxSeen, spec.periodMillis());
            if (spec.clockwise()) {
                sawClockwise = true;
            } else {
                sawCounterClockwise = true;
            }
        }
        assertTrue(sawClockwise && sawCounterClockwise, "must produce both CW and CCW");
        assertTrue(maxSeen - minSeen >= 400L, "must vary speed across the DbD range");
    }
}
