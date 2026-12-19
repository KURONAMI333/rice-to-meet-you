package com.kuronami.ricetomeetyou.jei;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.compat.RecipeHolder;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DeviceView;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
            *///?} else {
            new ResourceLocation(RiceToMeetYou.MODID, "jei");
            //?}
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
                guiHelper.createDrawableItemLike(ModItems.SALMON_NIGIRI.get()), guiHelper));
        registration.addRecipeCategories(new ServingCategory(SERVING_TYPE,
                guiHelper.createDrawableItemLike(ModItems.PLATE.get()), guiHelper));
    }

    //? if >=26.1 {
    /* @SuppressWarnings("unchecked")
    private static <T extends net.minecraft.world.item.crafting.Recipe<?>> List<RecipeHolder<T>> recipes(
            ClientLevel level, net.minecraft.world.item.crafting.RecipeType<T> type) {
        var registry = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.RECIPE);
        List<RecipeHolder<T>> result = new ArrayList<>();
        for (net.minecraft.world.item.crafting.Recipe<?> recipe : registry) {
            if (recipe.getType() == type) {
                result.add(new RecipeHolder<T>(registry.getResourceKey(recipe).orElseThrow(), (T) recipe));
            }
        }
        return result;
    }
    *///?}

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        //? if >=26.1 {
        /* for (DeviceView view : RecipeViewCatalog.deviceViews()) {
            registration.addRecipes(holderType(view.typeId()),
                    recipes(level, deviceType(view.typeId())));
        }
        registration.addRecipes(holderType(PrepTableRecipe.TYPE_ID),
                recipes(level, ModRecipes.PREP_TABLE_TYPE.get()));
        registration.addRecipes(holderType(RecipeViewCatalog.GRIP_TYPE_ID),
                recipes(level, ModRecipes.GRIP_TYPE.get()));
        *///?} else {
        RecipeManager recipeManager = level.getRecipeManager();
        for (DeviceView view : RecipeViewCatalog.deviceViews()) {
            registration.addRecipes(holderType(view.typeId()),
                    holders(recipeManager, deviceType(view.typeId())));
        }
        registration.addRecipes(holderType(PrepTableRecipe.TYPE_ID),
                holders(recipeManager, ModRecipes.PREP_TABLE_TYPE.get()));
        registration.addRecipes(holderType(RecipeViewCatalog.GRIP_TYPE_ID),
                holders(recipeManager, ModRecipes.GRIP_TYPE.get()));
        //?}
        registration.addRecipes(SERVING_TYPE, servingDisplays());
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

    private static List<ServingDisplay> servingDisplays() {
        List<ServingDisplay> displays = new ArrayList<>();
        for (FixedDish dish : DishCatalog.FIXED) {
            String work = dish.workType() == null ? "" : dish.workType().id();
            displays.add(new ServingDisplay(dish.id(), dish.vessel(), dish.ingredients(), dish.id(), work));
        }
        displays.add(new ServingDisplay("sample/sashimi", "plate",
                List.of("rice_to_meet_you:sashimi_piece"), "rice_to_meet_you:sashimi", "cut"));
        displays.add(new ServingDisplay("sample/kaisendon", "donburi",
                List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:sashimi_piece"),
                "rice_to_meet_you:kaisendon", "cut"));
        return displays;
    }

    @SuppressWarnings("unchecked")
    private static <T> RecipeType<RecipeHolder<T>> holderType(ResourceLocation id) {
        Class<? extends RecipeHolder<T>> recipeClass =
                (Class<? extends RecipeHolder<T>>) (Class<?>) RecipeHolder.class;
        return RecipeType.create(id.getNamespace(), id.getPath(), recipeClass);
    }

    @SuppressWarnings("unchecked")
    private static <T extends net.minecraft.world.item.crafting.Recipe<?>> List<RecipeHolder<T>> holders(
            RecipeManager manager, net.minecraft.world.item.crafting.RecipeType<T> type) {
        List<RecipeHolder<T>> result = new ArrayList<>();
        manager.getRecipeIds()
                .forEach(id -> manager.byKey(id)
                        .filter(recipe -> recipe.getType() == type)
                        .ifPresent(recipe -> result.add(new RecipeHolder<T>(id, (T) recipe))));
        return result;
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
