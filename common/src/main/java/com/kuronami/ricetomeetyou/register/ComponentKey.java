package com.kuronami.ricetomeetyou.register;

import com.mojang.serialization.Codec;
//? if >=1.21 {
import net.minecraft.core.component.DataComponentType;
//?} else {
/*// 1.20.1 には DataComponentType が無く、同名の NBT キーで保持する。
*///?}

/** アイテムの付加値のキー。1.21+ は DataComponentType、1.20.1 は同名の NBT キーとして扱う。 */
public final class ComponentKey<T> {

    public final String id;
    public final Codec<T> codec;
    //? if >=1.21 {
    public final DataComponentType<T> type;

    @SuppressWarnings("unchecked")
    private ComponentKey(String id, Codec<T> codec, Object type) {
        this.id = id;
        this.codec = codec;
        this.type = (DataComponentType<T>) type;
    }
    //?} else {
    /*private ComponentKey(String id, Codec<T> codec, Object type) {
        this.id = id;
        this.codec = codec;
    }
    *///?}

    public static <T> ComponentKey<T> of(String id, Codec<T> codec, Object type) {
        return new ComponentKey<>(id, codec, type);
    }
}
