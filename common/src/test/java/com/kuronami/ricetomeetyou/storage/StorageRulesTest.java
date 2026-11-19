package com.kuronami.ricetomeetyou.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

class StorageRulesTest {

    @Test
    void foodIsAcceptedOnlyThroughTheKindsTag() {
        for (StorageKind kind : StorageKind.values()) {
            assertTrue(StorageRules.acceptsFood(kind, Set.of(StorageTags.storageTag(kind))));
            assertFalse(StorageRules.acceptsFood(kind, Set.of("c:crops", "c:foods/raw_fish")));
        }
        assertFalse(StorageRules.acceptsFood(StorageKind.JAR, Set.of(StorageTags.storageTag(StorageKind.BASKET))));
    }

    @Test
    void toolIsAcceptedOnlyThroughHangableTag() {
        assertTrue(StorageRules.acceptsTool(Set.of(StorageTags.HANGABLE_TOOLS)));
        assertFalse(StorageRules.acceptsTool(Set.of("c:knives")));
    }

    @Test
    void insertAcceptsEmptySameTypeAndRejectsOtherType() {
        assertTrue(StorageRules.canInsert(null, "minecraft:wheat", 0, 64));
        assertTrue(StorageRules.canInsert("", "minecraft:wheat", 0, 64));
        assertTrue(StorageRules.canInsert("minecraft:wheat", "minecraft:wheat", 10, 64));
        assertFalse(StorageRules.canInsert("minecraft:wheat", "minecraft:carrot", 10, 64));
    }

    @Test
    void insertRejectsAtCapacity() {
        assertFalse(StorageRules.canInsert("minecraft:wheat", "minecraft:wheat", 64, 64));
        assertFalse(StorageRules.canInsert(null, "minecraft:wheat", 5, 5));
    }

    @Test
    void toolRackHoldsUpToFour() {
        assertTrue(StorageRules.canHang(0));
        assertTrue(StorageRules.canHang(3));
        assertFalse(StorageRules.canHang(StorageRules.TOOL_RACK_CAPACITY));
        assertEquals(4, StorageRules.TOOL_RACK_CAPACITY);
    }

    @Test
    void visualStageIsZeroForEmpty() {
        for (StorageKind kind : StorageKind.values()) {
            assertEquals(0, StorageRules.visualStage(0, kind));
        }
    }

    @Test
    void visualStageStartsAtOneAndClimbs() {
        StorageKind kind = StorageKind.BASKET;
        assertEquals(1, StorageRules.visualStage(1, kind));
        assertEquals(1, StorageRules.visualStage(16, kind));
        assertEquals(2, StorageRules.visualStage(17, kind));
        assertEquals(2, StorageRules.visualStage(32, kind));
        assertEquals(3, StorageRules.visualStage(33, kind));
        assertEquals(4, StorageRules.visualStage(49, kind));
    }

    @Test
    void visualStageClampsAtMaxAndUsesKindCapacity() {
        StorageKind jar = StorageKind.JAR;
        assertEquals(1, StorageRules.visualStage(1, jar));
        assertEquals(2, StorageRules.visualStage(5, jar));
        assertEquals(3, StorageRules.visualStage(9, jar));
        assertEquals(4, StorageRules.visualStage(13, jar));
        assertEquals(4, StorageRules.visualStage(64, jar));

        StorageKind hanging = StorageKind.HANGING;
        assertEquals(1, StorageRules.visualStage(1, hanging));
        assertEquals(2, StorageRules.visualStage(4, hanging));
        assertEquals(3, StorageRules.visualStage(7, hanging));
        assertEquals(3, StorageRules.visualStage(8, hanging));
    }

    @Test
    void everyKindHasPositiveValues() {
        for (StorageKind kind : StorageKind.values()) {
            assertTrue(kind.capacity() > 0);
            assertTrue(kind.stageCount() > 0);
        }
    }

    @Test
    void storageTagAndPathRoundTrip() {
        for (StorageKind kind : StorageKind.values()) {
            assertEquals(StorageTags.STORAGE_PREFIX + kind.path(), StorageTags.storageTag(kind));
            assertEquals(kind, StorageKind.fromPath(kind.path()));
        }
        assertThrows(IllegalArgumentException.class, () -> StorageKind.fromPath("missing"));
    }
}
