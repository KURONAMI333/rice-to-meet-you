package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.effect.UpstreamBehavior;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

@Mixin(LivingEntity.class)
public abstract class LivingEntityWaterfallMixin {

    @Inject(method = "getFluidFallingAdjustedMovement", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$upstreamClimbsWaterfall(double gravity, boolean isFalling, Vec3 motion,
                                                       CallbackInfoReturnable<Vec3> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (isFalling && self.isInWater() && UpstreamBehavior.climbsFallingWater(self)) {
            cir.setReturnValue(motion);
        }
    }
}
