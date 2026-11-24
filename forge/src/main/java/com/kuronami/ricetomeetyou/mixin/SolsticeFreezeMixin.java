package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.register.ModMobEffects;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

@Mixin(LivingEntity.class)
public abstract class SolsticeFreezeMixin {

    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$solsticeCannotFreeze(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof Player player && player.hasEffect(ModMobEffects.solstice().get())) {
            cir.setReturnValue(false);
        }
    }
}
