package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.event.P2_7cBehaviors;

import net.minecraft.world.entity.LivingEntity;

/** 吸盤: 壁に接して進もうとしている時、登れる状態にする。壁やはしご以外の登り判定は変えない。 */
@Mixin(LivingEntity.class)
public abstract class KyubanClimbMixin {

    @Inject(method = "onClimbable", at = @At("RETURN"), cancellable = true)
    private void riceToMeetYou$kyubanClimbsWalls(CallbackInfoReturnable<Boolean> cir) {
        if (P2_7cBehaviors.kyubanCanClimb((LivingEntity) (Object) this)) {
            cir.setReturnValue(true);
        }
    }
}
