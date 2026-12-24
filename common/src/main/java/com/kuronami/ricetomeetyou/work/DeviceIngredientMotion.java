package com.kuronami.ricetomeetyou.work;

import com.kuronami.ricetomeetyou.device.DeviceKind;

/**
 * 手作業中の器具の食材が動く様子の純粋な計算。Minecraft やローダー固有の型を持たない。
 * 返し波・湯切り波・杵の着地波は {@link HandWorkMotion} と共有し、レンダラは姿勢を適用するだけにする。
 */
public final class DeviceIngredientMotion {

    /**
     * 食材に掛ける移動・回転・伸縮。translate はブロック単位、回転は度、scale は倍率。
     * useResultModel が true のときは、完成レシピの結果モデルへ切り替えて描く。
     */
    public record Pose(double translateX, double translateY, double translateZ,
                       float pitchDeg, float rollDeg, float yawDeg,
                       float scaleX, float scaleY, float scaleZ, boolean useResultModel) {
    }

    private static final Pose IDENTITY = new Pose(
            0.0D, 0.0D, 0.0D, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, false);

    private static final double TWO_PI = Math.PI * 2.0D;

    /** 返しの波で宙に浮く量（ブロック）。 */
    public static final double PAN_LIFT = 0.16D;
    public static final double GRILL_LIFT = 0.08D;
    public static final double TAKOYAKI_LIFT = 0.05D;
    public static final double TAIYAKI_LIFT = 0.10D;

    /** 湯切り波（yukiriWave）の沈みの深さと、正側の最大値。 */
    private static final double YUKIRI_SINK = -0.35D;
    private static final double YUKIRI_PEAK = 0.7804393221517233D;
    /** 鍋・揚げ鍋で食材が沈む量と引き上がる量（ブロック）。 */
    public static final double LIFT_SINK_Y = -0.06D;
    public static final double LIFT_RISE_Y = 0.18D;

    /** 餅つきの着地帯と、着地した瞬間の餅の潰れ幅。 */
    private static final double POUND_LANDING_THRESHOLD = 0.08D;
    private static final float MORTAR_SQUASH_Y = 0.72F;
    private static final float MORTAR_SPREAD = 1.16F;

    /** 寿司桶のしゃもじ混ぜに合わせた、控えめな揺らぎ。 */
    private static final double SUSHI_WOBBLE_X = 0.012D;
    private static final double SUSHI_WOBBLE_Z = 0.008D;
    private static final float SUSHI_WOBBLE_ROLL_DEG = 2.5F;

    /** 完成モデルへ切り替える進み（0〜1）。 */
    public static final float PAN_RESULT_AT = 0.50F;
    public static final float GRILL_RESULT_AT = 0.50F;
    public static final float TAKOYAKI_RESULT_AT = 0.45F;
    public static final float TAIYAKI_RESULT_AT = 0.50F;
    public static final float FRYER_RESULT_AT = 0.50F;
    public static final float POT_RESULT_AT = 0.65F;
    public static final float MORTAR_RESULT_AT = 0.55F;
    public static final float SUSHI_OKE_RESULT_AT = 0.55F;

    /** かき氷機の氷の見た目の高さ（ブロック、FIXED 0.4 スケール実寸）と、削り終わりの薄さ。 */
    public static final double KAKIGORI_ICE_HEIGHT = 0.4D;
    public static final float KAKIGORI_ICE_MIN_SCALE = 0.15F;
    /** 削り氷が積もり始める進みと、積もり始め・満杯の大きさ。 */
    public static final float KAKIGORI_PILE_START = 0.10F;
    public static final float KAKIGORI_PILE_MIN = 0.20F;
    /** 中央の返しサイクル（p ∈ [1/3, 2/3]）と、その切替点。 */
    private static final float FLIP_START = 1.0F / 3.0F;
    private static final float FLIP_SWITCH = 0.50F;
    private static final float FLIP_END = 2.0F / 3.0F;

    public static final float KAKIGORI_PILE_MAX = 1.00F;

    private DeviceIngredientMotion() {
    }

    public static Pose identity() {
        return IDENTITY;
    }

    /**
     * 器具と作業の進みから食材の姿勢を返す。器具が無い・作業外（負・NaN）は identity。
     */
    public static Pose pose(DeviceKind kind, float progress) {
        if (kind == null || Float.isNaN(progress) || progress <= 0.0F) {
            return IDENTITY;
        }
        float p = Math.min(1.0F, progress);
        return switch (kind) {
            case PAN -> {
                double f = HandWorkMotion.cycleFraction(HandWorkMotion.TURN_CYCLES, p);
                double arc = Math.sin(Math.PI * f);
                yield new Pose(
                        0.0D, PAN_LIFT * arc, 0.0D,
                        flipAngle(p), 0.0F, 0.0F,
                        1.0F, 1.0F, 1.0F,
                        p >= PAN_RESULT_AT);
            }
            case GRILL -> {
                double f = HandWorkMotion.cycleFraction(HandWorkMotion.TURN_CYCLES, p);
                double arc = Math.sin(Math.PI * f);
                yield new Pose(
                        0.0D, GRILL_LIFT * arc, 0.0D,
                        0.0F, flipAngle(p), 0.0F,
                        1.0F, 1.0F, 1.0F,
                        p >= GRILL_RESULT_AT);
            }
            case TAKOYAKI_PLATE -> {
                // 1軸（pitch）だけで 360° 転がし、p=1 で正立に戻す。
                double f = HandWorkMotion.cycleFraction(HandWorkMotion.TURN_CYCLES, p);
                double arc = Math.sin(Math.PI * f);
                yield new Pose(
                        0.0D, TAKOYAKI_LIFT * arc, 0.0D,
                        360.0F * p, 0.0F, 0.0F,
                        1.0F, 1.0F, 1.0F,
                        p >= TAKOYAKI_RESULT_AT);
            }
            case TAIYAKI_MOLD -> {
                double f = HandWorkMotion.cycleFraction(HandWorkMotion.TURN_CYCLES, p);
                double arc = Math.sin(Math.PI * f);
                yield new Pose(
                        0.0D, TAIYAKI_LIFT * arc, 0.0D,
                        0.0F, flipAngle(p), 0.0F,
                        1.0F, 1.0F, 1.0F,
                        p >= TAIYAKI_RESULT_AT);
            }
            case FRYER -> {
                double wave = HandWorkMotion.yukiriWave(
                        HandWorkMotion.cycleFraction(HandWorkMotion.LIFT_CYCLES, p));
                yield new Pose(
                        0.0D, liftFollowY(wave), 0.0D,
                        0.0F, 0.0F, 0.0F,
                        1.0F, 1.0F, 1.0F,
                        p >= FRYER_RESULT_AT);
            }
            case POT -> {
                double wave = HandWorkMotion.yukiriWave(
                        HandWorkMotion.cycleFraction(HandWorkMotion.LIFT_CYCLES, p));
                yield new Pose(
                        0.0D, liftFollowY(wave), 0.0D,
                        (float) (-10.0D * wave), 0.0F, 0.0F,
                        1.0F, 1.0F, 1.0F,
                        p >= POT_RESULT_AT);
            }
            case MORTAR -> {
                double f = HandWorkMotion.cycleFraction(HandWorkMotion.POUND_CYCLES, p);
                double raise = HandWorkMotion.poundRaise(f);
                float crush = 0.0F;
                if (raise < POUND_LANDING_THRESHOLD) {
                    crush = 1.0F - (float) (raise / POUND_LANDING_THRESHOLD);
                }
                float scaleY = 1.0F - (1.0F - MORTAR_SQUASH_Y) * crush;
                float scaleXZ = 1.0F + (MORTAR_SPREAD - 1.0F) * crush;
                yield new Pose(
                        0.0D, 0.0D, 0.0D,
                        0.0F, 0.0F, 0.0F,
                        scaleXZ, scaleY, scaleXZ,
                        p >= MORTAR_RESULT_AT);
            }
            case SUSHI_OKE -> {
                double angle = TWO_PI * HandWorkMotion.MIX_CYCLES * p;
                float wobble = (float) Math.sin(angle);
                yield new Pose(
                        SUSHI_WOBBLE_X * wobble,
                        0.0D,
                        SUSHI_WOBBLE_Z * (float) Math.sin(angle * 2.0D),
                        0.0F,
                        SUSHI_WOBBLE_ROLL_DEG * wobble,
                        0.0F,
                        1.0F, 1.0F, 1.0F,
                        p >= SUSHI_OKE_RESULT_AT);
            }
            default -> IDENTITY;
        };
    }

    /**
     * 全 TURN_CYCLES のうち中央の1サイクル（p ∈ [1/3, 2/3]）の滞空中だけ 0°→180°→-180°→0° と1回返す。
     * 切替点（0.50）では 180° ≡ -180° で連続し、前後のサイクルでは 0° のまま、p=1 は必ず正立（0°）。
     */
    private static float flipAngle(float p) {
        if (p <= FLIP_START || p >= FLIP_END) {
            return 0.0F;
        }
        if (p < FLIP_SWITCH) {
            return 180.0F * ((p - FLIP_START) / (FLIP_SWITCH - FLIP_START));
        }
        return -180.0F * ((FLIP_END - p) / (FLIP_END - FLIP_SWITCH));
    }

    /**
     * yukiriWave を沈み -0.06〜引き上げ +0.18 ブロックへ単調に写す。
     * 波形の値に比例するので、てぼ・揚げ網の上下にそのまま追従する。
     */
    private static double liftFollowY(double wave) {
        if (wave >= 0.0D) {
            return LIFT_RISE_Y * Math.min(1.0D, wave / YUKIRI_PEAK);
        }
        return LIFT_SINK_Y * Math.min(1.0D, wave / YUKIRI_SINK);
    }

    /** かき氷機の氷の高さ倍率。1.0 から 0.15 へ単調に薄くなる。 */
    public static float kakigoriIceScaleY(float progress) {
        float p = clampProgress(progress);
        return 1.0F - (1.0F - KAKIGORI_ICE_MIN_SCALE) * p;
    }

    /** 受け皿に積もる削り氷の大きさ。p < 0.10 は 0、そこから 0.20 → 1.00 へ単調に育つ。 */
    public static float kakigoriPileScale(float progress) {
        float p = clampProgress(progress);
        if (p < KAKIGORI_PILE_START) {
            return 0.0F;
        }
        float t = (p - KAKIGORI_PILE_START) / (1.0F - KAKIGORI_PILE_START);
        return KAKIGORI_PILE_MIN + (KAKIGORI_PILE_MAX - KAKIGORI_PILE_MIN) * t;
    }

    /**
     * 氷を高さの中央まわりに縮めるとき、底面（刃の位置）へ接地させたままにする Y オフセット。
     * 縮めた分だけ中心を下げる（0 以下）。
     */
    public static double kakigoriIceYOffset(float progress) {
        float scaleY = kakigoriIceScaleY(progress);
        return -0.5D * KAKIGORI_ICE_HEIGHT * (1.0D - scaleY);
    }

    private static float clampProgress(float progress) {
        if (Float.isNaN(progress) || progress <= 0.0F) {
            return 0.0F;
        }
        return Math.min(1.0F, progress);
    }
}
