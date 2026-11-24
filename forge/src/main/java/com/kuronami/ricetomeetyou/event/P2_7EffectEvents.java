package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.effect.SakizukeState;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.fox.Fox;
*///?} else {
import net.minecraft.world.entity.animal.Fox;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.TickEvent;

/** 0.2 の料理の効果を NeoForge のイベントへつなぐ（0.1 の EffectEvents は変更しない）。 */
public final class P2_7EffectEvents {

    private P2_7EffectEvents() {
    }

    public static void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        P2_7Behaviors.clearGuardedEffects(target);
        if (!(target instanceof ServerPlayer player)) {
            return;
        }
        MobEffectInstance instance = event.getEffectInstance();
        if (instance.getEffect() == ModMobEffects.tarafuku().get()) {
            player.getFoodData().setFoodLevel(20);
            player.getFoodData().setSaturation(20.0F);
        } else if (instance.getEffect() == ModMobEffects.steadyLiver().get()) {
            //? if >=26.1 {
            /* player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,
                    EffectRules.STEADY_LIVER_RESISTANCE_TICKS, 1));
            *///?} else {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,
                    EffectRules.STEADY_LIVER_RESISTANCE_TICKS, 1));
            //?}
        } else if (instance.getEffect() == ModMobEffects.sakizuke().get()) {
            SakizukeState.mark(player.getUUID());
        } else if (instance.getEffect() == ModMobEffects.temakiParty().get() && player.level() instanceof ServerLevel level) {
            double r = EffectRules.PARTY_RADIUS;
            AABB area = new AABB(player.getX() - r, player.getY() - r, player.getZ() - r,
                    player.getX() + r, player.getY() + r, player.getZ() + r);
            for (Player friend : level.getEntitiesOfClass(Player.class, area)) {
                P2_7Behaviors.temakiPartyHeals(player, friend);
            }
        }
    }

    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (P2_7Behaviors.guardsAgainst(event.getEntity(), event.getEffectInstance().getEffect())) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }

    public static void onIncomingDamage(LivingHurtEvent event) {
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity living ? living : null;
        if (attacker != null) {
            P2_7Behaviors.togeReflects(event.getEntity(), attacker, event.getAmount(), event.getSource());
        }
    }

    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer killer
                && killer.level() instanceof ServerLevel level) {
            //? if >=26.1 {
            /* P2_7Behaviors.applyTekkaba(killer, event.getDrops(), level.getRandom());
            *///?} else {
            P2_7Behaviors.applyTekkaba(killer, event.getDrops(), level.random);
            //?}
        }
    }

    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        Player parent = event.getCausedByPlayer();
        if (parent != null && event.getChild() != null && parent.level() instanceof ServerLevel level) {
            P2_7Behaviors.kodakaraTwin(level, parent, event.getChild());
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
        P2_7Behaviors.rationRestores(player);
        if (player.hasEffect(ModMobEffects.inari().get()) && player.tickCount % EffectRules.INARI_SCAN_INTERVAL == 0) {
            double r = EffectRules.INARI_RADIUS;
            AABB area = new AABB(player.getX() - r, player.getY() - r, player.getZ() - r,
                    player.getX() + r, player.getY() + r, player.getZ() + r);
            for (Fox fox : level.getEntitiesOfClass(Fox.class, area)) {
                P2_7Behaviors.inariCharms(player, fox);
            }
        }
    }
}
