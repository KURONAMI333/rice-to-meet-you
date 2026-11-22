package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.work.HandWorkMotion;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 手作業の間、器具の中に置いた道具が動く様子の純粋な計算。Minecraft と NeoForge の型を持たないので
 * GameTest から直接確かめられる。周期は {@link HandWorkMotion} の各 CYCLES と同じものを使う。
 * レンダラはここが返す姿勢を適用するだけで、動きの形は決めない。
 */
public final class DeviceToolMotion {

    /** 回転の中心と移動量はブロック単位、回転は度。pivot は 1/16 単位で書いた値をここで割っている。 */
    public record Pose(double pivotX, double pivotY, double pivotZ,
                       double translateX, double translateY, double translateZ,
                       float pitchDeg, float rollDeg, float yawDeg) {
    }

    private static final double TWO_PI = Math.PI * 2.0D;

    /** 混ぜる：器具の中心のまわりを半径 3/16 で回り、道具の向きは円の接線に合わせる。 */
    private static final double MIX_PIVOT_X = 8.0D / 16.0D;
    private static final double MIX_PIVOT_Z = 8.0D / 16.0D;
    private static final double MIX_RADIUS = 3.0D / 16.0D;

    /** 搗く：柄の付け根を軸に、半周期かけて -30 度まで起こしてから打ち下ろす。 */
    private static final double POUND_PIVOT_X = 8.0D / 16.0D;
    private static final double POUND_PIVOT_Y = 11.5D / 16.0D;
    private static final double POUND_PIVOT_Z = 20.0D / 16.0D;
    private static final float POUND_PITCH_DEG = 30.0F;

    /**
     * 回す：1 周期につき箸先を 25 度起こしながら 1.5/16 浮かせる。箸は z 方向に寝ているので、
     * z 軸まわり（roll）に回すと箸が自分の長さの軸で回るだけで見えない。手前（z=12）を軸に x 軸まわりで起こす。
     */
    private static final double TURN_PIVOT_X = 8.0D / 16.0D;
    private static final double TURN_PIVOT_Y = 6.75D / 16.0D;
    private static final double TURN_PIVOT_Z = 12.0D / 16.0D;
    private static final double TURN_LIFT = 1.5D / 16.0D;
    private static final float TURN_PITCH_DEG = 25.0F;

    /** 持ち上げる：前半は 1/16 沈め、後半は 3/16 浮かせて -10 度傾ける。 */
    private static final double LIFT_PIVOT_X = 8.0D / 16.0D;
    private static final double LIFT_PIVOT_Y = 7.0D / 16.0D;
    private static final double LIFT_PIVOT_Z = 14.0D / 16.0D;
    private static final double LIFT_SINK = 1.0D / 16.0D;
    private static final double LIFT_RISE = 3.0D / 16.0D;
    private static final float LIFT_PITCH_DEG = 10.0F;

    /** 切る：x 方向へ 2/16 往復し、押す向きだけ 0.5/16 下げる。 */
    private static final double CUT_PIVOT_X = 8.0D / 16.0D;
    private static final double CUT_PIVOT_Y = 17.0D / 16.0D;
    private static final double CUT_PIVOT_Z = 8.0D / 16.0D;
    private static final double CUT_SLIDE = 2.0D / 16.0D;
    private static final double CUT_DOWN = 0.5D / 16.0D;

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
        // 円の接線。x/z の進む向きをそのまま Y 回転の角度にする。
        float yaw = normalizeDegrees(Math.toDegrees(Math.atan2(-Math.sin(angle), Math.cos(angle))));
        return new Pose(MIX_PIVOT_X, 0.0D, MIX_PIVOT_Z, x, 0.0D, z, 0.0F, 0.0F, yaw);
    }

    private static Pose pound(float p) {
        double cycles = HandWorkMotion.POUND_CYCLES * (double) p;
        double fraction = cycles - Math.floor(cycles);
        float pitch = -POUND_PITCH_DEG * (float) Math.sin(Math.PI * fraction);
        return new Pose(POUND_PIVOT_X, POUND_PIVOT_Y, POUND_PIVOT_Z,
                0.0D, 0.0D, 0.0D, pitch, 0.0F, 0.0F);
    }

    private static Pose turn(float p) {
        // 1周期で持ち上げて戻る。沈む側は作らないので 0 から 1 の山だけを往復する。
        double wave = 0.5D - 0.5D * Math.cos(TWO_PI * HandWorkMotion.TURN_CYCLES * p);
        return new Pose(TURN_PIVOT_X, TURN_PIVOT_Y, TURN_PIVOT_Z,
                0.0D, TURN_LIFT * wave, 0.0D, TURN_PITCH_DEG * (float) wave, 0.0F, 0.0F);
    }

    private static Pose lift(float p) {
        // 1周期の前半で沈み、後半で上がって傾く。手の LIFT と同じ周期数を使う。
        double cycles = HandWorkMotion.LIFT_CYCLES * (double) p;
        double fraction = cycles - Math.floor(cycles);
        if (fraction < 0.5D) {
            double wave = Math.sin(TWO_PI * fraction);
            return new Pose(LIFT_PIVOT_X, LIFT_PIVOT_Y, LIFT_PIVOT_Z,
                    0.0D, -LIFT_SINK * wave, 0.0D, 0.0F, 0.0F, 0.0F);
        }
        double wave = Math.sin(TWO_PI * (fraction - 0.5D));
        return new Pose(LIFT_PIVOT_X, LIFT_PIVOT_Y, LIFT_PIVOT_Z,
                0.0D, LIFT_RISE * wave, 0.0D, -LIFT_PITCH_DEG * (float) wave, 0.0F, 0.0F);
    }

    private static Pose cut(float p) {
        double wave = Math.sin(TWO_PI * HandWorkMotion.CUT_CYCLES * p);
        return new Pose(CUT_PIVOT_X, CUT_PIVOT_Y, CUT_PIVOT_Z,
                CUT_SLIDE * wave, -CUT_DOWN * Math.max(0.0D, wave), 0.0D, 0.0F, 0.0F, 0.0F);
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
