package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 0.4 の「握る・切る・混ぜる」の族。効果は1品1つ、お茶漬けだけ2つ。
 * ツナマヨ=非常食、明太子=辛口、昆布=うま味、おかか=かつお節、しぐれ=牛の力、
 * 焼きおにぎり=香ばしい、太巻き=恵方、冷奴=豆腐建築、牛丼=牛の力、親子丼=親子、
 * かつ丼=げんだん、味噌汁=いしゃいらず、豚汁=ぐだくさん、鮭茶漬け=ぶぶ漬け＋遡上、
 * 明太子茶漬け=ぶぶ漬け＋辛口。
 */
public final class P4eDishes {

    public static final FixedDish TUNAMAYO_ONIGIRI =
            effects(onigiri("tunamayo_onigiri", "tuna_mayo"), EffectIds.EMERGENCY_RATION);
    public static final FixedDish MENTAIKO_ONIGIRI =
            effects(onigiri("mentaiko_onigiri", "mentaiko"), EffectIds.KARAKUCHI);
    public static final FixedDish KOMBU_ONIGIRI =
            effects(onigiri("kombu_onigiri", "kombu_tsukudani"), EffectIds.UMAMI);
    public static final FixedDish OKAKA_ONIGIRI =
            effects(onigiri("okaka_onigiri", "katsuobushi"), EffectIds.KATSUO_BUSHI);
    public static final FixedDish SHIGURE_ONIGIRI =
            effects(onigiri("shigure_onigiri", "beef_shigureni"), EffectIds.USHI_NO_CHIKARA);
    public static final FixedDish YAKI_ONIGIRI = effects(dish("yaki_onigiri", "plate", HandWorkType.GRIP,
            "salt_onigiri", "soy_sauce"), EffectIds.KOUBASHII);
    public static final FixedDish FUTOMAKI = effects(dish("futomaki", "sushi_geta", HandWorkType.GRIP,
            "futomaki_base_3", "scallion"), EffectIds.EHOU);
    public static final FixedDish HIAYAYAKKO = effects(dish("hiyayakko", "plate", HandWorkType.CUT,
            "tofu", "scallion", "ginger", "katsuobushi", "soy_sauce"), EffectIds.TOUFU_KENCHIKU);
    public static final FixedDish GYUDON = effects(dish("gyudon", "donburi", HandWorkType.CUT,
            "cooked_rice", "simmered_beef", "red_ginger"), EffectIds.USHI_NO_CHIKARA);
    public static final FixedDish OYAKODON = effects(dish("oyakodon", "donburi", HandWorkType.CUT,
            "cooked_rice", "oyako_toji", "scallion"), EffectIds.OYAKO);
    public static final FixedDish KATSUDON = effects(dish("katsudon", "donburi", HandWorkType.LIFT,
            "cooked_rice", "katsu_toji"), EffectIds.GENDAN);
    public static final FixedDish MISO_SOUP = effects(dish("miso_soup", "chawan", HandWorkType.MIX,
            "tofu", "wakame", "miso"), EffectIds.ISHAIRAZU);
    public static final FixedDish TONJIRU = effects(dish("tonjiru", "chawan", HandWorkType.MIX,
            "minecraft:porkchop", "tonjiru_vegetables", "miso"), EffectIds.GUDAKUSAN);
    public static final FixedDish SALMON_CHAZUKE = effects(dish("salmon_chazuke", "chawan", HandWorkType.MIX,
            "cooked_rice", "grilled_salmon", "tea_leaves"), EffectIds.BUBUZUKE, EffectIds.UPSTREAM);
    public static final FixedDish MENTAIKO_CHAZUKE = effects(
            dish("mentaiko_chazuke", "chawan", HandWorkType.MIX,
                    "cooked_rice", "mentaiko", "tea_leaves"),
            EffectIds.BUBUZUKE, EffectIds.KARAKUCHI);

    public static final List<FixedDish> ALL = List.of(
            TUNAMAYO_ONIGIRI, MENTAIKO_ONIGIRI, KOMBU_ONIGIRI, OKAKA_ONIGIRI,
            SHIGURE_ONIGIRI, YAKI_ONIGIRI, FUTOMAKI, HIAYAYAKKO, GYUDON, OYAKODON,
            MISO_SOUP, TONJIRU, SALMON_CHAZUKE, MENTAIKO_CHAZUKE, KATSUDON);

    private P4eDishes() {
    }

    private static FixedDish effects(FixedDish dish, String... effects) {
        return new FixedDish(dish.id(), dish.vessel(), dish.workType(), dish.ingredients(), List.of(effects));
    }

    private static FixedDish onigiri(String id, String filling) {
        return dish(id, "plate", HandWorkType.GRIP, "cooked_rice", filling);
    }

    private static FixedDish dish(String id, String vessel, HandWorkType work, String... ingredients) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : "rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), vessel, work, ids.subList(1, ids.size()), List.of());
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
