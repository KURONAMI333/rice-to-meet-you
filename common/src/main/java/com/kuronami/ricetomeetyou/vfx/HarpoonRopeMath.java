package com.kuronami.ricetomeetyou.vfx;

/**
 * Pure, loader-agnostic math for the thrown harpoon rope: tail attachment offset, arm-side sign,
 * segment count, tension smoothing and the 6-sided tube mesh.
 */
public final class HarpoonRopeMath {

    public static final float TAIL_LENGTH = 1.50F;
    public static final float ROPE_RADIUS = 0.018F;
    public static final int ROPE_SIDES = 6;
    public static final int MIN_SEGMENTS = 20;
    public static final int MAX_SEGMENTS = 40;
    public static final float SEGMENTS_PER_BLOCK = 3.5F;
    public static final float TAIL_V_PER_BLOCK = 6.0F;

    private HarpoonRopeMath() {
    }

    public record TubeVertex(CatenaryMath.Vec3f position, CatenaryMath.Vec3f normal,
            float u, float v, float along) {
    }

    /**
     * Offset from the harpoon origin to the rope attachment point on its tail, for the model rotated
     * by {@code YRot(yaw - 90) * ZRot(pitch + 90)}. The model's tail sits at {@code (0, +TAIL_LENGTH, 0)}.
     */
    public static CatenaryMath.Vec3f tailOffset(float xRotRad, float yRotRad) {
        float cosPitch = (float) Math.cos(xRotRad);
        float sinPitch = (float) Math.sin(xRotRad);
        float cosYaw = (float) Math.cos(yRotRad);
        float sinYaw = (float) Math.sin(yRotRad);
        return new CatenaryMath.Vec3f(
                -sinYaw * cosPitch * TAIL_LENGTH,
                -sinPitch * TAIL_LENGTH,
                -cosYaw * cosPitch * TAIL_LENGTH);
    }

    /** +1 when the throwing arm is on the player's right side, -1 when on the left. */
    public static int armSign(boolean mainArmRight, boolean offhand) {
        boolean right = offhand ? !mainArmRight : mainArmRight;
        return right ? 1 : -1;
    }

    /**
     * 投擲済みもりの手元ロープを描画すべきか。
     * 投げた手にまだもりを持っているか、サバイバル投擲直後の同じ空きスロットのままなら描画し、
     * 別アイテム（包丁等）や別スロットへ持ち替えている間は抑止する。
     */
    public static boolean shouldShowRopeForHand(boolean offhandThrow, boolean holdingHarpoonInThrowHand,
            boolean throwHandEmpty, int throwSlot, int selectedSlot) {
        if (holdingHarpoonInThrowHand) {
            return true;
        }
        if (!throwHandEmpty) {
            return false;
        }
        if (offhandThrow) {
            return true;
        }
        return throwSlot < 0 || selectedSlot == throwSlot;
    }

    public static int segmentCount(float distance) {
        int count = (int) Math.ceil(distance * SEGMENTS_PER_BLOCK);
        return Math.max(MIN_SEGMENTS, Math.min(MAX_SEGMENTS, count));
    }

    public static float tensionSlack(float tension, float distance) {
        float t = clamp01(tension);
        return (1.0F - t) * (0.08F + distance * 0.014F);
    }

    public static float nextTension(float current, boolean taut, float deltaSeconds) {
        float target = taut ? 1.0F : 0.0F;
        float step = clamp01(deltaSeconds * 6.0F);
        return clamp01(current + (target - current) * step);
    }

    public static float tailReferenceV(float lengthFromTail) {
        return lengthFromTail * TAIL_V_PER_BLOCK;
    }

    /**
     * Returns {@code true} when the thrown harpoon's shaft tail or origin is behind or inside the
     * first-person camera's near plane, preventing a giant shaft/collar polygon from occluding the
     * center of the screen right after release or right before return finishes.
     */
    public static boolean isModelClippedByFirstPersonCamera(
            double originX, double originY, double originZ,
            double tailX, double tailY, double tailZ,
            double camX, double camY, double camZ,
            double fwdX, double fwdY, double fwdZ) {
        double tailDot = (tailX - camX) * fwdX
                + (tailY - camY) * fwdY
                + (tailZ - camZ) * fwdZ;
        double originDot = (originX - camX) * fwdX
                + (originY - camY) * fwdY
                + (originZ - camZ) * fwdZ;
        return tailDot < 0.25D || originDot < 0.65D;
    }

    /**
     * Builds an outward-wound quad list ({@code VertexFormat.Mode.QUADS}, 4 vertices per face) for
     * a tube following {@code frames} (hand first, tail last). {@code v} is 0 at the tail ring and
     * grows toward the hand; {@code along} is 0 at the hand.
     */
    public static TubeVertex[] buildTube(CatenaryMath.ChainFrame[] frames, int sides, float radius) {
        if (frames == null || frames.length < 2) {
            throw new IllegalArgumentException("at least two frames are required");
        }
        if (sides < 3) {
            throw new IllegalArgumentException("sides must be >= 3");
        }
        if (radius <= 0.0F) {
            throw new IllegalArgumentException("radius must be > 0");
        }
        int rings = frames.length;
        float[] arc = new float[rings];
        for (int i = 1; i < rings; i++) {
            arc[i] = arc[i - 1] + frames[i].origin().sub(frames[i - 1].origin()).length();
        }
        float totalLength = arc[rings - 1];

        TubeVertex[] out = new TubeVertex[(rings - 1) * sides * 4];
        int cursor = 0;
        for (int i = 0; i < rings - 1; i++) {
            float along0 = totalLength > 1.0E-6F ? arc[i] / totalLength : 0.0F;
            float along1 = totalLength > 1.0E-6F ? arc[i + 1] / totalLength : 1.0F;
            float v0 = tailReferenceV(totalLength - arc[i]);
            float v1 = tailReferenceV(totalLength - arc[i + 1]);
            for (int k = 0; k < sides; k++) {
                float angle0 = (float) (2.0 * Math.PI * k / sides);
                float angle1 = (float) (2.0 * Math.PI * (k + 1) / sides);
                float u0 = (float) k / (float) sides;
                float u1 = (float) (k + 1) / (float) sides;

                TubeVertex a = ringVertex(frames[i], angle0, radius, u0, v0, along0);
                TubeVertex b = ringVertex(frames[i], angle1, radius, u1, v0, along0);
                TubeVertex c = ringVertex(frames[i + 1], angle1, radius, u1, v1, along1);
                TubeVertex d = ringVertex(frames[i + 1], angle0, radius, u0, v1, along1);

                out[cursor++] = a;
                out[cursor++] = b;
                out[cursor++] = c;
                out[cursor++] = d;
            }
        }
        return out;
    }

    private static TubeVertex ringVertex(CatenaryMath.ChainFrame frame, float angle, float radius,
            float u, float v, float along) {
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        CatenaryMath.Vec3f normal = frame.normal().scale(cos).add(frame.binormal().scale(sin)).normalize();
        CatenaryMath.Vec3f position = frame.origin().add(normal.scale(radius));
        return new TubeVertex(position, normal, u, v, along);
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}
