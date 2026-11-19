package com.kuronami.ricetomeetyou.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class StorageRulesTest {

    @Test
    void basketAcceptsVegetablesAndCrops() {
        assertTrue(StorageRules.acceptsFood(StorageKind.BASKET, "minecraft:carrot", Set.of()));
        assertTrue(StorageRules.acceptsFood(StorageKind.BASKET, "whatever:modded", Set.of("c:foods/vegetable")));
        assertFalse(StorageRules.acceptsFood(StorageKind.BASKET, "minecraft:cod", Set.of("c:foods/raw_fish")));
    }

    @Test
    void riceBinAcceptsRiceTagAndWheat() {
        assertTrue(StorageRules.acceptsFood(StorageKind.RICE_BIN, "whatever:rice", Set.of("rice_to_meet_you:rice")));
        assertTrue(StorageRules.acceptsFood(StorageKind.RICE_BIN, "minecraft:wheat", Set.of()));
        assertTrue(StorageRules.acceptsFood(StorageKind.RICE_BIN, "whatever:crop", Set.of("c:crops/wheat")));
        assertFalse(StorageRules.acceptsFood(StorageKind.RICE_BIN, "minecraft:carrot", Set.of("c:foods/vegetable")));
    }

    @Test
    void jarAcceptsLiquidPlaceholders() {
        assertTrue(StorageRules.acceptsFood(StorageKind.JAR, "minecraft:honey_bottle", Set.of()));
        assertFalse(StorageRules.acceptsFood(StorageKind.JAR, "minecraft:carrot", Set.of()));
    }

    @Test
    void fishBoxAcceptsFishAndShellfishTags() {
        assertTrue(StorageRules.acceptsFood(StorageKind.FISH_BOX, "minecraft:salmon", Set.of()));
        assertTrue(StorageRules.acceptsFood(StorageKind.FISH_BOX, "whatever:modded_fish", Set.of("c:foods/raw_fish")));
        assertFalse(StorageRules.acceptsFood(StorageKind.FISH_BOX, "minecraft:wheat", Set.of("c:crops/wheat")));
    }

    @Test
    void hangingAcceptsDriedGoods() {
        assertTrue(StorageRules.acceptsFood(StorageKind.HANGING, "minecraft:dried_kelp", Set.of()));
        assertFalse(StorageRules.acceptsFood(StorageKind.HANGING, "minecraft:honey_bottle", Set.of()));
    }

    @Test
    void toolRackAcceptsOnlyTagEntries() {
        assertTrue(StorageRules.acceptsTool("minecraft:iron_sword", Set.of()));
        assertTrue(StorageRules.acceptsTool("whatever:knife", Set.of("c:knives")));
        assertTrue(StorageRules.acceptsTool("whatever:knife", Set.of("c:tools/knives")));
        assertFalse(StorageRules.acceptsTool("minecraft:dirt", Set.of()));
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
    void everyKindHasAcceptedEntriesAndPositiveValues() {
        for (StorageKind kind : StorageKind.values()) {
            assertFalse(StorageTags.acceptedEntries(kind).isEmpty());
            assertTrue(kind.capacity() > 0);
            assertTrue(kind.stageCount() > 0);
        }
        assertFalse(StorageTags.toolEntries().isEmpty());
    }

    @Test
    void acceptedEntriesUseResourceLocationOrTagSyntax() {
        for (StorageKind kind : StorageKind.values()) {
            for (String entry : StorageTags.acceptedEntries(kind)) {
                String value = entry.startsWith("#") ? entry.substring(1) : entry;
                assertTrue(value.contains(":"), entry + " is not a namespaced id");
                assertFalse(value.startsWith("rice_to_meet_you:") && !value.equals(StorageTags.RICE),
                        "must not register items that do not exist yet: " + entry);
            }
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

    @Test
    void acceptsMatchesExactIdOnlyNotTagItself() {
        List<String> entries = List.of("#c:crops", "minecraft:carrot");
        assertTrue(StorageRules.accepts("minecraft:carrot", Set.of(), entries));
        assertFalse(StorageRules.accepts("minecraft:potato", Set.of("minecraft:carrot"), entries));
    }
}
