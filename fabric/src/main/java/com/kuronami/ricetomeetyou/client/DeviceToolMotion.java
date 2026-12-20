package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.work.HandWorkMotion;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 手作業の間、器具の中に置いた道具が動く様子の純粋な計算。Minecraft やローダー固有の型を持たない。
 * 周期と物理波形は {@link HandWorkMotion} と共有し、レンダラはここが返す姿勢を適用するだけにする。
 */
public final class DeviceToolMotion {

    /** 回転の中心と移動量はブロック単位、回転は度。pivot は 1/16 単位で書いた値をここで割っている。 */
    public record Pose(double pivotX, double pivotY, double pivotZ,
                       double translateX, double translateY, double translateZ,
                       float pitchDeg, float rollDeg, float yawDeg) {
    }

    private static final double TWO_PI = Math.PI * 2.0D;

    /** 混ぜる：器具の中心のまわりを半径 3/16 で回りつつ、茶筅のように小刻みに振る。 */
    private static final double MIX_PIVOT_X = 8.0D / 16.0D;
    private static final double MIX_PIVOT_Y = 8.0D / 16.0D;
    private static final double MIX_PIVOT_Z = 8.0D / 16.0D;
    private static final double MIX_RADIUS = 3.0D / 16.0D;
    private static final double MIX_BOUNCE = 0.4D / 16.0D;
    private static final float MIX_WHISK_PITCH_DEG = 8.0F;

    /** 寿司桶の酢飯は底が浅いので、中心と振り幅を桶に合わせる。 */
    private static final double SUSHI_OKE_PIVOT_Y = 4.25D / 16.0D;
    private static final double SUSHI_OKE_RADIUS = 2.2D / 16.0D;

    /** 搗く：柄の付け根を軸に大きく -38 度まで振り上げてから力強く振り下ろす。 */
    private static final double POUND_PIVOT_X = 8.0D / 16.0D;
    private static final double POUND_PIVOT_Y = 11.5D / 16.0D;
    private static final double POUND_PIVOT_Z = 20.0D / 16.0D;
    private static final float POUND_PITCH_DEG = 38.0F;

    /** 回す：手前（z=12）を軸に掬い上げの弧を描き、手首を軽く返して戻す。 */
    private static final double TURN_PIVOT_X = 8.0D / 16.0D;
    private static final double TURN_PIVOT_Y = 6.75D / 16.0D;
    private static final double TURN_PIVOT_Z = 12.0D / 16.0D;
    private static final double TURN_LIFT = 2.0D / 16.0D;
    private static final double TURN_SCOOP_Z = 0.6D / 16.0D;
    private static final float TURN_PITCH_DEG = 28.0F;
    private static final float TURN_ROLL_DEG = 10.0F;

    /** フライパン・鉄板・型は高さが低いので、面の高さと持ち上がり量を器具ごとに合わせる。 */
    private static final double PAN_PIVOT_Y = 3.25D / 16.0D;
    private static final double PAN_LIFT = 1.4D / 16.0D;
    private static final double TAKOYAKI_PIVOT_Y = 3.0D / 16.0D;
    private static final double TAKOYAKI_LIFT = 1.0D / 16.0D;
    private static final double TAIYAKI_PIVOT_Y = 2.5D / 16.0D;
    private static final double TAIYAKI_LIFT = 1.2D / 16.0D;
    private static final double GRILL_PIVOT_Y = 7.0D / 16.0D;
    private static final double GRILL_LIFT = 1.8D / 16.0D;

    /** 持ち上げる（湯切り）：前半で沈めて掬い、後半で 2 段の振りを入れて水気を切る。 */
    private static final double LIFT_PIVOT_X = 8.0D / 16.0D;
    private static final double LIFT_PIVOT_Y = 7.0D / 16.0D;
    private static final double LIFT_PIVOT_Z = 14.0D / 16.0D;
    /** 鍋と揚げ鍋は縁の高さが違うので、持ち手（z=14）の高さを器具ごとに合わせる。 */
    private static final double POT_PIVOT_Y = 6.75D / 16.0D;
    private static final double FRYER_PIVOT_Y = 7.75D / 16.0D;
    private static final double LIFT_SINK = 1.0D / 16.0D;
    private static final double LIFT_RISE = 3.2D / 16.0D;
    private static final float LIFT_PITCH_DEG = 14.0F;

    /**
     * 切る：刃を奥（-Z）、柄を手前（+Z）に向けたまま柄側（z=13）を軸に刃先を振り上げ、
     * 横置きの魚・柵に対して真下へトントンッと縦に振り下ろす。横スライド（X）や前後ブレ（Z）は行わない。
     */
    private static final double CUT_PIVOT_X = 8.0D / 16.0D;
    private static final double CUT_PIVOT_Y = 17.0D / 16.0D;
    private static final double CUT_PIVOT_Z = 13.0D / 16.0D;
    private static final double CUT_RAISE_Y = 3.5D / 16.0D;
    private static final float CUT_RAISE_PITCH_DEG = 18.0F;

    /** 回す機械（かき氷機のハンドル・石臼の上臼と持ち手）は、軸を中心に Y 回転だけさせる。 */
    private static final double KAKIGORI_PIVOT_X = 8.0D / 16.0D;
    private static final double KAKIGORI_PIVOT_Y = 14.0D / 16.0D;
    private static final double KAKIGORI_PIVOT_Z = 8.0D / 16.0D;
    private static final double STONE_MILL_PIVOT_X = 8.0D / 16.0D;
    private static final double STONE_MILL_PIVOT_Y = 7.5D / 16.0D;
    private static final double STONE_MILL_PIVOT_Z = 8.0D / 16.0D;

    private DeviceToolMotion() {
    }

    /** 器具の中の道具の姿勢。器具に道具のモデルが無い作業（GRIP・SPIN）は動かさない。 */
    public static Pose pose(HandWorkType type, float progress) {
        return pose(null, type, progress);
    }

    /**
     * 器具ごとの可動部に合わせた道具の姿勢。器具を持たない呼び出し（null）は型ごとの既定値になる。
     * 器具ごとに変えるのは回転の中心と持ち上がり量・振り幅だけで、波形と周期は {@link HandWorkMotion} と共有する。
     */
    public static Pose pose(DeviceKind kind, HandWorkType type, float progress) {
        float p = clamp01(progress);
        if (type == null) {
            return rest();
        }
        return switch (type) {
            case MIX -> mix(kind, p);
            case POUND -> pound(kind, p);
            case TURN -> turn(kind, p);
            case LIFT -> lift(kind, p);
            case CUT -> cut(p);
            case GRIP -> rest();
            case SPIN -> spin(kind, p);
        };
    }

    private static Pose mix(DeviceKind kind, float p) {
        double pivotY = kind == DeviceKind.SUSHI_OKE ? SUSHI_OKE_PIVOT_Y : MIX_PIVOT_Y;
        double radius = kind == DeviceKind.SUSHI_OKE ? SUSHI_OKE_RADIUS : MIX_RADIUS;
        double angle = TWO_PI * HandWorkMotion.MIX_CYCLES * p;
        double x = radius * Math.cos(angle);
        double z = radius * Math.sin(angle);
        double whisk = Math.sin(TWO_PI * (HandWorkMotion.MIX_CYCLES * 2) * p);
        double y = MIX_BOUNCE * (0.5D + 0.5D * whisk);
        float pitch = MIX_WHISK_PITCH_DEG * (float) whisk;
        float yaw = normalizeDegrees(Math.toDegrees(Math.atan2(-Math.sin(angle), Math.cos(angle))));
        return new Pose(MIX_PIVOT_X, pivotY, MIX_PIVOT_Z, x, y, z, pitch, 0.0F, yaw);
    }

    private static Pose pound(DeviceKind kind, float p) {
        double fraction = HandWorkMotion.cycleFraction(HandWorkMotion.POUND_CYCLES, p);
        double raise = HandWorkMotion.poundRaise(fraction);
        float pitch = -POUND_PITCH_DEG * (float) raise;
        // 臼の杵は器具が臼ひとつのみ。中心と長さは型の既定値（器具指定でも同じ値）を使う。
        return new Pose(POUND_PIVOT_X, POUND_PIVOT_Y, POUND_PIVOT_Z,
                0.0D, 0.0D, 0.0D, pitch, 0.0F, 0.0F);
    }

    private static Pose turn(DeviceKind kind, float p) {
        double pivotY = TURN_PIVOT_Y;
        double liftAmount = TURN_LIFT;
        if (kind != null) {
            switch (kind) {
                case PAN -> {
                    pivotY = PAN_PIVOT_Y;
                    liftAmount = PAN_LIFT;
                }
                case TAKOYAKI_PLATE -> {
                    pivotY = TAKOYAKI_PIVOT_Y;
                    liftAmount = TAKOYAKI_LIFT;
                }
                case TAIYAKI_MOLD -> {
                    pivotY = TAIYAKI_PIVOT_Y;
                    liftAmount = TAIYAKI_LIFT;
                }
                case GRILL -> {
                    pivotY = GRILL_PIVOT_Y;
                    liftAmount = GRILL_LIFT;
                }
                default -> {
                }
            }
        }
        double fraction = HandWorkMotion.cycleFraction(HandWorkMotion.TURN_CYCLES, p);
        double wave = 0.5D - 0.5D * Math.cos(TWO_PI * fraction);
        double arc = Math.pow(wave, 0.85D);
        double scoop = Math.sin(TWO_PI * fraction);
        return new Pose(TURN_PIVOT_X, pivotY, TURN_PIVOT_Z,
                0.0D, liftAmount * arc, -TURN_SCOOP_Z * scoop,
                TURN_PITCH_DEG * (float) arc, TURN_ROLL_DEG * (float) scoop, 0.0F);
    }

    private static Pose lift(DeviceKind kind, float p) {
        double pivotY = kind == DeviceKind.POT ? POT_PIVOT_Y
                : kind == DeviceKind.FRYER ? FRYER_PIVOT_Y : LIFT_PIVOT_Y;
        double fraction = HandWorkMotion.cycleFraction(HandWorkMotion.LIFT_CYCLES, p);
        double yk = HandWorkMotion.yukiriWave(fraction);
        if (yk < 0.0D) {
            return new Pose(LIFT_PIVOT_X, pivotY, LIFT_PIVOT_Z,
                    0.0D, LIFT_SINK * (yk / 0.35D), 0.0D, 0.0F, 0.0F, 0.0F);
        }
        return new Pose(LIFT_PIVOT_X, pivotY, LIFT_PIVOT_Z,
                0.0D, LIFT_RISE * yk, 0.0D, -LIFT_PITCH_DEG * (float) yk, 0.0F, 0.0F);
    }

    private static Pose cut(float p) {
        double fraction = HandWorkMotion.cycleFraction(HandWorkMotion.CUT_CYCLES, p);
        double raise = HandWorkMotion.chopRaise(fraction);
        return new Pose(CUT_PIVOT_X, CUT_PIVOT_Y, CUT_PIVOT_Z,
                0.0D, CUT_RAISE_Y * raise, 0.0D,
                CUT_RAISE_PITCH_DEG * (float) raise, 0.0F, 0.0F);
    }

    /** かき氷機のハンドルと石臼の上臼は、持ち手の軸まわりに Y 回転だけさせる（上下にも傾きにも動かさない）。 */
    private static Pose spin(DeviceKind kind, float p) {
        if (kind == DeviceKind.KAKIGORI_SHAVER) {
            return new Pose(KAKIGORI_PIVOT_X, KAKIGORI_PIVOT_Y, KAKIGORI_PIVOT_Z,
                    0.0D, 0.0D, 0.0D, 0.0F, 0.0F, (float) (360.0D * HandWorkMotion.SPIN_CYCLES * p));
        }
        if (kind == DeviceKind.STONE_MILL) {
            return new Pose(STONE_MILL_PIVOT_X, STONE_MILL_PIVOT_Y, STONE_MILL_PIVOT_Z,
                    0.0D, 0.0D, 0.0D, 0.0F, 0.0F, (float) (360.0D * HandWorkMotion.SPIN_CYCLES * p));
        }
        return rest();
    }

    private static Pose rest() {
        return new Pose(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F, 0.0F);
    }

    private static float clamp01(float value) {
        if (Float.isNaN(value)) {
            return 0.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    /** -180 度より大きく 180 度以下に収める。 */
    private static float normalizeDegrees(double degrees) {
        double wrapped = degrees % 360.0D;
        if (wrapped <= -180.0D) {
            wrapped += 360.0D;
        } else if (wrapped > 180.0D) {
            wrapped -= 360.0D;
        }
        return (float) wrapped;
    }
}
