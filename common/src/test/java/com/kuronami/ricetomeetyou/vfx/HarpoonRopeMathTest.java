package com.kuronami.ricetomeetyou.vfx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HarpoonRopeMathTest {

    private static final float EPS = 1.0E-3F;

    @Test
    void tailOffsetMatchesModelRotation() {
        for (int yaw = -180; yaw <= 180; yaw += 15) {
            for (int pitch = -80; pitch <= 80; pitch += 20) {
                float yawRad = (float) Math.toRadians(yaw);
                float pitchRad = (float) Math.toRadians(pitch);
                // Model tail sits at (0, +1.5, 0); transform = RY(yaw - 90) * RZ(pitch + 90).
                float y = 1.5F;
                float rz = pitchRad + (float) (Math.PI / 2.0);
                float x1 = -(float) Math.sin(rz) * y;
                float y1 = (float) Math.cos(rz) * y;
                float ry = yawRad - (float) (Math.PI / 2.0);
                float x2 = x1 * (float) Math.cos(ry);
                float z2 = -x1 * (float) Math.sin(ry);

                CatenaryMath.Vec3f offset = HarpoonRopeMath.tailOffset(pitchRad, yawRad);
                assertEquals(x2, offset.x(), 2.0E-3F, "x yaw=" + yaw + " pitch=" + pitch);
                assertEquals(y1, offset.y(), 2.0E-3F, "y yaw=" + yaw + " pitch=" + pitch);
                assertEquals(z2, offset.z(), 2.0E-3F, "z yaw=" + yaw + " pitch=" + pitch);
            }
        }
    }

    @Test
    void tailOffsetCardinalAxes() {
        CatenaryMath.Vec3f level = HarpoonRopeMath.tailOffset(0.0F, 0.0F);
        assertEquals(0.0F, level.x(), EPS);
        assertEquals(0.0F, level.y(), EPS);
        assertEquals(-1.5F, level.z(), EPS);

        CatenaryMath.Vec3f rightYaw = HarpoonRopeMath.tailOffset(0.0F, (float) (Math.PI / 2.0));
        assertEquals(-1.5F, rightYaw.x(), EPS);
        assertEquals(0.0F, rightYaw.z(), EPS);

        CatenaryMath.Vec3f upPitch = HarpoonRopeMath.tailOffset((float) (Math.PI / 2.0), 0.0F);
        assertEquals(0.0F, upPitch.z(), EPS);
        assertEquals(-1.5F, upPitch.y(), EPS);

        assertEquals(1.5F, level.length(), EPS);
    }

    @Test
    void armSignFollowsThrowingHand() {
        assertEquals(1, HarpoonRopeMath.armSign(true, false));
        assertEquals(-1, HarpoonRopeMath.armSign(true, true));
        assertEquals(-1, HarpoonRopeMath.armSign(false, false));
        assertEquals(1, HarpoonRopeMath.armSign(false, true));
    }

    @Test
    void segmentCountClampsAndScales() {
        assertEquals(20, HarpoonRopeMath.segmentCount(0.1F));
        assertEquals(20, HarpoonRopeMath.segmentCount(2.0F));
        assertEquals(24, HarpoonRopeMath.segmentCount(6.8F));
        assertEquals(35, HarpoonRopeMath.segmentCount(10.0F));
        assertEquals(40, HarpoonRopeMath.segmentCount(20.0F));
        assertEquals(40, HarpoonRopeMath.segmentCount(100.0F));
    }

    @Test
    void tensionSlackShrinksAsRopeTightens() {
        assertEquals(0.0F, HarpoonRopeMath.tensionSlack(1.0F, 10.0F), EPS);
        assertEquals(0.22F, HarpoonRopeMath.tensionSlack(0.0F, 10.0F), EPS);
        assertEquals(0.11F, HarpoonRopeMath.tensionSlack(0.5F, 10.0F), EPS);
        assertEquals(0.0F, HarpoonRopeMath.tensionSlack(5.0F, 10.0F), EPS);
        assertEquals(0.08F, HarpoonRopeMath.tensionSlack(-3.0F, 0.0F), EPS);
    }

    @Test
    void nextTensionSmoothsTowardTarget() {
        assertEquals(0.0F, HarpoonRopeMath.nextTension(0.0F, true, 0.0F), EPS);
        assertEquals(0.3F, HarpoonRopeMath.nextTension(0.0F, true, 0.05F), EPS);
        assertEquals(1.0F, HarpoonRopeMath.nextTension(0.0F, true, 10.0F), EPS);
        assertEquals(0.35F, HarpoonRopeMath.nextTension(0.5F, false, 0.05F), EPS);
        assertEquals(0.0F, HarpoonRopeMath.nextTension(0.0F, false, 0.05F), EPS);
        assertEquals(1.0F, HarpoonRopeMath.nextTension(1.0F, true, 0.05F), EPS);
        float value = 0.0F;
        for (int i = 0; i < 60; i++) {
            value = HarpoonRopeMath.nextTension(value, true, 0.05F);
        }
        assertTrue(value > 0.99F, "tension should converge to 1, was " + value);
    }

    @Test
    void tailReferenceVIsZeroAtTail() {
        assertEquals(0.0F, HarpoonRopeMath.tailReferenceV(0.0F), EPS);
        assertEquals(6.0F, HarpoonRopeMath.tailReferenceV(1.0F), EPS);
        assertEquals(9.0F, HarpoonRopeMath.tailReferenceV(1.5F), EPS);
    }

    @Test
    void buildTubeIsOutwardWoundSixSidedTube() {
        int rings = 5;
        float radius = HarpoonRopeMath.ROPE_RADIUS;
        CatenaryMath.ChainFrame[] frames = straightFrames(new CatenaryMath.Vec3f(0.0F, 0.0F, 1.0F), rings, 2.0F);
        HarpoonRopeMath.TubeVertex[] vertices =
                HarpoonRopeMath.buildTube(frames, HarpoonRopeMath.ROPE_SIDES, radius);

        int sides = HarpoonRopeMath.ROPE_SIDES;
        assertEquals((rings - 1) * sides * 4, vertices.length);
        for (HarpoonRopeMath.TubeVertex vertex : vertices) {
            CatenaryMath.Vec3f p = vertex.position();
            float radial = (float) Math.sqrt(p.x() * p.x() + p.y() * p.y());
            assertEquals(radius, radial, 2.0E-4F);
            assertEquals(1.0F, vertex.normal().length(), 2.0E-4F);
            assertTrue(vertex.u() >= 0.0F && vertex.u() <= 1.0F);
            assertTrue(vertex.v() >= 0.0F);
            assertTrue(vertex.along() >= 0.0F && vertex.along() <= 1.0F);
        }
        assertEquals(0.0F, vertices[vertices.length - 1].v(), 2.0E-4F);
        assertTrue(vertices[0].v() > 0.0F);

        for (int q = 0; q < vertices.length; q += 4) {
            CatenaryMath.Vec3f a = vertices[q].position();
            CatenaryMath.Vec3f b = vertices[q + 1].position();
            CatenaryMath.Vec3f c = vertices[q + 2].position();
            CatenaryMath.Vec3f d = vertices[q + 3].position();
            CatenaryMath.Vec3f outward = vertices[q].normal()
                    .add(vertices[q + 1].normal())
                    .add(vertices[q + 2].normal())
                    .add(vertices[q + 3].normal());
            CatenaryMath.Vec3f face1 = b.sub(a).cross(c.sub(a));
            CatenaryMath.Vec3f face2 = c.sub(a).cross(d.sub(a));
            CatenaryMath.Vec3f faceQuad = b.sub(a).cross(d.sub(a));
            assertTrue(face1.dot(outward) > 0.0F, "quad " + (q / 4) + " tri1 must face outward");
            assertTrue(face2.dot(outward) > 0.0F, "quad " + (q / 4) + " tri2 must face outward");
            assertTrue(faceQuad.dot(outward) > 0.0F, "quad " + (q / 4) + " must face outward");
        }
    }

    @Test
    void buildTubeHandlesSteepVerticalFrames() {
        CatenaryMath.Vec3f[] points = new CatenaryMath.Vec3f[9];
        for (int i = 0; i < points.length; i++) {
            float t = (float) i / (float) (points.length - 1);
            points[i] = new CatenaryMath.Vec3f(0.2F * t, t * 6.0F, 0.05F * t);
        }
        CatenaryMath.ChainFrame[] frames = CatenaryMath.buildParallelTransportFrames(points);
        HarpoonRopeMath.TubeVertex[] vertices =
                HarpoonRopeMath.buildTube(frames, HarpoonRopeMath.ROPE_SIDES, HarpoonRopeMath.ROPE_RADIUS);
        assertEquals((points.length - 1) * HarpoonRopeMath.ROPE_SIDES * 4, vertices.length);
        for (HarpoonRopeMath.TubeVertex vertex : vertices) {
            assertTrue(Float.isFinite(vertex.position().x()));
            assertTrue(Float.isFinite(vertex.position().y()));
            assertTrue(Float.isFinite(vertex.position().z()));
            assertEquals(1.0F, vertex.normal().length(), 2.0E-4F);
        }
    }

    @Test
    void catenaryFramesStayFiniteAtNearVerticalTangent() {
        CatenaryMath.Vec3f[] points = new CatenaryMath.Vec3f[5];
        for (int i = 0; i < points.length; i++) {
            points[i] = new CatenaryMath.Vec3f(0.14F * i, i, 0.0F);
        }
        CatenaryMath.ChainFrame[] frames = CatenaryMath.buildParallelTransportFrames(points);
        for (CatenaryMath.ChainFrame frame : frames) {
            assertTrue(Float.isFinite(frame.normal().x()));
            assertTrue(frame.normal().length() > 0.5F);
            assertTrue(frame.binormal().length() > 0.5F);
        }
    }

    @Test
    void firstPersonModelClipGuardHidesNearThrowAndAllowsClearedHarpoon() {
        double camX = 10.0D, camY = 65.62D, camZ = 20.0D;
        double fwdX = 0.0D, fwdY = 0.0D, fwdZ = 1.0D;

        // 陸上投擲直後（origin = eye - 0.1, tail = origin - 1.56 * fwd）
        assertTrue(HarpoonRopeMath.isModelClippedByFirstPersonCamera(
                camX, camY - 0.1D, camZ,
                camX, camY - 0.1D, camZ - 1.56D,
                camX, camY, camZ, fwdX, fwdY, fwdZ));

        // 陸上投擲 1 tick 後（d = 0.65, 尾部がまだカメラ背後）
        assertTrue(HarpoonRopeMath.isModelClippedByFirstPersonCamera(
                camX, camY - 0.1D, camZ + 0.65D,
                camX, camY - 0.1D, camZ + 0.65D - 1.56D,
                camX, camY, camZ, fwdX, fwdY, fwdZ));

        // 十分前方へ抜けた後（d = 2.2, originDot=2.2 >= 0.65 かつ tailDot=0.64 >= 0.25）
        assertFalse(HarpoonRopeMath.isModelClippedByFirstPersonCamera(
                camX, camY - 0.1D, camZ + 2.2D,
                camX, camY - 0.1D, camZ + 2.2D - 1.56D,
                camX, camY, camZ, fwdX, fwdY, fwdZ));
    }

    @Test
    void ropeVisibilitySuppressesWhenSwitchedToAnotherItemOrSlot() {
        // クリエイティブ等で手にもりを持ったまま -> 表示
        assertTrue(HarpoonRopeMath.shouldShowRopeForHand(false, true, false, 0, 0));
        // サバイバル投擲直後で投げたスロット（空）のまま -> 表示
        assertTrue(HarpoonRopeMath.shouldShowRopeForHand(false, false, true, 0, 0));
        // 包丁など別アイテムへ持ち替え -> 非表示
        assertFalse(HarpoonRopeMath.shouldShowRopeForHand(false, false, false, 0, 1));
        assertFalse(HarpoonRopeMath.shouldShowRopeForHand(false, false, false, 0, 0));
        // 別の空きスロットへ切り替え -> 非表示
        assertFalse(HarpoonRopeMath.shouldShowRopeForHand(false, false, true, 0, 2));
        // オフハンド投擲: オフハンドに別アイテム（盾等）を持つと非表示、空またはもりなら表示
        assertTrue(HarpoonRopeMath.shouldShowRopeForHand(true, true, false, 40, 1));
        assertTrue(HarpoonRopeMath.shouldShowRopeForHand(true, false, true, 40, 1));
        assertFalse(HarpoonRopeMath.shouldShowRopeForHand(true, false, false, 40, 1));
    }

    private static CatenaryMath.ChainFrame[] straightFrames(CatenaryMath.Vec3f direction, int rings, float length) {
        CatenaryMath.Vec3f tangent = direction.normalize();
        CatenaryMath.Vec3f normal = new CatenaryMath.Vec3f(1.0F, 0.0F, 0.0F);
        CatenaryMath.Vec3f binormal = tangent.cross(normal).normalize();
        CatenaryMath.ChainFrame[] frames = new CatenaryMath.ChainFrame[rings];
        for (int i = 0; i < rings; i++) {
            float d = length * (float) i / (float) (rings - 1);
            frames[i] = new CatenaryMath.ChainFrame(tangent.scale(d), tangent, normal, binormal);
        }
        return frames;
    }
}
