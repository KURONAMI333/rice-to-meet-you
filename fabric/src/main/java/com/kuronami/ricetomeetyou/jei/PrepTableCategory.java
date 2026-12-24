package com.kuronami.ricetomeetyou.jei;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.register.ModItems;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}

/** 調理台レシピの JEI カード（166x76）。材料・道具→出力を横一列に並べる。 */
public final class PrepTableCategory extends AbstractRecipeCategory<RecipeHolder<PrepTableRecipe>> {

    private static final int SLOT_Y = 40;

    private final JeiDraw draw;

    public PrepTableCategory(RecipeType<RecipeHolder<PrepTableRecipe>> type, IDrawable icon, IGuiHelper guiHelper) {
        super(type, Component.translatable("rice_to_meet_you.jei.category.prep_table"), icon, 166, 76);
        this.draw = new JeiDraw(guiHelper);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PrepTableRecipe> holder, IFocusGroup focuses) {
        PrepTableRecipe recipe = holder.value();
        // 左脇の触媒スロット（調理台本体）。
        //? if >=26.1 {
        /* builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 7, 6)
        *///?} else {
        builder.addSlot(RecipeIngredientRole.CATALYST, 7, 6)
        //?}
                .addItemStack(new ItemStack(ModItems.PREP_TABLE_ITEM.get()))
                .setBackground(this.draw.blockFrame(), -2, -2);
        builder.addInputSlot(10, SLOT_Y)
                .addIngredients(recipe.input())
                .setBackground(this.draw.slotFrame(), -1, -1);
        if (recipe.needsSecond()) {
            builder.addInputSlot(37, SLOT_Y)
                    .addIngredients(recipe.second())
                    .setBackground(this.draw.slotFrame(), -1, -1);
        }
        if (recipe.toolTag() != null) {
            //? if >=26.1 {
            /* builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 60, SLOT_Y)
                    .addIngredients(Ingredient.of(net.minecraft.core.registries.BuiltInRegistries.ITEM.getOrThrow(recipe.toolTag())))
            *///?} else {
            builder.addSlot(RecipeIngredientRole.CATALYST, 60, SLOT_Y).addIngredients(Ingredient.of(recipe.toolTag()))
            //?}
                    .setBackground(this.draw.toolFrame(), -1, -1);
        }
        builder.addOutputSlot(118, SLOT_Y)
                .addItemStack(recipe.result())
                .setBackground(this.draw.outputFrame(), -3, -3);
        if (!recipe.byproduct().isEmpty()) {
            builder.addOutputSlot(142, SLOT_Y)
                    .addItemStack(recipe.byproduct())
                    .setBackground(this.draw.slotFrame(), -1, -1);
        }
    }

    @Override
    public void draw(RecipeHolder<PrepTableRecipe> holder, IRecipeSlotsView slotsView,
                     //? if >=26.1 {
                     /* GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
                     *///?} else {
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
                     //?}
        this.draw.cardA().draw(guiGraphics, 0, 0);
        PrepTableRecipe recipe = holder.value();
        boolean knife = recipe.tool() != null && recipe.tool().equals(PrepTags.KNIVES.location());
        List<Component> parts = new ArrayList<>();
        parts.add(Component.translatable(knife
                ? "rice_to_meet_you.jei.handwork.cut"
                : "rice_to_meet_you.jei.category.prep_table"));
        if (recipe.strokes() > 1) {
            parts.add(JeiText.count(recipe.strokes()));
        }
        this.draw.text(guiGraphics, JeiText.join(parts), 32, 10);
        if (recipe.needsSecond()) {
            this.draw.text(guiGraphics, Component.literal("+"), 29, SLOT_Y + 4);
        }
        if (!recipe.byproduct().isEmpty()) {
            String resultId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(recipe.result().getItem()).toString();
            String byproductId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(recipe.byproduct().getItem()).toString();
            int chance = com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog
                    .dynamicByproductChancePercent(resultId, byproductId);
            if (chance > 0) {
                this.draw.text(guiGraphics, Component.literal(chance + "%"), 140, SLOT_Y + 19);
            }
        }
        this.draw.arrow().draw(guiGraphics, 86, SLOT_Y);
    }
}
