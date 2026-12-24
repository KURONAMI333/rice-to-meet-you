package com.kuronami.ricetomeetyou.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.device.DeviceKind;

class DeviceIngredientMotionTest {

    private static final float EPS = 1e-4F;

    @Test
    void nullKindIsIdentity() {
        DeviceIngredientMotion.Pose pose = DeviceIngredientMotion.pose(null, 0.6F);
        assertEquals(0.0D, pose.translateX(), 1e-9D);
        assertEquals(0.0D, pose.translateY(), 1e-9D);
        assertEquals(0.0D, pose.translateZ(), 1e-9D);
        assertEquals(0.0F, pose.pitchDeg(), EPS);
        assertEquals(0.0F, pose.rollDeg(), EPS);
        assertEquals(0.0F, pose.yawDeg(), EPS);
        assertEquals(1.0F, pose.scaleX(), EPS);
        assertEquals(1.0F, pose.scaleY(), EPS);
        assertEquals(1.0F, pose.scaleZ(), EPS);
        assertFalse(pose.useResultModel());
    }

    @Test
    void turnKindsLiftAndRotateAndSwitchToResultModel() {
        assertFlip(DeviceKind.PAN, 0.50F, 0.15D);
        assertFlip(DeviceKind.GRILL, 0.50F, 0.07D);
        assertTakoyakiSpin(DeviceKind.TAKOYAKI_PLATE);
        assertFlip(DeviceKind.TAIYAKI_MOLD, 0.50F, 0.09D);
        for (DeviceKind kind : new DeviceKind[]{
                DeviceKind.PAN, DeviceKind.GRILL, DeviceKind.TAKOYAKI_PLATE, DeviceKind.TAIYAKI_MOLD}) {
            assertFalse(DeviceIngredientMotion.pose(kind, 0.10F).useResultModel(),
                    kind + " must keep the raw ingredient early in the work");
            assertTrue(DeviceIngredientMotion.pose(kind, 0.55F).useResultModel(),
                    kind + " must switch to the finished model from 0.55");
        }
    }

    private static void assertFlip(DeviceKind kind, float resultAt, double minLift) {
        double maxLift = 0.0D;
        boolean sawFlip = false;
        for (int i = 0; i <= 200; i++) {
            float p = i / 200.0F;
            DeviceIngredientMotion.Pose pose = DeviceIngredientMotion.pose(kind, p);
            maxLift = Math.max(maxLift, pose.translateY());
            float angle = turnAngle(kind, p);
            if (Math.abs(angle) >= 90.0F) {
                sawFlip = true;
            }
            float other = kind == DeviceKind.PAN ? pose.rollDeg() : pose.pitchDeg();
            assertEquals(0.0F, other, 1e-4F, kind + " must turn on a single axis at p=" + p);
            if (p <= 1.0F / 3.0F + 1e-4F || p >= 2.0F / 3.0F - 1e-4F) {
                assertEquals(0.0F, angle, 1e-4F,
                        kind + " must not flip outside the centre turn cycle at p=" + p);
            }
        }
        assertTrue(maxLift >= minLift, kind + " must lift off the surface (max lift " + maxLift + ")");
        assertTrue(sawFlip, kind + " must flip while turning");
        float before = turnAngle(kind, 0.5F - 0.001F);
        float after = turnAngle(kind, 0.5F + 0.001F);
        assertTrue(Math.abs(wrapDeg(after - before)) < 5.0F,
                kind + " flip must stay continuous across the switch (before=" + before + ", after=" + after + ")");
        assertEquals(180.0F, Math.abs(wrapDeg(turnAngle(kind, 0.5F))), 1e-3F,
                kind + " must pass through upside down at the switch");
        assertTrue(DeviceIngredientMotion.pose(kind, resultAt).useResultModel(),
                kind + " must switch to the result model at " + resultAt);
        assertFalse(DeviceIngredientMotion.pose(kind, Math.max(0.0F, resultAt - 0.05F)).useResultModel(),
                kind + " must not switch before " + resultAt);
        DeviceIngredientMotion.Pose end = DeviceIngredientMotion.pose(kind, 1.0F);
        assertEquals(0.0D, end.translateY(), 1e-4D, kind + " must land cleanly at p=1");
        assertEquals(0.0F, end.pitchDeg(), 1e-3F, kind + " must end upright (pitch=0) at p=1");
        assertEquals(0.0F, end.rollDeg(), 1e-3F, kind + " must end upright (roll=0) at p=1");
    }

    private static void assertTakoyakiSpin(DeviceKind kind) {
        double maxLift = 0.0D;
        boolean sawTumble = false;
        for (int i = 0; i <= 200; i++) {
            float p = i / 200.0F;
            DeviceIngredientMotion.Pose pose = DeviceIngredientMotion.pose(kind, p);
            maxLift = Math.max(maxLift, pose.translateY());
            assertEquals(0.0F, pose.rollDeg(), 1e-4F, "TAKOYAKI_PLATE must spin on pitch only at p=" + p);
            assertEquals(wrapDeg(360.0F * p), wrapDeg(pose.pitchDeg()), 1e-2F,
                    "TAKOYAKI_PLATE pitch must follow 360*p at p=" + p);
            if (Math.abs(pose.pitchDeg()) >= 90.0F && Math.abs(pose.pitchDeg()) <= 270.0F) {
                sawTumble = true;
            }
        }
        assertTrue(maxLift >= 0.04D, kind + " must lift off the plate (max lift " + maxLift + ")");
        assertTrue(sawTumble, kind + " must tumble past upside down");
        assertFalse(DeviceIngredientMotion.pose(kind, 0.40F).useResultModel(),
                kind + " must not switch before 0.45");
        assertTrue(DeviceIngredientMotion.pose(kind, 0.45F).useResultModel(),
                kind + " must switch to the result model at 0.45");
        DeviceIngredientMotion.Pose end = DeviceIngredientMotion.pose(kind, 1.0F);
        assertEquals(0.0D, end.translateY(), 1e-4D, kind + " must land cleanly at p=1");
        assertEquals(0.0F, wrapDeg(end.pitchDeg()), 1e-3F, kind + " must end upright at p=1");
    }

    private static float turnAngle(DeviceKind kind, float p) {
        DeviceIngredientMotion.Pose pose = DeviceIngredientMotion.pose(kind, p);
        return kind == DeviceKind.PAN ? pose.pitchDeg() : pose.rollDeg();
    }

    private static float wrapDeg(float deg) {
        float d = deg % 360.0F;
        if (d >= 180.0F) {
            d -= 360.0F;
        }
        if (d < -180.0F) {
            d += 360.0F;
        }
        return d;
    }

    @Test
    void fryerAndPotFollowYukiriWaveBelowAndAboveZero() {
        for (DeviceKind kind : new DeviceKind[]{DeviceKind.FRYER, DeviceKind.POT}) {
            double minY = 0.0D;
            double maxY = 0.0D;
            for (int i = 0; i <= 300; i++) {
                float p = i / 300.0F;
                double y = DeviceIngredientMotion.pose(kind, p).translateY();
                minY = Math.min(minY, y);
                maxY = Math.max(maxY, y);
            }
            assertTrue(minY < -0.03D, kind + " must sink with the dip (min " + minY + ")");
            assertTrue(maxY > 0.10D, kind + " must rise with the drain flick (max " + maxY + ")");
            assertTrue(minY >= -0.0601D, kind + " sink must not go below -0.06");
            assertTrue(maxY <= 0.1801D, kind + " lift must not exceed 0.18");
        }
        assertTrue(DeviceIngredientMotion.pose(DeviceKind.FRYER, 0.75F).useResultModel());
        assertFalse(DeviceIngredientMotion.pose(DeviceKind.FRYER, 0.45F).useResultModel());
        assertTrue(DeviceIngredientMotion.pose(DeviceKind.POT, 0.70F).useResultModel());
        assertFalse(DeviceIngredientMotion.pose(DeviceKind.POT, 0.60F).useResultModel());
    }

    @Test
    void mortarSquashesWhenPestleLands() {
        boolean sawSquash = false;
        float minScaleY = 1.0F;
        float maxScaleX = 1.0F;
        for (int i = 0; i <= 400; i++) {
            float p = i / 400.0F;
            DeviceIngredientMotion.Pose pose = DeviceIngredientMotion.pose(DeviceKind.MORTAR, p);
            minScaleY = Math.min(minScaleY, pose.scaleY());
            maxScaleX = Math.max(maxScaleX, pose.scaleX());
            if (pose.scaleY() < 0.85F && pose.scaleX() > 1.05F && pose.scaleZ() > 1.05F) {
                sawSquash = true;
            }
        }
        assertTrue(sawSquash, "MORTAR must squash on the pestle landing frame");
        assertTrue(minScaleY <= 0.72F + 1e-3F, "MORTAR squash must reach 0.72 on landing");
        assertTrue(maxScaleX >= 1.16F - 1e-3F, "MORTAR must spread to 1.16 on landing");
        assertTrue(DeviceIngredientMotion.pose(DeviceKind.MORTAR, 0.60F).useResultModel());
        assertFalse(DeviceIngredientMotion.pose(DeviceKind.MORTAR, 0.50F).useResultModel());
    }

    @Test
    void sushiOkeWobblesAndSwitchesToResultModel() {
        boolean sawWobble = false;
        for (int i = 0; i <= 200; i++) {
            float p = i / 200.0F;
            DeviceIngredientMotion.Pose pose = DeviceIngredientMotion.pose(DeviceKind.SUSHI_OKE, p);
            if (Math.abs(pose.translateX()) > 1e-3D || Math.abs(pose.rollDeg()) > 1e-2F) {
                sawWobble = true;
            }
            assertTrue(Math.abs(pose.translateX()) <= 0.02D, "SUSHI_OKE wobble must stay subtle");
        }
        assertTrue(sawWobble, "SUSHI_OKE must wobble while mixing");
        assertTrue(DeviceIngredientMotion.pose(DeviceKind.SUSHI_OKE, 0.60F).useResultModel());
        assertFalse(DeviceIngredientMotion.pose(DeviceKind.SUSHI_OKE, 0.50F).useResultModel());
    }

    @Test
    void kakigoriIceShrinksMonotonicallyAndPileGrowsMonotonically() {
        assertEquals(1.0F, DeviceIngredientMotion.kakigoriIceScaleY(0.0F), EPS);
        assertEquals(0.15F, DeviceIngredientMotion.kakigoriIceScaleY(1.0F), EPS);
        float previousIce = DeviceIngredientMotion.kakigoriIceScaleY(0.0F);
        for (int i = 1; i <= 100; i++) {
            float p = i / 100.0F;
            float ice = DeviceIngredientMotion.kakigoriIceScaleY(p);
            assertTrue(ice <= previousIce + EPS, "ice scale must not grow at p=" + p);
            previousIce = ice;
        }

        assertEquals(0.0F, DeviceIngredientMotion.kakigoriPileScale(0.0F), EPS);
        assertEquals(0.0F, DeviceIngredientMotion.kakigoriPileScale(0.09F), EPS);
        assertEquals(0.20F, DeviceIngredientMotion.kakigoriPileScale(0.10F), EPS);
        assertEquals(1.00F, DeviceIngredientMotion.kakigoriPileScale(1.0F), EPS);
        float previousPile = DeviceIngredientMotion.kakigoriPileScale(0.0F);
        for (int i = 1; i <= 100; i++) {
            float p = i / 100.0F;
            float pile = DeviceIngredientMotion.kakigoriPileScale(p);
            assertTrue(pile >= previousPile - EPS, "pile scale must not shrink at p=" + p);
            previousPile = pile;
        }

        assertEquals(0.0D, DeviceIngredientMotion.kakigoriIceYOffset(0.0F), 1e-6D);
        assertTrue(DeviceIngredientMotion.kakigoriIceYOffset(1.0F) < 0.0D,
                "shrinking ice must lower its center to stay on the blade");
    }
}
