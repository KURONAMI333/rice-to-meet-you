package com.kuronami.ricetomeetyou.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;

class WorkSubmissionCheckTest {

    private static final long TOTAL = WorkProgress.DEFAULT_TOTAL_MILLIS;
    private static final long START = 1_000_000L;
    private static final List<CheckOutcome> HONEST =
            List.of(CheckOutcome.GREAT, CheckOutcome.GOOD, CheckOutcome.GREAT);

    @Test
    void shortestWaitUsesTheLongerOfPerNeedleFloorAndRecordShare() {
        assertEquals(0L, WorkSubmissionCheck.shortestWaitMillis(0, TOTAL));
        assertEquals(0L, WorkSubmissionCheck.shortestWaitMillis(-1, TOTAL));
        // 3 needles: 400*3 = 1200 > 0.35*TOTAL
        assertEquals(Math.max(1200L, Math.round(TOTAL * 0.35D)) - WorkSubmissionCheck.TOLERANCE_MILLIS,
                WorkSubmissionCheck.shortestWaitMillis(3, TOTAL));
        // 10 needles on 20s: 4000 < 7000 -> record share wins
        assertEquals(7000L - WorkSubmissionCheck.TOLERANCE_MILLIS,
                WorkSubmissionCheck.shortestWaitMillis(10, 20_000L));
        // Tiny records still enforce the per-needle minimum (400 - 250 = 150)
        assertEquals(150L, WorkSubmissionCheck.shortestWaitMillis(1, 100L));
    }

    @Test
    void honestSubmissionAfterTheLastNeedleIsPlausible() {
        assertTrue(WorkSubmissionCheck.plausible(3, TOTAL, START, HONEST, START + TOTAL));
    }

    @Test
    void submissionEarlierThanTheShortestWaitIsRejected() {
        long shortest = WorkSubmissionCheck.shortestWaitMillis(3, TOTAL);
        assertTrue(WorkSubmissionCheck.plausible(3, TOTAL, START, HONEST, START + shortest));
        assertFalse(WorkSubmissionCheck.plausible(3, TOTAL, START, HONEST, START + shortest - 1));
    }

    @Test
    void shortestTimeScalesWithTheRecordsTotalMillis() {
        // 記録の実 totalMillis が大きいほど最短時間も長くなる（既定値決め打ちなら 5 秒の申告が通ってしまう）。
        long total = 20_000L;
        long shortest = WorkSubmissionCheck.shortestWaitMillis(3, total);
        assertFalse(WorkSubmissionCheck.plausible(3, total, START, HONEST, START + TOTAL));
        assertTrue(WorkSubmissionCheck.plausible(3, total, START, HONEST, START + shortest));
        assertFalse(WorkSubmissionCheck.plausible(3, total, START, HONEST, START + shortest - 1));
    }

    @Test
    void rejectsInstantSubmission() {
        assertFalse(WorkSubmissionCheck.plausible(3, TOTAL, START, HONEST, START));
    }

    @Test
    void rejectsWrongNeedleCount() {
        assertFalse(WorkSubmissionCheck.plausible(3, TOTAL, START,
                List.of(CheckOutcome.GREAT), START + TOTAL));
        assertFalse(WorkSubmissionCheck.plausible(3, TOTAL, START,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT),
                START + TOTAL));
    }

    @Test
    void rejectsNullOutcomes() {
        assertFalse(WorkSubmissionCheck.plausible(3, TOTAL, START, null, START + TOTAL));
        assertFalse(WorkSubmissionCheck.plausible(1, TOTAL, START,
                java.util.Collections.singletonList(null), START + TOTAL));
    }

    @Test
    void noNeedlesMeansNoOutcomes() {
        assertTrue(WorkSubmissionCheck.plausible(0, TOTAL, START, List.of(), START));
        assertFalse(WorkSubmissionCheck.plausible(0, TOTAL, START, HONEST, START + TOTAL));
    }
}
