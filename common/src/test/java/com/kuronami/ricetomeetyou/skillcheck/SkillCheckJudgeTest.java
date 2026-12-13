package com.kuronami.ricetomeetyou.skillcheck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    void bandEdgesFollowTheSpecWidths() {
        double center = 180.0;
        assertEquals(center - SPEC.goodHalfWidthDegrees(),
                SkillCheckJudge.bandStartDegrees(center, SPEC), 1e-9);
        assertEquals(center - SPEC.goodHalfWidthDegrees() + 2.0 * SPEC.greatHalfWidthDegrees(),
                SkillCheckJudge.greatEndDegrees(center, SPEC), 1e-9);
        assertEquals(center + SPEC.goodHalfWidthDegrees(),
                SkillCheckJudge.bandEndDegrees(center, SPEC), 1e-9);
    }

    /** DbD: 成功帯の時計回り先頭が GREAT、続く残りが GOOD。Great は帯の先頭側だけ。 */
    @Test
    void greatOccupiesTheClockwiseStartOfTheBand() {
        double center = 180.0;
        double start = SkillCheckJudge.bandStartDegrees(center, SPEC);
        double greatEnd = SkillCheckJudge.greatEndDegrees(center, SPEC);
        double end = SkillCheckJudge.bandEndDegrees(center, SPEC);

        // 先頭側: 帯に入った直後が GREAT
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(start + 0.5), center, SPEC));
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(greatEnd - 0.5), center, SPEC));
        // Great 終端を過ぎたら GOOD（帯の後半側は GOOD のみ、後半に Great は無い）
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(greatEnd + 0.5), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(end - 0.5), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(center), center, SPEC));

        // 早押し（帯の手前）は MISS、遅押し（帯の後ろ）は MISS
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(start - 0.5), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(end + 0.5), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(90.0), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(270.0), center, SPEC));
    }

    /** 帯が 0°/360° をまたぐ場合も、先頭 GREAT → 後続 GOOD の順で判定される。 */
    @Test
    void bandWrappingPastZeroDegreesKeepsTheOrder() {
        double center = 10.0;
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(350.0), center, SPEC));
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(355.0), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(0.0), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(5.0), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(340.0), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(45.0), center, SPEC));
    }

    @Test
    void hasPassedBandAfterTheBandPlusEighteenDegrees() {
        double center = 180.0;
        double passedMark = SkillCheckJudge.bandEndDegrees(center, SPEC) + 18.0;
        assertFalse(SkillCheckJudge.hasPassedBand(timeAt(passedMark - 1.0), center, SPEC));
        assertTrue(SkillCheckJudge.hasPassedBand(timeAt(passedMark + 1.0), center, SPEC));
        assertFalse(SkillCheckJudge.hasPassedBand(0L, center, SPEC));
        assertFalse(SkillCheckJudge.hasPassedBand(timeAt(center), center, SPEC));
        // 1周したら必ず通過扱い
        assertTrue(SkillCheckJudge.hasPassedBand(SPEC.periodMillis(), center, SPEC));
        assertTrue(SkillCheckJudge.hasPassedBand(SPEC.periodMillis() + 1L, center, SPEC));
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
        double wrapped = degrees % 360.0;
        if (wrapped < 0.0) {
            wrapped += 360.0;
        }
        return Math.round(wrapped / 360.0 * SPEC.periodMillis());
    }
}
