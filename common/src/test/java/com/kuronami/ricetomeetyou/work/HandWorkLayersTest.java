package com.kuronami.ricetomeetyou.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * handWorkLayers が使う層の表を確かめる。全 HandWorkType × HandWorkSoundPhase に主層があり、
 * 副層の遅延は 0 tick 以上で sound_direction.yaml の delay_ticks と一致し、鳴らすイベントは
 * すべて sounds.json に存在する。
 */
class HandWorkLayersTest {

    private static final Map<String, Integer> ACCENT_DELAYS = new LinkedHashMap<>();

    static {
        ACCENT_DELAYS.put("GRIP/START", 0);
        ACCENT_DELAYS.put("GRIP/NEEDLE", 0);
        ACCENT_DELAYS.put("GRIP/COMPLETE", 1);
        ACCENT_DELAYS.put("CUT/START", 0);
        ACCENT_DELAYS.put("TURN/START", 0);
        ACCENT_DELAYS.put("TURN/NEEDLE", 1);
        ACCENT_DELAYS.put("LIFT/START", 0);
        ACCENT_DELAYS.put("LIFT/NEEDLE", 1);
        ACCENT_DELAYS.put("LIFT/COMPLETE", 1);
        ACCENT_DELAYS.put("MIX/START", 0);
        ACCENT_DELAYS.put("MIX/NEEDLE", 1);
        ACCENT_DELAYS.put("MIX/COMPLETE", 1);
    }

    @Test
    void everyTypeAndPhasePlansAMainLayer() {
        for (HandWorkType type : HandWorkType.values()) {
            for (HandWorkSoundPhase phase : HandWorkSoundPhase.values()) {
                HandWorkStyle style = HandWorkStyle.of(type);
                String main = style.soundId(phase);
                assertTrue(main != null && !main.isBlank(), type + " " + phase + " has no main cue");
                assertTrue(main.startsWith("handwork_" + type.id() + "_"), "wrong main id: " + main);
                int delay = style.extraLayerDelay(phase);
                assertTrue(delay >= -1, type + " " + phase + " delay below the -1 sentinel: " + delay);
                if (delay >= 0) {
                    assertNotEquals(main, style.layerSoundId(phase));
                    assertTrue(style.layerSoundId(phase).startsWith(main), "accent must be named after the main cue");
                }
            }
        }
    }

    @Test
    void accentDelaysMatchSoundDirection() {
        for (HandWorkType type : HandWorkType.values()) {
            for (HandWorkSoundPhase phase : HandWorkSoundPhase.values()) {
                String key = type.name() + "/" + phase.name();
                int expected = ACCENT_DELAYS.getOrDefault(key, -1);
                assertEquals(expected, HandWorkStyle.of(type).extraLayerDelay(phase),
                        "delay_ticks changed for " + key);
            }
        }
    }

    @Test
    void plannedEventsExistInSoundsJson() throws IOException {
        Set<String> events = soundsJsonEvents();
        List<String> missing = new ArrayList<>();
        for (HandWorkType type : HandWorkType.values()) {
            HandWorkStyle style = HandWorkStyle.of(type);
            for (HandWorkSoundPhase phase : HandWorkSoundPhase.values()) {
                if (!events.contains(style.soundId(phase))) {
                    missing.add(style.soundId(phase));
                }
                if (style.extraLayerDelay(phase) >= 0 && !events.contains(style.layerSoundId(phase))) {
                    missing.add(style.layerSoundId(phase));
                }
            }
        }
        assertTrue(missing.isEmpty(), () -> "planned cues missing from sounds.json: " + missing);
    }

    private static Set<String> soundsJsonEvents() throws IOException {
        Path sounds = commonRoot().resolve(
                "src/main/resources/assets/rice_to_meet_you/sounds.json");
        try (Reader reader = Files.newBufferedReader(sounds)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            return json.keySet();
        }
    }

    private static Path commonRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path base = dir.resolve(prefix);
                if (Files.isRegularFile(base.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModSounds.java"))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }
}
