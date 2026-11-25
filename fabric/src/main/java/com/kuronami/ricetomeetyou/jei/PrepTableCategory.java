package com.kuronami.ricetomeetyou.jei;

import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
/* import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.network.chat.Component;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.crafting.Ingredient;
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}

public final class PrepTableCategory extends AbstractRecipeCategory<RecipeHolder<PrepTableRecipe>> {

    private final IGuiHelper guiHelper;

    public PrepTableCategory(RecipeType<RecipeHolder<PrepTableRecipe>> type, IDrawable icon, IGuiHelper guiHelper) {
        super(type, Component.translatable("rice_to_meet_you.jei.category.prep_table"), icon, 178, 80);
        this.guiHelper = guiHelper;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PrepTableRecipe> holder, IFocusGroup focuses) {
        PrepTableRecipe recipe = holder.value();
        builder.addInputSlot(6, 26).addIngredients(recipe.input());
        if (recipe.needsSecond()) {
            builder.addInputSlot(30, 26).addIngredients(recipe.second());
        }
        if (recipe.toolTag() != null) {
            //? if >=26.1 {
            /* builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 6, 48)
                    .addIngredients(Ingredient.of(net.minecraft.core.registries.BuiltInRegistries.ITEM.getOrThrow(recipe.toolTag())));
            *///?} else {
            builder.addSlot(RecipeIngredientRole.CATALYST, 6, 48).addIngredients(Ingredient.of(recipe.toolTag()));
            //?}
        }
        builder.addOutputSlot(122, 26).addItemStack(recipe.result());
    }

    @Override
    public void draw(RecipeHolder<PrepTableRecipe> holder, IRecipeSlotsView slotsView,
                     //? if >=26.1 {
                     /* GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        IDrawableStatic arrow = this.guiHelper.getRecipeArrow();
        arrow.draw(guiGraphics, 94, 28);
        PrepTableRecipe recipe = holder.value();
        guiGraphics.text(Minecraft.getInstance().font,
                Component.literal(recipe.strokes() + "x"),
                6, 68, 0x404040, false);
                     *///?} else {
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
        IDrawableStatic arrow = this.guiHelper.getRecipeArrow();
        arrow.draw(guiGraphics, 94, 28);
        PrepTableRecipe recipe = holder.value();
        guiGraphics.drawString(Minecraft.getInstance().font,
                Component.literal(recipe.strokes() + "x"),
                6, 68, 0x404040, false);
                     //?}
    }
}
