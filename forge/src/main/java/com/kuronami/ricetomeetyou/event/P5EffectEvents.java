package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerSpawnPhantomsEvent;
import net.minecraftforge.event.TickEvent;

/** P5-6: 0.5 の甘味と茶の効果を NeoForge のイベントへつなぐ。 */
public final class P5EffectEvents {

    private P5EffectEvents() {
    }

    public static void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        MobEffectInstance instance = event.getEffectInstance();
        P5EffectBehaviors.mirrorMapped(target, instance);
        if (instance.getEffect() == ModMobEffects.hottoSuru().get()) {
            P5EffectBehaviors.halveBadEffects(target);
        }
    }

    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        LivingEntity target = event.getEntity();
        MobEffectInstance removed = event.getEffectInstance();
        if (target.level().isClientSide() || removed == null) {
            return;
        }
        P5EffectBehaviors.removeMirrored(target, removed);
    }

    public static void onMobSpawnPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        for (Player player : level.players()) {
            if (P5EffectBehaviors.blocksNaturalSpawn(player,
                    new net.minecraft.world.phys.Vec3(event.getX(), event.getY(), event.getZ()),
                    event.getSpawnType())) {
                event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
                return;
            }
        }
    }

    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewTarget();
        if (target == null) {
            return;
        }
        if (P5EffectBehaviors.blocksPiglinTarget(event.getEntity(), target)
                || P5EffectBehaviors.blocksBeeAnger(event.getEntity(), target)) {
            event.setCanceled(true);
        }
    }

    public static void onIncomingDamage(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (P5EffectBehaviors.blocksStarvation(victim, event.getSource())) {
            event.setCanceled(true);
            return;
        }
        if (victim.hasEffect(com.kuronami.ricetomeetyou.register.ModMobEffects.kiin().get())
                && event.getSource().is(DamageTypes.LAVA)) {
            event.setAmount(P5EffectBehaviors.lavaDamage(event.getAmount()));
        }
    }

    public static void onPlayerSpawnPhantoms(PlayerSpawnPhantomsEvent event) {
        if (!P5EffectBehaviors.allowsPhantoms(event.getEntity())) {
            event.setResult(PlayerSpawnPhantomsEvent.Result.DENY);
        }
    }

    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer killer
                && event.getEntity().level() instanceof ServerLevel level) {
            P5EffectBehaviors.duplicateAnimalDrops(level, killer, event.getEntity(), event.getDrops());
        }
    }

    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide() || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        P5EffectBehaviors.guardPets(level, player);
        P5EffectBehaviors.dropExperience(level, player);
        P5EffectBehaviors.healInWater(player);
        P5EffectBehaviors.attractCats(level, player);
        P5EffectBehaviors.glowNearbyMobs(level, player);
        P5EffectBehaviors.extinguishFire(player);
        P5EffectBehaviors.healWhileRiding(player);
        P5EffectBehaviors.growCrops(level, player);
        P5EffectBehaviors.slowFood(player);
    }
}
