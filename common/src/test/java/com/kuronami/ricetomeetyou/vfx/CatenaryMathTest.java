package com.kuronami.ricetomeetyou.vfx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CatenaryMathTest {

    private static final float EPS = 1.0E-3F;

    @Test
    void catenaryEndpointsAndHorizontalSag() {
        CatenaryMath.Vec3f a = new CatenaryMath.Vec3f(0.0F, 1.0F, 0.0F);
        CatenaryMath.Vec3f b = new CatenaryMath.Vec3f(4.0F, 1.0F, 0.0F);
        int segments = 8;
        float restLength = 7.0F;
        CatenaryMath.Vec3f[] points = CatenaryMath.sampleCatenary(a, b, segments, restLength, 1.0F, 0.0F, 1.0F, 0.0F);

        assertEquals(segments + 1, points.length);
        assertVec(a, points[0]);
        assertVec(b, points[segments]);

        float expectedSag = (float) Math.sqrt(3.0F * 4.0F * 3.0F / 8.0F);
        for (int i = 1; i < segments; i++) {
            float t = (float) i / (float) segments;
            float envelope = 4.0F * t * (1.0F - t);
            assertEquals(4.0F * t, points[i].x(), EPS, "horizontal chord at " + i);
            assertEquals(1.0F - expectedSag * envelope, points[i].y(), EPS, "sag at " + i);
            assertEquals(0.0F, points[i].z(), EPS, "no sideways bulge at " + i);
        }
    }

    @Test
    void verticalThrowHasNoSidewaysSag() {
        CatenaryMath.Vec3f[] up = CatenaryMath.sampleCatenary(
                new CatenaryMath.Vec3f(0.0F, 0.0F, 0.0F),
                new CatenaryMath.Vec3f(0.0F, 4.0F, 0.0F), 10, 6.0F, 1.0F, 0.0F, 1.0F, 0.0F);
        CatenaryMath.Vec3f[] down = CatenaryMath.sampleCatenary(
                new CatenaryMath.Vec3f(0.0F, 4.0F, 0.0F),
                new CatenaryMath.Vec3f(0.0F, 0.0F, 0.0F), 10, 6.0F, 1.0F, 0.0F, 1.0F, 0.0F);
        for (CatenaryMath.Vec3f[] points : new CatenaryMath.Vec3f[][]{up, down}) {
            for (CatenaryMath.Vec3f point : points) {
                assertEquals(0.0F, point.x(), EPS, "vertical throw must not bulge in x");
                assertEquals(0.0F, point.z(), EPS, "vertical throw must not bulge in z");
            }
        }
    }

    @Test
    void nearlyVerticalThrowSagShrinksWithHorizontalComponent() {
        float dy = 0.999F;
        float dx = (float) Math.sqrt(1.0F - dy * dy);
        CatenaryMath.Vec3f a = new CatenaryMath.Vec3f(0.0F, 0.0F, 0.0F);
        CatenaryMath.Vec3f b = new CatenaryMath.Vec3f(dx * 4.0F, dy * 4.0F, 0.0F);
        CatenaryMath.Vec3f[] points = CatenaryMath.sampleCatenary(a, b, 8, 7.0F, 1.0F, 0.0F, 1.0F, 0.0F);
        float maxOffset = 0.0F;
        for (int i = 1; i < points.length - 1; i++) {
            float t = (float) i / (float) (points.length - 1);
            float lineX = a.x() + (b.x() - a.x()) * t;
            float lineY = a.y() + (b.y() - a.y()) * t;
            float offset = (float) Math.sqrt(
                    (points[i].x() - lineX) * (points[i].x() - lineX)
                            + (points[i].y() - lineY) * (points[i].y() - lineY));
            maxOffset = Math.max(maxOffset, offset);
        }
        assertTrue(maxOffset < 0.1F, "nearly vertical throw should barely sag, was " + maxOffset);
    }

    private static void assertVec(CatenaryMath.Vec3f expected, CatenaryMath.Vec3f actual) {
        assertEquals(expected.x(), actual.x(), EPS, "x");
        assertEquals(expected.y(), actual.y(), EPS, "y");
        assertEquals(expected.z(), actual.z(), EPS, "z");
    }
}
