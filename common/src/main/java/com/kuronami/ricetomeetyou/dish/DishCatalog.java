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
            List.of("rice_to_meet_you:teahouse"));

    public static final FixedDish TONKOTSU_RAMEN = new FixedDish("rice_to_meet_you:tonkotsu_ramen", "donburi",
            HandWorkType.LIFT,
            List.of("rice_to_meet_you:tonkotsu_broth", "rice_to_meet_you:soy_sauce",
                    "rice_to_meet_you:boiled_noodles_thin", "rice_to_meet_you:chashu",
                    "rice_to_meet_you:scallion", "rice_to_meet_you:red_ginger"),
            List.of("rice_to_meet_you:stout"));

    public static final FixedDish MISO_RAMEN = new FixedDish("rice_to_meet_you:miso_ramen", "donburi",
            HandWorkType.LIFT,
            List.of("rice_to_meet_you:tonkotsu_broth", "rice_to_meet_you:miso",
                    "rice_to_meet_you:boiled_noodles_thick", "rice_to_meet_you:bean_sprouts",
                    "rice_to_meet_you:cabbage", "rice_to_meet_you:chashu"),
            List.of("rice_to_meet_you:snowland"));

    public static final FixedDish SHRIMP_TEMPURA = new FixedDish("rice_to_meet_you:shrimp_tempura", "plate",
            HandWorkType.LIFT, List.of("rice_to_meet_you:shrimp_tempura"), List.of("rice_to_meet_you:bountiful"));

    public static final FixedDish TEMPURA_DON = new FixedDish("rice_to_meet_you:tempura_don", "donburi",
            HandWorkType.LIFT,
            List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:shrimp_tempura",
                    "rice_to_meet_you:squid_tempura", "rice_to_meet_you:pumpkin_tempura",
                    "rice_to_meet_you:tsuyu"),
            List.of("rice_to_meet_you:bountiful", "rice_to_meet_you:ink", "rice_to_meet_you:solstice"));

    public static final FixedDish YAKITORI_MOMO = new FixedDish("rice_to_meet_you:yakitori_momo", "plate",
            HandWorkType.TURN, List.of("rice_to_meet_you:yakitori_momo"), List.of("rice_to_meet_you:avian"));

    public static final FixedDish SALT_GRILLED_SALMON = new FixedDish("rice_to_meet_you:salt_grilled_salmon",
            "plate", HandWorkType.TURN,
            List.of("rice_to_meet_you:salt_grilled_salmon", "rice_to_meet_you:grated_daikon"), List.of("rice_to_meet_you:upstream"));

    public static final FixedDish YAKITORI_MOMO_TARE = new FixedDish("rice_to_meet_you:yakitori_momo_tare",
            "plate", HandWorkType.TURN, List.of("rice_to_meet_you:yakitori_momo_tare"), List.of("rice_to_meet_you:avian"));

    public static final FixedDish TUNA_AKAMI_NIGIRI = new FixedDish("rice_to_meet_you:tuna_akami_nigiri", "sushi_geta",
            HandWorkType.GRIP, List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:tuna_akami_fillet"),
            List.of("rice_to_meet_you:migration"));

    public static final FixedDish TUNA_TORO_NIGIRI = new FixedDish("rice_to_meet_you:tuna_toro_nigiri", "sushi_geta",
            HandWorkType.GRIP, List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:tuna_toro_fillet"),
            List.of("rice_to_meet_you:marbled"));

    public static final FixedDish SALT_ONIGIRI = new FixedDish("rice_to_meet_you:salt_onigiri", "plate",
            HandWorkType.GRIP, List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:salt"), List.of("rice_to_meet_you:cleansing"));

    public static final FixedDish SALMON_ONIGIRI = new FixedDish("rice_to_meet_you:salmon_onigiri", "plate",
            HandWorkType.GRIP, List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:grilled_salmon"),
            List.of("rice_to_meet_you:upstream"));

    public static final FixedDish SANSHOKU_DANGO = new FixedDish("rice_to_meet_you:sanshoku_dango", "plate",
            HandWorkType.GRIP, List.of("rice_to_meet_you:dango", "rice_to_meet_you:strawberry"),
            List.of("rice_to_meet_you:hanami"));

    public static final FixedDish DAIFUKU = new FixedDish("rice_to_meet_you:daifuku", "plate",
            HandWorkType.GRIP, List.of("rice_to_meet_you:mochi", "rice_to_meet_you:adzuki_paste"), List.of("rice_to_meet_you:daifuku"));

    public static final FixedDish SAKE = new FixedDish("rice_to_meet_you:sake", "isshobin",
            HandWorkType.MIX, List.of("rice_to_meet_you:rice"), List.of("rice_to_meet_you:tipsy"));

    private static final List<FixedDish> BASE_FIXED = List.of(SALMON_NIGIRI, MATCHA, TONKOTSU_RAMEN,
            MISO_RAMEN, SHRIMP_TEMPURA, TEMPURA_DON, YAKITORI_MOMO, YAKITORI_MOMO_TARE,
            SALT_GRILLED_SALMON, TUNA_AKAMI_NIGIRI, TUNA_TORO_NIGIRI, SALT_ONIGIRI, SALMON_ONIGIRI,
            SANSHOKU_DANGO, DAIFUKU, SAKE);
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

    /** ちらし寿司。丼のメニューで選び、酢飯に好きな具を並べる。具で名前は変わらない。 */
    public static final VariableDish CHIRASHI = new VariableDish("rice_to_meet_you:chirashi", "donburi", List.of());

    public static final List<VariableDish> VARIABLE = List.of(SASHIMI, KAISENDON, CHIRASHI);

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
