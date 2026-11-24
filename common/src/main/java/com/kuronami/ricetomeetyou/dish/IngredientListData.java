package com.kuronami.ricetomeetyou.dish;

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

public record IngredientListData(List<Ingredient> ingredients) {

    public static final Codec<IngredientListData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Ingredient.CODEC.listOf().optionalFieldOf("ingredients", List.of()).forGetter(IngredientListData::ingredients)
    ).apply(instance, IngredientListData::new));

    //? if >=1.21 {
    public static final StreamCodec<RegistryFriendlyByteBuf, IngredientListData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);
    //?} else {
    /*// 1.20.1 は CODEC (NBT) で保持するため StreamCodec は不要。
    *///?}

    public static final IngredientListData DEFAULT = new IngredientListData(List.of());

    public IngredientListData {
        ingredients = List.copyOf(ingredients);
    }
}
