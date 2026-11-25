package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.world.entity.LivingEntity;

/**
 * ぷるぷるは落下ダメージを無くし、ふわふわは半分にする。
 * 1.20.1 には FALL_DAMAGE_MULTIPLIER 属性が無いので、ダメージ倍率そのものを差し替える。
 */
//? if <1.21 {
/*@Mixin(LivingEntity.class)
public abstract class FallDamageEffectMixin {

    @ModifyVariable(method = "calculateFallDamage", at = @At("HEAD"), argsOnly = true, index = 2)
    private float riceToMeetYou$fallDamageMultiplier(float damageMultiplier) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.hasEffect(Fx.purupuu())) {
            return 0.0F;
        }
        if (self.hasEffect(Fx.fluffy())) {
            return damageMultiplier * 0.5F;
        }
        return damageMultiplier;
    }
}
*///?} else {
@Mixin(LivingEntity.class)
public abstract class FallDamageEffectMixin {
}
//?}
