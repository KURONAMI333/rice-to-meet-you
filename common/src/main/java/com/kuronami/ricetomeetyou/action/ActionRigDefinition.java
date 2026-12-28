package com.kuronami.ricetomeetyou.action;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Data-driven first/third-person action rig loaded from assets/<modid>/action_rigs/<id>.json.
 * Enforces:
 *   - Strips any server-authoritative "hit_window" cues from client assets.
 *   - Allows only safe 3rd-person tracks (right_arm, left_arm, body_yaw).
 */
public final class ActionRigDefinition {

    public static final Set<String> ALLOWED_THIRD_PERSON_TRACKS = Set.of(
            "third_person_right_arm",
            "third_person_left_arm",
            "third_person_body_yaw"
    );

    public record ArmAnchor(
            float tx, float ty, float tz,
            float rx, float ry, float rz,
            float scale,
            float armLenScale,
            float wristLocalX, float wristLocalY, float wristLocalZ,
            float mountX, float mountY, float mountZ
    ) {
    }

    public record Keyframe(
            float t,
            float px, float py, float pz,
            float rx, float ry, float rz,
            String easing
    ) {
    }

    public record Cue(float t, String kind, String id, float value) {
    }

    public record Clip(
            String name,
            float length,
            boolean loop,
            String actionKind,
            Map<String, List<Keyframe>> tracks,
            List<Cue> cues
    ) {
    }

    private final String cameraSpace;
    private final String armMode;
    private final float defaultScale;
    private final float defaultArmLenScale;
    private final Map<String, ArmAnchor> anchors;
    private final Map<String, Clip> clips;

    public ActionRigDefinition(
            String cameraSpace,
            String armMode,
            float defaultScale,
            float defaultArmLenScale,
            Map<String, ArmAnchor> anchors,
            Map<String, Clip> clips
    ) {
        this.cameraSpace = cameraSpace;
        this.armMode = armMode;
        this.defaultScale = defaultScale;
        this.defaultArmLenScale = defaultArmLenScale;
        this.anchors = Collections.unmodifiableMap(anchors);
        this.clips = Collections.unmodifiableMap(clips);
    }

    public String cameraSpace() { return cameraSpace; }
    public String armMode() { return armMode; }
    public boolean isDualArm() { return "dual".equalsIgnoreCase(armMode); }
    public float defaultScale() { return defaultScale; }
    public float defaultArmLenScale() { return defaultArmLenScale; }
    public ArmAnchor anchor(String key) { return anchors.get(key); }
    public Clip clip(String name) { return clips.get(name); }
    public Map<String, Clip> clips() { return clips; }

    public static ActionRigDefinition fromJson(JsonObject root) {
        String cameraSpace = root.has("camera_space") ? root.get("camera_space").getAsString() : "mc_fp_v1";
        String armMode = root.has("arm_mode") ? root.get("arm_mode").getAsString() : "dual";
        float defScale = root.has("arm_scale") ? root.get("arm_scale").getAsFloat() : 0.68f;
        float defLen = root.has("arm_len_scale") ? root.get("arm_len_scale").getAsFloat() : 1.15f;

        Map<String, ArmAnchor> anchors = new HashMap<>();
        if (root.has("anchors") && root.get("anchors").isJsonObject()) {
            JsonObject aObj = root.getAsJsonObject("anchors");
            for (String key : aObj.keySet()) {
                JsonObject ao = aObj.getAsJsonObject(key);
                float[] pos = readVec3(ao, "pos", 0f, 0f, 0f);
                float[] rot = readVec3(ao, "rot", 0f, 0f, 0f);
                float[] wl = readVec3(ao, "wrist_local", 0f, 0.25f, 0f);
                float[] wm = readVec3(ao, "weapon_mount", wl[0], wl[1], wl[2]);
                float sc = ao.has("scale") ? ao.get("scale").getAsFloat() : defScale;
                float al = ao.has("arm_len_scale") ? ao.get("arm_len_scale").getAsFloat() : defLen;
                anchors.put(key, new ArmAnchor(
                        pos[0], pos[1], pos[2], rot[0], rot[1], rot[2], sc, al,
                        wl[0], wl[1], wl[2], wm[0], wm[1], wm[2]
                ));
            }
        }

        Map<String, Clip> clips = new HashMap<>();
        if (root.has("clips") && root.get("clips").isJsonObject()) {
            JsonObject cObj = root.getAsJsonObject("clips");
            for (String cname : cObj.keySet()) {
                JsonObject co = cObj.getAsJsonObject(cname);
                float length = co.has("length") ? co.get("length").getAsFloat() : 1.0f;
                boolean loop = co.has("loop") && co.get("loop").getAsBoolean();
                String actionKind = co.has("action_kind") ? co.get("action_kind").getAsString() : "idle";

                Map<String, List<Keyframe>> tracks = new HashMap<>();
                if (co.has("tracks") && co.get("tracks").isJsonObject()) {
                    JsonObject tObj = co.getAsJsonObject("tracks");
                    for (String tname : tObj.keySet()) {
                        if (tname.startsWith("third_person_") && !ALLOWED_THIRD_PERSON_TRACKS.contains(tname)) {
                            throw new IllegalArgumentException(
                                    "Disallowed 3rd-person track '" + tname + "' in clip '" + cname
                                            + "' (only right_arm, left_arm, body_yaw permitted)");
                        }
                        JsonArray arr = tObj.getAsJsonArray(tname);
                        List<Keyframe> kfs = new ArrayList<>(arr.size());
                        for (JsonElement el : arr) {
                            JsonObject ko = el.getAsJsonObject();
                            float kt = ko.get("t").getAsFloat();
                            float[] kp = readVec3(ko, "pos", 0f, 0f, 0f);
                            float[] kr = readVec3(ko, "rot", 0f, 0f, 0f);
                            String easing = ko.has("easing") ? ko.get("easing").getAsString() : "linear";
                            kfs.add(new Keyframe(kt, kp[0], kp[1], kp[2], kr[0], kr[1], kr[2], easing));
                        }
                        kfs.sort(Comparator.comparingDouble(Keyframe::t));
                        tracks.put(tname, Collections.unmodifiableList(kfs));
                    }
                }

                List<Cue> cues = new ArrayList<>();
                if (co.has("cues") && co.get("cues").isJsonArray()) {
                    for (JsonElement el : co.getAsJsonArray("cues")) {
                        JsonObject qo = el.getAsJsonObject();
                        String kind = qo.has("kind") ? qo.get("kind").getAsString() : "";
                        // Server-authoritative hit_window must never come from client assets
                        if ("hit_window".equalsIgnoreCase(kind)) {
                            continue;
                        }
                        float qt = qo.has("t") ? qo.get("t").getAsFloat() : 0f;
                        String id = qo.has("id") ? qo.get("id").getAsString() : "";
                        float val = qo.has("value") ? qo.get("value").getAsFloat()
                                : (qo.has("trauma") ? qo.get("trauma").getAsFloat() : 0f);
                        cues.add(new Cue(qt, kind, id, val));
                    }
                }
                clips.put(cname, new Clip(cname, length, loop, actionKind,
                        Collections.unmodifiableMap(tracks), Collections.unmodifiableList(cues)));
            }
        }

        return new ActionRigDefinition(cameraSpace, armMode, defScale, defLen, anchors, clips);
    }

    private static float[] readVec3(JsonObject obj, String key, float dx, float dy, float dz) {
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            return new float[]{dx, dy, dz};
        }
        JsonArray a = obj.getAsJsonArray(key);
        if (a.size() < 3) {
            return new float[]{dx, dy, dz};
        }
        return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
    }
}
