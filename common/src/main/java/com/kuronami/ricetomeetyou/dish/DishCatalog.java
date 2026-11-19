package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.kuronami.ricetomeetyou.work.HandWorkType;

public final class DishCatalog {

    public static final FixedDish SALMON_NIGIRI = new FixedDish("rice_to_meet_you:salmon_nigiri", "sushi_geta",
            HandWorkType.GRIP, List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:salmon_fillet"),
            List.of("rice_to_meet_you:upstream"));

    public static final FixedDish PUFFERFISH_NIGIRI = new FixedDish("rice_to_meet_you:pufferfish_nigiri", "sushi_geta",
            HandWorkType.GRIP, List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:pufferfish_fillet"),
            List.of("rice_to_meet_you:poison_binder"));

    public static final FixedDish MATCHA = new FixedDish("rice_to_meet_you:matcha", "chawan",
            HandWorkType.MIX, List.of("rice_to_meet_you:matcha_powder", "rice_to_meet_you:hot_water"),
            List.of());

    public static final List<FixedDish> FIXED = List.of(SALMON_NIGIRI, PUFFERFISH_NIGIRI, MATCHA);
    public static final List<VariableDish> VARIABLE = List.of();

    private DishCatalog() {
    }

    public static List<String> validate(List<FixedDish> dishes, Set<String> knownEffects) {
        List<String> problems = new ArrayList<>();
        for (FixedDish dish : dishes) {
            if (dish.workType() == null) {
                problems.add(dish.id() + ": missing work type");
            }
            for (String effect : dish.effects()) {
                if (!knownEffects.contains(effect)) {
                    problems.add(dish.id() + ": unknown effect " + effect);
                }
            }
        }
        return problems;
    }
}
