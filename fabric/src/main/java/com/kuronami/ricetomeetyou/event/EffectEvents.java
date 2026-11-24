package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.VanillaGameEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.LivingIncomingDamageEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.MobEffectEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.PlayerTickEvent;

public final class EffectEvents {

    private EffectEvents() {
    }

    public static void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        MobEffectInstance instance = event.getEffectInstance();
        int duration = instance.getDuration();
        int amplifier = instance.getAmplifier();
        if (Fx.isEffect(instance.getEffect(), Fx.marbled())) {
            if (target instanceof Player player) {
                player.getFoodData().setFoodLevel(20);
                player.getFoodData().setSaturation(20.0F);
            }
        } else if (Fx.isEffect(instance.getEffect(), Fx.bountiful())) {
            target.addEffect(new MobEffectInstance(MobEffects.LUCK, duration, amplifier + 1));
        } else if (Fx.isEffect(instance.getEffect(), Fx.avian())) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, duration, amplifier));
        }
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity living ? living : null;
        if (attacker != null) {
            double multiplier = EffectBehaviors.cleansingMultiplier(attacker, victim);
            if (multiplier != 1.0D) {
                event.setAmount((float) (event.getAmount() * multiplier));
            }
        }
        if (victim instanceof Player player && player.hasEffect(Fx.ink()) && attacker != null) {
            EffectBehaviors.blindAttackers(player, attacker);
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (player.hasEffect(Fx.hanami())) {
            EffectBehaviors.tickHanami(serverLevel, player);
        }
        EffectBehaviors.tickMigration(serverLevel, player);
    }

    public static void onVanillaGameEvent(VanillaGameEvent event) {
        if (EffectBehaviors.teahouseQuiets(event.getCause())) {
            event.setCanceled(true);
        }
    }
}
