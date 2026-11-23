package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/** 0.4 P4-B のたこ焼き3品。 */
public final class P4bDishes {

    public static final FixedDish TAKOYAKI = dish("takoyaki", List.of(EffectIds.KUIDAORE),
            "grilled_takoyaki", "okonomi_sauce", "mayonnaise", "katsuobushi");
    public static final FixedDish NEGITAKO = dish("negitako", List.of(EffectIds.YAKUMI),
            "grilled_takoyaki", "scallion", "soy_sauce");
    public static final FixedDish CHEESE_MENTAIKO_TAKOYAKI = dish("cheese_mentaiko_takoyaki",
            List.of(EffectIds.KARAKUCHI), "grilled_takoyaki", "cheese", "mentaiko");

    public static final List<FixedDish> ALL = List.of(TAKOYAKI, NEGITAKO, CHEESE_MENTAIKO_TAKOYAKI);

    private P4bDishes() {
    }

    private static FixedDish dish(String id, List<String> effects, String... ingredients) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : "rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), "plate", HandWorkType.TURN,
                ids.subList(1, ids.size()), effects);
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
