package com.kuronami.ricetomeetyou.effect;

import java.util.List;
import java.util.Optional;

import com.kuronami.ricetomeetyou.dish.EffectApplication;
import com.kuronami.ricetomeetyou.dish.W100Dishes;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
//? if >=1.21.11 {
/* import net.minecraft.world.entity.animal.equine.AbstractHorse;
*///?} else {
import net.minecraft.world.entity.animal.horse.AbstractHorse;
//?}
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;

/**
 * 料理を食べ終えた時に効果を付ける。料理アイテムの食べ終わりから呼ぶ。
 * 不出来は効果なし。特上は料理の効果に加えて舌鼓（待ち時間中は出ない）。
 * うま味を持っていると料理の効果の時間が伸びて、うま味を1つ消費する。
 * 親子は自分と近くの飼い慣らした動物、いしゃいらずは悪い効果を消して回復する。
 * レジストリに無い効果の ID は飛ばす（他の段の料理が先に入っても落ちない）。
 */
public final class DishEffects {

    private DishEffects() {
    }

    public static void onEaten(LivingEntity eater, Quality quality, List<EffectApplication> effects) {
        if (eater.level().isClientSide() || quality == Quality.POOR) {
            return;
        }
        boolean umami = !effects.isEmpty() && eater.hasEffect(com.kuronami.ricetomeetyou.compat.Effects.effect(ModMobEffects.umami()));
        if (umami) {
            // 先に使い切る（昆布おにぎりで付け直したうま味まで消さない）
            eater.removeEffect(com.kuronami.ricetomeetyou.compat.Effects.effect(ModMobEffects.umami()));
        }
        for (EffectApplication effect : effects) {
            int duration = umami
                    ? (int) Math.round(effect.durationTicks() * EffectRules.UMAMI_DURATION_MULTIPLIER)
                    : effect.durationTicks();
            resolve(effect.effectId()).ifPresent(holder ->
                    eater.addEffect(com.kuronami.ricetomeetyou.compat.Effects.instance(holder, duration)));
        }
        if (contains(effects, EffectIds.GUDAKUSAN) && eater instanceof Player player) {
            // 具だくさん: 満腹度と隠れ値を一度に大きく回復する（続けて満腹にはしない）
            player.getFoodData().eat(EffectRules.GUDAKUSAN_FOOD, EffectRules.GUDAKUSAN_SATURATION_MODIFIER);
        }
        boolean oyako = contains(effects, EffectIds.OYAKO);
        boolean ishairazu = contains(effects, EffectIds.ISHAIRAZU);
        if (oyako) {
            applyOyako(eater);
        }
        if (ishairazu) {
            applyIshairazu(eater);
        }
        if (quality == Quality.SUPERB && ShitatsuzumiCooldown.canTrigger(eater, eater.level())) {
            Shitatsuzumi.apply(eater);
            ShitatsuzumiCooldown.mark(eater, eater.level());
        }
    }

    private static boolean contains(List<EffectApplication> effects, String effectId) {
        return effects.stream().anyMatch(effect -> effect.effectId().equals(effectId));
    }

    private static void applyOyako(LivingEntity eater) {
        eater.addEffect(new MobEffectInstance(MobEffects.REGENERATION, EffectRules.OYAKO_REGENERATION_TICKS));
        if (eater.level() instanceof ServerLevel level) {
            // 飼い慣らした動物（犬猫・オウムと、馬・ロバ・ラマなど）
            for (Animal animal : level.getEntitiesOfClass(Animal.class,
                    eater.getBoundingBox().inflate(EffectRules.OYAKO_RADIUS),
                    a -> a instanceof TamableAnimal tame ? tame.isTame()
                            : a instanceof AbstractHorse horse && horse.isTamed())) {
                animal.addEffect(new MobEffectInstance(MobEffects.REGENERATION,
                        EffectRules.OYAKO_REGENERATION_TICKS));
            }
        }
    }

    private static void applyIshairazu(LivingEntity eater) {
        clearHarmfulEffects(eater);
        eater.heal(EffectRules.ISHAIRAZU_HEAL);
    }

    public static void applyBonusEffects(LivingEntity eater, Quality quality,
                                          List<W100Dishes.VanillaBonus> bonuses,
                                          boolean cleansesHarmful) {
        if (eater.level().isClientSide() || quality == Quality.POOR) {
            return;
        }
        if (cleansesHarmful) {
            clearHarmfulEffects(eater);
        }
        if (bonuses == null || bonuses.isEmpty()) {
            return;
        }
        for (W100Dishes.VanillaBonus bonus : bonuses) {
            resolve(bonus.effectId()).ifPresent(holder ->
                    eater.addEffect(com.kuronami.ricetomeetyou.compat.Effects.instance(
                            holder, bonus.durationTicks(), bonus.amplifier())));
        }
    }

    public static void applyPoorPenalties(LivingEntity eater, List<W100Dishes.VanillaBonus> penalties) {
        if (eater.level().isClientSide() || penalties == null || penalties.isEmpty()) {
            return;
        }
        for (W100Dishes.VanillaBonus penalty : penalties) {
            resolve(penalty.effectId()).ifPresent(holder ->
                    eater.addEffect(com.kuronami.ricetomeetyou.compat.Effects.instance(
                            holder, penalty.durationTicks(), penalty.amplifier())));
        }
    }

    private static void clearHarmfulEffects(LivingEntity eater) {
        List<Holder<MobEffect>> harmful = eater.getActiveEffects().stream()
                .map(com.kuronami.ricetomeetyou.compat.Effects::holderOf)
                .filter(holder -> holder.value().getCategory() == MobEffectCategory.HARMFUL)
                .toList();
        for (Holder<MobEffect> holder : harmful) {
            eater.removeEffect(com.kuronami.ricetomeetyou.compat.Effects.effect(holder));
        }
    }

    static Optional<? extends Holder<MobEffect>> resolve(String effectId) {
        //? if >=1.21.11 {
        /*Identifier id = Identifier.tryParse(effectId);
        *///?} else {
        ResourceLocation id = ResourceLocation.tryParse(effectId);
        //?}
        //? if >=1.21.11 {
        /*return id == null ? Optional.empty() : BuiltInRegistries.MOB_EFFECT.get(id);
        *///?} else if >=1.21 {
        return id == null ? Optional.empty() : BuiltInRegistries.MOB_EFFECT.getHolder(id);
        //?} else {
        /*if (id == null) {
            return Optional.empty();
        }
        MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(id);
        return effect == null ? Optional.empty() : Optional.of(Holder.direct(effect));
        *///?}
    }
}
