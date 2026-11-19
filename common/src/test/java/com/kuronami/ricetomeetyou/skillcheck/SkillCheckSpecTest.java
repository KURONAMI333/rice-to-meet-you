package com.kuronami.ricetomeetyou.skillcheck;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
    }

    @Test
    void widthsAreThreeAndThirteenPercentOfTheCircle() {
        SkillCheckSpec spec = SkillCheckSpec.DEFAULT;
        assertEquals(360.0 * 0.03 / 2.0, spec.greatHalfWidthDegrees(), 1e-9);
        assertEquals(360.0 * 0.13 / 2.0, spec.goodHalfWidthDegrees(), 1e-9);
    }
}
