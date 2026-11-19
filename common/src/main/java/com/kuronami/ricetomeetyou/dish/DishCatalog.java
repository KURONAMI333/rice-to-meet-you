package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class DishCatalog {

    public static final List<FixedDish> FIXED = List.of();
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
