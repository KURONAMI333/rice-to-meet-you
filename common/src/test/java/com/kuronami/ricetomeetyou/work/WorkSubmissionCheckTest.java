package com.kuronami.ricetomeetyou.work;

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
    void honestSubmissionAfterTheLastNeedleIsPlausible() {
        assertTrue(WorkSubmissionCheck.plausible(3, TOTAL, START, HONEST, START + TOTAL));
    }

    @Test
    void greatHitsMakeTheShortestTimeShorter() {
        // 全3針が作業完了前に出るため、GREAT 3回ぶん（2%×3）だけ早く完了しうる。許容幅を超えて早ければ通さない。
        long shortest = TOTAL - Math.round(WorkSubmissionCheck.GREAT_ADVANCE_FRACTION * 3 * TOTAL)
                - WorkSubmissionCheck.TOLERANCE_MILLIS;
        assertTrue(WorkSubmissionCheck.plausible(3, TOTAL, START, HONEST, START + shortest));
        assertFalse(WorkSubmissionCheck.plausible(3, TOTAL, START, HONEST, START + shortest - 1));
    }

    @Test
    void shortestTimeScalesWithTheRecordsTotalMillis() {
        // 記録の実 totalMillis が大きいほど最短時間も長くなる（既定値決め打ちなら 5 秒の申告が通ってしまう）。
        long total = 20_000L;
        long shortest = total - Math.round(WorkSubmissionCheck.GREAT_ADVANCE_FRACTION * 3 * total)
                - WorkSubmissionCheck.TOLERANCE_MILLIS;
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
