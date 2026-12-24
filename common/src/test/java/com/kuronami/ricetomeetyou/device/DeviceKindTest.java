package com.kuronami.ricetomeetyou.device;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class DeviceKindTest {

    @Test
    void onlyTheShikomiDaruWaitsAfterHandWork() {
        assertEquals(Set.of(DeviceKind.SHIKOMI_DARU),
                EnumSet.allOf(DeviceKind.class).stream().filter(DeviceKind::waitsAfterHandWork).collect(
                        java.util.stream.Collectors.toSet()));
        for (DeviceKind kind : DeviceKind.values()) {
            assertEquals(kind == DeviceKind.SHIKOMI_DARU, kind.waitsAfterHandWork(), kind.name());
        }
    }

    @Test
    void devicesWithMovingPartsUseStaticBodyModelsForTheirShape() {
        assertEquals("kakigori_shaver", DeviceKind.KAKIGORI_SHAVER.modelName());
        assertEquals("stone_mill_shape", DeviceKind.STONE_MILL.modelName());
        assertFalse(DeviceKind.KAKIGORI_SHAVER.waitsAfterHandWork());
        assertFalse(DeviceKind.STONE_MILL.waitsAfterHandWork());
        assertTrue(DeviceKind.KAKIGORI_SHAVER.usesHandWork());
        assertTrue(DeviceKind.STONE_MILL.usesHandWork());
    }
}
