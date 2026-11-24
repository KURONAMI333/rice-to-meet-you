//? if >=1.21 {
package com.kuronami.ricetomeetyou.register;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** 1.20.1 では同名の NBT キー、1.21+ ではレジストリ登録される DataComponentType そのもの。 */
public final class ComponentKey<T> implements DataComponentType<T> {

    public final String id;
    public final Codec<T> codec;
    private final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;

    @SuppressWarnings("unchecked")
    private ComponentKey(String id, Codec<T> codec, Object streamCodec) {
        this.id = id;
        this.codec = codec;
        this.streamCodec = (StreamCodec<? super RegistryFriendlyByteBuf, T>) streamCodec;
    }

    @Override
    public Codec<T> codec() {
        return this.codec;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
        return this.streamCodec;
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean ignoreSwapAnimation() {
        return false;
    }
    *///?}

    public static <T> ComponentKey<T> of(String id, Codec<T> codec, Object streamCodec) {
        return new ComponentKey<>(id, codec, streamCodec);
    }
}
//?} else {
/*package com.kuronami.ricetomeetyou.register;

import com.mojang.serialization.Codec;

public final class ComponentKey<T> {

    public final String id;
    public final Codec<T> codec;

    private ComponentKey(String id, Codec<T> codec, Object streamCodec) {
        this.id = id;
        this.codec = codec;
    }

    public static <T> ComponentKey<T> of(String id, Codec<T> codec, Object streamCodec) {
        return new ComponentKey<>(id, codec, streamCodec);
    }
}
*///?}
