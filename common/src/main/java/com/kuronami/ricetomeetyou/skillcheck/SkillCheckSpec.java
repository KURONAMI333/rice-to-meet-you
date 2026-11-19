package com.kuronami.ricetomeetyou.skillcheck;

public record SkillCheckSpec(long periodMillis, double greatHalfWidthDegrees, double goodHalfWidthDegrees,
                             double bandMinDegrees, double bandMaxDegrees) {

    public static final SkillCheckSpec DEFAULT = new SkillCheckSpec(
            1100L,
            360.0 * 0.03 / 2.0,
            360.0 * 0.13 / 2.0,
            120.0,
            330.0);
}
