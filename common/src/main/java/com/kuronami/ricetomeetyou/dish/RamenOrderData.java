package com.kuronami.ricetomeetyou.dish;

import java.util.Arrays;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

//? if >=1.21 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?} else {
/*// 1.20.1 は CODEC (NBT) で保持するため StreamCodec は不要。
*///?}

public record RamenOrderData(String dishId, String form, int[] values) {

    public static final Codec<RamenOrderData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("dish", "").forGetter(RamenOrderData::dishId),
            Codec.STRING.optionalFieldOf("form", "").forGetter(RamenOrderData::form),
            Codec.INT.listOf().optionalFieldOf("values", List.<Integer>of())
                    .forGetter(data -> Arrays.stream(data.values).boxed().toList())
    ).apply(instance, (dish, sheet, list) -> new RamenOrderData(
            dish, sheet, list.stream().mapToInt(Integer::intValue).toArray())));

    //? if >=1.21 {
    public static final StreamCodec<RegistryFriendlyByteBuf, RamenOrderData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);
    //?} else {
    /*// 1.20.1 は CODEC (NBT) で保持するため StreamCodec は不要。
    *///?}

    public static final RamenOrderData EMPTY = new RamenOrderData("", "", new int[0]);

    public RamenOrderData {
        dishId = dishId == null ? "" : dishId;
        form = form == null ? "" : form;
        values = OrderSheet.clampAll(form, values == null ? new int[0] : values);
    }

    public static RamenOrderData of(String dishId, String form, int[] raw) {
        return new RamenOrderData(dishId, form, raw);
    }

    public static RamenOrderData forDish(String dishId) {
        return new RamenOrderData(dishId, "", new int[0]);
    }

    @Override
    public int[] values() {
        return values.clone();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RamenOrderData data)) {
            return false;
        }
        return this.dishId.equals(data.dishId) && this.form.equals(data.form)
                && Arrays.equals(this.values, data.values);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * this.dishId.hashCode() + this.form.hashCode()) + Arrays.hashCode(this.values);
    }
}
