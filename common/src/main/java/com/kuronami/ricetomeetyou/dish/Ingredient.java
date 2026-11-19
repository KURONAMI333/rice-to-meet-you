package com.kuronami.ricetomeetyou.dish;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record Ingredient(String id) {

    public static final Codec<Ingredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("id").forGetter(Ingredient::id)
    ).apply(instance, Ingredient::new));
}
