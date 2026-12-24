package com.kuronami.ricetomeetyou.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PrepTableWorkMotionTest {

    @Test
    void gripPhaseOneBringsBothIngredientsToTheCentreAndStacksSecondAboveFirst() {
        for (PrepTableWorkMotion.GripMode mode : PrepTableWorkMotion.GripMode.values()) {
            PrepTableWorkMotion.Offset firstStart = PrepTableWorkMotion.firstOffset(mode, 0.0F);
            PrepTableWorkMotion.Offset secondStart = PrepTableWorkMotion.secondOffset(mode, 0.0F);
            assertEquals(0.28F, firstStart.x(), 1e-4F, "first ingredient starts at the left cell");
            assertEquals(0.72F, secondStart.x(), 1e-4F, "second ingredient starts at the right cell");
            assertTrue(firstStart.x() < secondStart.x(), "ingredients must start separated left/right");
            assertEquals(0.0F, firstStart.y(), 1e-4F);
            assertTrue(secondStart.y() > firstStart.y(), "second ingredient starts above the first");

            PrepTableWorkMotion.Offset firstEnd = PrepTableWorkMotion.firstOffset(mode, 0.4F);
            PrepTableWorkMotion.Offset secondEnd = PrepTableWorkMotion.secondOffset(mode, 0.4F);
            assertEquals(0.50F, firstEnd.x(), 1e-4F, "first ingredient reaches the centre");
            assertEquals(0.50F, firstEnd.z(), 1e-4F);
            assertEquals(0.50F, secondEnd.x(), 1e-4F, "second ingredient reaches the centre");
            assertEquals(0.50F, secondEnd.z(), 1e-4F);
            assertTrue(secondEnd.y() > firstEnd.y(), "second lands on top of first");
            assertEquals(0.04F, secondEnd.y(), 1e-4F, "second settles at y=+0.04");

            // Once formed the offsets stay at the centre and never drift back apart.
            PrepTableWorkMotion.Offset firstLate = PrepTableWorkMotion.firstOffset(mode, 0.85F);
            PrepTableWorkMotion.Offset secondLate = PrepTableWorkMotion.secondOffset(mode, 0.85F);
            assertEquals(0.50F, firstLate.x(), 1e-4F);
            assertEquals(0.50F, secondLate.x(), 1e-4F);
        }
        assertFalse(PrepTableWorkMotion.isFormed(0.39F));
        assertTrue(PrepTableWorkMotion.isFormed(0.40F));
        assertTrue(PrepTableWorkMotion.isFormed(1.0F));
    }

    @Test
    void gripPhaseTwoSqueezesAndRecoversThroughThreeBeats() {
        for (PrepTableWorkMotion.GripMode mode : new PrepTableWorkMotion.GripMode[]{
                PrepTableWorkMotion.GripMode.NIGIRI, PrepTableWorkMotion.GripMode.SHAPE}) {
            int compressions = 0;
            int recoveries = 0;
            boolean compressed = false;
            float minScaleY = Float.MAX_VALUE;
            for (int i = 0; i <= 600; i++) {
                float p = 0.40F + (1.0F - 0.40F) * i / 600.0F;
                PrepTableWorkMotion.FormedPose pose = PrepTableWorkMotion.formedPose(mode, p);
                assertFiniteBounded(pose);
                minScaleY = Math.min(minScaleY, pose.scaleY());
                if (pose.scaleY() < 0.975F && !compressed) {
                    compressed = true;
                    compressions++;
                }
                if (pose.scaleY() > 0.99F && compressed) {
                    compressed = false;
                    recoveries++;
                }
            }
            assertTrue(minScaleY <= 0.951F, "squeeze must compress scaleY to about 0.95: " + minScaleY);
            assertTrue(compressions >= PrepTableWorkMotion.GRIP_CYCLES,
                    "must squeeze once per beat, saw " + compressions);
            assertTrue(recoveries >= PrepTableWorkMotion.GRIP_CYCLES,
                    "must recover after every squeeze, saw " + recoveries);
            PrepTableWorkMotion.FormedPose settled = PrepTableWorkMotion.formedPose(mode, 1.0F);
            assertEquals(1.0F, settled.scaleY(), 1e-4F, "final pose settles flat on the board");
            assertEquals(0.0F, settled.rollDeg(), 1e-4F);
            assertEquals(0.0F, settled.translateY(), 1e-4F);
        }
    }

    @Test
    void rollAndMoldPosesStayFiniteAndBounded() {
        for (int i = 0; i <= 200; i++) {
            float p = i / 200.0F;
            PrepTableWorkMotion.FormedPose roll = PrepTableWorkMotion.formedPose(PrepTableWorkMotion.GripMode.ROLL, p);
            PrepTableWorkMotion.FormedPose mold = PrepTableWorkMotion.formedPose(PrepTableWorkMotion.GripMode.MOLD, p);
            PrepTableWorkMotion.PropPose makisu = PrepTableWorkMotion.makisuPose(p);
            PrepTableWorkMotion.PropPose moldProp = PrepTableWorkMotion.moldPose(p);
            for (PrepTableWorkMotion.FormedPose pose : new PrepTableWorkMotion.FormedPose[]{roll, mold}) {
                assertFiniteBounded(pose);
            }
            for (PrepTableWorkMotion.PropPose prop : new PrepTableWorkMotion.PropPose[]{makisu, moldProp}) {
                assertTrue(Float.isFinite(prop.translateX()) && Float.isFinite(prop.translateY())
                        && Float.isFinite(prop.translateZ()), "prop translation must be finite");
                assertTrue(Math.abs(prop.translateY()) < 0.5F, "prop stays near the board");
                assertTrue(Math.abs(prop.rollDeg()) <= 180.0F, "prop roll stays bounded");
                assertTrue(prop.scaleX() > 0.2F && prop.scaleX() < 2.0F, "prop scale stays bounded");
            }
            double makisuClearance = makisu.translateY()
                    - 0.25D * (Math.sin(Math.toRadians(Math.abs(makisu.rollDeg())))
                            + Math.sin(Math.toRadians(Math.abs(makisu.pitchDeg()))));
            assertTrue(makisuClearance >= -1e-4D,
                    "makisu edge must never dip below the table surface at p=" + p + " (clearance=" + makisuClearance + ")");
        }
        PrepTableWorkMotion.PropPose moldStart = PrepTableWorkMotion.moldPose(0.0F);
        PrepTableWorkMotion.PropPose moldPress = PrepTableWorkMotion.moldPose(0.55F);
        PrepTableWorkMotion.PropPose moldEnd = PrepTableWorkMotion.moldPose(1.0F);
        assertEquals(0.22F, moldStart.translateY(), 1e-4F, "mold starts raised");
        assertTrue(moldPress.translateY() <= 0.02F, "mold presses down onto the sweet");
        assertEquals(0.22F, moldEnd.translateY(), 1e-4F, "mold rises cleanly away");
        PrepTableWorkMotion.FormedPose moldSqueezed = PrepTableWorkMotion.formedPose(
                PrepTableWorkMotion.GripMode.MOLD, 0.55F);
        assertTrue(moldSqueezed.scaleY() < 0.96F, "sweet compresses while the mold presses");
        assertEquals(0.95F, moldSqueezed.scaleY(), 1e-3F, "mold press squash settles at 5 percent");
        assertTrue(moldSqueezed.scaleX() > 1.02F && moldSqueezed.scaleX() <= 1.03F,
                "mold press spreads sideways subtly");
    }

    @Test
    void cutKnifeWalksLeftToRightAndSlicesIncrease() {
        float previous = PrepTableWorkMotion.cutKnifePose(0.0F).slideX();
        assertEquals(-0.14F, previous, 1e-4F, "knife starts at the left edge");
        for (int i = 1; i <= 300; i++) {
            float p = i / 300.0F;
            PrepTableWorkMotion.KnifePose pose = PrepTableWorkMotion.cutKnifePose(p);
            assertTrue(Float.isFinite(pose.pitchDeg()) && Float.isFinite(pose.lift()) && Float.isFinite(pose.slideX()));
            assertTrue(pose.slideX() >= previous - 1e-6F, "slideX must never walk backwards");
            assertTrue(pose.lift() >= -1e-6F && pose.lift() <= 0.15F, "vertical chop stays bounded");
            previous = pose.slideX();
        }
        assertEquals(0.14F, previous, 1e-4F, "knife ends at the right edge");

        assertEquals(0, PrepTableWorkMotion.cutSliceCount(0.0F));
        assertEquals(0, PrepTableWorkMotion.cutSliceCount(0.24F));
        assertEquals(1, PrepTableWorkMotion.cutSliceCount(0.25F));
        assertEquals(1, PrepTableWorkMotion.cutSliceCount(0.49F));
        assertEquals(2, PrepTableWorkMotion.cutSliceCount(0.50F));
        assertEquals(2, PrepTableWorkMotion.cutSliceCount(0.74F));
        assertEquals(3, PrepTableWorkMotion.cutSliceCount(0.75F));
        assertEquals(3, PrepTableWorkMotion.cutSliceCount(1.0F));

        for (int i = 0; i <= 50; i++) {
            float p = i / 50.0F;
            assertEquals(1.0F, PrepTableWorkMotion.cutMainScaleX(p), 1e-4F,
                    "main fish never shrinks sideways at p=" + p);
        }

        float previousOffset = PrepTableWorkMotion.cutSliceOffsetX(0);
        assertTrue(previousOffset < 0.0F, "slices sit to the left of the main fish");
        for (int index = 1; index < 3; index++) {
            float offset = PrepTableWorkMotion.cutSliceOffsetX(index);
            assertTrue(offset < previousOffset - 0.05F, "each additional slice leaves clear spacing");
            previousOffset = offset;
        }
    }

    @Test
    void chasenShakesBoundedAndSymmetrically() {
        for (int i = 0; i <= 300; i++) {
            float p = i / 300.0F;
            PrepTableWorkMotion.ChasenPose pose = PrepTableWorkMotion.chasenPose(p);
            assertTrue(Float.isFinite(pose.translateX()) && Float.isFinite(pose.translateY())
                    && Float.isFinite(pose.translateZ()), "chasen translation must be finite");
            assertTrue(Math.abs(pose.translateZ()) <= PrepTableWorkMotion.CHASEN_SHAKE + 1e-5F,
                    "shake stays within +-0.05");
            assertTrue(Math.abs(pose.pitchDeg()) <= 7.0F + 1e-4F, "tilt stays subtle");
            assertTrue(pose.translateY() >= -1e-5F && pose.translateY() <= 0.012F + 1e-5F);

            PrepTableWorkMotion.ChasenPose mirrored = PrepTableWorkMotion.chasenPose(1.0F - p);
            assertEquals(-pose.translateZ(), mirrored.translateZ(), 1e-4F,
                    "shake is symmetric around halfway");
            assertEquals(-pose.pitchDeg(), mirrored.pitchDeg(), 1e-3F);
        }
        assertTrue(PrepTableWorkMotion.isMatchaFormed(0.55F));
        assertFalse(PrepTableWorkMotion.isMatchaFormed(0.54F));
    }

    private static void assertFiniteBounded(PrepTableWorkMotion.FormedPose pose) {
        assertTrue(Float.isFinite(pose.translateY()) && Float.isFinite(pose.scaleX())
                && Float.isFinite(pose.scaleY()) && Float.isFinite(pose.scaleZ())
                && Float.isFinite(pose.rollDeg()) && Float.isFinite(pose.pitchDeg()),
                "formed pose must stay finite");
        assertTrue(Math.abs(pose.translateY()) <= 0.02F, "formed lift stays near the board");
        assertTrue(pose.scaleX() >= 0.99F && pose.scaleX() <= 1.031F, "formed X scale stays subtle");
        assertTrue(pose.scaleY() >= 0.949F && pose.scaleY() <= 1.03F, "formed Y scale stays subtle");
        assertTrue(pose.scaleZ() >= 0.99F && pose.scaleZ() <= 1.031F, "formed Z scale stays subtle");
        assertTrue(Math.abs(pose.rollDeg()) <= 4.1F, "wrist roll stays within +-4 degrees");
        assertTrue(Math.abs(pose.pitchDeg()) <= 4.1F, "wrist pitch stays within +-4 degrees");
    }
}
