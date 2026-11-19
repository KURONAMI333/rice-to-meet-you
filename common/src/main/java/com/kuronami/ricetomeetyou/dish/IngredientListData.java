package com.kuronami.ricetomeetyou.dish;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record IngredientListData(List<Ingredient> ingredients) {

    public static final Codec<IngredientListData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Ingredient.CODEC.listOf().optionalFieldOf("ingredients", List.of()).forGetter(IngredientListData::ingredients)
    ).apply(instance, IngredientListData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, IngredientListData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public static final IngredientListData DEFAULT = new IngredientListData(List.of());

    public IngredientListData {
        ingredients = List.copyOf(ingredients);
    }
}
