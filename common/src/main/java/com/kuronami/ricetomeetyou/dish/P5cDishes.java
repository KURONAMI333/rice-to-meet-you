package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 0.5 P5-C の茶（緑茶・ほうじ茶・玄米茶）と甘酒。効果は EFFECTS の「甘味・茶」どおり。
 * 茶3品は茶碗の上で部品から組み上がり、出来は揉む・炒るのチェックを持つ部品から引き継ぐ。
 * 甘酒は味噌汁と同じく鍋で酒粕と砂糖を混ぜて作り（{@code pot/amazake}）、出来は混ぜるチェックから付く。
 */
public final class P5cDishes {

    public static final FixedDish GREEN_TEA = chawan("green_tea", List.of(EffectIds.ME_GA_SAERU),
            "sencha_leaves", "hot_water");
    public static final FixedDish HOJICHA = chawan("hojicha", List.of(EffectIds.HOTTO_SURU),
            "hojicha_leaves", "hot_water");
    public static final FixedDish GENMAICHA = chawan("genmaicha", List.of(EffectIds.HARAMOCHI),
            "sencha_leaves", "roasted_rice", "hot_water");
    public static final FixedDish AMAZAKE = chawan("amazake", List.of(EffectIds.NOMU_TENTEKI),
            "sake_lees", "minecraft:sugar");

    public static final List<FixedDish> ALL = List.of(GREEN_TEA, HOJICHA, GENMAICHA, AMAZAKE);

    private P5cDishes() {
    }

    private static FixedDish chawan(String id, List<String> effects, String... ingredients) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : "rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), "chawan", HandWorkType.MIX, ids.subList(1, ids.size()), effects);
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
