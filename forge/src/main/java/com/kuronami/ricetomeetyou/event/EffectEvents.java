package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.event.entity.living.LivingBreatheEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;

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
        if (instance.getEffect() == ModMobEffects.marbled().get()) {
            if (target instanceof Player player) {
                player.getFoodData().setFoodLevel(20);
                player.getFoodData().setSaturation(20.0F);
            }
        } else if (instance.getEffect() == ModMobEffects.bountiful().get()) {
            target.addEffect(new MobEffectInstance(MobEffects.LUCK, duration, amplifier + 1));
        } else if (instance.getEffect() == ModMobEffects.avian().get()) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, duration, amplifier));
        }
    }

    public static void onIncomingDamage(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity living ? living : null;
        if (attacker != null) {
            double multiplier = EffectBehaviors.cleansingMultiplier(attacker, victim);
            if (multiplier != 1.0D) {
                event.setAmount((float) (event.getAmount() * multiplier));
            }
        }
        if (victim instanceof Player player && player.hasEffect(ModMobEffects.ink().get()) && attacker != null) {
            EffectBehaviors.blindAttackers(player, attacker);
        }
    }

    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide() || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (player.hasEffect(ModMobEffects.hanami().get())) {
            EffectBehaviors.tickHanami(serverLevel, player);
        }
        EffectBehaviors.tickMigration(serverLevel, player);
    }

    public static void onVanillaGameEvent(VanillaGameEvent event) {
        if (EffectBehaviors.teahouseQuiets(event.getCause())) {
            event.setCanceled(true);
        }
    }

    public static void onLivingFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.hasEffect(ModMobEffects.purupuu().get())) {
            event.setDamageMultiplier(0.0F);
        } else if (entity.hasEffect(ModMobEffects.fluffy().get())) {
            event.setDamageMultiplier(event.getDamageMultiplier() * 0.5F);
        }
    }

    public static void onLivingBreathe(LivingBreatheEvent event) {
        LivingEntity entity = event.getEntity();
        if (event.canBreathe() || !entity.hasEffect(ModMobEffects.wakame().get())) {
            return;
        }
        if (entity.getRandom().nextDouble() >= 1.0D / (EffectRules.WAKAME_OXYGEN_BONUS + 1.0D)) {
            event.setConsumeAirAmount(0);
        }
    }

    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        // 1.21.1 は水中で submerged_mining_speed（基本 0.2）を掛け、いそべは +0.8 ADD、水中採掘のエンチャントは
        // add_multiplied_total +4。いそべで エンチャント無し 0.2→1.0、有り 1.0→5.0 になり、どちらも ×5
        if (player.isEyeInFluid(FluidTags.WATER) && player.hasEffect(ModMobEffects.isobe().get())) {
            event.setNewSpeed(event.getNewSpeed() * 5.0F);
        }
    }
}
