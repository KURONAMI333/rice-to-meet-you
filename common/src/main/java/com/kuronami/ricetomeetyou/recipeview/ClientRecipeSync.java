package com.kuronami.ricetomeetyou.recipeview;

//? if >=26.1 {
/* import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

public final class ClientRecipeSync {

    private static List<RecipeHolder<?>> recipes = List.of();

    public static void set(Collection<RecipeHolder<?>> synced) {
        recipes = List.copyOf(synced);
    }

    public static void clear() {
        recipes = List.of();
    }

    @SuppressWarnings("unchecked")
    public static <T extends Recipe<?>> List<RecipeHolder<T>> getAllOfType(RecipeType<T> type) {
        List<RecipeHolder<T>> result = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value().getType() == type) {
                result.add((RecipeHolder<T>) holder);
            }
        }
        return result;
    }

    private ClientRecipeSync() {
    }
}
*///?}
