package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.LivingEntity;

/**
 * わかめは息の減りを鈍らせる。1.20.1 には呼吸のイベントが無いので、減少量を 0 に戻す。
 */
//? if <1.21 {
/*@Mixin(LivingEntity.class)
public abstract class WakameBreathMixin {

    @Inject(method = "decreaseAirSupply", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$wakameKeepsAir(int currentAir, CallbackInfoReturnable<Integer> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.hasEffect(Fx.wakame())) {
            return;
        }
        if (self.getRandom().nextDouble() >= 1.0D / (EffectRules.WAKAME_OXYGEN_BONUS + 1.0D)) {
            cir.setReturnValue(currentAir);
        }
    }
}
*///?} else {
@Mixin(LivingEntity.class)
public abstract class WakameBreathMixin {
}
//?}
