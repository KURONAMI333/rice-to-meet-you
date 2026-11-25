package com.kuronami.ricetomeetyou.jei;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DeviceView;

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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}

public final class DeviceRecipeCategory extends AbstractRecipeCategory<RecipeHolder<DeviceRecipe>> {

    private final IGuiHelper guiHelper;
    private final DeviceView view;

    public DeviceRecipeCategory(RecipeType<RecipeHolder<DeviceRecipe>> type, DeviceView view,
                                IDrawable icon, IGuiHelper guiHelper) {
        super(type, Component.translatable("rice_to_meet_you.jei.category." + view.typeId().getPath()),
                icon, 178, 80);
        this.guiHelper = guiHelper;
        this.view = view;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<DeviceRecipe> holder, IFocusGroup focuses) {
        DeviceRecipe recipe = holder.value();
        int x = 6;
        for (Ingredient ingredient : recipe.ingredients()) {
            builder.addInputSlot(x, 26).addIngredients(ingredient);
            x += 22;
        }
        if (recipe.water() > 0) {
            ItemStack fluidIcon = recipe.fluid().equals(DeviceRecipe.DEFAULT_FLUID)
                    ? new ItemStack(Items.WATER_BUCKET)
                    : JeiItems.stack(recipe.fluid().toString());
            if (!fluidIcon.isEmpty()) {
                builder.addInputSlot(x, 26).addItemStack(fluidIcon);
            }
        }
        builder.addOutputSlot(122, 22).addItemStack(recipe.result());
        if (recipe.hasPoorResult()) {
            builder.addOutputSlot(122, 48).addItemStack(recipe.poorResult());
        }
        if (!recipe.byproduct().isEmpty()) {
            builder.addOutputSlot(146, 48).addItemStack(recipe.byproduct());
        }
    }

    @Override
    public void draw(RecipeHolder<DeviceRecipe> holder, IRecipeSlotsView slotsView,
                     //? if >=26.1 {
                     /* GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
                     *///?} else {
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
                     //?}
        IDrawableStatic arrow = this.guiHelper.getRecipeArrow();
        arrow.draw(guiGraphics, 94, 28);
        DeviceRecipe recipe = holder.value();
        DeviceKind kind = this.view.kind();
        // 液体・不出来・副産物はスロットで見えるので、文字は量・加熱・手作業・時間だけにする。
        List<Component> parts = new ArrayList<>();
        if (recipe.water() > 0) {
            parts.add(Component.literal(recipe.water() + " mB"));
        }
        if (kind.requiresHeatSource()) {
            parts.add(Component.translatable("rice_to_meet_you.jei.heat"));
        }
        if (recipe.requiresHandWork() && kind.handWorkType() != null) {
            parts.add(JeiText.handWork(kind.handWorkType().id()));
        }
        parts.add(Component.literal(recipe.durationTicks() / 20 + "s"));
        //? if >=26.1 {
        /* guiGraphics.text(Minecraft.getInstance().font, JeiText.join(parts),
                6, 68, 0x404040, false);
        *///?} else {
        guiGraphics.drawString(Minecraft.getInstance().font, JeiText.join(parts),
                6, 68, 0x404040, false);
        //?}
    }
}
