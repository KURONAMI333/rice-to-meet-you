package com.kuronami.ricetomeetyou.work;

/**
 * Pure numeric motion for the seven hand-work types. No Minecraft or NeoForge types live here so the
 * table can be exercised by the JUnit source set. Every number that shapes the visible motion is a
 * constant in this file; renderers only read the resulting {@link Pose}.
 */
public final class HandWorkMotion {

    public record Pose(float pitchDeg, float yawDeg, float rollDeg, float lift, float slide, float spinDeg) {
    }

    private static final double TWO_PI = Math.PI * 2.0D;

    /** 器具の中の道具も同じ周期で動かすので、手の動きの周期は外から読めるようにしてある。 */
    public static final int GRIP_CYCLES = 3;
    public static final int CUT_CYCLES = 6;
    public static final int TURN_CYCLES = 3;
    public static final int LIFT_CYCLES = 3;
    public static final int MIX_CYCLES = 5;
    public static final int POUND_CYCLES = 4;
    public static final int SPIN_CYCLES = 2;

    private static final float GRIP_PITCH_DEG = 16.0F;
    private static final float GRIP_ROLL_DEG = 8.0F;
    private static final float GRIP_LIFT = 0.045F;

    private static final float CUT_PITCH_DEG = 22.0F;
    private static final float CUT_LIFT = 0.14F;

    private static final float TURN_PITCH_DEG = 12.0F;
    private static final float TURN_ROLL_DEG = 34.0F;
    private static final float TURN_LIFT = 0.07F;

    private static final float LIFT_HEIGHT = 0.18F;
    private static final float LIFT_PITCH_DEG = 14.0F;

    private static final float MIX_PITCH_DEG = 18.0F;
    private static final float MIX_LIFT = 0.035F;
    private static final float MIX_SPIN_DEG = 360.0F;

    private static final float SPIN_SPIN_DEG = 720.0F;
    private static final float SPIN_SLIDE = 0.03F;
    private static final float SPIN_PITCH_DEG = 6.0F;

    private static final float POUND_HEIGHT = 0.24F;
    private static final float POUND_PITCH_DEG = 26.0F;

    private HandWorkMotion() {
    }

    public static Pose pose(HandWorkType type, float progress) {
        float p = clamp01(progress);
        return switch (type) {
            case GRIP -> {
                double f = cycleFraction(GRIP_CYCLES, p);
                float press = (float) (Math.sin(Math.PI * f) * Math.sin(Math.PI * f));
                yield new Pose(
                        GRIP_PITCH_DEG * wave(GRIP_CYCLES, p),
                        0.0F,
                        GRIP_ROLL_DEG * (float) Math.sin(Math.PI * GRIP_CYCLES * p),
                        GRIP_LIFT * press,
                        0.0F,
                        0.0F);
            }
            case CUT -> {
                // 縦に振り上げてトントンッと切り下ろす（横ブレ yaw・前後 slide は完全に 0）
                float raise = (float) chopRaise(cycleFraction(CUT_CYCLES, p));
                yield new Pose(
                        -CUT_PITCH_DEG * raise,
                        0.0F,
                        0.0F,
                        CUT_LIFT * raise,
                        0.0F,
                        0.0F);
            }
            case TURN -> {
                // 返しの弧：掬い上げて手首を返し、戻す
                double f = cycleFraction(TURN_CYCLES, p);
                float arc = (float) Math.sin(Math.PI * f);
                yield new Pose(
                        TURN_PITCH_DEG * arc,
                        0.0F,
                        TURN_ROLL_DEG * wave(TURN_CYCLES, p),
                        TURN_LIFT * arc,
                        0.0F,
                        0.0F);
            }
            case LIFT -> {
                // 湯切り2段振り上げ：沈めて掬い、2段階の振りで水気を切る
                double yk = yukiriWave(cycleFraction(LIFT_CYCLES, p));
                float lift = LIFT_HEIGHT * (float) yk;
                float flickPitch = yk > 0.0D ? -LIFT_PITCH_DEG * (float) yk : 0.0F;
                yield new Pose(
                        flickPitch,
                        0.0F,
                        0.0F,
                        lift,
                        0.0F,
                        0.0F);
            }
            case MIX -> {
                // 小刻みな茶筅振り＋円を描く撹拌
                yield new Pose(
                        MIX_PITCH_DEG * wave(MIX_CYCLES * 2, p),
                        0.0F,
                        0.0F,
                        MIX_LIFT * pulse(MIX_CYCLES * 2, p),
                        0.0F,
                        MIX_SPIN_DEG * p);
            }
            case SPIN -> new Pose(
                    SPIN_PITCH_DEG * (float) Math.cos(TWO_PI * SPIN_CYCLES * p),
                    0.0F,
                    0.0F,
                    0.0F,
                    SPIN_SLIDE * (float) Math.sin(TWO_PI * SPIN_CYCLES * p),
                    SPIN_SPIN_DEG * p);
            case POUND -> {
                // 杵の重い振り上げ→力強い振り下ろし→わずかな餅の弾み
                float raise = (float) poundRaise(cycleFraction(POUND_CYCLES, p));
                yield new Pose(
                        -POUND_PITCH_DEG * raise,
                        0.0F,
                        0.0F,
                        POUND_HEIGHT * raise,
                        0.0F,
                        0.0F);
            }
        };
    }

    /**
     * 包丁の縦切り波形（0 = まな板に着地、1 = 振り上げ頂点）。
     * 0.00〜0.55 振り上げ → 0.55〜0.78 鋭く真下へ切り下ろし → 0.78〜1.00 着地のタメ。
     */
    public static double chopRaise(double fraction) {
        double f = wrapFraction(fraction);
        if (f < 0.55D) {
            double u = f / 0.55D;
            double inv = 1.0D - u;
            return 1.0D - inv * inv * inv;
        }
        if (f < 0.78D) {
            double u = (f - 0.55D) / 0.23D;
            return Math.max(0.0D, 1.0D - Math.pow(u, 2.2D));
        }
        return 0.0D;
    }

    /**
     * 杵の餅つき波形（0 = 臼に着地、1 = 大きく振り上げた頂点）。
     * 0.00〜0.62 重い振り上げ → 0.62〜0.82 力強い振り下ろし → 0.82〜1.00 小さな弾み。
     */
    public static double poundRaise(double fraction) {
        double f = wrapFraction(fraction);
        if (f < 0.62D) {
            double u = f / 0.62D;
            return Math.sin(u * Math.PI * 0.5D);
        }
        if (f < 0.82D) {
            double u = (f - 0.62D) / 0.20D;
            return Math.max(0.0D, 1.0D - Math.pow(u, 2.4D));
        }
        double u = (f - 0.82D) / 0.18D;
        return 0.08D * Math.sin(u * Math.PI);
    }

    /**
     * 湯切り2段振り上げ波形（負 = 沈めて掬う、正 = 2段の振りで湯切りする）。
     * 0.00〜0.32 沈み込み → 0.32〜1.00 2段振り上げ。
     */
    public static double yukiriWave(double fraction) {
        double f = wrapFraction(fraction);
        if (f < 0.32D) {
            double u = f / 0.32D;
            return -0.35D * Math.sin(u * Math.PI);
        }
        double u = (f - 0.32D) / 0.68D;
        double env = Math.sin(u * Math.PI);
        double shake = Math.sin(u * 2.0D * Math.PI);
        return env * (0.58D + 0.42D * shake * shake);
    }

    public static double cycleFraction(int cycles, float progress) {
        double scaled = cycles * (double) clamp01(progress);
        return scaled - Math.floor(scaled);
    }

    private static double wrapFraction(double fraction) {
        double f = fraction - Math.floor(fraction);
        return f < 0.0D ? f + 1.0D : f;
    }

    private static float clamp01(float value) {
        if (Float.isNaN(value)) {
            return 0.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static float wave(int cycles, float progress) {
        return (float) Math.sin(TWO_PI * cycles * progress);
    }

    private static float pulse(int cycles, float progress) {
        return 0.5F + 0.5F * wave(cycles, progress);
    }
}
