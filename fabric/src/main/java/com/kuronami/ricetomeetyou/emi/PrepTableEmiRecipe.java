package com.kuronami.ricetomeetyou.emi;

import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;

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

/** 調理台のレシピ。座標と中身は JEI の PrepTableCategory に合わせる。 */
final class PrepTableEmiRecipe extends BasicEmiRecipe {

    private final RecipeHolder<PrepTableRecipe> holder;

    PrepTableEmiRecipe(ModEmiCategory category, RecipeHolder<PrepTableRecipe> holder) {
        super(category, holder.id(), 178, 80);
        this.holder = holder;
        PrepTableRecipe recipe = holder.value();
        this.inputs.add(EmiIngredient.of(recipe.input()));
        if (recipe.needsSecond()) {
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
        PrepTableRecipe recipe = this.holder.value();
        widgets.addSlot(EmiIngredient.of(recipe.input()), 6, 26);
        if (recipe.needsSecond()) {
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
        widgets.addText(Component.literal(recipe.strokes() + "x"), 6, 68, 0xFF404040, false);
    }
}
