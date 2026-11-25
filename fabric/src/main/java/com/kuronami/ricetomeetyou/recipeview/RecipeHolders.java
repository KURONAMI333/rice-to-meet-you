//? if >=1.21 {
package com.kuronami.ricetomeetyou.recipeview;

import java.util.List;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

/** レシピ種別ごとのレシピ一覧を、版ごとの持ち方の差を吸収して返す。 */
public final class RecipeHolders {
    private RecipeHolders() {
    }

    @SuppressWarnings("unchecked")
    public static <T extends Recipe<?>> List<RecipeHolder<T>> all(RecipeManager manager, RecipeType<T> type) {
        //? if >=26.1 {
        /*return (List<RecipeHolder<T>>) (List<?>) manager.getRecipes().stream()
                .filter(holder -> holder.value().getType() == type).toList();
        *///?} else {
        return (List<RecipeHolder<T>>) (List<?>) manager.getAllRecipesFor((RecipeType) type);
        //?}
    }
}
//?} else {
/*package com.kuronami.ricetomeetyou.recipeview;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import com.kuronami.ricetomeetyou.compat.RecipeHolder;

public final class RecipeHolders {
    private RecipeHolders() {
    }

    @SuppressWarnings("unchecked")
    public static <T extends Recipe<?>> List<RecipeHolder<T>> all(RecipeManager manager, RecipeType<T> type) {
        List<RecipeHolder<T>> holders = new ArrayList<>();
        for (ResourceLocation id : manager.getRecipeIds().toList()) {
            Recipe<?> recipe = manager.byKey(id).orElse(null);
            if (recipe != null && recipe.getType() == type) {
                holders.add(new RecipeHolder<>(id, (T) recipe));
            }
        }
        return holders;
    }
}
*///?}
