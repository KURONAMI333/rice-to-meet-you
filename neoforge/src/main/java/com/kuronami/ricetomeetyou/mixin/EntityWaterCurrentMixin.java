package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.effect.UpstreamBehavior;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

//? if >=26.4 {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;

@Mixin(Entity.class)
public abstract class EntityWaterCurrentMixin {

    @WrapOperation(
            method = "updateFluidInteraction",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityFluidInteraction;update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Z")
    )
    private boolean riceToMeetYou$upstreamIgnoresCurrent(EntityFluidInteraction instance, Entity entity,
                                                         java.util.function.Predicate<Fluid> push,
                                                         Operation<Boolean> original) {
        if (entity instanceof LivingEntity living && UpstreamBehavior.ignoresWaterCurrent(living)) {
            return original.call(instance, entity, (java.util.function.Predicate<Fluid>) fluid -> false);
        }
        return original.call(instance, entity, push);
    }

    @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$upstreamIsNotPushed(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LivingEntity living && UpstreamBehavior.ignoresWaterCurrent(living)) {
            cir.setReturnValue(false);
        }
    }
}
*///?} else if >=26.1 {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.entity.LivingEntity;

@Mixin(Entity.class)
public abstract class EntityWaterCurrentMixin {

    @WrapOperation(
            method = "updateFluidInteraction",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityFluidInteraction;update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Z")
    )
    private boolean riceToMeetYou$upstreamIgnoresCurrent(EntityFluidInteraction instance, Entity entity,
                                                         java.util.function.Predicate<net.neoforged.neoforge.fluids.FluidType> push,
                                                         Operation<Boolean> original) {
        if (entity instanceof LivingEntity living && UpstreamBehavior.ignoresWaterCurrent(living)) {
            return original.call(instance, entity, (java.util.function.Predicate<net.neoforged.neoforge.fluids.FluidType>) type -> false);
        }
        return original.call(instance, entity, push);
    }

    @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$upstreamIsNotPushed(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LivingEntity living && UpstreamBehavior.ignoresWaterCurrent(living)) {
            cir.setReturnValue(false);
        }
    }
}
*///?} else {
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;

@Mixin(Entity.class)
public abstract class EntityWaterCurrentMixin {

    @WrapOperation(
            method = "updateInWaterStateAndDoWaterCurrentPushing",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;updateFluidHeightAndDoFluidPushing(Lnet/minecraft/tags/TagKey;D)Z")
    )
    private boolean riceToMeetYou$upstreamIgnoresCurrent(Entity instance, TagKey<Fluid> tag, double pushSpeed,
                                                         Operation<Boolean> original) {
        if (instance instanceof LivingEntity living) {
            return original.call(instance, tag, UpstreamBehavior.waterPushSpeed(living));
        }
        return original.call(instance, tag, pushSpeed);
    }

    @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$upstreamIsNotPushed(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LivingEntity living && UpstreamBehavior.ignoresWaterCurrent(living)) {
            cir.setReturnValue(false);
        }
    }
}
//?}
