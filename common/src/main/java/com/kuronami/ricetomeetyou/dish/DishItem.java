package com.kuronami.ricetomeetyou.dish;

import net.minecraft.world.item.Item;

//? if <1.21 {
/*import com.kuronami.ricetomeetyou.quality.QualityStyles;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
*///?}

public class DishItem extends Item {

    public DishItem(Item.Properties properties) {
        super(DishFood.properties(properties));
    }

    //? if <1.21 {
    /*@Override
    public FoodProperties getFoodProperties() {
        return DishFood.PROPERTIES;
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return QualityStyles.rarityFor(ModDataComponents.getQuality(stack));
    }
    *///?}
}
