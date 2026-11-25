package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class DummyDishItem extends Item {

    public DummyDishItem() {
        super(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationMod(0.4F).build()));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (ModDataComponents.get(stack, ModDataComponents.QUALITY) != null || ModDataComponents.get(stack, ModDataComponents.INGREDIENTS) != null) {
            DummyDishes.finishEating(stack, entity);
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
