package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.dish.DishFood;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModRecipes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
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
                : level.getRecipeManager().getAllRecipesFor(ModRecipes.GRIP_TYPE.get())) {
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
                : level.getRecipeManager().getAllRecipesFor(ModRecipes.GRIP_TYPE.get())) {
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
        ItemStack base = recipe.result();
        String id = BuiltInRegistries.ITEM.getKey(base.getItem()).toString();
        Item item = base.getItem();
        if (quality == Quality.POOR) {
            Item broken = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id + "_broken"));
            if (broken != net.minecraft.world.item.Items.AIR) {
                item = broken;
            }
        }
        ItemStack result = new ItemStack(item, base.getCount());
        result.set(ModDataComponents.QUALITY, new QualityData(quality));
        DishFood.apply(result);
        return result;
    }
}
