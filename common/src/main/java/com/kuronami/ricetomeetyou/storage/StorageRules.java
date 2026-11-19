package com.kuronami.ricetomeetyou.storage;

import java.util.Collection;

public final class StorageRules {

    public static final int TOOL_RACK_CAPACITY = 4;

    private StorageRules() {
    }

    public static boolean acceptsFood(StorageKind kind, Collection<String> itemTags) {
        return itemTags.contains(StorageTags.storageTag(kind));
    }

    public static boolean acceptsTool(Collection<String> itemTags) {
        return itemTags.contains(StorageTags.HANGABLE_TOOLS);
    }

    public static boolean canInsert(String storedId, String incomingId, int storedCount, int capacity) {
        if (storedCount >= capacity) {
            return false;
        }
        return storedId == null || storedId.isEmpty() || storedId.equals(incomingId);
    }

    public static boolean canHang(int hangingCount) {
        return hangingCount < TOOL_RACK_CAPACITY;
    }

    public static int visualStage(int count, StorageKind kind) {
        if (count <= 0 || kind.stageCount() <= 0) {
            return 0;
        }
        long scaled = (long) (count - 1) * kind.stageCount();
        int stage = 1 + (int) (scaled / kind.capacity());
        return Math.min(stage, kind.stageCount());
    }
}
