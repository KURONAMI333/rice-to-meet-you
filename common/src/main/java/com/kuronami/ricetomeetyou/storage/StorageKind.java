package com.kuronami.ricetomeetyou.storage;

public enum StorageKind {
    BASKET("basket", 64, 4),
    RICE_BIN("rice_bin", 64, 4),
    JAR("jar", 16, 4),
    FISH_BOX("fish_box", 32, 4),
    HANGING("hanging", 8, 3);

    private final String path;
    private final int capacity;
    private final int stageCount;

    StorageKind(String path, int capacity, int stageCount) {
        this.path = path;
        this.capacity = capacity;
        this.stageCount = stageCount;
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

    public static StorageKind fromPath(String path) {
        for (StorageKind kind : values()) {
            if (kind.path.equals(path)) {
                return kind;
            }
        }
        throw new IllegalArgumentException("Unknown storage kind: " + path);
    }
}
