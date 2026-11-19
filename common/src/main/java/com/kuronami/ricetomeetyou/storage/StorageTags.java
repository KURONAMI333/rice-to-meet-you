package com.kuronami.ricetomeetyou.storage;

import java.util.List;

public final class StorageTags {

    public static final String HANGABLE_TOOLS = "rice_to_meet_you:hangable_tools";
    public static final String RICE = "rice_to_meet_you:rice";
    public static final String STORAGE_PREFIX = "rice_to_meet_you:storage/";

    private StorageTags() {
    }

    public static String storageTag(StorageKind kind) {
        return STORAGE_PREFIX + kind.path();
    }

    public static List<String> acceptedEntries(StorageKind kind) {
        return switch (kind) {
            case BASKET -> List.of(
                    "#c:foods/vegetable", "#c:foods/fruit", "#c:crops", "#c:crops/cocoa_bean",
                    "minecraft:beetroot", "minecraft:carrot", "minecraft:potato",
                    "minecraft:pumpkin", "minecraft:melon_slice", "minecraft:apple");
            case RICE_BIN -> List.of(
                    "#rice_to_meet_you:rice", "#c:crops/wheat", "#c:seeds/wheat",
                    "minecraft:wheat", "minecraft:wheat_seeds");
            case JAR -> List.of(
                    "minecraft:honey_bottle", "minecraft:potion",
                    "minecraft:water_bucket", "minecraft:milk_bucket");
            case FISH_BOX -> List.of(
                    "#c:foods/raw_fish", "#c:foods/cooked_fish",
                    "minecraft:cod", "minecraft:salmon", "minecraft:tropical_fish",
                    "minecraft:pufferfish");
            case HANGING -> List.of(
                    "minecraft:dried_kelp", "#c:crops");
        };
    }

    public static List<String> toolEntries() {
        return List.of("#c:knives", "#c:tools/knives", "minecraft:iron_sword");
    }
}
