package com.kuronami.ricetomeetyou.storage;

/**
 * 置き場が受ける物は、データパックのアイテムタグだけで決める（中身は data/rice_to_meet_you/tags/item/）。
 * 他MOD・データパックはタグに足せば受けられる。
 */
public final class StorageTags {

    public static final String HANGABLE_TOOLS = "rice_to_meet_you:hangable_tools";
    public static final String STORAGE_PREFIX = "rice_to_meet_you:storage/";

    private StorageTags() {
    }

    public static String storageTag(StorageKind kind) {
        return STORAGE_PREFIX + kind.path();
    }
}
