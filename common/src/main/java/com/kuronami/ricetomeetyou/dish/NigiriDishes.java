package com.kuronami.ricetomeetyou.dish;

import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.prep.NigiriRecipes;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/** 0.2 の握り11品（魚介9品と炙り2品）。出来の補正は部品側で持ち、効果は決まった品だけ持つ（P2-7）。 */
public final class NigiriDishes {

    public static final FixedDish ZUKE = nigiri("zuke_nigiri", "zuke_tuna_fillet");
    public static final FixedDish HAMACHI = nigiri("hamachi_nigiri", "yellowtail_fillet");
    public static final FixedDish SEA_BREAM = nigiri("sea_bream_nigiri", "sea_bream_fillet",
            List.of(EffectIds.MEDETAI));
    public static final FixedDish SHIME_SABA = nigiri("shime_saba_nigiri", "shime_saba_fillet");
    public static final FixedDish KATSUO_TATAKI = nigiri("katsuo_tataki_nigiri", "katsuo_tataki_fillet");
    public static final FixedDish SHRIMP = nigiri("shrimp_nigiri", "raw_shrimp");
    public static final FixedDish SQUID = nigiri("squid_nigiri", "raw_squid");
    public static final FixedDish OCTOPUS = nigiri("octopus_nigiri", "raw_octopus",
            List.of(EffectIds.KYUBAN));
    public static final FixedDish SCALLOP = nigiri("scallop_nigiri", "scallop",
            List.of(EffectIds.HOTATE));
    public static final FixedDish SEARED_SALMON = nigiri("seared_salmon_nigiri", "seared_salmon_fillet");
    public static final FixedDish SEARED_WAGYU = nigiri("seared_wagyu_nigiri", "seared_marbled_beef");

    private static FixedDish nigiri(String name, String topping) {
        return nigiri(name, topping, List.of());
    }

    private static FixedDish nigiri(String name, String topping, List<String> effects) {
        return new FixedDish("rice_to_meet_you:" + name, "sushi_geta", HandWorkType.GRIP,
                List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:" + topping), effects);
    }

    private NigiriDishes() {
    }

    public static void register() {
        DishCatalog.registerFixed(ZUKE);
        DishCatalog.registerFixed(HAMACHI);
        DishCatalog.registerFixed(SEA_BREAM);
        DishCatalog.registerFixed(SHIME_SABA);
        DishCatalog.registerFixed(KATSUO_TATAKI);
        DishCatalog.registerFixed(SHRIMP);
        DishCatalog.registerFixed(SQUID);
        DishCatalog.registerFixed(OCTOPUS);
        DishCatalog.registerFixed(SCALLOP);
        DishCatalog.registerFixed(SEARED_SALMON);
        DishCatalog.registerFixed(SEARED_WAGYU);

        NigiriRecipes.registerOutput("rice_to_meet_you:zuke_tuna_fillet", "zuke_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:yellowtail_fillet", "hamachi_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:sea_bream_fillet", "sea_bream_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:shime_saba_fillet", "shime_saba_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:katsuo_tataki_fillet", "katsuo_tataki_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:raw_shrimp", "shrimp_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:raw_squid", "squid_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:raw_octopus", "octopus_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:scallop", "scallop_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:seared_salmon_fillet", "seared_salmon_nigiri");
    }
}
