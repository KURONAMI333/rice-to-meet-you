package com.kuronami.ricetomeetyou.work;

/**
 * Pure numeric motion for the prep table's cooking presentation (grip forming, knife slice walk,
 * chasen whisking in a chawan). No Minecraft or loader types live here so the JUnit source set can
 * exercise every curve directly. All numbers are in block units unless the name ends with {@code Deg}.
 */
public final class PrepTableWorkMotion {

    /** How the two ingredients are brought together and shaped during a GRIP work. */
    public enum GripMode {
        NIGIRI, ROLL, MOLD, SHAPE
    }

    /** Absolute board placement of a material during the combining phase. */
    public record Offset(float x, float z, float y) {
    }

    /** Forming pose of the finished piece: lift, non-uniform squash and wrist rotation. */
    public record FormedPose(float translateY, float scaleX, float scaleY, float scaleZ,
                             float rollDeg, float pitchDeg) {
        public static FormedPose rest() {
            return new FormedPose(0.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F);
        }
    }

    /** Pose of a 3D work prop (makisu, nerikiri mold) around the board centre pivot. */
    public record PropPose(float translateX, float translateY, float translateZ,
                           float pitchDeg, float rollDeg, float yawDeg,
                           float scaleX, float scaleY, float scaleZ) {
        public static PropPose rest() {
            return new PropPose(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    /** Knife pose during CUT: vertical chop from {@link HandWorkMotion#chopRaise} plus a left-to-right walk. */
    public record KnifePose(float pitchDeg, float lift, float slideX) {
    }

    /** Chasen pose inside the chawan while whisking matcha. */
    public record ChasenPose(float translateX, float translateY, float translateZ,
                             float pitchDeg, float rollDeg, float yawDeg) {
    }

    /** Progress at which the combined ingredients become the formed dish model. */
    public static final float FORM_PROGRESS = 0.40F;
    /** Progress at which the whisked matcha replaces the powder/water with the foamy bowl model. */
    public static final float MATCHA_FORMED_PROGRESS = 0.55F;

    /** Number of grip squeeze/pop beats over the forming phase. */
    public static final int GRIP_CYCLES = HandWorkMotion.GRIP_CYCLES;
    /** Number of knife strokes walking left to right over a CUT work. */
    public static final int CUT_CYCLES = HandWorkMotion.CUT_CYCLES;
    /** Number of rapid chasen shakes over a MIX work. */
    public static final int CHASEN_CYCLES = HandWorkMotion.MIX_CYCLES * 3;

    public static final float CUT_SLIDE_MIN = -0.14F;
    public static final float CUT_SLIDE_MAX = 0.14F;
    public static final float CUT_MAIN_SCALE_MIN = 0.55F;
    public static final float CHASEN_SHAKE = 0.05F;

    private static final float GRIP_FIRST_X = 0.28F;
    private static final float GRIP_SECOND_X = 0.72F;
    private static final float GRIP_CENTER_X = 0.50F;
    private static final float GRIP_CENTER_Z = 0.50F;
    private static final float SECOND_START_LIFT = 0.08F;
    private static final float SECOND_END_LIFT = 0.04F;

    private static final float GRIP_SQUEEZE_Y = 0.18F;
    private static final float GRIP_SQUEEZE_XZ = 0.08F;
    private static final float GRIP_POP_LIFT = 0.055F;
    private static final float GRIP_POP_ROLL_DEG = 14.0F;
    private static final float GRIP_POP_PITCH_DEG = -5.0F;
    private static final float GRIP_SETTLE_START = 0.90F;

    private static final float MOLD_TOP_Y = 0.22F;
    private static final float MOLD_PRESS_Y = 0.02F;
    private static final float MOLD_DESCEND_END = 0.45F;
    private static final float MOLD_RISE_START = 0.62F;
    private static final float MOLD_RISE_END = 0.92F;

    private static final float SLICE_SPACING = 0.19F;
    private static final float SLICE_FIRST_OFFSET = -0.20F;

    private static final float CHASEN_LIFT = 0.012F;
    private static final float CHASEN_PITCH_DEG = 7.0F;
    private static final float CHASEN_ROLL_DEG = 3.0F;

    private static final double TWO_PI = Math.PI * 2.0D;

    private PrepTableWorkMotion() {
    }

    /** True once the two ingredients have merged and the formed model/pose takes over. */
    public static boolean isFormed(float progress) {
        return clamp01(progress) >= FORM_PROGRESS;
    }

    /** True once the whisked matcha is ready to replace the powder and hot water. */
    public static boolean isMatchaFormed(float progress) {
        return clamp01(progress) >= MATCHA_FORMED_PROGRESS;
    }

    /**
     * First ingredient (rice, paste, dough) slides from the left cell (x=0.28) to the board centre.
     * Stays at the centre after {@link #FORM_PROGRESS}.
     */
    public static Offset firstOffset(GripMode mode, float progress) {
        float t = combineFraction(progress);
        return new Offset(lerp(GRIP_FIRST_X, GRIP_CENTER_X, t), GRIP_CENTER_Z, 0.0F);
    }

    /**
     * Second ingredient (topping, filling, bean paste) slides from the right cell (x=0.72) to the
     * centre while arcing gently over the first from y=+0.08 down to y=+0.04.
     */
    public static Offset secondOffset(GripMode mode, float progress) {
        float t = combineFraction(progress);
        float x = lerp(GRIP_SECOND_X, GRIP_CENTER_X, t);
        float baseLift = lerp(SECOND_START_LIFT, SECOND_END_LIFT, t);
        float arc = t < 1.0F ? (float) Math.sin(Math.PI * t) : 0.0F;
        return new Offset(x, GRIP_CENTER_Z, baseLift + 0.03F * arc);
    }

    /** Forming pose for the second half of GRIP. */
    public static FormedPose formedPose(GripMode mode, float progress) {
        GripMode resolved = mode == null ? GripMode.SHAPE : mode;
        return switch (resolved) {
            case ROLL -> rollFormedPose(progress);
            case MOLD -> moldFormedPose(progress);
            case NIGIRI, SHAPE -> squeezeFormedPose(progress);
        };
    }

    /**
     * Path of the makisu across the whole GRIP work: flat until combining ends, then lifts cleanly
     * above the board while tilting (lift always exceeds half-width * sin(angle) so edges never clip
     * into the table surface).
     */
    public static PropPose makisuPose(float progress) {
        float p = clamp01(progress);
        if (p <= FORM_PROGRESS) {
            return PropPose.rest();
        }
        float t = (p - FORM_PROGRESS) / (1.0F - FORM_PROGRESS);
        float arc = (float) Math.sin(Math.PI * t);
        float curl = arc * arc;
        float pitch = -14.0F * arc;
        float roll = -32.0F * curl;
        float clearance = 0.25F * (float) (Math.sin(Math.toRadians(Math.abs(roll)))
                + Math.sin(Math.toRadians(Math.abs(pitch))));
        float lift = clearance + 0.02F * arc;
        return new PropPose(0.0F, lift, 0.0F, pitch, roll, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * Path of the hinoki mold across the whole GRIP work: descends from y=+0.22 to y=+0.02, presses
     * briefly, then rises cleanly back up.
     */
    public static PropPose moldPose(float progress) {
        float p = clamp01(progress);
        float y;
        if (p < MOLD_DESCEND_END) {
            float u = smooth01(p / MOLD_DESCEND_END);
            y = lerp(MOLD_TOP_Y, MOLD_PRESS_Y, u);
        } else if (p < MOLD_RISE_START) {
            float u = (p - MOLD_DESCEND_END) / (MOLD_RISE_START - MOLD_DESCEND_END);
            y = MOLD_PRESS_Y - 0.01F * (float) Math.sin(Math.PI * u);
        } else if (p < MOLD_RISE_END) {
            float u = smooth01((p - MOLD_RISE_START) / (MOLD_RISE_END - MOLD_RISE_START));
            y = lerp(MOLD_PRESS_Y, MOLD_TOP_Y, u);
        } else {
            y = MOLD_TOP_Y;
        }
        return new PropPose(0.0F, y, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * Knife pose during CUT: the existing sharp vertical chop plus a horizontal walk from the left
     * edge to the right edge (-0.14 to +0.14) so the six strokes cut across the fish.
     */
    public static KnifePose cutKnifePose(float progress) {
        float p = clamp01(progress);
        double fraction = HandWorkMotion.cycleFraction(CUT_CYCLES, p);
        float raise = (float) HandWorkMotion.chopRaise(fraction);
        float slideX = lerp(CUT_SLIDE_MIN, CUT_SLIDE_MAX, smooth01(p));
        float pitchDeg = -22.0F * raise;
        float lift = 0.14F * raise;
        return new KnifePose(pitchDeg, lift, slideX);
    }

    /** Number of finished slices laid out on the left side: 0, 1, 2, then 3. */
    public static int cutSliceCount(float progress) {
        float p = clamp01(progress);
        if (p < 0.25F) {
            return 0;
        }
        if (p < 0.50F) {
            return 1;
        }
        if (p < 0.75F) {
            return 2;
        }
        return 3;
    }

    /** Horizontal length factor of the remaining fish/fillet as slices are removed: 1.0 to 0.55. */
    public static float cutMainScaleX(float progress) {
        return lerp(1.0F, CUT_MAIN_SCALE_MIN, smooth01(clamp01(progress)));
    }

    /** X offset (from the main fish cell) where slice {@code index} (0, 1, 2) rests on the left side. */
    public static float cutSliceOffsetX(int index) {
        int clamped = Math.max(0, Math.min(2, index));
        return SLICE_FIRST_OFFSET - SLICE_SPACING * clamped;
    }

    /** Rapid back-and-forth whisking pose of the chasen inside the chawan. */
    public static ChasenPose chasenPose(float progress) {
        float p = clamp01(progress);
        double angle = TWO_PI * CHASEN_CYCLES * p;
        float sin = (float) Math.sin(angle);
        float shakeZ = CHASEN_SHAKE * sin;
        float pitchDeg = CHASEN_PITCH_DEG * sin;
        float rollDeg = CHASEN_ROLL_DEG * sin;
        float lift = CHASEN_LIFT * (0.5F - 0.5F * (float) Math.cos(angle));
        return new ChasenPose(0.0F, lift, shakeZ, pitchDeg, rollDeg, 0.0F);
    }

    private static float combineFraction(float progress) {
        return smooth01(clamp01(clamp01(progress) / FORM_PROGRESS));
    }

    private static float phase2Fraction(float progress) {
        return clamp01((clamp01(progress) - FORM_PROGRESS) / (1.0F - FORM_PROGRESS));
    }

    private static float settleEnvelope(float progress) {
        float p = clamp01(progress);
        if (p <= GRIP_SETTLE_START) {
            return 1.0F;
        }
        return 1.0F - smooth01(clamp01((p - GRIP_SETTLE_START) / (1.0F - GRIP_SETTLE_START)));
    }

    private static FormedPose squeezeFormedPose(float progress) {
        float p = clamp01(progress);
        float t = phase2Fraction(p);
        if (t <= 0.0F) {
            return FormedPose.rest();
        }
        float f = (float) HandWorkMotion.cycleFraction(GRIP_CYCLES, t);
        int cycle = Math.min(GRIP_CYCLES - 1, (int) Math.floor(GRIP_CYCLES * t));
        float squeeze;
        if (f < 0.42F) {
            squeeze = smooth01(f / 0.42F);
        } else if (f < 0.68F) {
            squeeze = 1.0F - smooth01((f - 0.42F) / 0.26F);
        } else {
            squeeze = 0.0F;
        }
        float pop = 0.0F;
        if (f >= 0.42F && f < 0.68F) {
            pop = (float) Math.sin(Math.PI * (f - 0.42F) / 0.26F);
        }
        float sign = (cycle % 2 == 0) ? 1.0F : -1.0F;
        float scaleY = 1.0F - GRIP_SQUEEZE_Y * squeeze + 0.045F * pop;
        float scaleXZ = 1.0F + GRIP_SQUEEZE_XZ * squeeze - 0.02F * pop;
        float translateY = -0.012F * squeeze + GRIP_POP_LIFT * pop;
        float rollDeg = sign * GRIP_POP_ROLL_DEG * pop;
        float pitchDeg = GRIP_POP_PITCH_DEG * pop;
        float settle = settleEnvelope(p);
        return new FormedPose(
                translateY * settle,
                lerp(1.0F, scaleXZ, settle),
                lerp(1.0F, scaleY, settle),
                lerp(1.0F, scaleXZ, settle),
                rollDeg * settle,
                pitchDeg * settle);
    }

    private static FormedPose rollFormedPose(float progress) {
        float p = clamp01(progress);
        float t = phase2Fraction(p);
        if (t <= 0.0F) {
            return FormedPose.rest();
        }
        float arc = (float) Math.sin(Math.PI * t);
        float curl = arc * arc;
        float settle = settleEnvelope(p);
        float scaleY = 1.0F - 0.12F * curl;
        float scaleXZ = 1.0F + 0.05F * curl;
        return new FormedPose(
                0.015F * curl * settle,
                lerp(1.0F, scaleXZ, settle),
                lerp(1.0F, scaleY, settle),
                lerp(1.0F, scaleXZ, settle),
                0.0F,
                -4.0F * curl * settle);
    }

    private static FormedPose moldFormedPose(float progress) {
        float p = clamp01(progress);
        if (p <= FORM_PROGRESS) {
            return FormedPose.rest();
        }
        PropPose mold = moldPose(p);
        float press = 1.0F - clamp01((mold.translateY() - MOLD_PRESS_Y) / (MOLD_TOP_Y - MOLD_PRESS_Y));
        float settle = settleEnvelope(p);
        float scaleY = 1.0F - 0.16F * press;
        float scaleXZ = 1.0F + 0.06F * press;
        return new FormedPose(
                0.0F,
                lerp(1.0F, scaleXZ, settle),
                lerp(1.0F, scaleY, settle),
                lerp(1.0F, scaleXZ, settle),
                0.0F,
                0.0F);
    }

    private static float clamp01(float value) {
        if (Float.isNaN(value)) {
            return 0.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static float lerp(float from, float to, float t) {
        return from + (to - from) * clamp01(t);
    }

    private static float smooth01(float t) {
        float c = clamp01(t);
        return c * c * (3.0F - 2.0F * c);
    }
}
