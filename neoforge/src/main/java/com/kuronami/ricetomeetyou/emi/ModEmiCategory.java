package com.kuronami.ricetomeetyou.emi;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** EMI のカテゴリ名を JEI と同じ lang キーから引く。 */
final class ModEmiCategory extends EmiRecipeCategory {

    private final Component name;

    ModEmiCategory(ResourceLocation id, EmiRenderable icon, String langPath) {
        super(id, icon);
        this.name = Component.translatable("rice_to_meet_you.jei.category." + langPath);
    }

    @Override
    public Component getName() {
        return this.name;
    }
}
