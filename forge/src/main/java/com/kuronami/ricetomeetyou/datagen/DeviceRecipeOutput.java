package com.kuronami.ricetomeetyou.datagen;

import java.util.Map;
import java.util.function.Consumer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.mojang.serialization.JsonOps;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;

interface DeviceRecipeOutput {

    void accept(ResourceLocation id, DeviceRecipe recipe, Object ignoredAdvancement);

    static DeviceRecipeOutput of(Consumer<FinishedRecipe> consumer) {
        return (id, recipe, ignoredAdvancement) -> {
            RecipeSerializer<?> serializer = recipe.getSerializer();
            ResourceLocation typeId = BuiltInRegistries.RECIPE_SERIALIZER.getKey(serializer);
            if (typeId == null) {
                throw new IllegalStateException("Unregistered recipe serializer for " + id);
            }
            if (!(serializer instanceof DeviceRecipe.Serializer deviceSerializer)) {
                throw new IllegalStateException("Unexpected recipe serializer " + typeId + " for " + id);
            }

            JsonElement encoded = deviceSerializer.codec().codec()
                    .encodeStart(JsonOps.INSTANCE, recipe)
                    .result()
                    .orElseThrow(() -> new IllegalStateException("Failed to encode recipe " + id));

            JsonObject json = new JsonObject();
            json.addProperty("type", typeId.toString());
            for (Map.Entry<String, JsonElement> entry : encoded.getAsJsonObject().entrySet()) {
                json.add(entry.getKey(), entry.getValue());
            }

            consumer.accept(new FinishedRecipe() {
                @Override
                public void serializeRecipeData(JsonObject target) {
                }

                @Override
                public JsonObject serializeRecipe() {
                    return json;
                }

                @Override
                public ResourceLocation getId() {
                    return id;
                }

                @Override
                public RecipeSerializer<?> getType() {
                    return serializer;
                }

                @Override
                public JsonObject serializeAdvancement() {
                    return null;
                }

                @Override
                public ResourceLocation getAdvancementId() {
                    return null;
                }
            });
        };
    }
}
