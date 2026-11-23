package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.work.HandWorkType;

/** 0.4 P4-B のたこ焼き3品。効果は P4-F で割り当てるので空のまま登録する。 */
public final class P4bDishes {

    public static final FixedDish TAKOYAKI = dish("takoyaki",
            "grilled_takoyaki", "okonomi_sauce", "mayonnaise", "katsuobushi");
    public static final FixedDish NEGITAKO = dish("negitako",
            "grilled_takoyaki", "scallion", "soy_sauce");
    public static final FixedDish CHEESE_MENTAIKO_TAKOYAKI = dish("cheese_mentaiko_takoyaki",
            "grilled_takoyaki", "cheese", "mentaiko");

    public static final List<FixedDish> ALL = List.of(TAKOYAKI, NEGITAKO, CHEESE_MENTAIKO_TAKOYAKI);

    private P4bDishes() {
    }

    private static FixedDish dish(String id, String... ingredients) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : "rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), "plate", HandWorkType.TURN,
                ids.subList(1, ids.size()), List.of());
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
