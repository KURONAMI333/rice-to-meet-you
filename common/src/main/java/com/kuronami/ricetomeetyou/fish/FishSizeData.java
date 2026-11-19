package com.kuronami.ricetomeetyou.fish;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record FishSizeData(float size, FishTier tier) {

    public static final Codec<FishSizeData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.optionalFieldOf("size", 1.0f).forGetter(FishSizeData::size),
            FishTier.CODEC.optionalFieldOf("tier", FishTier.NONE).forGetter(FishSizeData::tier)
    ).apply(instance, FishSizeData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FishSizeData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public static final FishSizeData DEFAULT = new FishSizeData(1.0f, FishTier.NONE);
}
