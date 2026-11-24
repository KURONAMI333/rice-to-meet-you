package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.event.P5EffectBehaviors;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** 朝顔: はしご・ツタを登る上向きの速さを上げる。バニラは登る速さを 0.2 に固定するので、その後の値に掛ける。 */
@Mixin(LivingEntity.class)
public abstract class AsagaoClimbMixin {

    @Inject(method = "handleRelativeFrictionAndCalculateMovement", at = @At("RETURN"), cancellable = true)
    private void riceToMeetYou$asagaoClimbsFaster(Vec3 deltaMovement, float friction,
                                                 CallbackInfoReturnable<Vec3> cir) {
        Vec3 boosted = P5EffectBehaviors.asagaoClimb((LivingEntity) (Object) this, cir.getReturnValue());
        if (boosted != cir.getReturnValue()) {
            cir.setReturnValue(boosted);
        }
    }
}
