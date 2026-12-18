package com.kuronami.ricetomeetyou.skillcheck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

class SkillCheckJudgeTest {

    private static final SkillCheckSpec SPEC = SkillCheckSpec.DEFAULT;

    @Test
    void angleAtTimeFromTwelveOClockClockwise() {
        assertEquals(0.0, SkillCheckJudge.angleAt(0, SPEC), 1e-9);
        assertEquals(90.0, SkillCheckJudge.angleAt(275, SPEC), 1e-9);
        assertEquals(180.0, SkillCheckJudge.angleAt(550, SPEC), 1e-9);
        assertEquals(270.0, SkillCheckJudge.angleAt(825, SPEC), 1e-9);
        assertEquals(0.0, SkillCheckJudge.angleAt(1100, SPEC), 1e-9);
        assertEquals(90.0, SkillCheckJudge.angleAt(1100 + 275, SPEC), 1e-9);
    }

    @Test
    void angleAtTimeFromTwelveOClockCounterClockwise() {
        SkillCheckSpec ccw = SPEC.withMotion(1200L, false);
        assertEquals(0.0, SkillCheckJudge.angleAt(0, ccw), 1e-9);
        assertEquals(270.0, SkillCheckJudge.angleAt(300, ccw), 1e-9);
        assertEquals(180.0, SkillCheckJudge.angleAt(600, ccw), 1e-9);
        assertEquals(90.0, SkillCheckJudge.angleAt(900, ccw), 1e-9);
        assertEquals(0.0, SkillCheckJudge.angleAt(1200, ccw), 1e-9);
        assertEquals(270.0, SkillCheckJudge.angleAt(1200 * 2 + 300, ccw), 1e-9);
    }

    @Test
    void bandEdgesFollowTheSpecWidthsForBothDirections() {
        double center = 180.0;
        assertEquals(center - SPEC.goodHalfWidthDegrees(),
                SkillCheckJudge.bandStartDegrees(center, SPEC), 1e-9);
        assertEquals(center - SPEC.goodHalfWidthDegrees(),
                SkillCheckJudge.greatStartDegrees(center, SPEC), 1e-9);
        assertEquals(center - SPEC.goodHalfWidthDegrees() + 2.0 * SPEC.greatHalfWidthDegrees(),
                SkillCheckJudge.greatEndDegrees(center, SPEC), 1e-9);
        assertEquals(center + SPEC.goodHalfWidthDegrees(),
                SkillCheckJudge.bandEndDegrees(center, SPEC), 1e-9);

        SkillCheckSpec ccw = SPEC.withMotion(1000L, false);
        assertEquals(center + ccw.goodHalfWidthDegrees() - 2.0 * ccw.greatHalfWidthDegrees(),
                SkillCheckJudge.greatStartDegrees(center, ccw), 1e-9);
        assertEquals(center + ccw.goodHalfWidthDegrees(),
                SkillCheckJudge.greatEndDegrees(center, ccw), 1e-9);
        assertEquals(center - ccw.goodHalfWidthDegrees(),
                SkillCheckJudge.goodStartDegrees(center, ccw), 1e-9);
        assertEquals(SkillCheckJudge.greatStartDegrees(center, ccw),
                SkillCheckJudge.goodEndDegrees(center, ccw), 1e-9);
    }

    /** DbD: 成功帯の時計回り先頭が GREAT、続く残りが GOOD。Great は帯の先頭側だけ。 */
    @Test
    void greatOccupiesTheClockwiseStartOfTheBand() {
        double center = 180.0;
        double start = SkillCheckJudge.bandStartDegrees(center, SPEC);
        double greatEnd = SkillCheckJudge.greatEndDegrees(center, SPEC);
        double end = SkillCheckJudge.bandEndDegrees(center, SPEC);

        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(start + 0.5, SPEC), center, SPEC));
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(greatEnd - 0.5, SPEC), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(greatEnd + 0.5, SPEC), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(end - 0.5, SPEC), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(center, SPEC), center, SPEC));

        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(start - 0.5, SPEC), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(end + 0.5, SPEC), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(90.0, SPEC), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(270.0, SPEC), center, SPEC));
    }

    /** 反時計回りでは針が bandEnd 側から進入するため、Great は bandEnd 側に来る。 */
    @Test
    void greatOccupiesTheCounterClockwiseLeadingEdgeOfTheBand() {
        SkillCheckSpec ccw = SPEC.withMotion(1000L, false);
        double center = 180.0;
        double start = SkillCheckJudge.bandStartDegrees(center, ccw);
        double greatStart = SkillCheckJudge.greatStartDegrees(center, ccw);
        double end = SkillCheckJudge.bandEndDegrees(center, ccw);

        // 反時計回りで先頭（end 側）から入った直後が GREAT
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(end - 0.5, ccw), center, ccw));
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(greatStart + 0.5, ccw), center, ccw));
        // Great を過ぎた後半側（start 側）は GOOD
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(greatStart - 0.5, ccw), center, ccw));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(center, ccw), center, ccw));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(start + 0.5, ccw), center, ccw));

        // 早押し（end より大きい側）・遅押し（start より小さい側）は MISS
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(end + 0.5, ccw), center, ccw));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(start - 0.5, ccw), center, ccw));
    }

    /** 帯が 0°/360° をまたぐ場合も、両方向で先頭 GREAT → 後続 GOOD の順で判定される。 */
    @Test
    void bandWrappingPastZeroDegreesKeepsTheOrderForBothDirections() {
        double center = 10.0;
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(350.0, SPEC), center, SPEC));
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(355.0, SPEC), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(0.0, SPEC), center, SPEC));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(5.0, SPEC), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(340.0, SPEC), center, SPEC));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(45.0, SPEC), center, SPEC));

        SkillCheckSpec ccw = SPEC.withMotion(1200L, false);
        double ccwCenter = 350.0; // bandStart=326.6, bandEnd=373.4(13.4°), great=[2.6°, 13.4°]
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(10.0, ccw), ccwCenter, ccw));
        assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(timeAt(4.0, ccw), ccwCenter, ccw));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(0.0, ccw), ccwCenter, ccw));
        assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(timeAt(330.0, ccw), ccwCenter, ccw));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(20.0, ccw), ccwCenter, ccw));
        assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(timeAt(320.0, ccw), ccwCenter, ccw));
    }

    /** 何周しても OK：2周目・3周目・5周目でも Great / Good / Miss が正確に判定される。 */
    @Test
    void multipleLapsJudgeAccuratelyForBothDirectionsAndVariableSpeeds() {
        SkillCheckSpec[] specs = {
                SPEC.withMotion(800L, true),
                SPEC.withMotion(1100L, true),
                SPEC.withMotion(1450L, false),
                SPEC.withMotion(920L, false)
        };
        double center = 200.0;
        for (SkillCheckSpec spec : specs) {
            double greatAngle = (SkillCheckJudge.greatStartDegrees(center, spec)
                    + SkillCheckJudge.greatEndDegrees(center, spec)) * 0.5;
            double goodAngle = (SkillCheckJudge.goodStartDegrees(center, spec)
                    + SkillCheckJudge.goodEndDegrees(center, spec)) * 0.5;
            double missAngle = 45.0;

            for (int lap : new int[]{1, 2, 3, 5}) {
                long lapOffset = (long) (lap - 1) * spec.periodMillis();
                long greatTime = lapOffset + timeAt(greatAngle, spec);
                long goodTime = lapOffset + timeAt(goodAngle, spec);
                long missTime = lapOffset + timeAt(missAngle, spec);

                assertEquals(lap, SkillCheckJudge.lapNumber(greatTime, spec));
                assertEquals(CheckOutcome.GREAT, SkillCheckJudge.judge(greatTime, center, spec),
                        "lap=" + lap + " spec=" + spec);
                assertEquals(CheckOutcome.GOOD, SkillCheckJudge.judge(goodTime, center, spec),
                        "lap=" + lap + " spec=" + spec);
                assertEquals(CheckOutcome.MISS, SkillCheckJudge.judge(missTime, center, spec),
                        "lap=" + lap + " spec=" + spec);
            }
        }
    }

    @Test
    void bandFitsBetweenFourAndElevenOClockAndMirrorsForCounterClockwise() {
        Random random = new Random(1234L);
        for (int i = 0; i < 1000; i++) {
            double center = SkillCheckJudge.randomBandCenter(random, SPEC);
            assertTrue(center - SPEC.goodHalfWidthDegrees() >= SPEC.bandMinDegrees() - 1e-9);
            assertTrue(center + SPEC.goodHalfWidthDegrees() <= SPEC.bandMaxDegrees() + 1e-9);
        }

        SkillCheckSpec ccw = SPEC.withMotion(1050L, false);
        for (int i = 0; i < 1000; i++) {
            double center = SkillCheckJudge.randomBandCenter(random, ccw);
            double mirrored = 360.0 - center;
            assertTrue(mirrored - ccw.goodHalfWidthDegrees() >= ccw.bandMinDegrees() - 1e-9);
            assertTrue(mirrored + ccw.goodHalfWidthDegrees() <= ccw.bandMaxDegrees() + 1e-9);
        }
    }

    private static long timeAt(double degrees, SkillCheckSpec spec) {
        double wrapped = degrees % 360.0;
        if (wrapped < 0.0) {
            wrapped += 360.0;
        }
        double travel = spec.clockwise() ? wrapped : (wrapped == 0.0 ? 0.0 : 360.0 - wrapped);
        return Math.round(travel / 360.0 * spec.periodMillis());
    }
}
