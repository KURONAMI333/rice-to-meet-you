package com.kuronami.ricetomeetyou.skillcheck;

import java.util.Random;

public final class SkillCheckJudge {

    private SkillCheckJudge() {
    }

    /**
     * 経過時間に対する針の角度（0°=12時）。
     * 時計回りなら 0°→90°→180°→270°、反時計回りなら 0°→270°→180°→90° の順に進み、
     * 何周でも途切れずに回転し続ける。
     */
    public static double angleAt(long elapsedMillis, SkillCheckSpec spec) {
        long wrapped = Math.floorMod(elapsedMillis, spec.periodMillis());
        double progress = wrapped / (double) spec.periodMillis() * 360.0;
        if (spec.clockwise()) {
            return progress;
        }
        return wrapped == 0L ? 0.0 : 360.0 - progress;
    }

    /** 現在の周回数（1周目=1, 2周目=2, ...）。予告期間（elapsed < 0）は 0。 */
    public static int lapNumber(long elapsedMillis, SkillCheckSpec spec) {
        if (elapsedMillis < 0L) {
            return 0;
        }
        return (int) (elapsedMillis / spec.periodMillis()) + 1;
    }

    /** 成功帯の時計回り側始端角（生値。0°をまたぐ帯では負になりうる）。 */
    public static double bandStartDegrees(double bandCenterDegrees, SkillCheckSpec spec) {
        return bandCenterDegrees - spec.goodHalfWidthDegrees();
    }

    /** 成功帯の時計回り側終端角。 */
    public static double bandEndDegrees(double bandCenterDegrees, SkillCheckSpec spec) {
        return bandCenterDegrees + spec.goodHalfWidthDegrees();
    }

    /**
     * Great 帯の時計回り側始端角。
     * Great 帯は常に針の進行方向の先頭側（時計回りなら bandStart 側、反時計回りなら bandEnd 側）に置く。
     */
    public static double greatStartDegrees(double bandCenterDegrees, SkillCheckSpec spec) {
        if (spec.clockwise()) {
            return bandStartDegrees(bandCenterDegrees, spec);
        }
        return bandEndDegrees(bandCenterDegrees, spec) - 2.0 * spec.greatHalfWidthDegrees();
    }

    /** Great 帯の時計回り側終端角。 */
    public static double greatEndDegrees(double bandCenterDegrees, SkillCheckSpec spec) {
        if (spec.clockwise()) {
            return bandStartDegrees(bandCenterDegrees, spec) + 2.0 * spec.greatHalfWidthDegrees();
        }
        return bandEndDegrees(bandCenterDegrees, spec);
    }

    /** Good 帯（Great を除いた成功帯）の時計回り側始端角。 */
    public static double goodStartDegrees(double bandCenterDegrees, SkillCheckSpec spec) {
        if (spec.clockwise()) {
            return greatEndDegrees(bandCenterDegrees, spec);
        }
        return bandStartDegrees(bandCenterDegrees, spec);
    }

    /** Good 帯（Great を除いた成功帯）の時計回り側終端角。 */
    public static double goodEndDegrees(double bandCenterDegrees, SkillCheckSpec spec) {
        if (spec.clockwise()) {
            return bandEndDegrees(bandCenterDegrees, spec);
        }
        return greatStartDegrees(bandCenterDegrees, spec);
    }

    /**
     * DbD と同じく、針の進行方向から最初に入る先頭側 `2 * greatHalfWidthDegrees()` が GREAT、
     * 続く残りが GOOD、それ以外が MISS。何周目でも同じ基準で判定する。
     */
    public static CheckOutcome judge(long elapsedMillis, double bandCenterDegrees, SkillCheckSpec spec) {
        double angle = angleAt(elapsedMillis, spec);
        double rawOffset = spec.clockwise()
                ? angle - bandStartDegrees(bandCenterDegrees, spec)
                : bandEndDegrees(bandCenterDegrees, spec) - angle;
        double offset = positiveMod(rawOffset, 360.0);
        if (offset <= 2.0 * spec.greatHalfWidthDegrees()) {
            return CheckOutcome.GREAT;
        }
        if (offset <= 2.0 * spec.goodHalfWidthDegrees()) {
            return CheckOutcome.GOOD;
        }
        return CheckOutcome.MISS;
    }

    /**
     * サーバーが時計回り基準で配った帯中心角を、反時計回り時は 12時対称に鏡映して
     * 初周の反応余裕（120°以上）を時計回り時と同等に保つ。
     */
    public static double bandCenterForDirection(double clockwiseBandCenter, SkillCheckSpec spec) {
        if (spec.clockwise()) {
            return positiveMod(clockwiseBandCenter, 360.0);
        }
        return positiveMod(360.0 - clockwiseBandCenter, 360.0);
    }

    public static double randomBandCenter(Random random, SkillCheckSpec spec) {
        double low = spec.bandMinDegrees() + spec.goodHalfWidthDegrees();
        double high = spec.bandMaxDegrees() - spec.goodHalfWidthDegrees();
        double cwCenter = low + random.nextDouble() * (high - low);
        return bandCenterForDirection(cwCenter, spec);
    }

    private static double positiveMod(double value, double modulus) {
        double mod = value % modulus;
        return mod < 0.0 ? mod + modulus : mod;
    }
}
