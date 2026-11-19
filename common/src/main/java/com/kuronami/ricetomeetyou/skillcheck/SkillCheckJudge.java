package com.kuronami.ricetomeetyou.skillcheck;

import java.util.Random;

public final class SkillCheckJudge {

    private SkillCheckJudge() {
    }

    public static double angleAt(long elapsedMillis, SkillCheckSpec spec) {
        long wrapped = Math.floorMod(elapsedMillis, spec.periodMillis());
        return wrapped / (double) spec.periodMillis() * 360.0;
    }

    public static CheckOutcome judge(long elapsedMillis, double bandCenterDegrees, SkillCheckSpec spec) {
        double angle = angleAt(elapsedMillis, spec);
        double diff = Math.abs(angle - bandCenterDegrees);
        diff = Math.min(diff, 360.0 - diff);
        if (diff <= spec.greatHalfWidthDegrees()) {
            return CheckOutcome.GREAT;
        }
        if (diff <= spec.goodHalfWidthDegrees()) {
            return CheckOutcome.GOOD;
        }
        return CheckOutcome.MISS;
    }

    public static double randomBandCenter(Random random, SkillCheckSpec spec) {
        double low = spec.bandMinDegrees() + spec.goodHalfWidthDegrees();
        double high = spec.bandMaxDegrees() - spec.goodHalfWidthDegrees();
        return low + random.nextDouble() * (high - low);
    }
}
