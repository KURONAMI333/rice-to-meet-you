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

    private static final float GRIP_PITCH_DEG = 14.0F;
    private static final float GRIP_LIFT = 0.05F;

    private static final float CUT_SLIDE = 0.13F;
    private static final float CUT_YAW_DEG = 10.0F;

    private static final float TURN_ROLL_DEG = 30.0F;

    private static final float LIFT_HEIGHT = 0.16F;

    private static final float MIX_PITCH_DEG = 16.0F;
    private static final float MIX_LIFT = 0.04F;
    private static final float MIX_SPIN_DEG = 360.0F;

    private static final float SPIN_SPIN_DEG = 720.0F;

    private static final float POUND_HEIGHT = 0.20F;

    private HandWorkMotion() {
    }

    public static Pose pose(HandWorkType type, float progress) {
        float p = clamp01(progress);
        return switch (type) {
            case GRIP -> new Pose(
                    GRIP_PITCH_DEG * wave(GRIP_CYCLES, p),
                    0.0F,
                    0.0F,
                    GRIP_LIFT * pulse(GRIP_CYCLES, p),
                    0.0F,
                    0.0F);
            case CUT -> new Pose(
                    0.0F,
                    CUT_YAW_DEG * wave(CUT_CYCLES, p),
                    0.0F,
                    0.0F,
                    CUT_SLIDE * wave(CUT_CYCLES, p),
                    0.0F);
            case TURN -> new Pose(
                    0.0F,
                    0.0F,
                    TURN_ROLL_DEG * wave(TURN_CYCLES, p),
                    0.0F,
                    0.0F,
                    0.0F);
            case LIFT -> new Pose(
                    0.0F,
                    0.0F,
                    0.0F,
                    LIFT_HEIGHT * pulse(LIFT_CYCLES, p),
                    0.0F,
                    0.0F);
            case MIX -> new Pose(
                    MIX_PITCH_DEG * wave(MIX_CYCLES, p),
                    0.0F,
                    0.0F,
                    MIX_LIFT * pulse(MIX_CYCLES, p),
                    0.0F,
                    MIX_SPIN_DEG * p);
            case SPIN -> new Pose(
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    SPIN_SPIN_DEG * p);
            case POUND -> new Pose(
                    0.0F,
                    0.0F,
                    0.0F,
                    POUND_HEIGHT * pulse(POUND_CYCLES, p),
                    0.0F,
                    0.0F);
        };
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
