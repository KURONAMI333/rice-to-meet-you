package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.work.HandWorkType;

/** 0.4 の「握る・切る・混ぜる」の族。効果は P4-F で割り当てるので空のまま登録する。 */
public final class P4eDishes {

    public static final FixedDish TUNAMAYO_ONIGIRI = onigiri("tunamayo_onigiri", "tuna_mayo");
    public static final FixedDish MENTAIKO_ONIGIRI = onigiri("mentaiko_onigiri", "mentaiko");
    public static final FixedDish KOMBU_ONIGIRI = onigiri("kombu_onigiri", "kombu_tsukudani");
    public static final FixedDish OKAKA_ONIGIRI = onigiri("okaka_onigiri", "katsuobushi");
    public static final FixedDish SHIGURE_ONIGIRI = onigiri("shigure_onigiri", "beef_shigureni");
    public static final FixedDish YAKI_ONIGIRI = dish("yaki_onigiri", "plate", HandWorkType.GRIP,
            "salt_onigiri", "soy_sauce");
    public static final FixedDish FUTOMAKI = dish("futomaki", "sushi_geta", HandWorkType.GRIP,
            "futomaki_base_3", "scallion");
    public static final FixedDish HIAYAYAKKO = dish("hiyayakko", "plate", HandWorkType.CUT,
            "tofu", "scallion", "ginger", "katsuobushi", "soy_sauce");
    public static final FixedDish GYUDON = dish("gyudon", "donburi", HandWorkType.CUT,
            "cooked_rice", "simmered_beef", "red_ginger");
    public static final FixedDish OYAKODON = dish("oyakodon", "donburi", HandWorkType.CUT,
            "cooked_rice", "oyako_toji", "scallion");
    public static final FixedDish KATSUDON = dish("katsudon", "donburi", HandWorkType.LIFT,
            "cooked_rice", "katsu_toji");
    public static final FixedDish MISO_SOUP = dish("miso_soup", "chawan", HandWorkType.MIX,
            "tofu", "wakame", "miso");
    public static final FixedDish TONJIRU = dish("tonjiru", "chawan", HandWorkType.MIX,
            "minecraft:porkchop", "tonjiru_vegetables", "miso");
    public static final FixedDish SALMON_CHAZUKE = dish("salmon_chazuke", "chawan", HandWorkType.MIX,
            "cooked_rice", "grilled_salmon", "tea_leaves");
    public static final FixedDish MENTAIKO_CHAZUKE = dish("mentaiko_chazuke", "chawan", HandWorkType.MIX,
            "cooked_rice", "mentaiko", "tea_leaves");

    public static final List<FixedDish> ALL = List.of(
            TUNAMAYO_ONIGIRI, MENTAIKO_ONIGIRI, KOMBU_ONIGIRI, OKAKA_ONIGIRI,
            SHIGURE_ONIGIRI, YAKI_ONIGIRI, FUTOMAKI, HIAYAYAKKO, GYUDON, OYAKODON,
            MISO_SOUP, TONJIRU, SALMON_CHAZUKE, MENTAIKO_CHAZUKE, KATSUDON);

    private P4eDishes() {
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
