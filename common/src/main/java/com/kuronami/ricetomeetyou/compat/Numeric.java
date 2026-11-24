//? if >=1.21.11 {
/*package com.kuronami.ricetomeetyou.compat;

import net.minecraft.world.food.FoodProperties;

public final class Numeric {
    private Numeric() {
    }

    public static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }
}
*///?} else if >=1.21 {
package com.kuronami.ricetomeetyou.compat;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;

public final class Numeric {
    private Numeric() {
    }

    public static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }

    public static int durability(ArmorItem.Type type, int base) {
        return type.getDurability(base);
    }
}
//?} else {
/*package com.kuronami.ricetomeetyou.compat;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;

public final class Numeric {
    private Numeric() {
    }

    public static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation).build();
    }

    public static int durability(ArmorItem.Type type, int base) {
        return switch (type) {
            case HELMET -> 11;
            case CHESTPLATE -> 25;
            case LEGGINGS -> 22;
            default -> 13;
        };
    }
}
*///?}
