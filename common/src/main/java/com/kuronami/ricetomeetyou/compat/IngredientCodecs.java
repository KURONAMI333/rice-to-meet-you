//? if >=1.21 {
package com.kuronami.ricetomeetyou.compat;

import com.mojang.serialization.Codec;
import net.minecraft.world.item.crafting.Ingredient;

public final class IngredientCodecs {
    public static final Codec<Ingredient> CODEC = Ingredient.CODEC;
}
//?} else {
/*package com.kuronami.ricetomeetyou.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import net.minecraft.world.item.crafting.Ingredient;

public final class IngredientCodecs {
    public static final Codec<Ingredient> CODEC = Codec.PASSTHROUGH.comapFlatMap(
            dynamic -> DataResult.success(
                    Ingredient.fromJson(dynamic.convert(JsonOps.INSTANCE).getValue())),
            ingredient -> new Dynamic<>(JsonOps.INSTANCE, ingredient.toJson()));
}
*///?}
