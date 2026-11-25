package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.MobEffectEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.PlayerTickEvent;

/** 0.3 の麺の効果を NeoForge のイベントへつなぐ。 */
public final class P3cEffectEvents {

    private P3cEffectEvents() {
    }

    public static void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        MobEffectInstance instance = event.getEffectInstance();
        int duration = instance.getDuration();
        int amplifier = instance.getAmplifier();
        if (Fx.isEffect(instance.getEffect(), Fx.omori())) {
            //? if >=26.1 {
            /*target.addEffect(new MobEffectInstance(MobEffects.HASTE, duration, amplifier));
            *///?} else {
            target.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, duration, amplifier));
            //?}
        } else if (Fx.isEffect(instance.getEffect(), Fx.iki())) {
            //? if >=26.1 {
            /*target.addEffect(new MobEffectInstance(MobEffects.SPEED, duration, 2));
            *///?} else {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, 2));
            //?}
        } else if (Fx.isEffect(instance.getEffect(), Fx.yuagari())) {

            target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, duration, 1));
        } else if (Fx.isEffect(instance.getEffect(), Fx.bukkake())) {
            target.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, duration));
        }
        if (target instanceof ServerPlayer player && Fx.isEffect(instance.getEffect(), Fx.mashimashi())) {
            // 満腹度の上限は FoodData 側（MashimashiFoodCapMixin）で効果中だけ上げる。持ち主を先に渡しておく。
            MashimashiFoodOwner.bind(player);
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        P3cEffectBehaviors.tickYonakiSoba(player);
        P3cEffectBehaviors.tickTsukimi(player);
        P3cEffectBehaviors.clearHiddenTargets(level, player);
        P3cEffectBehaviors.bukkakeExtinguish(player);
        P3cEffectBehaviors.tickChikuwa(player);
    }
}
