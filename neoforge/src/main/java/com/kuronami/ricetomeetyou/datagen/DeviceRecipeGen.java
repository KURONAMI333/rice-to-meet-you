package com.kuronami.ricetomeetyou.datagen;

import java.util.concurrent.CompletableFuture;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.DeviceTags;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModRecipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public final class DeviceRecipeGen extends RecipeProvider {

    public DeviceRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void buildRecipes(RecipeOutput output, HolderLookup.Provider registries) {
        output.accept(id("kamado/cooked_rice"), cookedRice(), null);
        output.accept(id("fermentation/sake"), fermentation(
                Ingredient.of(DeviceTags.RICE), 1000, 400,
                new ItemStack(ModItems.SAKE.get(), 1), true, true), null);
        output.accept(id("fermentation/vinegar"), fermentation(
                Ingredient.of(ModItems.SAKE.get()), 0, 300,
                new ItemStack(ModItems.VINEGAR.get(), 1), false, false), null);
        output.accept(id("sushi_mixing/sushi_rice"), sushiRice(), null);
    }

    private static DeviceRecipe cookedRice() {
        return new DeviceRecipe(type(DeviceKind.KAMA), ModRecipes.KAMADO_SERIALIZER.get(),
                Ingredient.of(DeviceTags.RICE), Ingredient.EMPTY,
                1000, new ItemStack(ModItems.COOKED_RICE.get(), 2), 200, false, false);
    }

    private static DeviceRecipe fermentation(Ingredient ingredient, int water, int duration, ItemStack result,
                                             boolean requiresHandWork, boolean resultCarriesQuality) {
        return new DeviceRecipe(type(DeviceKind.SHIKOMI_DARU), ModRecipes.FERMENTATION_SERIALIZER.get(),
                ingredient, Ingredient.EMPTY, water, result, duration,
                requiresHandWork, resultCarriesQuality);
    }

    private static DeviceRecipe sushiRice() {
        return new DeviceRecipe(type(DeviceKind.SUSHI_OKE), ModRecipes.SUSHI_MIXING_SERIALIZER.get(),
                Ingredient.of(ModItems.COOKED_RICE.get()), Ingredient.of(ModItems.VINEGAR.get()),
                0, new ItemStack(ModItems.SUSHI_RICE.get(), 1), 1, true, false);
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.world.item.crafting.RecipeType<DeviceRecipe> type(DeviceKind kind) {
        Object raw = net.minecraft.core.registries.BuiltInRegistries.RECIPE_TYPE.get(kind.recipeTypeId());
        return raw instanceof net.minecraft.world.item.crafting.RecipeType<?> type
                ? (net.minecraft.world.item.crafting.RecipeType<DeviceRecipe>) type : null;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, path);
    }
}
