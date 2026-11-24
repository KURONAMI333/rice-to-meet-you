package com.kuronami.ricetomeetyou.storage;

import com.kuronami.ricetomeetyou.shape.PlacementShape;

public enum StorageKind {
    BASKET("basket", 64, 4,
            new PlacementShape(2, 0, 2, 14, 9, 14, 4.0D / 16.0D, 4, 4, 12, 12)),
    RICE_BIN("rice_bin", 64, 4,
            new PlacementShape(0.5, 0, 0.5, 15.5, 14, 15.5, 14.0D / 16.0D, 3, 3, 13, 13)),
    JAR("jar", 16, 4,
            new PlacementShape(3, 0, 3, 13, 14, 13, 14.0D / 16.0D, 5, 5, 11, 11)),
    FISH_BOX("fish_box", 32, 4,
            new PlacementShape(1, 0, 2, 15, 6, 14, 3.0D / 16.0D, 3, 4, 13, 12)),
    HANGING("hanging", 8, 3,
            new PlacementShape(0, 0, 5, 16, 16, 11, 0.5D, 3, 8, 13, 8)),
    DISH_CABINET("dish_cabinet", 16, 5,
            new PlacementShape(1, 0, 2, 15, 16, 14, 5.0D / 16.0D, 3, 7, 13, 9));

    private final String path;
    private final int capacity;
    private final int stageCount;
    private final PlacementShape placement;

    StorageKind(String path, int capacity, int stageCount, PlacementShape placement) {
        this.path = path;
        this.capacity = capacity;
        this.stageCount = stageCount;
        this.placement = placement;
    }

    public String path() {
        return this.path;
    }

    public int capacity() {
        return this.capacity;
    }

    public int stageCount() {
        return this.stageCount;
    }

    public PlacementShape placement() {
        return this.placement;
    }

    public static StorageKind fromPath(String path) {
        for (StorageKind kind : values()) {
            if (kind.path.equals(path)) {
                return kind;
            }
        }
        throw new IllegalArgumentException("Unknown storage kind: " + path);
    }
}
