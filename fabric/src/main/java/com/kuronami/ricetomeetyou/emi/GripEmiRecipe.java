package com.kuronami.ricetomeetyou.emi;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.PrepTags;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}

/** 握りのレシピ。座標と中身は JEI の GripCategory に合わせる。 */
final class GripEmiRecipe extends BasicEmiRecipe {

    private final RecipeHolder<GripRecipe> holder;

    GripEmiRecipe(ModEmiCategory category, RecipeHolder<GripRecipe> holder) {
        super(category, holder.id(), 178, 80);
        this.holder = holder;
        GripRecipe recipe = holder.value();
        this.inputs.add(EmiIngredient.of(recipe.input()));
        if (!recipe.second().isEmpty()) {
            this.inputs.add(EmiIngredient.of(recipe.second()));
        }
        if (recipe.toolTag() != null) {
            this.catalysts.add(EmiIngredient.of(Ingredient.of(recipe.toolTag())));
        }
        EmiStack result = EmiStack.of(recipe.result());
        if (!result.isEmpty()) {
            this.outputs.add(result);
        }
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        GripRecipe recipe = this.holder.value();
        widgets.addSlot(EmiIngredient.of(recipe.input()), 6, 26);
        if (!recipe.second().isEmpty()) {
            widgets.addSlot(EmiIngredient.of(recipe.second()), 30, 26);
        }
        if (recipe.toolTag() != null) {
            widgets.addSlot(EmiIngredient.of(Ingredient.of(recipe.toolTag())), 6, 48).catalyst(true);
        }
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 94, 28);
        EmiStack result = EmiStack.of(recipe.result());
        if (!result.isEmpty()) {
            widgets.addSlot(result, 122, 26).recipeContext(this);
        }
        List<Component> parts = new ArrayList<>();
        parts.add(Component.translatable(gripLabelKey(recipe)));
        if (recipe.materialCount() > 1) {
            // 材料の数は値なので文字で出す（材料スロットの下）。
            parts.add(Component.literal("x" + recipe.materialCount()));
        }
        if (!recipe.second().isEmpty()) {
            parts.add(Component.literal("+"));
        }
        widgets.addText(EmiText.join(parts), 6, 68, 0xFF404040, false);
    }

    private static String gripLabelKey(GripRecipe recipe) {
        if (recipe.tool() == null) {
            return "rice_to_meet_you.jei.handwork.grip";
        }
        if (recipe.tool().equals(PrepTags.KNIVES.location())) {
            return "rice_to_meet_you.jei.handwork.cut";
        }
        if (recipe.tool().equals(PrepTags.MAKISU.location())) {
            return "rice_to_meet_you.jei.handwork.roll";
        }
        if (recipe.tool().getPath().startsWith("nerikiri_mold")) {
            return "rice_to_meet_you.jei.handwork.mold";
        }
        return "rice_to_meet_you.jei.handwork.grip";
    }
}
