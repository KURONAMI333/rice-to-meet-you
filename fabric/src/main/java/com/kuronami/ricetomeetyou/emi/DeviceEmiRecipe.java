package com.kuronami.ricetomeetyou.emi;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.recipeview.RecipeViewCatalog.DeviceView;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}

/** 器具12種のレシピ。座標と中身は JEI の DeviceRecipeCategory に合わせる。 */
final class DeviceEmiRecipe extends BasicEmiRecipe {

    private final RecipeHolder<DeviceRecipe> holder;
    private final DeviceView view;

    DeviceEmiRecipe(ModEmiCategory category, RecipeHolder<DeviceRecipe> holder, DeviceView view) {
        super(category, holder.id(), 178, 80);
        this.holder = holder;
        this.view = view;
        DeviceRecipe recipe = holder.value();
        for (Ingredient ingredient : recipe.ingredients()) {
            this.inputs.add(EmiIngredient.of(ingredient));
        }
        EmiStack fluid = fluidStack(recipe);
        if (!fluid.isEmpty()) {
            this.inputs.add(fluid);
        }
        EmiStack result = EmiStack.of(recipe.result());
        if (!result.isEmpty()) {
            this.outputs.add(result);
        }
        EmiStack poor = EmiStack.of(recipe.poorResult());
        if (!poor.isEmpty()) {
            this.outputs.add(poor);
        }
        EmiStack byproduct = EmiStack.of(recipe.byproduct());
        if (!byproduct.isEmpty()) {
            this.outputs.add(byproduct);
        }
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        DeviceRecipe recipe = this.holder.value();
        int x = 6;
        for (Ingredient ingredient : recipe.ingredients()) {
            widgets.addSlot(EmiIngredient.of(ingredient), x, 26);
            x += 22;
        }
        if (recipe.water() > 0) {
            EmiStack fluid = fluidStack(recipe);
            if (!fluid.isEmpty()) {
                widgets.addSlot(fluid, x, 26);
            }
        }
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 94, 28);
        EmiStack result = EmiStack.of(recipe.result());
        if (!result.isEmpty()) {
            widgets.addSlot(result, 122, 22).recipeContext(this);
        }
        EmiStack poor = EmiStack.of(recipe.poorResult());
        if (!poor.isEmpty()) {
            widgets.addSlot(poor, 122, 48).recipeContext(this);
        }
        EmiStack byproduct = EmiStack.of(recipe.byproduct());
        if (!byproduct.isEmpty()) {
            widgets.addSlot(byproduct, 146, 48).recipeContext(this);
        }
        // 液体・不出来・副産物はスロットで見えるので、文字は量・加熱・手作業・時間だけにする。
        List<Component> parts = new ArrayList<>();
        if (recipe.water() > 0) {
            parts.add(Component.literal(recipe.water() + " mB"));
        }
        DeviceKind kind = this.view.kind();
        if (kind.requiresHeatSource()) {
            parts.add(Component.translatable("rice_to_meet_you.jei.heat"));
        }
        if (recipe.requiresHandWork() && kind.handWorkType() != null) {
            parts.add(EmiText.handWork(kind.handWorkType().id()));
        }
        // 手作業だけで終わるレシピは待ち時間が無いので、時間を出さない。
        if (!recipe.requiresHandWork() || kind.handWorkType() == null || kind.waitsAfterHandWork()) {
            parts.add(Component.literal(recipe.durationTicks() / 20 + "s"));
        }
        widgets.addText(EmiText.join(parts), 6, 68, 0xFF404040, false);
    }

    private static EmiStack fluidStack(DeviceRecipe recipe) {
        if (recipe.water() <= 0) {
            return EmiStack.EMPTY;
        }
        if (recipe.fluid().equals(DeviceRecipe.DEFAULT_FLUID)) {
            return EmiStack.of(new ItemStack(Items.WATER_BUCKET));
        }
        return EmiStacks.stack(recipe.fluid().toString());
    }
}
