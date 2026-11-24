package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.LivingDamageEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.LivingDeathEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.LivingIncomingDamageEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.MobEffectEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.PlayerEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.PlayerXpEvent;

/** P2-7b: 握り8品とネギトロ軍艦の効果を NeoForge のイベントへつなぐ（P2-7a のクラスは変更しない）。 */
public final class P2_7bEffectEvents {

    private P2_7bEffectEvents() {
    }

    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            P2_7bBehaviors.snapshotDishEffects(player);
        }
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
        // 拾うこと自体は取り消さない（修繕・まとまったオーブの残り数をバニラに任せる）。上乗せ分だけ渡す。
        int bonus = P2_7bBehaviors.shusseBonusXp(event.getOrb().getValue());
        if (bonus > 0) {
            event.getEntity().giveExperiencePoints(bonus);
        }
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

    /** 防具などで減らした後の値で判定する（受ける前の値では、実は死なない一撃でも使い切ってしまう）。 */
    public static void onDamagePre(LivingDamageEvent.Pre event) {
        float clamped = P2_7bBehaviors.clampLethalDamage(event.getEntity(), event.getNewDamage());
        if (clamped != event.getNewDamage()) {
            event.setNewDamage(clamped);
            event.getEntity().removeEffect(ModMobEffects.hatsumono());
        }
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity living ? living : null;
        float boosted = P2_7bBehaviors.amplifiedAttack(attacker, event.getAmount());
        if (boosted != event.getAmount()) {
            event.setAmount(boosted);
        }
    }
}
