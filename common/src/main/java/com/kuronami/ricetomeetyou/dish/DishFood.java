package com.kuronami.ricetomeetyou.dish;

//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*// 1.20.1 は食物成分をスタックではなくアイテム側で持つ。
*///?}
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
            //? if >=1.21 {
            stack.set(DataComponents.FOOD, PROPERTIES);
            //?} else {
            /*// 1.20.1 は食物成分をスタックではなくアイテム側で持つ。動的な料理は VesselBlock が
            // DishEffects.isCatalogDish を見て同じ PROPERTIES で食べさせる（P9-4a の差として記録）。
            *///?}
        }
    }
}
