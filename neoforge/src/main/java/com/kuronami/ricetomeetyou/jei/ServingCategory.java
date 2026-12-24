package com.kuronami.ricetomeetyou.jei;

import java.util.List;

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

/** 盛り付けレシピの JEI カード（186x76）。器・材料→料理を横一列に並べる。 */
public final class ServingCategory extends AbstractRecipeCategory<ServingDisplay> {

    private static final int SLOT_Y = 40;
    private static final int MAX_INGREDIENTS = 6;

    private final JeiDraw draw;

    public ServingCategory(RecipeType<ServingDisplay> type, IDrawable icon, IGuiHelper guiHelper) {
        super(type, Component.translatable("rice_to_meet_you.jei.category.serving"), icon, 186, 76);
        this.draw = new JeiDraw(guiHelper);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ServingDisplay display, IFocusGroup focuses) {
        // 左脇の触媒スロット（器）。
        //? if >=26.1 {
        /* builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 7, 6)
        *///?} else {
        builder.addSlot(RecipeIngredientRole.CATALYST, 7, 6)
        //?}
                .addItemStack(JeiItems.stack(display.vesselId()))
                .setBackground(this.draw.blockFrame(), -2, -2);
        int count = Math.min(display.ingredientIds().size(), MAX_INGREDIENTS);
        for (int i = 0; i < count; i++) {
            builder.addInputSlot(10 + i * 20, SLOT_Y)
                    .addItemStack(JeiItems.stack(display.ingredientIds().get(i)))
                    .setBackground(this.draw.slotFrame(), -1, -1);
        }
        builder.addOutputSlot(160, SLOT_Y)
                .addItemStack(JeiItems.stack(display.resultId()))
                .setBackground(this.draw.outputFrame(), -3, -3);
    }

    @Override
    public void draw(ServingDisplay display, IRecipeSlotsView slotsView,
                     //? if >=26.1 {
                     /* GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
                     *///?} else {
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
                     //?}
        this.draw.cardB().draw(guiGraphics, 0, 0);
        if (!display.workId().isEmpty()) {
            this.draw.hand().draw(guiGraphics, 30, 7);
            this.draw.text(guiGraphics, JeiText.handWork(display.workId()), 46, 10);
        } else {
            ItemStack vessel = JeiItems.stack(display.vesselId());
            Component label = JeiText.join(List.of(vessel.getHoverName(),
                    Component.translatable("rice_to_meet_you.jei.handwork.serve")));
            this.draw.text(guiGraphics, label, 32, 10);
        }
        this.draw.arrow().draw(guiGraphics, 132, SLOT_Y);
    }
}
