package com.kuronami.ricetomeetyou.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

class HandWorkStyleTest {

    @Test
    void allSevenTypesHaveACompleteSoundSet() {
        assertEquals(7, HandWorkType.values().length);
        assertEquals(7, HandWorkStyle.values().length);
        Set<String> soundIds = new HashSet<>();
        for (HandWorkType type : HandWorkType.values()) {
            HandWorkStyle style = HandWorkStyle.of(type);
            assertEquals(type, style.type());
            assertNotNull(style.poorForm());
            assertTrue(!style.poorForm().isEmpty());
            for (HandWorkSoundPhase phase : HandWorkSoundPhase.values()) {
                String id = style.soundId(phase);
                assertNotNull(id);
                assertTrue(id.startsWith("handwork_" + type.id() + "_"), "wrong id: " + id);
                assertTrue(soundIds.add(id), "duplicate sound id: " + id);
            }
        }
        assertEquals(21, soundIds.size());
    }

    @Test
    void everyTypeHasFiniteAndDistinctMotion() {
        Set<String> signatures = new HashSet<>();
        for (HandWorkType type : HandWorkType.values()) {
            StringBuilder signature = new StringBuilder(type.name()).append(':');
            for (float progress : new float[]{0.1F, 0.2F, 0.35F, 0.5F, 0.8F}) {
                HandWorkMotion.Pose pose = HandWorkMotion.pose(type, progress);
                assertNotNull(pose);
                assertTrue(Float.isFinite(pose.pitchDeg()));
                assertTrue(Float.isFinite(pose.yawDeg()));
                assertTrue(Float.isFinite(pose.rollDeg()));
                assertTrue(Float.isFinite(pose.lift()));
                assertTrue(Float.isFinite(pose.slide()));
                assertTrue(Float.isFinite(pose.spinDeg()));
                signature.append(format(pose.pitchDeg())).append(',')
                        .append(format(pose.yawDeg())).append(',')
                        .append(format(pose.rollDeg())).append(',')
                        .append(format(pose.lift())).append(',')
                        .append(format(pose.slide())).append(',')
                        .append(format(pose.spinDeg())).append(';');
            }
            assertTrue(signatures.add(signature.toString()), "same motion as another type: " + type);
        }
        assertEquals(7, signatures.size());
    }

    @Test
    void progressIsClampedBeforeEvaluatingMotion() {
        for (HandWorkType type : HandWorkType.values()) {
            assertEquals(HandWorkMotion.pose(type, 0.0F), HandWorkMotion.pose(type, -3.0F));
            assertEquals(HandWorkMotion.pose(type, 1.0F), HandWorkMotion.pose(type, 4.0F));
        }
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.3f", value);
    }
}
