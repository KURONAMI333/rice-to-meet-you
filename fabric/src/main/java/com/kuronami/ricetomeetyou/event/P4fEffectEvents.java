package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.platform.fabric.Fx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.LivingDeathEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.LivingDropsEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.LivingIncomingDamageEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.MobEffectEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.AttackEntityEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.PlayerEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.PlayerTickEvent;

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
        if (Fx.isEffect(instance.getEffect(), Fx.reba())) {
            P4fEffectBehaviors.clearWeakness(target);
        }
        P4fEffectBehaviors.mirrorMapped(target, instance);
    }

    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity target = event.getEntity();
        if (P4fEffectBehaviors.blocksWeakness(target, event.getEffectInstance())) {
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
        if (event.getEntity().hasEffect(Fx.sunagimo())) {
            event.setNewSpeed(P4fEffectBehaviors.miningSpeed(
                    event.getEntity(), event.getState(), event.getNewSpeed()));
        }
        event.setNewSpeed(com.kuronami.ricetomeetyou.gather.IsoChiselItem.compensateWaterPenalty(
                event.getEntity(), event.getState(), event.getNewSpeed()));
        //? if <1.21 {
        /*// 1.20.1 には水中採掘速度の属性が無いので、バニラが水中で割った後の速さに掛け戻す
        // 1.21.1 は水中で submerged_mining_speed（基本 0.2）を掛け、いそべは +0.8 ADD、水中採掘のエンチャントは
        // add_multiplied_total +4。いそべで エンチャント無し 0.2→1.0、有り 1.0→5.0 になり、どちらも ×5
        if (event.getEntity().isEyeInFluid(FluidTags.WATER)
                && event.getEntity().hasEffect(Fx.isobe())) {
            event.setNewSpeed(event.getNewSpeed() * 5.0F);
        }
        *///?}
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
