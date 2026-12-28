package com.kuronami.ricetomeetyou.action;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * 全 7 所作（grip, cut, turn, lift, mix, spin, pound）のアクションリグ定義を読み込み・キャッシュする。
 * クライアントのリソースリロード時に {@link #reload(ResourceManager)} で差し替え可能。
 */
public final class HandWorkActionRigs {

    private static volatile Map<HandWorkType, ActionRigDefinition> rigs = Map.of();

    private HandWorkActionRigs() {
    }

    public static ActionRigDefinition get(HandWorkType type) {
        HandWorkType resolved = type == null ? HandWorkType.CUT : type;
        Map<HandWorkType, ActionRigDefinition> current = rigs;
        ActionRigDefinition cached = current.get(resolved);
        if (cached != null) {
            return cached;
        }
        synchronized (HandWorkActionRigs.class) {
            cached = rigs.get(resolved);
            if (cached != null) {
                return cached;
            }
            Map<HandWorkType, ActionRigDefinition> updated = new EnumMap<>(HandWorkType.class);
            updated.putAll(rigs);
            ActionRigDefinition loaded = loadFromClasspath(resolved);
            updated.put(resolved, loaded);
            rigs = updated;
            return loaded;
        }
    }

    public static synchronized void reload(ResourceManager resources) {
        Map<HandWorkType, ActionRigDefinition> next = new EnumMap<>(HandWorkType.class);
        for (HandWorkType type : HandWorkType.values()) {
            ActionRigDefinition loaded = resources == null ? null : loadFromResources(resources, type);
            if (loaded == null) {
                loaded = loadFromClasspath(type);
            }
            next.put(type, loaded);
        }
        rigs = next;
    }

    public static float clipTime(HandWorkType type, float progress) {
        ActionRigDefinition rig = get(type);
        ActionRigDefinition.Clip clip = rig.clip("work");
        float length = clip != null && clip.length() > 0.0F ? clip.length() : 0.48F;
        float phase = progress - (float) Math.floor(progress);
        return phase * length;
    }

    public static float beatSnapLength(HandWorkType type) {
        ActionRigDefinition rig = get(type);
        ActionRigDefinition.Clip clip = rig.clip("beat_snap");
        return clip != null && clip.length() > 0.0F ? clip.length() : 0.24F;
    }

    private static ActionRigDefinition loadFromResources(ResourceManager resources, HandWorkType type) {
        var id = RL.of(RiceToMeetYou.MODID, "action_rigs/" + type.id() + ".json");
        try {
            Optional<Resource> resource = resources.getResource(id);
            if (resource.isEmpty()) {
                return null;
            }
            try (InputStream in = resource.get().open()) {
                JsonObject root = JsonParser.parseReader(
                        new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                return ActionRigDefinition.fromJson(root);
            }
        } catch (Exception e) {
            RiceToMeetYou.LOGGER.warn("Failed to reload action rig {}: {}", id, e.getMessage());
            return null;
        }
    }

    private static ActionRigDefinition loadFromClasspath(HandWorkType type) {
        String path = "/assets/" + RiceToMeetYou.MODID + "/action_rigs/" + type.id() + ".json";
        try (InputStream in = HandWorkActionRigs.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing action rig resource: " + path);
            }
            JsonObject root = JsonParser.parseReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            return ActionRigDefinition.fromJson(root);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load action rig: " + path, e);
        }
    }
}
