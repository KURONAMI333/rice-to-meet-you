package com.kuronami.ricetomeetyou.dish;

//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*// 1.20.1 は食物成分をスタックではなくアイテム側で持つ。
*///?}
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 料理を手に持って食べるための共通の食物成分。満腹の時は食べられない。 */
public final class DishFood {

    /**
     * 料理を食べ終わるまでの tick 数。
     *
     * <p>1.21.1 の {@code FoodProperties} は既定 1.6 秒（32 tick）で、和食MOD の料理はどれも
     * fast food にしていない。26.3 の {@code Consumable} も同じ 1.6 秒にする（P10-B）。
     */
    public static final int EAT_TICKS = 32;

    /** {@link #EAT_TICKS} を秒で表した値。26.3 の {@code consume_seconds} に渡す。 */
    public static final float EAT_SECONDS = EAT_TICKS / 20.0F;

    public static final FoodProperties PROPERTIES = com.kuronami.ricetomeetyou.compat.Numeric.food(6, 0.4F);

    private DishFood() {
    }

    public static Item.Properties properties(Item.Properties properties) {
        //? if <1.21 {
        /*return properties.food(PROPERTIES);
        *///?} else {
        return properties;
        //?}
    }

    public static void apply(ItemStack stack) {
        if (!stack.isEmpty()) {
            //? if >=1.21 {
            stack.set(DataComponents.FOOD, PROPERTIES);
            //? if >=26.1 {
            /*setConsumable(stack);
            *///?}
            //?} else {
            /*// 1.20.1 は食物成分をスタックではなくアイテム側で持つ。動的な料理は VesselBlock が
            // DishEffects.isCatalogDish を見て同じ PROPERTIES で食べさせる（P9-4a の差として記録）。
            *///?}
        }
    }

    //? if >=26.1 {
    /*public static void setConsumable(net.minecraft.core.component.DataComponentMap.Builder builder) {
        builder.set(DataComponents.CONSUMABLE, consumable());
    }

    public static void setConsumable(ItemStack stack) {
        stack.set(DataComponents.CONSUMABLE, consumable());
    }

    // 26.3 の料理の食べ方。1.21.1 の FoodProperties の既定と同じ 1.6 秒。テストから直接確かめる。
    static net.minecraft.world.item.component.Consumable consumable() {
        return net.minecraft.world.item.component.Consumable.builder()
                .consumeSeconds(EAT_SECONDS)
                .animation(net.minecraft.world.item.ItemUseAnimation.EAT)
                .sound(net.minecraft.sounds.SoundEvents.GENERIC_EAT)
                .hasConsumeParticles(true).build();
    }
    *///?}
}
