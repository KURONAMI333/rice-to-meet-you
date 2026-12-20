package com.kuronami.ricetomeetyou.jei;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DeviceView;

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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}

/** 機械レシピの JEI カード（166x76）。左に加熱・水・手作業と時間、材料→出力を横一列に並べる。 */
public final class DeviceRecipeCategory extends AbstractRecipeCategory<RecipeHolder<DeviceRecipe>> {

    private static final int SLOT_Y = 40;
    private static final int MAX_MATERIALS = 3;

    private final JeiDraw draw;
    private final DeviceView view;

    public DeviceRecipeCategory(RecipeType<RecipeHolder<DeviceRecipe>> type, DeviceView view,
                                IDrawable icon, IGuiHelper guiHelper) {
        super(type, Component.translatable("rice_to_meet_you.jei.category." + view.typeId().getPath()),
                icon, 166, 76);
        this.draw = new JeiDraw(guiHelper);
        this.view = view;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<DeviceRecipe> holder, IFocusGroup focuses) {
        DeviceRecipe recipe = holder.value();
        // 左脇の触媒スロット（機械本体）。
        //? if >=26.1 {
        /* builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 7, 6)
        *///?} else {
        builder.addSlot(RecipeIngredientRole.CATALYST, 7, 6)
        //?}
                .addItemStack(JeiItems.stack(this.view.catalystItemId().toString()))
                .setBackground(this.draw.blockFrame(), -2, -2);
        int materialCount = Math.min(recipe.ingredients().size(), MAX_MATERIALS);
        for (int i = 0; i < materialCount; i++) {
            Ingredient ingredient = recipe.ingredients().get(i);
            builder.addInputSlot(10 + i * 20, SLOT_Y)
                    .addIngredients(ingredient)
                    .setBackground(this.draw.slotFrame(), -1, -1);
        }
        if (recipe.water() > 0) {
            ItemStack fluidIcon = recipe.fluid().equals(DeviceRecipe.DEFAULT_FLUID)
                    ? new ItemStack(Items.WATER_BUCKET)
                    : JeiItems.stack(recipe.fluid().toString());
            if (!fluidIcon.isEmpty()) {
                builder.addInputSlot(10 + materialCount * 20, SLOT_Y)
                        .addItemStack(fluidIcon)
                        .setBackground(this.draw.slotFrame(), -1, -1);
            }
        }
        builder.addOutputSlot(122, SLOT_Y)
                .addItemStack(recipe.result())
                .setBackground(this.draw.outputFrame(), -3, -3);
        if (!recipe.byproduct().isEmpty()) {
            builder.addOutputSlot(146, SLOT_Y)
                    .addItemStack(recipe.byproduct())
                    .setBackground(this.draw.slotFrame(), -1, -1);
        } else if (recipe.hasPoorResult()
                && recipe.poorResult().getItem() != recipe.result().getItem()) {
            builder.addOutputSlot(146, SLOT_Y)
                    .addItemStack(recipe.poorResult())
                    .setBackground(this.draw.slotFrame(), -1, -1);
        }
    }

    @Override
    public void draw(RecipeHolder<DeviceRecipe> holder, IRecipeSlotsView slotsView,
                     //? if >=26.1 {
                     /* GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
                     *///?} else {
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
                     //?}
        this.draw.cardA().draw(guiGraphics, 0, 0);
        DeviceRecipe recipe = holder.value();
        var kind = this.view.kind();
        int iconX = 30;
        List<Component> parts = new ArrayList<>();
        if (kind.requiresHeatSource()) {
            this.draw.flame().draw(guiGraphics, iconX, 7);
            iconX += 16;
        }
        if (recipe.water() > 0) {
            this.draw.droplet().draw(guiGraphics, iconX, 7);
            iconX += 16;
        }
        if (recipe.requiresHandWork() && kind.handWorkType() != null) {
            this.draw.hand().draw(guiGraphics, iconX, 7);
            iconX += 16;
            parts.add(JeiText.handWork(kind.handWorkType().id()));
        }
        if (recipe.water() > 0) {
            parts.add(Component.literal(recipe.water() + "mB"));
        }
        // 手作業だけで終わるレシピは待ち時間が無いので、時間を出さない。
        if (!recipe.requiresHandWork() || kind.handWorkType() == null || kind.waitsAfterHandWork()) {
            parts.add(Component.literal(recipe.durationTicks() / 20 + "s"));
        }
        this.draw.text(guiGraphics, JeiText.join(parts), iconX, 10);
        this.draw.arrow().draw(guiGraphics, 92, SLOT_Y);
    }
}
