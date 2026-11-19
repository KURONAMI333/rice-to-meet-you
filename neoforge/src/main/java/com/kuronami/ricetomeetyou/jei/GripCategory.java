package com.kuronami.ricetomeetyou.jei;

import com.kuronami.ricetomeetyou.prep.GripRecipe;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

public final class GripCategory extends AbstractRecipeCategory<RecipeHolder<GripRecipe>> {

    private final IGuiHelper guiHelper;

    public GripCategory(RecipeType<RecipeHolder<GripRecipe>> type, IDrawable icon, IGuiHelper guiHelper) {
        super(type, Component.translatable("rice_to_meet_you.jei.category.grip"), icon, 178, 80);
        this.guiHelper = guiHelper;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<GripRecipe> holder, IFocusGroup focuses) {
        GripRecipe recipe = holder.value();
        builder.addInputSlot(6, 26).addIngredients(recipe.input());
        if (!recipe.second().isEmpty()) {
            builder.addInputSlot(30, 26).addIngredients(recipe.second());
        }
        builder.addOutputSlot(122, 26).addItemStack(recipe.result());
    }

    @Override
    public void draw(RecipeHolder<GripRecipe> holder, IRecipeSlotsView slotsView,
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
        IDrawableStatic arrow = this.guiHelper.getRecipeArrow();
        arrow.draw(guiGraphics, 94, 28);
        GripRecipe recipe = holder.value();
        guiGraphics.drawString(Minecraft.getInstance().font,
                Component.literal("material " + recipe.materialCount() + " | part " + recipe.partQuality()),
                6, 68, 0x404040, false);
    }
}
