package com.kuronami.ricetomeetyou.platform.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/** Item id handed to an item supplier while 26.3's DeferredRegister creates it. */
public final class PendingItemId {

    private static final ThreadLocal<ResourceKey<Item>> CURRENT = new ThreadLocal<>();

    private PendingItemId() {
    }

    //? if >=1.21.11 {
    /* public static void set(net.minecraft.resources.Identifier id) {
        CURRENT.set(ResourceKey.create(Registries.ITEM, id));
    }
    *///?} else {
    public static void set(net.minecraft.resources.ResourceLocation id) {
        CURRENT.set(ResourceKey.create(Registries.ITEM, id));
    }
    //?}

    public static ResourceKey<Item> get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
