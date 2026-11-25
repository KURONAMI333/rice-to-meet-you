package com.kuronami.ricetomeetyou.jei;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.recipeview.RecipeHolders;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog;
//? if >=26.1 {
/* import com.kuronami.ricetomeetyou.recipeview.ClientRecipeSync;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
*///?}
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
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}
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

    //? if >=26.1 {
    /* public RiceToMeetYouJeiPlugin() {
        ClientRecipeSynchronizedEvent.EVENT.register(
                (client, synced) -> ClientRecipeSync.set(synced.recipes()));
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> ClientRecipeSync.clear());
    }
    *///?}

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
        //? if >=26.1 {
        /* for (DeviceView view : RecipeViewCatalog.deviceViews()) {
            registration.addRecipes(RecipeType.createRecipeHolderType(view.typeId()),
                    recipes(deviceType(view.typeId())));
        }
        registration.addRecipes(RecipeType.createRecipeHolderType(PrepTableRecipe.TYPE_ID),
                recipes(ModRecipes.PREP_TABLE_TYPE.get()));
        registration.addRecipes(RecipeType.createRecipeHolderType(RecipeViewCatalog.GRIP_TYPE_ID),
                recipes(ModRecipes.GRIP_TYPE.get()));
        *///?} else {
        RecipeManager recipeManager = level.getRecipeManager();
        for (DeviceView view : RecipeViewCatalog.deviceViews()) {
            registration.addRecipes(holderType(view.typeId()),
                    RecipeHolders.all(recipeManager, deviceType(view.typeId())));
        }
        registration.addRecipes(holderType(PrepTableRecipe.TYPE_ID),
                RecipeHolders.all(recipeManager, ModRecipes.PREP_TABLE_TYPE.get()));
        registration.addRecipes(holderType(RecipeViewCatalog.GRIP_TYPE_ID),
                RecipeHolders.all(recipeManager, ModRecipes.GRIP_TYPE.get()));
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
            default -> throw new IllegalArgumentException("unknown device recipe type: " + id);
        };
    }
}
