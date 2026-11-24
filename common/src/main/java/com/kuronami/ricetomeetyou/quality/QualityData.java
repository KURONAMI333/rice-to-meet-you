package com.kuronami.ricetomeetyou.quality;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

//? if >=1.21 {
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
//?} else {
/*// 1.20.1 は CODEC (NBT) で保持するため StreamCodec は不要。
*///?}

public record QualityData(Quality quality) {

    public static final Codec<QualityData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Quality.CODEC.optionalFieldOf("quality", Quality.REGULAR).forGetter(QualityData::quality)
    ).apply(instance, QualityData::new));

    //? if >=1.21 {
    public static final StreamCodec<RegistryFriendlyByteBuf, QualityData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);
    //?} else {
    /*// 1.20.1 は CODEC (NBT) で保持するため StreamCodec は不要。
    *///?}

    public static final QualityData DEFAULT = new QualityData(Quality.REGULAR);
}
