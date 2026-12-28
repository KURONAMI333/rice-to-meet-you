package com.kuronami.ricetomeetyou.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class ActionRigEvaluatorTest {

    private static ActionRigDefinition loadCutRig() {
        InputStream in = ActionRigEvaluatorTest.class
                .getResourceAsStream("/assets/rice_to_meet_you/action_rigs/cut.json");
        assertNotNull(in, "cut.json must be on the test classpath");
        JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        return ActionRigDefinition.fromJson(root);
    }

    @Test
    void cutRigParsesAnchorsAndClips() {
        ActionRigDefinition rig = loadCutRig();
        assertEquals("mc_fp_v1", rig.cameraSpace());
        assertTrue(rig.isDualArm());
        assertNotNull(rig.anchor("right_arm"));
        assertNotNull(rig.anchor("left_arm"));
        assertNotNull(rig.clip("idle"));
        assertNotNull(rig.clip("work"));
        assertNotNull(rig.clip("beat_snap"));
        assertTrue(rig.clip("idle").loop());
        assertTrue(rig.clip("work").loop());
        assertEquals("work", rig.clip("work").actionKind());
        assertTrue(rig.clip("work").length() > 0.0F);
    }

    @Test
    void easingMatchesStudioCurves() {
        assertEquals(0.5F, ActionRigEvaluator.evalEasing("linear", 0.5F), 1.0E-6F);
        assertEquals(0.25F, ActionRigEvaluator.evalEasing("ease_in_quad", 0.5F), 1.0E-6F);
        assertEquals(0.75F, ActionRigEvaluator.evalEasing("ease_out_quad", 0.5F), 1.0E-6F);
        assertEquals(0.5F, ActionRigEvaluator.evalEasing("ease_in_out_sine", 0.5F), 1.0E-6F);
        assertEquals(0.0F, ActionRigEvaluator.evalEasing("step", 0.99F), 1.0E-6F);
        assertEquals(1.0F, ActionRigEvaluator.evalEasing("step", 1.0F), 1.0E-6F);
        assertEquals(0.0F, ActionRigEvaluator.evalEasing("unknown_curve", 0.0F), 1.0E-6F);
        assertEquals(1.0F, ActionRigEvaluator.evalEasing("unknown_curve", 3.0F), 1.0E-6F);
    }

    @Test
    void workClipAtTimeZeroAppliesKeyframeDeltaToAnchor() {
        ActionRigDefinition rig = loadCutRig();
        ActionRigDefinition.ArmAnchor anchor = rig.anchor("right_arm");
        ActionRigDefinition.Keyframe first = rig.clip("work").tracks().get("right_arm").get(0);
        ActionRigEvaluator.EvaluatedArmPose right = ActionRigEvaluator.evaluateArmPose(rig, true, "work", 0.0F);
        assertEquals(anchor.tx() + first.px(), right.tx(), 1.0E-4F);
        assertEquals(anchor.ty() + first.py(), right.ty(), 1.0E-4F);
        assertEquals(anchor.tz() + first.pz(), right.tz(), 1.0E-4F);
        assertEquals(anchor.rx() + first.rx(), right.rx(), 1.0E-4F);
        assertEquals(anchor.ry() + first.ry(), right.ry(), 1.0E-4F);
        assertEquals(anchor.rz() + first.rz(), right.rz(), 1.0E-4F);
        assertEquals(anchor.scale(), right.scale(), 1.0E-6F);
        assertEquals(anchor.armLenScale(), right.armLenScale(), 1.0E-6F);
    }

    @Test
    void loopClipWrapsAndNonLoopClipClamps() {
        ActionRigDefinition rig = loadCutRig();
        ActionRigDefinition.Clip idle = rig.clip("idle");
        assertEquals(0.2F, ActionRigEvaluator.normalizeClipTime(idle, 1.0F), 1.0E-6F);
        ActionRigDefinition.Clip beat = rig.clip("beat_snap");
        assertEquals(0.24F, ActionRigEvaluator.normalizeClipTime(beat, 5.0F), 1.0E-6F);
        assertEquals(0.0F, ActionRigEvaluator.normalizeClipTime(beat, -1.0F), 1.0E-6F);
    }

    @Test
    void thirdPersonTracksOnlyAllowTheWhitelist() {
        ActionRigDefinition rig = loadCutRig();
        ActionRigDefinition.Keyframe first = rig.clip("beat_snap").tracks().get("third_person_right_arm").get(0);
        ActionRigEvaluator.EvaluatedTrackDelta snapping = ActionRigEvaluator.evaluateThirdPersonTrack(
                rig, "beat_snap", "third_person_right_arm", 0.0F);
        assertEquals(first.rx(), snapping.rx(), 1.0E-4F);
        assertEquals(first.ry(), snapping.ry(), 1.0E-4F);
        assertEquals(first.rz(), snapping.rz(), 1.0E-4F);
        assertEquals(ActionRigEvaluator.EvaluatedTrackDelta.ZERO,
                ActionRigEvaluator.evaluateThirdPersonTrack(rig, "beat_snap", "right_arm", 0.0F));
    }

    @Test
    void disallowedThirdPersonTrackIsRejectedAtParseTime() {
        JsonObject root = new JsonObject();
        JsonObject clips = new JsonObject();
        JsonObject clip = new JsonObject();
        JsonObject tracks = new JsonObject();
        tracks.add("third_person_head", new com.google.gson.JsonArray());
        clip.add("tracks", tracks);
        clips.add("bad", clip);
        root.add("clips", clips);
        assertThrows(IllegalArgumentException.class, () -> ActionRigDefinition.fromJson(root));
    }

    @Test
    void allSevenHandWorkRigsLoadAndEvaluateCleanly() {
        for (com.kuronami.ricetomeetyou.work.HandWorkType type : com.kuronami.ricetomeetyou.work.HandWorkType.values()) {
            ActionRigDefinition rig = HandWorkActionRigs.get(type);
            assertNotNull(rig, "missing rig for " + type);
            assertNotNull(rig.anchor("right_arm"), "missing right_arm anchor for " + type);
            assertNotNull(rig.anchor("left_arm"), "missing left_arm anchor for " + type);
            assertNotNull(rig.clip("idle"), "missing idle clip for " + type);
            assertNotNull(rig.clip("work"), "missing work clip for " + type);
            assertNotNull(rig.clip("beat_snap"), "missing beat_snap clip for " + type);
            ActionRigEvaluator.EvaluatedArmPose right = ActionRigEvaluator.evaluateArmPose(rig, true, "work", 0.1F);
            ActionRigEvaluator.EvaluatedArmPose left = ActionRigEvaluator.evaluateArmPose(rig, false, "work", 0.1F);
            assertTrue(Float.isFinite(right.tx()) && Float.isFinite(left.tx()), "non-finite rig pose for " + type);
        }
    }
}
