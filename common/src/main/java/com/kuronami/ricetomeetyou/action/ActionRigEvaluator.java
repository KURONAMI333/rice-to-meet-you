package com.kuronami.ricetomeetyou.action;

import java.util.List;
import java.util.Locale;

/**
 * Pure-logic keyframe evaluator for the hand-work animation rigs.
 */
public final class ActionRigEvaluator {

    public record EvaluatedArmPose(
            float tx, float ty, float tz,
            float rx, float ry, float rz,
            float scale,
            float armLenScale
    ) {
    }

    public record EvaluatedTrackDelta(
            float px, float py, float pz,
            float rx, float ry, float rz
    ) {
        public static final EvaluatedTrackDelta ZERO = new EvaluatedTrackDelta(0, 0, 0, 0, 0, 0);
    }

    private ActionRigEvaluator() {
    }

    public static float evalEasing(String name, float rawU) {
        float u = Math.max(0.0f, Math.min(1.0f, rawU));
        String e = (name == null ? "linear" : name).toLowerCase(Locale.ROOT).replace('-', '_');
        return switch (e) {
            case "linear", "none" -> u;
            case "step" -> u >= 1.0f ? 1.0f : 0.0f;
            case "ease_in_quad" -> u * u;
            case "ease_out_quad" -> {
                float inv = 1.0f - u;
                yield 1.0f - inv * inv;
            }
            case "ease_in_out_quad" -> u < 0.5f
                    ? 2.0f * u * u
                    : 1.0f - ((-2.0f * u + 2.0f) * (-2.0f * u + 2.0f)) * 0.5f;
            case "ease_out_cubic" -> {
                float inv = 1.0f - u;
                yield 1.0f - inv * inv * inv;
            }
            case "ease_in_out_sine" -> (float) (-(Math.cos(Math.PI * u) - 1.0) * 0.5);
            case "ease_out_back" -> {
                double c1 = 1.70158;
                double c3 = c1 + 1.0;
                double d = u - 1.0;
                yield (float) (1.0 + c3 * d * d * d + c1 * d * d);
            }
            default -> u;
        };
    }

    public static EvaluatedTrackDelta evaluateTrack(List<ActionRigDefinition.Keyframe> frames, float t) {
        if (frames == null || frames.isEmpty()) {
            return EvaluatedTrackDelta.ZERO;
        }
        ActionRigDefinition.Keyframe first = frames.get(0);
        if (t <= first.t()) {
            return new EvaluatedTrackDelta(first.px(), first.py(), first.pz(), first.rx(), first.ry(), first.rz());
        }
        ActionRigDefinition.Keyframe last = frames.get(frames.size() - 1);
        if (t >= last.t()) {
            return new EvaluatedTrackDelta(last.px(), last.py(), last.pz(), last.rx(), last.ry(), last.rz());
        }
        for (int i = 0; i < frames.size() - 1; i++) {
            ActionRigDefinition.Keyframe a = frames.get(i);
            ActionRigDefinition.Keyframe b = frames.get(i + 1);
            if (t >= a.t() && t <= b.t()) {
                float span = Math.max(1e-7f, b.t() - a.t());
                String easing = (b.easing() != null && !b.easing().isEmpty()) ? b.easing() : a.easing();
                float u = evalEasing(easing, (t - a.t()) / span);
                return new EvaluatedTrackDelta(
                        lerp(a.px(), b.px(), u),
                        lerp(a.py(), b.py(), u),
                        lerp(a.pz(), b.pz(), u),
                        lerp(a.rx(), b.rx(), u),
                        lerp(a.ry(), b.ry(), u),
                        lerp(a.rz(), b.rz(), u)
                );
            }
        }
        return new EvaluatedTrackDelta(last.px(), last.py(), last.pz(), last.rx(), last.ry(), last.rz());
    }

    public static EvaluatedArmPose evaluateArmPose(ActionRigDefinition rig, boolean isRight, String clipName, float t) {
        String key = isRight ? "right_arm" : "left_arm";
        ActionRigDefinition.ArmAnchor anchor = rig.anchor(key);
        boolean mirroredFromRight = false;
        if (anchor == null && !isRight && !rig.isDualArm()) {
            anchor = rig.anchor("right_arm");
            mirroredFromRight = anchor != null;
            key = "right_arm";
        }
        if (anchor == null) {
            return new EvaluatedArmPose(0, 0, 0, 0, 0, 0, rig.defaultScale(), rig.defaultArmLenScale());
        }
        ActionRigDefinition.Clip clip = rig.clip(clipName);
        EvaluatedTrackDelta d = EvaluatedTrackDelta.ZERO;
        if (clip != null) {
            List<ActionRigDefinition.Keyframe> track = clip.tracks().get(key);
            if (track != null && !track.isEmpty()) {
                d = evaluateTrack(track, normalizeClipTime(clip, t));
            }
        }
        float tx = anchor.tx() + d.px();
        float ty = anchor.ty() + d.py();
        float tz = anchor.tz() + d.pz();
        float rx = anchor.rx() + d.rx();
        float ry = anchor.ry() + d.ry();
        float rz = anchor.rz() + d.rz();
        if (mirroredFromRight) {
            tx = -tx;
            ry = -ry;
            rz = -rz;
        }
        return new EvaluatedArmPose(tx, ty, tz, rx, ry, rz, anchor.scale(), anchor.armLenScale());
    }

    public static EvaluatedTrackDelta evaluateThirdPersonTrack(
            ActionRigDefinition rig, String clipName, String trackName, float t) {
        if (!ActionRigDefinition.ALLOWED_THIRD_PERSON_TRACKS.contains(trackName)) {
            return EvaluatedTrackDelta.ZERO;
        }
        ActionRigDefinition.Clip clip = rig.clip(clipName);
        if (clip == null) {
            return EvaluatedTrackDelta.ZERO;
        }
        List<ActionRigDefinition.Keyframe> track = clip.tracks().get(trackName);
        if (track == null || track.isEmpty()) {
            return EvaluatedTrackDelta.ZERO;
        }
        return evaluateTrack(track, normalizeClipTime(clip, t));
    }

    public static float normalizeClipTime(ActionRigDefinition.Clip clip, float t) {
        float len = clip.length();
        if (len <= 0.0f) return 0.0f;
        if (clip.loop()) {
            float m = t % len;
            return m < 0.0f ? m + len : m;
        }
        return Math.max(0.0f, Math.min(len, t));
    }

    private static float lerp(float a, float b, float u) {
        return a + (b - a) * u;
    }
}
