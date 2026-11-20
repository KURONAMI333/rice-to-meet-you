package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;

/** P2-7b: 握り8品とネギトロ軍艦の効果を NeoForge のイベントへつなぐ（P2-7a のクラスは変更しない）。 */
public final class P2_7bEffectEvents {

    private P2_7bEffectEvents() {
    }

    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            P2_7bBehaviors.restoreDishEffects(event.getOriginal(), event.getEntity());
        }
    }

    public static void onPickupXp(PlayerXpEvent.PickupXp event) {
        if (!event.getEntity().hasEffect(ModMobEffects.shusse())) {
            return;
        }
        ExperienceOrb orb = event.getOrb();
        int doubled = P2_7bBehaviors.doubledXpValue(orb.getValue());
        event.setCanceled(true);
        orb.discard();
        event.getEntity().giveExperiencePoints(doubled);
    }

    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity target = event.getEntity();
        MobEffectInstance incoming = event.getEffectInstance();
        Holder<MobEffect> effect = incoming.getEffect();
        if (P2_7bBehaviors.blocksFoodIllness(target, effect)
                || P2_7bBehaviors.blocksNextHarmful(target, incoming)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            if (P2_7bBehaviors.blocksNextHarmful(target, incoming)) {
                target.removeEffect(ModMobEffects.yakumi());
            }
        }
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        float clamped = P2_7bBehaviors.clampLethalDamage(event.getEntity(), event.getAmount());
        if (clamped != event.getAmount()) {
            event.setAmount(clamped);
            event.getEntity().removeEffect(ModMobEffects.hatsumono());
        }
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity living ? living : null;
        float boosted = P2_7bBehaviors.amplifiedAttack(attacker, event.getAmount());
        if (boosted != event.getAmount()) {
            event.setAmount(boosted);
        }
    }
}
