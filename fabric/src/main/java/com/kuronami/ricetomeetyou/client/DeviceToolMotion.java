package com.kuronami.ricetomeetyou.client;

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

    /** 持ち上げる（湯切り）：前半で沈めて掬い、後半で 2 段の振りを入れて水気を切る。 */
    private static final double LIFT_PIVOT_X = 8.0D / 16.0D;
    private static final double LIFT_PIVOT_Y = 7.0D / 16.0D;
    private static final double LIFT_PIVOT_Z = 14.0D / 16.0D;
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

    private DeviceToolMotion() {
    }

    /** 器具の中の道具の姿勢。器具に道具のモデルが無い作業（GRIP・SPIN）は動かさない。 */
    public static Pose pose(HandWorkType type, float progress) {
        float p = clamp01(progress);
        if (type == null) {
            return rest();
        }
        return switch (type) {
            case MIX -> mix(p);
            case POUND -> pound(p);
            case TURN -> turn(p);
            case LIFT -> lift(p);
            case CUT -> cut(p);
            case GRIP, SPIN -> rest();
        };
    }

    private static Pose mix(float p) {
        double angle = TWO_PI * HandWorkMotion.MIX_CYCLES * p;
        double x = MIX_RADIUS * Math.cos(angle);
        double z = MIX_RADIUS * Math.sin(angle);
        double whisk = Math.sin(TWO_PI * (HandWorkMotion.MIX_CYCLES * 2) * p);
        double y = MIX_BOUNCE * (0.5D + 0.5D * whisk);
        float pitch = MIX_WHISK_PITCH_DEG * (float) whisk;
        float yaw = normalizeDegrees(Math.toDegrees(Math.atan2(-Math.sin(angle), Math.cos(angle))));
        return new Pose(MIX_PIVOT_X, MIX_PIVOT_Y, MIX_PIVOT_Z, x, y, z, pitch, 0.0F, yaw);
    }

    private static Pose pound(float p) {
        double fraction = HandWorkMotion.cycleFraction(HandWorkMotion.POUND_CYCLES, p);
        double raise = HandWorkMotion.poundRaise(fraction);
        float pitch = -POUND_PITCH_DEG * (float) raise;
        return new Pose(POUND_PIVOT_X, POUND_PIVOT_Y, POUND_PIVOT_Z,
                0.0D, 0.0D, 0.0D, pitch, 0.0F, 0.0F);
    }

    private static Pose turn(float p) {
        double fraction = HandWorkMotion.cycleFraction(HandWorkMotion.TURN_CYCLES, p);
        double wave = 0.5D - 0.5D * Math.cos(TWO_PI * fraction);
        double arc = Math.pow(wave, 0.85D);
        double scoop = Math.sin(TWO_PI * fraction);
        return new Pose(TURN_PIVOT_X, TURN_PIVOT_Y, TURN_PIVOT_Z,
                0.0D, TURN_LIFT * arc, -TURN_SCOOP_Z * scoop,
                TURN_PITCH_DEG * (float) arc, TURN_ROLL_DEG * (float) scoop, 0.0F);
    }

    private static Pose lift(float p) {
        double fraction = HandWorkMotion.cycleFraction(HandWorkMotion.LIFT_CYCLES, p);
        double yk = HandWorkMotion.yukiriWave(fraction);
        if (yk < 0.0D) {
            return new Pose(LIFT_PIVOT_X, LIFT_PIVOT_Y, LIFT_PIVOT_Z,
                    0.0D, LIFT_SINK * (yk / 0.35D), 0.0D, 0.0F, 0.0F, 0.0F);
        }
        return new Pose(LIFT_PIVOT_X, LIFT_PIVOT_Y, LIFT_PIVOT_Z,
                0.0D, LIFT_RISE * yk, 0.0D, -LIFT_PITCH_DEG * (float) yk, 0.0F, 0.0F);
    }

    private static Pose cut(float p) {
        double fraction = HandWorkMotion.cycleFraction(HandWorkMotion.CUT_CYCLES, p);
        double raise = HandWorkMotion.chopRaise(fraction);
        return new Pose(CUT_PIVOT_X, CUT_PIVOT_Y, CUT_PIVOT_Z,
                0.0D, CUT_RAISE_Y * raise, 0.0D,
                CUT_RAISE_PITCH_DEG * (float) raise, 0.0F, 0.0F);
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
