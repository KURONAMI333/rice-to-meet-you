package com.kuronami.ricetomeetyou.dish;

import java.util.List;

import com.kuronami.ricetomeetyou.work.HandWorkType;

/** 0.2 の寿司の残り（巻物・軍艦・玉子の握り）。効果は P2-7 でまとめて付けるので空。 */
public final class P2_5aDishes {

    public static final FixedDish TEKKA_MAKI = sushi("tekka_maki",
            "sushi_rice", "tuna_akami_fillet", "nori");
    public static final FixedDish FUTOMAKI = sushi("futomaki",
            "sushi_rice", "nori", "tamagoyaki", "raw_shrimp", "raw_eel", "scallion");
    public static final FixedDish TEMAKI = sushi("temaki",
            "sushi_rice", "nori", "salmon_fillet");
    public static final FixedDish INARI = sushi("inari",
            "sushi_rice", "fried_tofu");
    public static final FixedDish IKURA_GUNKAN = sushi("ikura_gunkan",
            "sushi_rice", "nori", "ikura");
    public static final FixedDish UNI_GUNKAN = sushi("uni_gunkan",
            "sushi_rice", "nori", "sea_urchin");
    public static final FixedDish TARAKO_GUNKAN = sushi("tarako_gunkan",
            "sushi_rice", "nori", "tarako");
    public static final FixedDish NEGITORO_GUNKAN = sushi("negitoro_gunkan",
            "sushi_rice", "nori", "tuna_toro_fillet", "scallion");
    public static final FixedDish TUNAMAYO_GUNKAN = sushi("tunamayo_gunkan",
            "sushi_rice", "nori", "raw_tuna", "mayonnaise");
    public static final FixedDish TAMAGO_NIGIRI = sushi("tamago_nigiri",
            "sushi_rice", "tamagoyaki");

    public static final List<FixedDish> ALL = List.of(TEKKA_MAKI, FUTOMAKI, TEMAKI, INARI,
            IKURA_GUNKAN, UNI_GUNKAN, TARAKO_GUNKAN, NEGITORO_GUNKAN, TUNAMAYO_GUNKAN, TAMAGO_NIGIRI);

    private P2_5aDishes() {
    }

    private static FixedDish sushi(String path, String... ingredients) {
        java.util.List<String> ids = new java.util.ArrayList<>();
        ids.add("rice_to_meet_you:" + path);
        for (String ingredient : ingredients) {
            ids.add("rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), "sushi_geta", HandWorkType.GRIP,
                ids.subList(1, ids.size()), List.of());
    }

    public static void register() {
        for (FixedDish dish : ALL) {
            DishCatalog.registerFixed(dish);
        }
    }
}
