package com.kuronami.ricetomeetyou.quality;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

public record QualityData(Quality quality) {

    public static final Codec<QualityData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Quality.CODEC.optionalFieldOf("quality", Quality.REGULAR).forGetter(QualityData::quality)
    ).apply(instance, QualityData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, QualityData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public static final QualityData DEFAULT = new QualityData(Quality.REGULAR);
}
