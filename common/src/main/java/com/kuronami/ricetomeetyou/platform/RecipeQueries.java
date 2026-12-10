package com.kuronami.ricetomeetyou.platform;

import java.util.List;

import net.minecraft.world.item.crafting.Recipe;
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import net.minecraft.world.Container;
import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
//? if >=26.1 {
/*import net.minecraft.world.item.crafting.RecipeManager;
import com.kuronami.ricetomeetyou.recipeview.ClientRecipeSync;
*///?}

/** Lists every registered recipe of a type, independent of the recipe-manager API change. */
public final class RecipeQueries {

    private RecipeQueries() {
    }

    /**
     * レシピ一覧の世代を表す印。データパックの再読込でレシピが入れ替わると別の物になるので、
     * 呼び出し側は前回の印と比べて照合結果を捨てる（同一なら同じレシピ一覧）。
     */
    public static Object token(Level level) {
        //? if >=26.1 {
        /*return level.recipeAccess();
        *///?} else {
        return level.getRecipeManager();
        //?}
    }

    //? if >=1.21 {
    @SuppressWarnings("unchecked")
    public static <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> allOf(Level level, RecipeType<T> type) {
        //? if >=26.1 {
        /*if (level.isClientSide()) {
            return ClientRecipeSync.getAllOfType(type);
        }
        RecipeManager manager = (RecipeManager) level.recipeAccess();
        return manager.getRecipes().stream()
                .filter(holder -> holder.value().getType() == type)
                .map(holder -> (RecipeHolder<T>) holder)
                .toList();
        *///?} else {
        return (List<RecipeHolder<T>>) (List<?>) level.getRecipeManager().getAllRecipesFor(type);
        //?}
    }
    //?} else {
    /*@SuppressWarnings("unchecked")
    public static <I extends Container, T extends Recipe<I>> List<RecipeHolder<T>> allOf(Level level, RecipeType<T> type) {
        var manager = level.getRecipeManager();
        return manager.getRecipeIds()
                .map(id -> new RecipeHolder<T>(id, (T) manager.byKey(id).orElseThrow()))
                .filter(holder -> holder.value().getType() == type)
                .toList();
    }
    *///?}
}
