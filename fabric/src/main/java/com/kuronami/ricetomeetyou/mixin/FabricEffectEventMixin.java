package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.event.EffectEvents;
import com.kuronami.ricetomeetyou.event.P2_7EffectEvents;
import com.kuronami.ricetomeetyou.event.P2_7bEffectEvents;
import com.kuronami.ricetomeetyou.event.P3cEffectEvents;
import com.kuronami.ricetomeetyou.event.P4fEffectEvents;
import com.kuronami.ricetomeetyou.event.P5EffectEvents;
import com.kuronami.ricetomeetyou.event.PoisonBinderEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/** NeoForge の MobEffectEvent.Applicable / Added を Fabric で再現する。 */
@Mixin(LivingEntity.class)
public abstract class FabricEffectEventMixin {

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z",
            at = @At("HEAD"), cancellable = true)
    private void washokuBlockEffect(MobEffectInstance instance, CallbackInfoReturnable<Boolean> cir) {
        if (((LivingEntity) (Object) this).level().isClientSide()) {
            return;
        }
        EventAdapters.MobEffectEvent.Applicable event =
                new EventAdapters.MobEffectEvent.Applicable((LivingEntity) (Object) this, instance);
        PoisonBinderEvents.onMobEffectApplicable(event);
        P2_7EffectEvents.onEffectApplicable(event);
        P2_7bEffectEvents.onEffectApplicable(event);
        P4fEffectEvents.onEffectApplicable(event);
        if (event.result() == EventAdapters.MobEffectEvent.Applicable.Result.DO_NOT_APPLY) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z",
            at = @At("RETURN"))
    private void washokuAfterEffect(MobEffectInstance instance, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            return;
        }
        EventAdapters.MobEffectEvent.Added event =
                new EventAdapters.MobEffectEvent.Added((LivingEntity) (Object) this, instance);
        EffectEvents.onEffectAdded(event);
        P2_7EffectEvents.onEffectAdded(event);
        P3cEffectEvents.onEffectAdded(event);
        P4fEffectEvents.onEffectAdded(event);
        P5EffectEvents.onEffectAdded(event);
    }

    @Unique
    private MobEffectInstance washokuRemovedEffect;

//? if >=1.21 {
    @Inject(method = "removeEffect(Lnet/minecraft/core/Holder;)Z",
            at = @At("HEAD"))
    private void washokuBeforeRemove(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
//?} else {
/*
    @Inject(method = "removeEffect(Lnet/minecraft/world/effect/MobEffect;)Z",
            at = @At("HEAD"))
    private void washokuBeforeRemove(net.minecraft.world.effect.MobEffect effect, CallbackInfoReturnable<Boolean> cir) {
*///?}
        this.washokuRemovedEffect = ((LivingEntity) (Object) this).getEffect(effect);
    }

//? if >=1.21 {
    @Inject(method = "removeEffect(Lnet/minecraft/core/Holder;)Z",
            at = @At("RETURN"))
    private void washokuAfterRemove(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
//?} else {
/*
    @Inject(method = "removeEffect(Lnet/minecraft/world/effect/MobEffect;)Z",
            at = @At("RETURN"))
    private void washokuAfterRemove(net.minecraft.world.effect.MobEffect effect, CallbackInfoReturnable<Boolean> cir) {
*///?}
        if (cir.getReturnValue() && this.washokuRemovedEffect != null) {
            P5EffectEvents.onEffectRemoved(
                    new EventAdapters.MobEffectEvent.Remove((LivingEntity) (Object) this, this.washokuRemovedEffect));
        }
        this.washokuRemovedEffect = null;
    }
}
