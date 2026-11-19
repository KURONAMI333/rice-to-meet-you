package com.kuronami.ricetomeetyou.slice;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public final class SlicePoisonBinderRule {

    private SlicePoisonBinderRule() {
    }

    public static boolean blocks(LivingEntity target, Holder<MobEffect> incoming) {
        if (!target.hasEffect(SliceMobEffects.poisonBinder())) {
            return false;
        }
        return incoming.equals(MobEffects.POISON) || incoming.equals(MobEffects.WEAKNESS);
    }
}
