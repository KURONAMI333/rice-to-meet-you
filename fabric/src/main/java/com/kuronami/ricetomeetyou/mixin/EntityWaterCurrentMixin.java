package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.effect.UpstreamBehavior;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;

@Mixin(Entity.class)
public abstract class EntityWaterCurrentMixin {

    @Redirect(
            method = "updateInWaterStateAndDoWaterCurrentPushing",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;updateFluidHeightAndDoFluidPushing(Lnet/minecraft/tags/TagKey;D)Z")
    )
    private boolean riceToMeetYou$upstreamIgnoresCurrent(Entity instance, TagKey<Fluid> tag, double pushSpeed) {
        if (instance instanceof LivingEntity living) {
            return instance.updateFluidHeightAndDoFluidPushing(tag, UpstreamBehavior.waterPushSpeed(living));
        }
        return instance.updateFluidHeightAndDoFluidPushing(tag, pushSpeed);
    }

    @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$upstreamIsNotPushed(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LivingEntity living && UpstreamBehavior.ignoresWaterCurrent(living)) {
            cir.setReturnValue(false);
        }
    }
}
