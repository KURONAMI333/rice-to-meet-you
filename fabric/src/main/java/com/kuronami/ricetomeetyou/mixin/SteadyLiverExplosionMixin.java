package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.LivingEntity;

/**
 * レバニラは爆発のノックバックを受けない。
 * 1.20.1 には爆発ノックバック耐性の属性が無いので、防具の軽減量を 0 にする。
 */
//? if <1.21 {
/*@Mixin(targets = "net.minecraft.world.item.enchantment.ProtectionEnchantment")
public abstract class SteadyLiverExplosionMixin {

    @Inject(method = "getExplosionKnockbackAfterDampener", at = @At("HEAD"), cancellable = true)
    private static void riceToMeetYou$steadyLiverIgnoresExplosionKnockback(
            LivingEntity entity, double distance, CallbackInfoReturnable<Double> cir) {
        if (entity.hasEffect(Fx.steadyLiver())) {
            cir.setReturnValue(0.0D);
        }
    }
}
*///?} else {
@Mixin(LivingEntity.class)
public abstract class SteadyLiverExplosionMixin {
}
//?}
