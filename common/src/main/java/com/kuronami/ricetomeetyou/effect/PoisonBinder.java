package com.kuronami.ricetomeetyou.effect;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** 効果「毒を制す」。毒と弱体化が効かなくなる（DESIGN l.911、2026-11-20 本体へ移管）。 */
public final class PoisonBinder {

    public static final String ID = "rice_to_meet_you:poison_binder";

    private PoisonBinder() {
    }

    //? if >=1.21 {
    public static boolean blocks(LivingEntity target, Holder<MobEffect> incoming) {
        if (!target.hasEffect(com.kuronami.ricetomeetyou.compat.Effects.effect(com.kuronami.ricetomeetyou.register.ModMobEffects.poisonBinder()))) {
            return false;
        }
        return incoming.equals(MobEffects.POISON) || incoming.equals(MobEffects.WEAKNESS);
    }
    //?} else {
    public static boolean blocks(LivingEntity target, MobEffect incoming) {
        if (!target.hasEffect(com.kuronami.ricetomeetyou.compat.Effects.effect(com.kuronami.ricetomeetyou.register.ModMobEffects.poisonBinder()))) {
            return false;
        }
        return incoming == MobEffects.POISON || incoming == MobEffects.WEAKNESS;
    }
    //?}
}
