package com.kuronami.ricetomeetyou.prep;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

//? if >=1.21 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?} else {
/*// 1.20.1 は CODEC (NBT) で保持するため StreamCodec は不要。
*///?}

public record PoisonMark(boolean poisonous) {

    public static final Codec<PoisonMark> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("poisonous", false).forGetter(PoisonMark::poisonous)
    ).apply(instance, PoisonMark::new));

    //? if >=1.21 {
    public static final StreamCodec<RegistryFriendlyByteBuf, PoisonMark> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);
    //?} else {
    /*// 1.20.1 は CODEC (NBT) で保持するため StreamCodec は不要。
    *///?}

    public static final PoisonMark DEFAULT = new PoisonMark(false);
}
