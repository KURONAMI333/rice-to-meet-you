package com.kuronami.ricetomeetyou.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.dish.CompatDishGate;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.recipeview.RecipeHolders;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog;
//? if >=26.1 {
/* import com.kuronami.ricetomeetyou.recipeview.ClientRecipeSync;
*///?}
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DeviceView;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DynamicGripView;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DynamicPrepView;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.ServingView;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
//? if >=26.1 {
/* import net.minecraft.core.registries.BuiltInRegistries;
*///?}
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
//? if >=26.1 {
/* import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;

@JeiPlugin
public final class RiceToMeetYouJeiPlugin implements IModPlugin {

    //? if >=1.21.11 {
    /* private static final Identifier UID =
    *///?} else {
    private static final ResourceLocation UID =
    //?}
            //? if >=1.21.11 {
            /* Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "jei");
            *///?} else if >=1.21 {
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "jei");
            //?} else {
            /*com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "jei");
            *///?}
    private static final RecipeType<ServingDisplay> SERVING_TYPE =
            RecipeType.create(RiceToMeetYou.MODID, "serving", ServingDisplay.class);

    @Override
    //? if >=1.21.11 {
    /* public Identifier getPluginUid() {
    *///?} else {
    public ResourceLocation getPluginUid() {
    //?}
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        for (DeviceView view : RecipeViewCatalog.deviceViews()) {
            Item catalyst = JeiItems.item(view.catalystItemId().toString());
            registration.addRecipeCategories(new DeviceRecipeCategory(
                    holderType(view.typeId()), view,
                    guiHelper.createDrawableItemLike(catalyst), guiHelper));
        }
        RecipeType<RecipeHolder<PrepTableRecipe>> prepType =
                holderType(PrepTableRecipe.TYPE_ID);
        registration.addRecipeCategories(new PrepTableCategory(prepType,
                guiHelper.createDrawableItemLike(ModItems.PREP_TABLE_ITEM.get()), guiHelper));
        RecipeType<RecipeHolder<GripRecipe>> gripType =
                holderType(RecipeViewCatalog.GRIP_TYPE_ID);
        registration.addRecipeCategories(new GripCategory(gripType,
                guiHelper.createDrawableItemLike(ModItems.PREP_TABLE_ITEM.get()), guiHelper));
        registration.addRecipeCategories(new ServingCategory(SERVING_TYPE,
                guiHelper.createDrawableItemLike(ModItems.PLATE.get()), guiHelper));
    }

    //? if >=26.1 {
    /* private static <T extends net.minecraft.world.item.crafting.Recipe<?>> List<RecipeHolder<T>> recipes(
            net.minecraft.world.item.crafting.RecipeType<T> type) {
        return ClientRecipeSync.getAllOfType(type);
    }
    *///?}

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        HolderLookup.Provider holders = level.registryAccess();
        //? if >=26.1 {
        /* for (DeviceView view : RecipeViewCatalog.deviceViews()) {
            registration.addRecipes(RecipeType.createRecipeHolderType(view.typeId()),
                    filterUnlocked(recipes(deviceType(view.typeId())), DeviceRecipe::result, holders));
        }
        List<RecipeHolder<PrepTableRecipe>> prep = new ArrayList<>(
                filterUnlocked(recipes(ModRecipes.PREP_TABLE_TYPE.get()), PrepTableRecipe::result, holders));
        prep.addAll(filterUnlocked(syntheticPrepRecipes(), PrepTableRecipe::result, holders));
        registration.addRecipes(RecipeType.createRecipeHolderType(PrepTableRecipe.TYPE_ID), prep);
        List<RecipeHolder<GripRecipe>> grip = new ArrayList<>(
                filterUnlocked(recipes(ModRecipes.GRIP_TYPE.get()), GripRecipe::result, holders));
        grip.addAll(filterUnlocked(syntheticGripRecipes(), GripRecipe::result, holders));
        registration.addRecipes(RecipeType.createRecipeHolderType(RecipeViewCatalog.GRIP_TYPE_ID), grip);
        *///?} else {
        RecipeManager recipeManager = level.getRecipeManager();
        for (DeviceView view : RecipeViewCatalog.deviceViews()) {
            registration.addRecipes(holderType(view.typeId()),
                    filterUnlocked(RecipeHolders.all(recipeManager, deviceType(view.typeId())),
                            DeviceRecipe::result, holders));
        }
        List<RecipeHolder<PrepTableRecipe>> prep = new ArrayList<>(
                filterUnlocked(RecipeHolders.all(recipeManager, ModRecipes.PREP_TABLE_TYPE.get()),
                        PrepTableRecipe::result, holders));
        prep.addAll(filterUnlocked(syntheticPrepRecipes(), PrepTableRecipe::result, holders));
        registration.addRecipes(holderType(PrepTableRecipe.TYPE_ID), prep);
        List<RecipeHolder<GripRecipe>> grip = new ArrayList<>(
                filterUnlocked(RecipeHolders.all(recipeManager, ModRecipes.GRIP_TYPE.get()),
                        GripRecipe::result, holders));
        grip.addAll(filterUnlocked(syntheticGripRecipes(), GripRecipe::result, holders));
        registration.addRecipes(holderType(RecipeViewCatalog.GRIP_TYPE_ID), grip);
        //?}

        registration.addRecipes(SERVING_TYPE, servingDisplays(holders));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        List<ItemStack> locked = CompatDishGate.lockedStacks(level.registryAccess());
        if (locked.isEmpty()) {
            return;
        }
        java.util.Set<net.minecraft.world.item.Item> present = new java.util.HashSet<>();
        for (ItemStack existing : jeiRuntime.getIngredientManager().getAllIngredients(VanillaTypes.ITEM_STACK)) {
            present.add(existing.getItem());
        }
        List<ItemStack> toRemove = new ArrayList<>();
        for (ItemStack stack : locked) {
            if (present.contains(stack.getItem())) {
                toRemove.add(stack);
            }
        }
        if (!toRemove.isEmpty()) {
            jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, toRemove);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (DeviceView view : RecipeViewCatalog.deviceViews()) {
            registration.addRecipeCatalyst(new ItemStack(JeiItems.item(view.catalystItemId().toString())),
                    holderType(view.typeId()));
        }
        registration.addRecipeCatalyst(new ItemStack(ModItems.PREP_TABLE_ITEM.get()),
                holderType(PrepTableRecipe.TYPE_ID));
        registration.addRecipeCatalyst(new ItemStack(ModItems.PREP_TABLE_ITEM.get()),
                holderType(RecipeViewCatalog.GRIP_TYPE_ID));
        for (com.kuronami.ricetomeetyou.serving.VesselDefinition vessel
                : VesselCatalog.ALL) {
            registration.addRecipeCatalyst(new ItemStack(JeiItems.item(vessel.id())), SERVING_TYPE);
        }
    }

    private static <T extends net.minecraft.world.item.crafting.Recipe<?>> List<RecipeHolder<T>> filterUnlocked(
            List<RecipeHolder<T>> source, Function<T, ItemStack> resultOf, HolderLookup.Provider holders) {
        List<RecipeHolder<T>> filtered = new ArrayList<>(source.size());
        for (RecipeHolder<T> holder : source) {
            if (CompatDishGate.isRecipeResultUnlocked(resultOf.apply(holder.value()), holders)) {
                filtered.add(holder);
            }
        }
        return filtered;
    }

    private static List<ServingDisplay> servingDisplays(HolderLookup.Provider holders) {
        List<ServingDisplay> displays = new ArrayList<>();
        for (ServingView view : RecipeViewCatalog.servingViews()) {
            if (!CompatDishGate.isUnlocked(view.resultId(), holders)) {
                continue;
            }
            displays.add(new ServingDisplay(view.id(), view.vesselId(), view.ingredientIds(),
                    view.resultId(), view.workId()));
        }
        return displays;
    }

    private static ItemStack itemStack(String id, int count) {
        return new ItemStack(JeiItems.item(id), count);
    }

    private static Ingredient tagIngredient(String tagId) {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, RL.of(tagId));
        //? if >=26.1 {
        /* return Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(tag));
        *///?} else {
        return Ingredient.of(tag);
        //?}
    }

    //? if >=26.1 {
    /* private static List<RecipeHolder<PrepTableRecipe>> syntheticPrepRecipes() {
        List<RecipeHolder<PrepTableRecipe>> holders = new ArrayList<>();
        for (DynamicPrepView view : RecipeViewCatalog.dynamicPrepViews()) {
            PrepTableRecipe recipe = new PrepTableRecipe(
                    ModRecipes.PREP_TABLE_TYPE.get(), ModRecipes.PREP_TABLE_SERIALIZER.get(),
                    Ingredient.of(JeiItems.item(view.inputId())), RL.of(view.toolTagId()), null, 1,
                    itemStack(view.resultId(), view.resultCount()),
                    view.byproductId().isEmpty() ? ItemStack.EMPTY : itemStack(view.byproductId(), 1));
            holders.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE,
                    RL.of(RiceToMeetYou.MODID, "jei/prep/" + view.id())), recipe));
        }
        return holders;
    }

    private static List<RecipeHolder<GripRecipe>> syntheticGripRecipes() {
        List<RecipeHolder<GripRecipe>> holders = new ArrayList<>();
        for (DynamicGripView view : RecipeViewCatalog.dynamicGripViews()) {
            GripRecipe recipe = new GripRecipe(
                    ModRecipes.GRIP_TYPE.get(), ModRecipes.GRIP_SERIALIZER.get(),
                    tagIngredient(view.firstTagId()), Ingredient.of(JeiItems.item(view.secondItemId())),
                    1, itemStack(view.resultId(), 1), false);
            holders.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE,
                    RL.of(RiceToMeetYou.MODID, "jei/grip/" + view.id())), recipe));
        }
        return holders;
    }
    *///?} else {
    private static List<RecipeHolder<PrepTableRecipe>> syntheticPrepRecipes() {
        List<RecipeHolder<PrepTableRecipe>> holders = new ArrayList<>();
        for (DynamicPrepView view : RecipeViewCatalog.dynamicPrepViews()) {
            PrepTableRecipe recipe = new PrepTableRecipe(
                    ModRecipes.PREP_TABLE_TYPE.get(), ModRecipes.PREP_TABLE_SERIALIZER.get(),
                    Ingredient.of(JeiItems.item(view.inputId())), RL.of(view.toolTagId()), null, 1,
                    itemStack(view.resultId(), view.resultCount()),
                    view.byproductId().isEmpty() ? ItemStack.EMPTY : itemStack(view.byproductId(), 1));
            holders.add(new RecipeHolder<>(RL.of(RiceToMeetYou.MODID, "jei/prep/" + view.id()), recipe));
        }
        return holders;
    }

    private static List<RecipeHolder<GripRecipe>> syntheticGripRecipes() {
        List<RecipeHolder<GripRecipe>> holders = new ArrayList<>();
        for (DynamicGripView view : RecipeViewCatalog.dynamicGripViews()) {
            GripRecipe recipe = new GripRecipe(
                    ModRecipes.GRIP_TYPE.get(), ModRecipes.GRIP_SERIALIZER.get(),
                    tagIngredient(view.firstTagId()), Ingredient.of(JeiItems.item(view.secondItemId())),
                    1, itemStack(view.resultId(), 1), false);
            holders.add(new RecipeHolder<>(RL.of(RiceToMeetYou.MODID, "jei/grip/" + view.id()), recipe));
        }
        return holders;
    }
    //?}

    /**
     * JEI 側のレシピ種別を作る。1.21 以降はレシピを包む型、1.20.1 はレシピそのものの型で登録する。
     */
    @SuppressWarnings("unchecked")
    //? if >=1.21.11 {
    /*private static <T extends net.minecraft.world.item.crafting.Recipe<?>> RecipeType<RecipeHolder<T>> holderType(
            Identifier id) {
    *///?} else {
    private static <T extends net.minecraft.world.item.crafting.Recipe<?>> RecipeType<RecipeHolder<T>> holderType(
            ResourceLocation id) {
    //?}
        //? if >=1.21 {
        return RecipeType.createRecipeHolderType(id);
        //?} else {
        /*return new RecipeType<>(id, (Class) RecipeHolder.class);
        *///?}
    }

    //? if >=1.21.11 {
    /* private static net.minecraft.world.item.crafting.RecipeType<DeviceRecipe> deviceType(Identifier id) {
    *///?} else {

    private static net.minecraft.world.item.crafting.RecipeType<DeviceRecipe> deviceType(ResourceLocation id) {
    //?}
        return switch (id.getPath()) {
            case "kamado" -> ModRecipes.KAMADO_TYPE.get();
            case "fermentation" -> ModRecipes.FERMENTATION_TYPE.get();
            case "sushi_mixing" -> ModRecipes.SUSHI_MIXING_TYPE.get();
            case "pot" -> ModRecipes.POT_TYPE.get();
            case "pan" -> ModRecipes.PAN_TYPE.get();
            case "takoyaki" -> ModRecipes.TAKOYAKI_TYPE.get();
            case "fryer" -> ModRecipes.FRYER_TYPE.get();
            case "grill" -> ModRecipes.GRILL_TYPE.get();
            case "grinding" -> ModRecipes.GRINDING_TYPE.get();
            case "drying" -> ModRecipes.DRYING_TYPE.get();
            case "steaming" -> ModRecipes.STEAMING_TYPE.get();
            case "pounding" -> ModRecipes.POUNDING_TYPE.get();
            case "shaving" -> ModRecipes.SHAVING_TYPE.get();
            case "taiyaki" -> ModRecipes.TAIYAKI_TYPE.get();
            default -> throw new IllegalArgumentException("unknown device recipe type: " + id);
        };
    }
}
