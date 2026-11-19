package com.kuronami.ricetomeetyou.dish;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.kuronami.ricetomeetyou.work.HandWorkType;

public final class DishCatalog {

    public static final FixedDish SALMON_NIGIRI = new FixedDish("rice_to_meet_you:salmon_nigiri", "sushi_geta",
            HandWorkType.GRIP, List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:salmon_fillet"),
            List.of("rice_to_meet_you:upstream"));

    public static final FixedDish MATCHA = new FixedDish("rice_to_meet_you:matcha", "chawan",
            HandWorkType.MIX, List.of("rice_to_meet_you:matcha_powder", "rice_to_meet_you:hot_water"),
            List.of());

    private static final List<FixedDish> BASE_FIXED = List.of(SALMON_NIGIRI, MATCHA);
    private static final List<FixedDish> EXTRA_FIXED = new ArrayList<>();

    public static final List<FixedDish> FIXED = new AbstractList<>() {
        @Override
        public FixedDish get(int index) {
            return index < BASE_FIXED.size()
                    ? BASE_FIXED.get(index)
                    : EXTRA_FIXED.get(index - BASE_FIXED.size());
        }

        @Override
        public int size() {
            return BASE_FIXED.size() + EXTRA_FIXED.size();
        }
    };

    public static final List<VariableDish> VARIABLE = List.of();

    public static void registerFixed(FixedDish dish) {
        EXTRA_FIXED.add(dish);
    }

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
