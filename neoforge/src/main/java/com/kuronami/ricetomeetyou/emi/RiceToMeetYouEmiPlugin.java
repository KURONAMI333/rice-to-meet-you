package com.kuronami.ricetomeetyou.emi;

import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DeviceView;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.ServingView;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

/** EMI へのレシピ登録。中身は JEI と同じ RecipeViewCatalog から引く。 */
@EmiEntrypoint
public final class RiceToMeetYouEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        RecipeManager recipeManager = registry.getRecipeManager();

        for (DeviceView view : RecipeViewCatalog.deviceViews()) {
            ModEmiCategory category = new ModEmiCategory(
                    view.typeId(), EmiStacks.stack(view.catalystItemId().toString()), view.typeId().getPath());
            registry.addCategory(category);
            registry.addWorkstation(category, EmiStacks.stack(view.catalystItemId().toString()));
            RecipeType<DeviceRecipe> type = deviceType(view.typeId());
            for (RecipeHolder<DeviceRecipe> holder : recipeManager.getAllRecipesFor(type)) {
                registry.addRecipe(new DeviceEmiRecipe(category, holder, view));
            }
        }

        ModEmiCategory prepTable = new ModEmiCategory(
                PrepTableRecipe.TYPE_ID, EmiStack.of(ModItems.PREP_TABLE_ITEM.get()), "prep_table");
        registry.addCategory(prepTable);
        registry.addWorkstation(prepTable, EmiStack.of(ModItems.PREP_TABLE_ITEM.get()));
        for (RecipeHolder<PrepTableRecipe> holder
                : recipeManager.getAllRecipesFor(ModRecipes.PREP_TABLE_TYPE.get())) {
            registry.addRecipe(new PrepTableEmiRecipe(prepTable, holder));
        }

        ModEmiCategory grip = new ModEmiCategory(
                RecipeViewCatalog.GRIP_TYPE_ID, EmiStack.of(ModItems.SALMON_NIGIRI.get()), "grip");
        registry.addCategory(grip);
        for (RecipeHolder<GripRecipe> holder : recipeManager.getAllRecipesFor(ModRecipes.GRIP_TYPE.get())) {
            registry.addRecipe(new GripEmiRecipe(grip, holder));
        }

        ModEmiCategory serving = new ModEmiCategory(
                RecipeViewCatalog.SERVING_TYPE_ID, EmiStack.of(ModItems.PLATE.get()), "serving");
        registry.addCategory(serving);
        for (VesselDefinition vessel : VesselCatalog.ALL) {
            registry.addWorkstation(serving, EmiStacks.stack(vessel.id()));
        }
        for (ServingView view : RecipeViewCatalog.servingViews()) {
            registry.addRecipe(new ServingEmiRecipe(serving, view));
        }
    }

    private static RecipeType<DeviceRecipe> deviceType(ResourceLocation id) {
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
