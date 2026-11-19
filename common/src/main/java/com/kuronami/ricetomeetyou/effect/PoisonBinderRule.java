package com.kuronami.ricetomeetyou.effect;

import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public final class PoisonBinderRule {

    private PoisonBinderRule() {
    }

    public static boolean blocks(LivingEntity target, Holder<MobEffect> incoming) {
        if (!target.hasEffect(ModMobEffects.poisonBinder())) {
            return false;
        }
        return incoming.equals(MobEffects.POISON) || incoming.equals(MobEffects.WEAKNESS);
    }
}
