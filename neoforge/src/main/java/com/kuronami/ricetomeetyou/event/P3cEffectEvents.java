package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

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
        if (instance.is(ModMobEffects.omori())) {
            target.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, duration, amplifier));
        } else if (instance.is(ModMobEffects.iki())) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, 2));
        } else if (instance.is(ModMobEffects.yuagari())) {
            target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, duration, 1));
        } else if (instance.is(ModMobEffects.bukkake())) {
            target.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, duration));
        }
        if (target instanceof ServerPlayer player && instance.is(ModMobEffects.mashimashi())) {
            int cap = P3cEffectBehaviors.mashimashiFoodCap(player);
            if (player.getFoodData().getFoodLevel() < cap) {
                player.getFoodData().setFoodLevel(cap);
            }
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
        P3cEffectBehaviors.tickMashimashi(player);
    }
}
