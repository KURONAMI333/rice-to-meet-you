package com.kuronami.ricetomeetyou.effect;

import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.world.entity.LivingEntity;

public final class UpstreamBehavior {

    public static final double WATER_PUSH_SPEED = 0.014D;

    private UpstreamBehavior() {
    }

    public static boolean isActive(LivingEntity entity) {
        return entity.hasEffect(com.kuronami.ricetomeetyou.compat.Effects.effect(ModMobEffects.upstream()));
    }

    public static boolean ignoresWaterCurrent(LivingEntity entity) {
        return isActive(entity);
    }

    public static double waterPushSpeed(LivingEntity entity) {
        return ignoresWaterCurrent(entity) ? 0.0D : WATER_PUSH_SPEED;
    }

    public static boolean climbsFallingWater(LivingEntity entity) {
        return isActive(entity);
    }
}
