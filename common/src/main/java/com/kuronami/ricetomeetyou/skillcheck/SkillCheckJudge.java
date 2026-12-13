package com.kuronami.ricetomeetyou.skillcheck;

import java.util.Random;

public final class SkillCheckJudge {

    private SkillCheckJudge() {
    }

    public static double angleAt(long elapsedMillis, SkillCheckSpec spec) {
        long wrapped = Math.floorMod(elapsedMillis, spec.periodMillis());
        return wrapped / (double) spec.periodMillis() * 360.0;
    }

    /** 成功帯の時計回り先頭角（生値。0°をまたぐ帯では負になりうる）。 */
    public static double bandStartDegrees(double bandCenterDegrees, SkillCheckSpec spec) {
        return bandCenterDegrees - spec.goodHalfWidthDegrees();
    }

    /** Great 帯の時計回り終端角（成功帯先頭から Great 全幅 `2 * greatHalfWidth`）。 */
    public static double greatEndDegrees(double bandCenterDegrees, SkillCheckSpec spec) {
        return bandStartDegrees(bandCenterDegrees, spec) + 2.0 * spec.greatHalfWidthDegrees();
    }

    /** 成功帯の時計回り終端角。 */
    public static double bandEndDegrees(double bandCenterDegrees, SkillCheckSpec spec) {
        return bandCenterDegrees + spec.goodHalfWidthDegrees();
    }

    /**
     * DbD と同じく、成功帯の先頭（時計回りで最初に入る側）の
     * `2 * greatHalfWidthDegrees()` が GREAT、続く残りが GOOD、それ以外が MISS。
     */
    public static CheckOutcome judge(long elapsedMillis, double bandCenterDegrees, SkillCheckSpec spec) {
        double angle = angleAt(elapsedMillis, spec);
        double offset = (angle - bandStartDegrees(bandCenterDegrees, spec)) % 360.0;
        if (offset < 0.0) {
            offset += 360.0;
        }
        if (offset <= 2.0 * spec.greatHalfWidthDegrees()) {
            return CheckOutcome.GREAT;
        }
        if (offset <= 2.0 * spec.goodHalfWidthDegrees()) {
            return CheckOutcome.GOOD;
        }
        return CheckOutcome.MISS;
    }

    /**
     * 針が成功帯を完全に抜けたか。帯終了からさらに 18° 進んだ時点で通過とみなす
     * （1周し終えたら自動的に true）。
     */
    public static boolean hasPassedBand(long elapsedMillis, double bandCenterDegrees, SkillCheckSpec spec) {
        if (elapsedMillis >= spec.periodMillis()) {
            return true;
        }
        double sweep = elapsedMillis / (double) spec.periodMillis() * 360.0;
        return sweep >= bandEndDegrees(bandCenterDegrees, spec) + 18.0;
    }

    public static double randomBandCenter(Random random, SkillCheckSpec spec) {
        double low = spec.bandMinDegrees() + spec.goodHalfWidthDegrees();
        double high = spec.bandMaxDegrees() - spec.goodHalfWidthDegrees();
        return low + random.nextDouble() * (high - low);
    }
}
