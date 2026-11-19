package com.kuronami.ricetomeetyou.dish;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

/** 料理を手に持って食べるための共通の食物成分。満腹の時は食べられない。 */
public final class DishFood {

    public static final FoodProperties PROPERTIES = new FoodProperties.Builder()
            .nutrition(6).saturationModifier(0.4F).build();

    private DishFood() {
    }

    public static void apply(ItemStack stack) {
        if (!stack.isEmpty()) {
            stack.set(DataComponents.FOOD, PROPERTIES);
        }
    }
}
