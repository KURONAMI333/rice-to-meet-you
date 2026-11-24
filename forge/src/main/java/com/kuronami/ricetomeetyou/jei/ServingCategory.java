package com.kuronami.ricetomeetyou.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
/* import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.network.chat.Component;

public final class ServingCategory extends AbstractRecipeCategory<ServingDisplay> {

    private final IGuiHelper guiHelper;

    public ServingCategory(RecipeType<ServingDisplay> type, IDrawable icon, IGuiHelper guiHelper) {
        super(type, Component.translatable("rice_to_meet_you.jei.category.serving"), icon, 200, 80);
        this.guiHelper = guiHelper;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ServingDisplay display, IFocusGroup focuses) {
        //? if >=26.1 {
        /* builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 6, 26)
        *///?} else {
        builder.addSlot(RecipeIngredientRole.CATALYST, 6, 26)
        //?}
                .addItemStack(JeiItems.stack(display.vesselId()));
        int x = 30;
        for (String ingredientId : display.ingredientIds()) {
            builder.addInputSlot(x, 26).addItemStack(JeiItems.stack(ingredientId));
            x += 20;
        }
        builder.addOutputSlot(172, 26).addItemStack(JeiItems.stack(display.resultId()));
    }

    @Override
    public void draw(ServingDisplay display, IRecipeSlotsView slotsView,
                     //? if >=26.1 {
                     /* GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        IDrawableStatic arrow = this.guiHelper.getRecipeArrow();
        arrow.draw(guiGraphics, 148, 28);
        // 器はスロットで見えるので、文字は手作業の種類だけ。
        if (!display.workId().isEmpty()) {
            guiGraphics.text(Minecraft.getInstance().font,
                    JeiText.handWork(display.workId()),
                    6, 68, 0x404040, false);
        }
                     *///?} else {
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
        IDrawableStatic arrow = this.guiHelper.getRecipeArrow();
        arrow.draw(guiGraphics, 148, 28);
        // 器はスロットで見えるので、文字は手作業の種類だけ。
        if (!display.workId().isEmpty()) {
            guiGraphics.drawString(Minecraft.getInstance().font,
                    JeiText.handWork(display.workId()),
                    6, 68, 0x404040, false);
        }
                     //?}
    }
}
