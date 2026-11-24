package com.kuronami.ricetomeetyou.platform.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;

/** Block id handed to a block supplier while 26.3's DeferredRegister creates it. */
public final class PendingBlockId {

    private static final ThreadLocal<ResourceKey<Block>> CURRENT = new ThreadLocal<>();

    private PendingBlockId() {
    }

    //? if >=1.21.11 {
    /* public static void set(net.minecraft.resources.Identifier id) {
        CURRENT.set(ResourceKey.create(Registries.BLOCK, id));
    }
    *///?} else {
    public static void set(net.minecraft.resources.ResourceLocation id) {
        CURRENT.set(ResourceKey.create(Registries.BLOCK, id));
    }
    //?}

    public static ResourceKey<Block> get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
