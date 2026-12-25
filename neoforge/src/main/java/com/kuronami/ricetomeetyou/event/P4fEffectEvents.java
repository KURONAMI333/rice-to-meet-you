package com.kuronami.ricetomeetyou.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** P4-F: 0.4 の料理の効果を NeoForge のイベントへつなぐ。 */
public final class P4fEffectEvents {

    private P4fEffectEvents() {
    }

    public static void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        MobEffectInstance instance = event.getEffectInstance();
        if (instance.is(com.kuronami.ricetomeetyou.register.ModMobEffects.reba())) {
            P4fEffectBehaviors.clearWeakness(target);
        }
        P4fEffectBehaviors.mirrorMapped(target, instance);
    }

    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity target = event.getEntity();
        if (P4fEffectBehaviors.blocksWeakness(target, event.getEffectInstance().getEffect())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    public static void onAttack(AttackEntityEvent event) {
        if (event.getTarget() instanceof LivingEntity victim) {
            P4fEffectBehaviors.setAttackerOnFire(event.getEntity(), victim);
        }
    }

    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        // 効果がある時だけ、他の MOD の補正を含む今の速さに掛ける
        if (event.getEntity().hasEffect(com.kuronami.ricetomeetyou.register.ModMobEffects.sunagimo())) {
            event.setNewSpeed(P4fEffectBehaviors.miningSpeed(
                    event.getEntity(), event.getState(), event.getNewSpeed()));
        }
        event.setNewSpeed(com.kuronami.ricetomeetyou.gather.IsoChiselItem.compensateWaterPenalty(
                event.getEntity(), event.getState(), event.getNewSpeed()));
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        // 無敵時間中の被弾はバニラがほぼ無効にするので、鉄板もサバを読むも使わない
        //? if >=26.1 {
        /* if (victim.getInvulnerableTime() > 10) {
        *///?} else {
        if (victim.invulnerableTime > 10) {
        //?}
            return;
        }
        float softened = P4fEffectBehaviors.softenHit(victim, event.getAmount());
        if (softened != event.getAmount()) {
            event.setAmount(softened);
        }
        if (P4fEffectBehaviors.dodgesHit(victim, victim.getRandom().nextDouble())) {
            event.setCanceled(true);
        }
    }

    public static void onDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer killer) {
            P4fEffectBehaviors.extendStrength(killer);
        }
    }

    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player dead && !dead.level().isClientSide()) {
            for (net.minecraft.world.entity.item.ItemEntity item : event.getDrops()) {
                P4fEffectBehaviors.markDeathDrop(item, dead);
            }
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        P4fEffectBehaviors.pullExperience(level, player);
        P4fEffectBehaviors.tickAttributes(player);
        P4fEffectBehaviors.pullItems(level, player);
        P4fEffectBehaviors.freezeSurface(level, player);
        P4fEffectBehaviors.attractAnimals(level, player);
        P4fEffectBehaviors.pushMonsters(level, player);
    }
}
