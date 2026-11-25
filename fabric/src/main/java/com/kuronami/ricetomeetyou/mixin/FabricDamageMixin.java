package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.event.EffectEvents;
import com.kuronami.ricetomeetyou.event.P2_7EffectEvents;
import com.kuronami.ricetomeetyou.event.P2_7bEffectEvents;
import com.kuronami.ricetomeetyou.event.P4fEffectEvents;
import com.kuronami.ricetomeetyou.event.P5EffectEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * NeoForge の LivingIncomingDamageEvent は hurt の無敵判定直後、LivingDamageEvent.Pre は
 * actuallyHurt の装甲・魔法軽減後（吸収前）に発火する。HEAD でバニラの早期 return と同じ判定をしてから
 * 同じハンドラを順に呼び、actuallyHurt は軽減後の値を書き換える位置へ当てる。
 */
@Mixin(LivingEntity.class)
public abstract class FabricDamageMixin {

    //? if >=26.1 {
    /*@ModifyVariable(method = "hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float riceToMeetYouIncomingDamage(float current, net.minecraft.server.level.ServerLevel level,
            DamageSource source, float amount) {
        return applyIncomingDamage(source, current);
    }

    @Inject(method = "hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At("HEAD"), cancellable = true)
    private void riceToMeetYouCancelDamage(net.minecraft.server.level.ServerLevel level, DamageSource source,
            float amount, CallbackInfoReturnable<Boolean> cir) {
        if (EventAdapters.consumeDamageCanceled()) {
            cir.setReturnValue(false);
        }
    }
    *///?} else {
    @ModifyVariable(method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float riceToMeetYouIncomingDamage(float current, DamageSource source, float amount) {
        return applyIncomingDamage(source, current);
    }

    @Inject(method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At("HEAD"), cancellable = true)
    private void riceToMeetYouCancelDamage(DamageSource source, float amount,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (EventAdapters.consumeDamageCanceled()) {
            cir.setReturnValue(false);
        }
    }
    //?}

    private float applyIncomingDamage(DamageSource source, float current) {
        LivingEntity victim = (LivingEntity) (Object) this;
        //? if >=26.1 {
        /*if (victim.isInvulnerableTo((net.minecraft.server.level.ServerLevel) victim.level(), source)
                || victim.level().isClientSide() || victim.isDeadOrDying()
        *///?} else {
        if (victim.isInvulnerableTo(source) || victim.level().isClientSide() || victim.isDeadOrDying()
        //?}

                || (source.is(DamageTypeTags.IS_FIRE) && victim.hasEffect(MobEffects.FIRE_RESISTANCE))) {
            EventAdapters.setDamageCanceled(false);
            return current;
        }
        EventAdapters.LivingIncomingDamageEvent event =
                new EventAdapters.LivingIncomingDamageEvent(victim, source, current);
        EffectEvents.onIncomingDamage(event);
        P2_7EffectEvents.onIncomingDamage(event);
        P2_7bEffectEvents.onIncomingDamage(event);
        P4fEffectEvents.onIncomingDamage(event);
        P5EffectEvents.onIncomingDamage(event);
        EventAdapters.setDamageCanceled(event.isCanceled());
        return event.getAmount();
    }

    @Redirect(method = "actuallyHurt",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;"
                    + "getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float riceToMeetYouDamagePre(LivingEntity entity, DamageSource source, float amount) {
        float afterMagic = ((FabricDamageMixin) (Object) entity).riceToMeetYouGetDamageAfterMagicAbsorb(source, amount);
        EventAdapters.LivingDamageEvent.Pre event = new EventAdapters.LivingDamageEvent.Pre(entity, afterMagic);
        P2_7bEffectEvents.onDamagePre(event);
        return event.getNewDamage();
    }

    @Invoker("getDamageAfterMagicAbsorb")
    protected abstract float riceToMeetYouGetDamageAfterMagicAbsorb(DamageSource source, float amount);
}
