package com.kuronami.ricetomeetyou.datagen;

import java.util.concurrent.CompletableFuture;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.DeviceTags;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public final class DeviceRecipeGen extends RecipeProvider {

    public DeviceRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void buildRecipes(RecipeOutput output, HolderLookup.Provider registries) {
        output.accept(id("kamado/cooked_rice"), cookedRice(), null);
        output.accept(id("kamado/salt"), salt(), null);
        output.accept(id("fermentation/sake"), fermentation(
                Ingredient.of(DeviceTags.RICE), 1000, 400,
                stack(ModItems.SAKE.get(), 1), true, true), null);
        output.accept(id("fermentation/vinegar"), fermentation(
                Ingredient.of(ModItems.SAKE.get()), 0, 300,
                stack(ModItems.VINEGAR.get(), 1), false, false), null);
        output.accept(id("fermentation/bean_sprouts"), fermentation(
                Ingredient.of(DeviceTags.DRIED_SOYBEAN), 1000, 2400,
                stack(ModItems.BEAN_SPROUTS.get(), 1), false, false), null);
        output.accept(id("fermentation/salted_soybeans"), fermentation(
                Ingredient.of(DeviceTags.DRIED_SOYBEAN), Ingredient.of(ModItems.SALT.get()), 0, 1200,
                stack(ModItems.SALTED_SOYBEANS.get(), 1), false, false), null);
        output.accept(id("fermentation/soy_sauce"), fermentation(
                Ingredient.of(DeviceTags.SALTED_SOYBEANS), Ingredient.of(DeviceTags.WHEAT), 0, 3600,
                stack(ModItems.SOY_SAUCE.get(), 1), false, false), null);
        output.accept(id("fermentation/miso"), fermentation(
                Ingredient.of(DeviceTags.SALTED_SOYBEANS), Ingredient.of(DeviceTags.RICE), 0, 3600,
                stack(ModItems.MISO.get(), 1), false, false), null);
        output.accept(id("fermentation/red_ginger"), fermentation(
                Ingredient.of(ModCrops.produce("ginger")), Ingredient.of(ModItems.VINEGAR.get()), 0, 1800,
                stack(ModItems.RED_GINGER.get(), 1), false, false), null);
        output.accept(id("sushi_mixing/sushi_rice"), sushiRice(), null);

        output.accept(id("grinding/wheat_flour"), grinding(
                Ingredient.of(DeviceTags.WHEAT), stack(ModItems.WHEAT_FLOUR.get(), 1)), null);
        output.accept(id("grinding/rice_flour"), grinding(
                Ingredient.of(DeviceTags.RICE), stack(ModItems.RICE_FLOUR.get(), 1)), null);
        output.accept(id("grinding/matcha_powder"), grinding(
                Ingredient.of(DeviceTags.DRIED_TEA_LEAVES), stack(ModItems.MATCHA_POWDER.get(), 1)), null);
        output.accept(id("grinding/soybean_oil"), grinding(
                Ingredient.of(DeviceTags.DRIED_SOYBEAN), stack(ModItems.SOYBEAN_OIL.get(), 1)), null);

        output.accept(id("drying/dried_soybean"), drying(
                Ingredient.of(DeviceTags.EDAMAME), stack(ModItems.DRIED_SOYBEAN.get(), 1)), null);
        output.accept(id("drying/nori"), drying(
                Ingredient.of(ModItems.AMANORI.get()), stack(ModItems.NORI.get(), 1)), null);
        output.accept(id("drying/tea_leaves"), drying(
                Ingredient.of(ModItems.STEAMED_TEA.get()), stack(ModItems.DRIED_TEA_LEAVES.get(), 1)), null);

        output.accept(id("pot/dashi"), new DeviceRecipe(type(DeviceKind.POT), ModRecipes.POT_SERIALIZER.get(),
                Ingredient.of(DeviceTags.DRIED_KELP), Ingredient.of(DeviceTags.KATSUOBUSHI),
                1000, stack(ModItems.DASHI.get(), 8), 600, false, false), null);
        output.accept(id("pot/tsuyu_base"), new DeviceRecipe(type(DeviceKind.POT), ModRecipes.POT_SERIALIZER.get(),
                Ingredient.of(ModItems.DASHI.get()), Ingredient.of(ModItems.SOY_SAUCE.get()),
                0, stack(ModItems.TSUYU_BASE.get(), 1), 400, false, false), null);
        output.accept(id("pot/tsuyu"), new DeviceRecipe(type(DeviceKind.POT), ModRecipes.POT_SERIALIZER.get(),
                Ingredient.of(DeviceTags.TSUYU_BASE), Ingredient.of(DeviceTags.SUGAR),
                0, stack(ModItems.TSUYU.get(), 1), 400, false, false), null);
        output.accept(id("pot/sauce"), new DeviceRecipe(type(DeviceKind.POT), ModRecipes.POT_SERIALIZER.get(),
                Ingredient.of(ModItems.SOY_SAUCE.get()), Ingredient.of(DeviceTags.SUGAR),
                0, stack(ModItems.SAUCE.get(), 1), 400, false, false), null);
        output.accept(id("pot/tonkotsu_broth"), new DeviceRecipe(type(DeviceKind.POT), ModRecipes.POT_SERIALIZER.get(),
                Ingredient.of(DeviceTags.PORK), Ingredient.EMPTY,
                1000, stack(ModItems.TONKOTSU_BROTH.get(), 1), 4800, false, false), null);
        output.accept(id("pot/chashu"), new DeviceRecipe(type(DeviceKind.POT), ModRecipes.POT_SERIALIZER.get(),
                Ingredient.of(DeviceTags.PORK), Ingredient.of(ModItems.SOY_SAUCE.get()),
                500, stack(ModItems.CHASHU.get(), 1), 1200, false, false), null);
        output.accept(id("pot/adzuki_paste"), new DeviceRecipe(type(DeviceKind.POT), ModRecipes.POT_SERIALIZER.get(),
                Ingredient.of(ModCrops.produce("adzuki")), Ingredient.of(DeviceTags.SUGAR),
                500, stack(ModItems.ADZUKI_PASTE.get(), 1), 900, false, false), null);

        output.accept(id("steaming/steamed_glutinous_rice"), new DeviceRecipe(
                type(DeviceKind.STEAMER), ModRecipes.STEAMING_SERIALIZER.get(),
                Ingredient.of(ModCrops.produce("glutinous_rice")), Ingredient.EMPTY,
                1000, stack(ModItems.STEAMED_GLUTINOUS_RICE.get(), 1), 600, false, false), null);
        output.accept(id("steaming/steamed_tea"), new DeviceRecipe(
                type(DeviceKind.STEAMER), ModRecipes.STEAMING_SERIALIZER.get(),
                Ingredient.of(ModCrops.produce("tea")), Ingredient.EMPTY,
                500, stack(ModItems.STEAMED_TEA.get(), 1), 200, false, false), null);
        output.accept(id("pounding/mochi"), new DeviceRecipe(type(DeviceKind.MORTAR),
                ModRecipes.POUNDING_SERIALIZER.get(),
                Ingredient.of(DeviceTags.STEAMED_GLUTINOUS_RICE), Ingredient.EMPTY,
                0, stack(ModItems.MOCHI.get(), 1), 300, true, true), null);
        output.accept(id("grill/grilled_salmon"), new DeviceRecipe(type(DeviceKind.GRILL),
                ModRecipes.GRILL_SERIALIZER.get(),
                Ingredient.of(DeviceTags.SALMON), Ingredient.EMPTY,
                0, stack(ModItems.GRILLED_SALMON.get(), 1), 300, true, false), null);
        output.accept(id("fryer/oil"), new DeviceRecipe(type(DeviceKind.FRYER),
                ModRecipes.FRYER_SERIALIZER.get(),
                Ingredient.of(ModItems.SOYBEAN_OIL.get()), Ingredient.EMPTY,
                1000, oilId(), stack(ModItems.SOYBEAN_OIL.get(), 1), 1, false, false), null);
    }

    private static ItemStack stack(net.minecraft.world.level.ItemLike item, int count) {
        return new ItemStack(item.asItem(), count);
    }

    private static DeviceRecipe cookedRice() {
        return new DeviceRecipe(type(DeviceKind.KAMA), ModRecipes.KAMADO_SERIALIZER.get(),
                Ingredient.of(DeviceTags.RICE), Ingredient.EMPTY,
                1000, stack(ModItems.COOKED_RICE.get(), 2), 200, false, false);
    }

    private static DeviceRecipe salt() {
        return new DeviceRecipe(type(DeviceKind.KAMA), ModRecipes.KAMADO_SERIALIZER.get(),
                Ingredient.of(Items.WATER_BUCKET), Ingredient.EMPTY,
                0, stack(ModItems.SALT.get(), 1), 200, false, false);
    }

    private static DeviceRecipe fermentation(Ingredient ingredient, int water, int duration, ItemStack result,
                                              boolean requiresHandWork, boolean resultCarriesQuality) {
        return fermentation(ingredient, Ingredient.EMPTY, water, duration, result,
                requiresHandWork, resultCarriesQuality);
    }

    private static DeviceRecipe fermentation(Ingredient ingredient, Ingredient secondary, int water, int duration,
                                              ItemStack result, boolean requiresHandWork,
                                              boolean resultCarriesQuality) {
        return new DeviceRecipe(type(DeviceKind.SHIKOMI_DARU), ModRecipes.FERMENTATION_SERIALIZER.get(),
                ingredient, secondary, water, result, duration, requiresHandWork, resultCarriesQuality);
    }

    private static DeviceRecipe grinding(Ingredient ingredient, ItemStack result) {
        return new DeviceRecipe(type(DeviceKind.STONE_MILL), ModRecipes.GRINDING_SERIALIZER.get(),
                ingredient, Ingredient.EMPTY, 0, result, 200, true, false);
    }

    private static DeviceRecipe drying(Ingredient ingredient, ItemStack result) {
        return new DeviceRecipe(type(DeviceKind.DRYING_BASKET), ModRecipes.DRYING_SERIALIZER.get(),
                ingredient, Ingredient.EMPTY, 0, result, 600, false, false);
    }

    private static DeviceRecipe sushiRice() {
        return new DeviceRecipe(type(DeviceKind.SUSHI_OKE), ModRecipes.SUSHI_MIXING_SERIALIZER.get(),
                Ingredient.of(ModItems.COOKED_RICE.get()), Ingredient.of(ModItems.VINEGAR.get()),
                0, stack(ModItems.SUSHI_RICE.get(), 1), 1, true, false);
    }

    static ResourceLocation oilId() {
        return ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "soybean_oil");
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
