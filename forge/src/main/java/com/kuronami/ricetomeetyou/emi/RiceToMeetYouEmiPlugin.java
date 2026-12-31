package com.kuronami.ricetomeetyou.emi;

import java.util.LinkedHashMap;
import java.util.Map;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.compat.RecipeHolder;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.dish.CompatDishGate;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DeviceView;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DynamicGripView;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DynamicPrepView;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.ServingView;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

/** EMI へのレシピ登録。中身は JEI と同じ RecipeViewCatalog から引く。 */
@EmiEntrypoint
public final class RiceToMeetYouEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        RecipeManager recipeManager = registry.getRecipeManager();
        ClientLevel level = Minecraft.getInstance().level;
        HolderLookup.Provider holders = level == null ? null : level.registryAccess();

        for (DeviceView view : RecipeViewCatalog.deviceViews()) {
            // 器具を足した時に、EMI の登録全体を落とさない。対応するレシピ種別が無い種別だけを飛ばす。
            RecipeType<DeviceRecipe> type = deviceType(view.typeId());
            if (type == null) {
                RiceToMeetYou.LOGGER.warn("No recipe type is registered for {}; skipping its EMI category",
                        view.typeId());
                continue;
            }
            ModEmiCategory category = new ModEmiCategory(
                    view.typeId(), EmiStacks.stack(view.catalystItemId().toString()), view.typeId().getPath());
            registry.addCategory(category);
            registry.addWorkstation(category, EmiStacks.stack(view.catalystItemId().toString()));
            recipesOf(recipeManager, type).forEach((id, recipe) -> {
                if (CompatDishGate.isRecipeResultUnlocked(recipe.result(), holders)) {
                    registry.addRecipe(new DeviceEmiRecipe(category, new RecipeHolder<>(id, recipe), view));
                }
            });
        }

        ModEmiCategory prepTable = new ModEmiCategory(
                PrepTableRecipe.TYPE_ID, EmiStack.of(ModItems.PREP_TABLE_ITEM.get()), "prep_table");
        registry.addCategory(prepTable);
        registry.addWorkstation(prepTable, EmiStack.of(ModItems.PREP_TABLE_ITEM.get()));
        recipesOf(recipeManager, ModRecipes.PREP_TABLE_TYPE.get()).forEach((id, recipe) -> {
            if (CompatDishGate.isRecipeResultUnlocked(recipe.result(), holders)) {
                registry.addRecipe(new PrepTableEmiRecipe(prepTable, new RecipeHolder<>(id, recipe)));
            }
        });
        for (DynamicPrepView view : RecipeViewCatalog.dynamicPrepViews()) {
            if (!CompatDishGate.isUnlocked(view.resultId(), holders)) {
                continue;
            }
            PrepTableRecipe recipe = new PrepTableRecipe(
                    ModRecipes.PREP_TABLE_TYPE.get(), ModRecipes.PREP_TABLE_SERIALIZER.get(),
                    Ingredient.of(EmiStacks.item(view.inputId())), RL.of(view.toolTagId()), null, 1,
                    new ItemStack(EmiStacks.item(view.resultId()), view.resultCount()),
                    view.byproductId().isEmpty() ? ItemStack.EMPTY
                            : new ItemStack(EmiStacks.item(view.byproductId()), 1));
            registry.addRecipe(new PrepTableEmiRecipe(prepTable, new RecipeHolder<>(
                    RL.of(RiceToMeetYou.MODID, "/prep/" + view.id()), recipe)));
        }

        ModEmiCategory grip = new ModEmiCategory(
                RecipeViewCatalog.GRIP_TYPE_ID, EmiStack.of(ModItems.PREP_TABLE_ITEM.get()), "grip");
        registry.addCategory(grip);
        registry.addWorkstation(grip, EmiStack.of(ModItems.PREP_TABLE_ITEM.get()));
        recipesOf(recipeManager, ModRecipes.GRIP_TYPE.get()).forEach((id, recipe) -> {
            if (CompatDishGate.isRecipeResultUnlocked(recipe.result(), holders)) {
                registry.addRecipe(new GripEmiRecipe(grip, new RecipeHolder<>(id, recipe)));
            }
        });
        for (DynamicGripView view : RecipeViewCatalog.dynamicGripViews()) {
            if (!CompatDishGate.isUnlocked(view.resultId(), holders)) {
                continue;
            }
            GripRecipe recipe = new GripRecipe(
                    ModRecipes.GRIP_TYPE.get(), ModRecipes.GRIP_SERIALIZER.get(),
                    tagIngredient(view.firstTagId()), Ingredient.of(EmiStacks.item(view.secondItemId())),
                    1, new ItemStack(EmiStacks.item(view.resultId()), 1), false);
            registry.addRecipe(new GripEmiRecipe(grip, new RecipeHolder<>(
                    RL.of(RiceToMeetYou.MODID, "/grip/" + view.id()), recipe)));
        }

        ModEmiCategory serving = new ModEmiCategory(
                RecipeViewCatalog.SERVING_TYPE_ID, EmiStack.of(ModItems.PLATE.get()), "serving");
        registry.addCategory(serving);
        for (VesselDefinition vessel : VesselCatalog.ALL) {
            registry.addWorkstation(serving, EmiStacks.stack(vessel.id()));
        }
        for (ServingView view : RecipeViewCatalog.servingViews()) {
            if (!CompatDishGate.isUnlocked(view.resultId(), holders)) {
                continue;
            }
            registry.addRecipe(new ServingEmiRecipe(serving, view));
        }

        for (ItemStack locked : CompatDishGate.lockedStacks(holders)) {
            registry.removeEmiStacks(EmiStack.of(locked));
        }
    }

    private static Ingredient tagIngredient(String tagId) {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, RL.of(tagId));
        return Ingredient.of(tag);
    }

    /** 1.20.1 の {@link RecipeManager} は id 付きのレシピを返さないため、id を引き直して包む。 */
    @SuppressWarnings("unchecked")
    private static <T extends Recipe<?>> Map<ResourceLocation, T> recipesOf(
            RecipeManager manager, RecipeType<T> type) {
        Map<ResourceLocation, T> found = new LinkedHashMap<>();
        manager.getRecipeIds().forEach(id -> manager.byKey(id)
                .filter(recipe -> recipe.getType() == type)
                .ifPresent(recipe -> found.put(id, (T) recipe)));
        return found;
    }

    /** 器具のレシピ種別を、レシピ種別の ID から登録済みの物で引く（{@code DeviceBlockEntity#recipeType} と同じ）。 */
    @SuppressWarnings("unchecked")
    //? if >=1.21.11 {
    /* private static RecipeType<DeviceRecipe> deviceType(Identifier id) {
    *///?} else {
    private static RecipeType<DeviceRecipe> deviceType(ResourceLocation id) {
    //?}
        Object raw = BuiltInRegistries.RECIPE_TYPE.get(id);
        return raw instanceof RecipeType<?> type ? (RecipeType<DeviceRecipe>) type : null;
    }
}
