package com.kuronami.ricetomeetyou.dish;

import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/** 0.2 の寿司の残り2品（ネギトロ軍艦・うなぎの握り）。ネギトロ軍艦の効果（薬味）は P2-7b の効果ができてから付ける。 */
public final class P2_5dDishes {

    public static final FixedDish NEGITORO_GUNKAN = sushi("negitoro_gunkan", List.of(EffectIds.YAKUMI),
            "gunkan_base", "negitoro");
    public static final FixedDish EEL_NIGIRI = sushi("eel_nigiri", List.of(EffectIds.DOYO_NO_USHI),
            "sushi_rice", "kabayaki");

    public static final List<FixedDish> ALL = List.of(NEGITORO_GUNKAN, EEL_NIGIRI);

    private P2_5dDishes() {
    }

    private static FixedDish sushi(String path, List<String> effects, String... ingredients) {
        java.util.List<String> ids = new java.util.ArrayList<>();
        ids.add("rice_to_meet_you:" + path);
        for (String ingredient : ingredients) {
            ids.add("rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), "sushi_geta", HandWorkType.GRIP,
                ids.subList(1, ids.size()), effects);
    }

    public static void register() {
        for (FixedDish dish : ALL) {
            DishCatalog.registerFixed(dish);
        }
    }
}
