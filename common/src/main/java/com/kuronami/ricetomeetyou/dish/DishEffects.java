package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.effect.SakizukeState;
import com.kuronami.ricetomeetyou.prep.PoisonMark;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 料理アイテムから付く効果を決める。食べた時（器の上・手に持って）とツールチップの両方がここを通る。
 * 固定の料理は定義表の効果、刺身・海鮮丼は載せた具の効果（PieceEffects）。不出来は効果なし。
 */
public final class DishEffects {

    private DishEffects() {
    }

    /** 料理として扱う物か（固定の料理、または具で決まる料理）。不出来でも料理ではある。 */
    public static boolean isCatalogDish(ItemStack dish) {
        return fixedFor(dish) != null || isVariable(dish);
    }

    public static List<EffectApplication> effectsFor(ItemStack dish) {
        List<EffectApplication> effects = new ArrayList<>();
        if (dish.isEmpty() || ModDataComponents.getQuality(dish) == Quality.POOR) {
            return effects;
        }
        int duration = EffectDurations.forQuality(ModDataComponents.getQuality(dish));
        FixedDish fixed = fixedFor(dish);
        if (fixed != null) {
            for (String effectId : fixed.effects()) {
                effects.add(new EffectApplication(effectId, duration));
            }
            return effects;
        }
        if (isVariable(dish)) {
            List<String> sources = new ArrayList<>();
            for (var ingredient : ModDataComponents.getIngredients(dish)) {
                sources.add(ingredient.id());
            }
            return PieceEffects.split(sources, duration);
        }
        return effects;
    }

    public static void apply(ItemStack dish, Player player) {
        applyPoison(dish, player);
        if (dish.isEmpty() || !isCatalogDish(dish)) {
            return;
        }
        Quality quality = ModDataComponents.getQuality(dish);
        Quality servedQuality = SakizukeState.applyOnce(player.getUUID(), quality);
        ItemStack served = dish;
        if (servedQuality != quality) {
            served = dish.copy();
            ModDataComponents.setQuality(served, servedQuality);
        }
        // 未登録の効果を飛ばす・不出来は無し・特上の舌鼓・サーバーだけ、は本体の処理に任せる
        com.kuronami.ricetomeetyou.effect.DishEffects.onEaten(player, servedQuality, effectsFor(served));
        String itemId = BuiltInRegistries.ITEM.getKey(dish.getItem()).toString();
        if (servedQuality == Quality.POOR) {
            com.kuronami.ricetomeetyou.effect.DishEffects.applyPoorPenalties(
                    player,
                    W100Dishes.poorPenaltiesFor(itemId));
        } else {
            com.kuronami.ricetomeetyou.effect.DishEffects.applyBonusEffects(
                    player,
                    servedQuality,
                    W100Dishes.bonusEffectsFor(itemId),
                    W100Dishes.cleansesHarmful(itemId));
        }
    }

    /** 毒の印が付いた料理を食べた時、バニラのフグと同じ効果を与える（器・手持ちの両方から呼ぶ）。 */
    public static void applyPoison(ItemStack dish, Player player) {
        if (dish.isEmpty() || player.level().isClientSide()) {
            return;
        }
        PoisonMark mark = ModDataComponents.get(dish, ModDataComponents.POISON);
        if (mark == null || !mark.poisonous()) {
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 1200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 2));
        //? if >=1.21.11 {
        /*player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 300, 0));
        *///?} else {
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 300, 0));
        //?}
    }

    private static FixedDish fixedFor(ItemStack dish) {
        if (dish.isEmpty()) {
            return null;
        }
        String itemId = BuiltInRegistries.ITEM.getKey(dish.getItem()).toString();
        for (FixedDish fixed : DishCatalog.FIXED) {
            if (fixed.id().equals(itemId)) {
                return fixed;
            }
        }
        return null;
    }

    private static boolean isVariable(ItemStack dish) {
        return dish.is(ModItems.SASHIMI.get()) || dish.is(ModItems.KAISENDON.get())
                || dish.is(ModItems.CHIRASHI.get());
    }
}
