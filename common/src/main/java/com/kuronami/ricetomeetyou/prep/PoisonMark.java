package com.kuronami.ricetomeetyou.prep;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PoisonMark(boolean poisonous) {

    public static final Codec<PoisonMark> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("poisonous", false).forGetter(PoisonMark::poisonous)
    ).apply(instance, PoisonMark::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PoisonMark> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public static final PoisonMark DEFAULT = new PoisonMark(false);
}
