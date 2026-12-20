package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.recipe.DyedWoolFurnitureRecipe;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class ModRecipes {

    public static final RegistrationProvider<RecipeType<?>> RECIPE_TYPES =
            RegistrationProvider.get(Registries.RECIPE_TYPE, RiceToMeetYou.MODID);
    public static final RegistrationProvider<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            RegistrationProvider.get(Registries.RECIPE_SERIALIZER, RiceToMeetYou.MODID);

    public static final RegistryHolder<RecipeType<DeviceRecipe>> KAMADO_TYPE = recipeType("kamado");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> FERMENTATION_TYPE = recipeType("fermentation");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> SUSHI_MIXING_TYPE = recipeType("sushi_mixing");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> POT_TYPE = recipeType("pot");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> PAN_TYPE = recipeType("pan");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> TAKOYAKI_TYPE = recipeType("takoyaki");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> FRYER_TYPE = recipeType("fryer");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> GRILL_TYPE = recipeType("grill");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> GRINDING_TYPE = recipeType("grinding");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> DRYING_TYPE = recipeType("drying");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> STEAMING_TYPE = recipeType("steaming");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> POUNDING_TYPE = recipeType("pounding");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> SHAVING_TYPE = recipeType("shaving");
    public static final RegistryHolder<RecipeType<DeviceRecipe>> TAIYAKI_TYPE = recipeType("taiyaki");
    public static final RegistryHolder<RecipeType<PrepTableRecipe>> PREP_TABLE_TYPE =
            RECIPE_TYPES.register("prep_table", () -> new RecipeType<PrepTableRecipe>() {
            });
    public static final RegistryHolder<RecipeType<GripRecipe>> GRIP_TYPE =
            RECIPE_TYPES.register("grip", () -> new RecipeType<GripRecipe>() {
            });

    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> KAMADO_SERIALIZER =
            serializer("kamado", KAMADO_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> FERMENTATION_SERIALIZER =
            serializer("fermentation", FERMENTATION_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> SUSHI_MIXING_SERIALIZER =
            serializer("sushi_mixing", SUSHI_MIXING_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> POT_SERIALIZER =
            serializer("pot", POT_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> PAN_SERIALIZER =
            serializer("pan", PAN_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> TAKOYAKI_SERIALIZER =
            serializer("takoyaki", TAKOYAKI_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> FRYER_SERIALIZER =
            serializer("fryer", FRYER_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> GRILL_SERIALIZER =
            serializer("grill", GRILL_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> GRINDING_SERIALIZER =
            serializer("grinding", GRINDING_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> DRYING_SERIALIZER =
            serializer("drying", DRYING_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> STEAMING_SERIALIZER =
            serializer("steaming", STEAMING_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> POUNDING_SERIALIZER =
            serializer("pounding", POUNDING_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> SHAVING_SERIALIZER =
            serializer("shaving", SHAVING_TYPE);
    public static final RegistryHolder<RecipeSerializer<DeviceRecipe>> TAIYAKI_SERIALIZER =
            serializer("taiyaki", TAIYAKI_TYPE);
    public static final RegistryHolder<RecipeSerializer<PrepTableRecipe>> PREP_TABLE_SERIALIZER =
            //? if >=1.21.11 {
            /*RECIPE_SERIALIZERS.register("prep_table",
                    () -> PrepTableRecipe.createSerializer(PREP_TABLE_TYPE.get()));
            *///?} else {
            RECIPE_SERIALIZERS.register("prep_table", () -> new PrepTableRecipe.Serializer(PREP_TABLE_TYPE.get()));
            //?}
    public static final RegistryHolder<RecipeSerializer<GripRecipe>> GRIP_SERIALIZER =
            //? if >=1.21.11 {
            /*RECIPE_SERIALIZERS.register("grip", () -> GripRecipe.createSerializer(GRIP_TYPE.get()));
            *///?} else {
            RECIPE_SERIALIZERS.register("grip", () -> new GripRecipe.Serializer(GRIP_TYPE.get()));
            //?}

    /** 羊毛の色を刻んで作る家具（野点傘・座布団・無地のれん・屋台・ラーメンカウンター）の定形レシピ。 */
    public static final RegistryHolder<RecipeSerializer<DyedWoolFurnitureRecipe>> DYED_WOOL_FURNITURE_SERIALIZER =
            RECIPE_SERIALIZERS.register(DyedWoolFurnitureRecipe.NAME, () -> DyedWoolFurnitureRecipe.SERIALIZER);

    private static RegistryHolder<RecipeType<DeviceRecipe>> recipeType(String name) {
        return RECIPE_TYPES.register(name, () -> new RecipeType<DeviceRecipe>() {
        });
    }

    private static RegistryHolder<RecipeSerializer<DeviceRecipe>> serializer(
            String name, RegistryHolder<RecipeType<DeviceRecipe>> type) {
        //? if >=1.21.11 {
        /*return RECIPE_SERIALIZERS.register(name, () -> DeviceRecipe.createSerializer(type.get()));
        *///?} else {
        return RECIPE_SERIALIZERS.register(name, () -> new DeviceRecipe.Serializer(type.get()));
        //?}
    }

    private ModRecipes() {
    }

    public static void init() {
    }
}
