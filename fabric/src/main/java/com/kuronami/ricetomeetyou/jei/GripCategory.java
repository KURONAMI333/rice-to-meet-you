package com.kuronami.ricetomeetyou.jei;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.prep.GripRecipe;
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

/** 握り・型抜きレシピの JEI カード（166x76）。調理台の上で手作業する形を横一列に並べる。 */
public final class GripCategory extends AbstractRecipeCategory<RecipeHolder<GripRecipe>> {

    private static final int SLOT_Y = 40;

    private final JeiDraw draw;

    public GripCategory(RecipeType<RecipeHolder<GripRecipe>> type, IDrawable icon, IGuiHelper guiHelper) {
        super(type, Component.translatable("rice_to_meet_you.jei.category.grip"), icon, 166, 76);
        this.draw = new JeiDraw(guiHelper);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<GripRecipe> holder, IFocusGroup focuses) {
        GripRecipe recipe = holder.value();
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
        if (!recipe.second().isEmpty()) {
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
    }

    @Override
    public void draw(RecipeHolder<GripRecipe> holder, IRecipeSlotsView slotsView,
                     //? if >=26.1 {
                     /* GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
                     *///?} else {
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
                     //?}
        this.draw.cardA().draw(guiGraphics, 0, 0);
        GripRecipe recipe = holder.value();
        this.draw.hand().draw(guiGraphics, 30, 7);
        List<Component> parts = new ArrayList<>();
        parts.add(Component.translatable(gripLabelKey(recipe)));
        if (recipe.materialCount() > 1) {
            parts.add(JeiText.count(recipe.materialCount()));
        }
        this.draw.text(guiGraphics, JeiText.join(parts), 46, 10);
        if (!recipe.second().isEmpty()) {
            this.draw.text(guiGraphics, Component.literal("+"), 29, SLOT_Y + 4);
        }
        this.draw.arrow().draw(guiGraphics, 86, SLOT_Y);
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
