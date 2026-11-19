package com.kuronami.ricetomeetyou.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class WorkProgressTest {

    @Test
    void gaugeFollowsElapsedTimeAndClamps() {
        WorkProgress progress = WorkProgress.of(4000L);
        assertEquals(0.0F, progress.gaugeAt(0L));
        assertEquals(0.5F, progress.gaugeAt(2000L));
        assertEquals(1.0F, progress.gaugeAt(4000L));
        assertEquals(1.0F, progress.gaugeAt(9000L));
        assertEquals(0.0F, progress.gaugeAt(-100L));
    }

    @Test
    void needleCountDependsOnWorkTimeNotItemCount() {
        WorkProgress oneItem = WorkProgress.of(5000L);
        WorkProgress eightItems = WorkProgress.of(5000L);
        assertEquals(eightItems.needleCount(), oneItem.needleCount());
        assertEquals(1, WorkProgress.of(1000L).needleCount());
        assertEquals(3, oneItem.needleCount());
    }

    @Test
    void alwaysAtLeastOneNeedle() {
        assertEquals(1, WorkProgress.of(1L).needleCount());
        assertEquals(List.of(1L), WorkProgress.of(1L).needleTimes());
    }

    @Test
    void needleTimesAreWithinWork() {
        assertEquals(List.of(2000L, 4000L, 5000L), WorkProgress.of(5000L).needleTimes());
    }

    @Test
    void missRollsBackButNeverBelowZero() {
        WorkProgress progress = WorkProgress.of(5000L);
        assertEquals(500L, progress.afterMiss(1000L, 500L));
        assertEquals(0L, progress.afterMiss(100L, 500L));
    }
}
