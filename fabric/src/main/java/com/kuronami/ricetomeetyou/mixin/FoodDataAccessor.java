package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.food.FoodData;

@Mixin(FoodData.class)
public interface FoodDataAccessor {

    @Accessor("exhaustionLevel")
    float riceToMeetYou$exhaustionLevel();

    @Accessor("exhaustionLevel")
    void riceToMeetYou$setExhaustionLevel(float value);
}
