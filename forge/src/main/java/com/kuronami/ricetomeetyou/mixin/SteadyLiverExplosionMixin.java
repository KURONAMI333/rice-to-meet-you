package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.register.ModMobEffects;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;

@Mixin(ProtectionEnchantment.class)
public abstract class SteadyLiverExplosionMixin {

    @Inject(method = "getExplosionKnockbackAfterDampener", at = @At("HEAD"), cancellable = true)
    private static void riceToMeetYou$steadyLiverIgnoresExplosionKnockback(LivingEntity entity, double distance,
            CallbackInfoReturnable<Double> cir) {
        if (entity.hasEffect(ModMobEffects.steadyLiver().get())) {
            cir.setReturnValue(0.0D);
        }
    }
}
