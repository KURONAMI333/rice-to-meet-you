package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.event.EffectBehaviors;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

@Mixin(LivingEntity.class)
public abstract class SnowlandFrictionMixin {

    @Inject(method = "getFrictionInfluencedSpeed", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$snowlandRunsOnIce(float friction, CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Player player && player.hasEffect(ModMobEffects.snowland()) && self.onGround()
                && friction > EffectRules.SNOWLAND_GROUND_FRICTION
                && EffectBehaviors.isIcy(self.level().getBlockState(self.blockPosition().below()))) {
            float f = EffectRules.SNOWLAND_GROUND_FRICTION;
            float base = self.getSpeed() * (0.216F / (f * f * f));
            cir.setReturnValue(base * EffectRules.SNOWLAND_SPEED_MULTIPLIER);
        }
    }
}
