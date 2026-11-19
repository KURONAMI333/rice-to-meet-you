package com.kuronami.ricetomeetyou.skillcheck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

class SkillCheckJudgeTest {

    private static final SkillCheckSpec SPEC = SkillCheckSpec.DEFAULT;

    @Test
    void angleAtTimeFromTwelveOClock() {
        assertEquals(0.0, SkillCheckJudge.angleAt(0, SPEC), 1e-9);
        assertEquals(90.0, SkillCheckJudge.angleAt(275, SPEC), 1e-9);
        assertEquals(180.0, SkillCheckJudge.angleAt(550, SPEC), 1e-9);
        assertEquals(270.0, SkillCheckJudge.angleAt(825, SPEC), 1e-9);
        assertEquals(0.0, SkillCheckJudge.angleAt(1100, SPEC), 1e-9);
        assertEquals(90.0, SkillCheckJudge.angleAt(1100 + 275, SPEC), 1e-9);
    }

    @Test
    void bandBoundaries() {
        double center = 180.0;
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(550, center, SPEC));
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(center + SPEC.greatHalfWidthDegrees() - 0.01), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(center + SPEC.greatHalfWidthDegrees() + 0.01), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(center + SPEC.goodHalfWidthDegrees() - 0.01), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(center + SPEC.goodHalfWidthDegrees() + 0.01), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(center - SPEC.greatHalfWidthDegrees() - 0.01), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(center - SPEC.goodHalfWidthDegrees() - 0.01), center, SPEC));
    }

    @Test
    void bandFitsBetweenFourAndElevenOClock() {
        Random random = new Random(1234L);
        for (int i = 0; i < 1000; i++) {
            double center = SkillCheckJudge.randomBandCenter(random, SPEC);
            assertTrue(center - SPEC.goodHalfWidthDegrees() >= SPEC.bandMinDegrees() - 1e-9);
            assertTrue(center + SPEC.goodHalfWidthDegrees() <= SPEC.bandMaxDegrees() + 1e-9);
        }
    }

    private static long timeAt(double degrees) {
        return Math.round(degrees / 360.0 * SPEC.periodMillis());
    }
}
