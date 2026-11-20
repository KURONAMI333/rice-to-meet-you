package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** P2-7b: 握り8品とネギトロ軍艦の効果の中身。イベントと GameTest の両方から同じ判定を呼ぶ。 */
public final class P2_7bBehaviors {

    private P2_7bBehaviors() {
    }

    /** 漬け: 死亡前に付いていた本MODの効果だけ、残り時間つきで生き返った側へ戻す。 */
    public static void restoreDishEffects(Player original, Player revived) {
        if (original == null || !original.hasEffect(ModMobEffects.zuke())) {
            return;
        }
        for (MobEffectInstance instance : original.getActiveEffects()) {
            Holder<MobEffect> effect = instance.getEffect();
            ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(effect.value());
            if (id != null && RiceToMeetYou.MODID.equals(id.getNamespace())) {
                revived.addEffect(new MobEffectInstance(effect, instance.getDuration(), instance.getAmplifier(),
                        instance.isAmbient(), instance.isVisible()));
            }
        }
    }

    /** 出世: 拾う経験値オーブの量を2倍にする（XpChange は再帰するので使わない）。 */
    public static int doubledXpValue(int value) {
        return (int) Math.round(value * EffectRules.SHUSSE_XP_MULTIPLIER);
    }

    /** 酢締め: 生肉・腐った肉・クモの目由来の空腹と毒を付けない。 */
    public static boolean blocksFoodIllness(LivingEntity target, Holder<MobEffect> incoming) {
        return target.hasEffect(ModMobEffects.sujime())
                && (incoming.equals(MobEffects.HUNGER) || incoming.equals(MobEffects.POISON));
    }

    /** 初物七十五日: 致死ダメージを「今の体力−1」に減らす。 */
    public static float clampLethalDamage(LivingEntity victim, float amount) {
        if (victim.hasEffect(ModMobEffects.hatsumono()) && victim.getHealth() - amount <= 0.0F) {
            return Math.max(0.0F, victim.getHealth() - 1.0F);
        }
        return amount;
    }

    /** 炙り: 燃えている間だけ攻撃ダメージを1.5倍にする。攻撃力の属性はいじらない。 */
    public static float amplifiedAttack(LivingEntity attacker, float amount) {
        if (attacker != null && attacker.hasEffect(ModMobEffects.aburi()) && attacker.isOnFire()) {
            return amount * EffectRules.ABURI_DAMAGE_MULTIPLIER;
        }
        return amount;
    }

    /** 薬味: 次に来る悪い効果を1回だけ付けない。 */
    public static boolean blocksNextHarmful(LivingEntity target, MobEffectInstance incoming) {
        return target.hasEffect(ModMobEffects.yakumi())
                && incoming.getEffect().value().getCategory() == MobEffectCategory.HARMFUL;
    }
}
