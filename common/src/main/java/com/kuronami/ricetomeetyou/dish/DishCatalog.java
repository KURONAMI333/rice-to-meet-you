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

    public static final FixedDish TUNA_AKAMI_NIGIRI = new FixedDish("rice_to_meet_you:tuna_akami_nigiri", "sushi_geta",
            HandWorkType.GRIP, List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:tuna_akami_fillet"),
            List.of());

    public static final FixedDish TUNA_TORO_NIGIRI = new FixedDish("rice_to_meet_you:tuna_toro_nigiri", "sushi_geta",
            HandWorkType.GRIP, List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:tuna_toro_fillet"),
            List.of());

    public static final FixedDish SALT_ONIGIRI = new FixedDish("rice_to_meet_you:salt_onigiri", "plate",
            HandWorkType.GRIP, List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:salt"), List.of());

    public static final FixedDish SALMON_ONIGIRI = new FixedDish("rice_to_meet_you:salmon_onigiri", "plate",
            HandWorkType.GRIP, List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:grilled_salmon"),
            List.of());

    public static final FixedDish SANSHOKU_DANGO = new FixedDish("rice_to_meet_you:sanshoku_dango", "plate",
            HandWorkType.GRIP, List.of("rice_to_meet_you:dango", "minecraft:stick"), List.of());

    public static final FixedDish DAIFUKU = new FixedDish("rice_to_meet_you:daifuku", "plate",
            HandWorkType.GRIP, List.of("rice_to_meet_you:mochi", "rice_to_meet_you:adzuki_paste"), List.of());

    public static final FixedDish SAKE = new FixedDish("rice_to_meet_you:sake", "isshobin",
            HandWorkType.MIX, List.of("rice_to_meet_you:rice"), List.of());

    private static final List<FixedDish> BASE_FIXED = List.of(SALMON_NIGIRI, MATCHA, TUNA_AKAMI_NIGIRI,
            TUNA_TORO_NIGIRI, SALT_ONIGIRI, SALMON_ONIGIRI, SANSHOKU_DANGO, DAIFUKU, SAKE);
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

    public static final VariableDish SASHIMI = new VariableDish("rice_to_meet_you:sashimi", "plate", List.of());

    public static final VariableDish KAISENDON = new VariableDish("rice_to_meet_you:kaisendon", "donburi",
            List.of(
                    new NamingRule(List.of("rice_to_meet_you:tuna_akami"),
                            "rice_to_meet_you:dish.kaisendon.tekka"),
                    new NamingRule(List.of("rice_to_meet_you:tuna_toro"),
                            "rice_to_meet_you:dish.kaisendon.tekka"),
                    new NamingRule(List.of("minecraft:salmon"),
                            "rice_to_meet_you:dish.kaisendon.salmon")));

    public static final List<VariableDish> VARIABLE = List.of(SASHIMI, KAISENDON);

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
