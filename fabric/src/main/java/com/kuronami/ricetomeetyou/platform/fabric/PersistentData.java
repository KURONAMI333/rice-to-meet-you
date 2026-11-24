package com.kuronami.ricetomeetyou.platform.fabric;

import java.util.WeakHashMap;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** NeoForge の Entity#getPersistentData の代わり。Fabric では Entity に任意の NBT を載せられないので、実行中の保持だけを行う。 */
public final class PersistentData {

    private static final WeakHashMap<Entity, CompoundTag> DATA = new WeakHashMap<>();

    private PersistentData() {
    }

    public static CompoundTag get(Entity entity) {
        return DATA.computeIfAbsent(entity, ignored -> new CompoundTag());
    }
}
