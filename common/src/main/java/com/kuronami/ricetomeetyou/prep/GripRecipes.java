package com.kuronami.ricetomeetyou.prep;

import java.util.List;

import com.kuronami.ricetomeetyou.dish.DishFood;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.platform.RecipeQueries;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}
import net.minecraft.world.level.Level;

/** 握る型の料理のレシピをデータから引き、出来の付いた料理を作る。 */
public final class GripRecipes {

    private GripRecipes() {
    }

    public static RecipeHolder<GripRecipe> find(Level level, ItemStack material, ItemStack second) {
        return find(level, material, second, ItemStack.EMPTY, ItemStack.EMPTY);
    }

    /** 道具の有無を無視して材料だけに合う握りレシピ。道具が要る料理が材料だけ合っているかを調べるのに使う。 */
    public static RecipeHolder<GripRecipe> findAny(Level level, ItemStack material, ItemStack second) {
        if (level == null) {
            return null;
        }
        for (RecipeHolder<GripRecipe> holder
                : RecipeQueries.allOf(level, ModRecipes.GRIP_TYPE.get())) {
            if (holder.value().matches(material, second)) {
                return holder;
            }
        }
        return null;
    }

    public static RecipeHolder<GripRecipe> find(Level level, ItemStack material, ItemStack second,
                                                ItemStack held, ItemStack tableTool) {
        if (level == null) {
            return null;
        }
        RecipeHolder<GripRecipe> withoutTool = null;
        for (RecipeHolder<GripRecipe> holder
                : RecipeQueries.allOf(level, ModRecipes.GRIP_TYPE.get())) {
            if (!holder.value().matches(material, second, held, tableTool)) {
                continue;
            }
            if (holder.value().needsTool()) {
                return holder;
            }
            if (withoutTool == null) {
                withoutTool = holder;
            }
        }
        return withoutTool;
    }

    public static ItemStack create(GripRecipe recipe, Quality quality) {
        return create(recipe, quality, List.of());
    }

    /** 握り型の料理を作る。載せた具の効果が決まる料理（ちらし）は具の ID を結果に写す。 */
    public static ItemStack create(GripRecipe recipe, Quality quality, List<Ingredient> ingredients) {
        ItemStack base = recipe.result();
        ItemStack result = new ItemStack(base.getItem(), base.getCount());
        if (!ingredients.isEmpty()) {
            ModDataComponents.set(result, ModDataComponents.INGREDIENTS, new IngredientListData(ingredients));
        }
        DishFood.apply(result);
        ModDataComponents.setQuality(result, quality);
        return result;
    }
}
