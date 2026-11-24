package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.event.P5EffectBehaviors;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.PowderSnowBlock;

/** 椿: 革のブーツと同じく粉雪の上を沈まずに歩ける。 */
@Mixin(PowderSnowBlock.class)
public abstract class TsubakiPowderSnowMixin {

    @Inject(method = "canEntityWalkOnPowderSnow", at = @At("RETURN"), cancellable = true)
    private static void riceToMeetYou$tsubakiWalksOnPowderSnow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && P5EffectBehaviors.tsubakiWalksOnPowderSnow(entity)) {
            cir.setReturnValue(true);
        }
    }
}
