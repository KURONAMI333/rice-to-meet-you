package com.kuronami.ricetomeetyou.device;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class WaitTimeTest {

    @AfterEach
    void reset() {
        WaitTime.setSpeedMultiplierOverride(null);
    }

    @Test
    void defaultMultiplierKeepsDuration() {
        assertEquals(1.0D, WaitTime.speedMultiplier());
        assertEquals(200L, WaitTime.requiredTicks(200L));
        assertEquals(0.0F, WaitTime.progress(0L, 200L));
        assertEquals(0.5F, WaitTime.progress(100L, 200L));
        assertEquals(1.0F, WaitTime.progress(200L, 200L));
    }

    @Test
    void overrideFastForwardsTheWait() {
        WaitTime.setSpeedMultiplierOverride(20.0D);
        assertEquals(10L, WaitTime.requiredTicks(200L));
        assertEquals(1.0F, WaitTime.progress(10L, 200L));
    }

    @Test
    void invalidMultiplierFallsBackToOne() {
        WaitTime.setSpeedMultiplierOverride(0.0D);
        assertEquals(200L, WaitTime.requiredTicks(200L));
    }
}
