package com.kuronami.ricetomeetyou.emi;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.ServingView;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

/** 盛り付けのレシピ。座標と中身は JEI の ServingCategory に合わせる。 */
final class ServingEmiRecipe extends BasicEmiRecipe {

    private final ServingView view;

    ServingEmiRecipe(ModEmiCategory category, ServingView view) {
        super(category, id(view), 200, 80);
        this.view = view;
        EmiStack vessel = EmiStacks.stack(view.vesselId());
        if (!vessel.isEmpty()) {
            this.catalysts.add(vessel);
        }
        for (String ingredientId : view.ingredientIds()) {
            EmiStack ingredient = EmiStacks.stack(ingredientId);
            if (!ingredient.isEmpty()) {
                this.inputs.add(ingredient);
            }
        }
        EmiStack result = EmiStacks.stack(view.resultId());
        if (!result.isEmpty()) {
            this.outputs.add(result);
        }
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        EmiStack vessel = EmiStacks.stack(this.view.vesselId());
        if (!vessel.isEmpty()) {
            widgets.addSlot(vessel, 6, 26).catalyst(true);
        }
        int x = 30;
        for (String ingredientId : this.view.ingredientIds()) {
            EmiStack ingredient = EmiStacks.stack(ingredientId);
            if (!ingredient.isEmpty()) {
                widgets.addSlot(ingredient, x, 26);
            }
            x += 20;
        }
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 148, 28);
        EmiStack result = EmiStacks.stack(this.view.resultId());
        if (!result.isEmpty()) {
            widgets.addSlot(result, 172, 26).recipeContext(this);
        }
        // 器はスロットで見えるので、文字は手作業の種類だけ。
        if (!this.view.workId().isEmpty()) {
            widgets.addText(EmiText.handWork(this.view.workId()), 6, 68, 0xFF404040, false);
        } else {
            widgets.addText(EmiText.join(List.of(vessel.getName(),
                    Component.translatable("rice_to_meet_you.jei.handwork.serve"))),
                    6, 68, 0xFF404040, false);
        }
    }

    //? if >=1.21.11 {
    /*private static Identifier id(ServingView view) {
    *///?} else {
    private static ResourceLocation id(ServingView view) {
    //?}
        // DishCatalog の id は名前空間つき（rice_to_meet_you:salmon_nigiri）なので、
        // レシピ id には path だけを使う。sample は名前空間なしのまま。
        String raw = view.id();
        int colon = raw.indexOf(':');
        String path = colon >= 0 ? raw.substring(colon + 1) : raw;
        // 盛り付けはレシピマネージャに無い合成レシピ。EMI は path が / で始まる id を
        // 合成として扱い、開発モードの警告を出さない。
        //? if >=1.21.11 {
        /*return Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "/serving/" + path);
        *///?} else if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "/serving/" + path);
        //?} else {
        /*return com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "/serving/" + path);
        *///?}
    }
}
