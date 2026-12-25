package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 0.3 の料理26品。器は丼、手の型は湯切り（LIFT）。BASE_FIXED は触らず registerFixed で足す。
 * 丼の容量は6（VesselCatalog）なので、部品は既存の豚骨・味噌ラーメンと同じく6つまでにする（PENDING #80）。
 */
public final class P3cDishes {

    public static final FixedDish SHOYU_RAMEN = dish("shoyu_ramen", EffectIds.YONAKI_SOBA,
            "chicken_broth", "soy_sauce", "boiled_noodles_medium", "chashu", "naruto", "nori");
    public static final FixedDish SHIO_RAMEN = dish("shio_ramen", EffectIds.CLEANSING,
            "chicken_broth", "salt", "boiled_noodles_medium", "chashu", "menma", "scallion");
    public static final FixedDish TSUKEMEN = dish("tsukemen", EffectIds.OMORI,
            "tonkotsu_broth", "soy_sauce", "boiled_noodles_thick", "chashu", "ajitama", "nori");
    public static final FixedDish ICHIRAN_RAMEN = dish("ichiran_ramen", EffectIds.AJISHUCHU,
            "tonkotsu_broth", "ichiran_sauce", "boiled_noodles_thin", "chashu", "scallion");
    public static final FixedDish JIRO_RAMEN = dish("jiro_ramen", EffectIds.MASHIMASHI,
            "tonkotsu_broth", "soy_sauce", "boiled_noodles_thick", "bean_sprouts",
            "chashu", "garlic");

    public static final FixedDish KAKE_SOBA = noodle("kake_soba", "boiled_soba", EffectIds.TACHIGUI, "tsuyu", "scallion");
    public static final FixedDish KITSUNE_SOBA = noodle("kitsune_soba", "boiled_soba", EffectIds.INARI, "tsuyu", "inari_age");
    public static final FixedDish TANUKI_SOBA = noodle("tanuki_soba", "boiled_soba", EffectIds.BAKASU, "tsuyu", "tempura_crumbs");
    public static final FixedDish TEMPURA_SOBA = noodle("tempura_soba", "boiled_soba", EffectIds.BOUNTIFUL, "tsuyu", "shrimp_tempura");
    public static final FixedDish TSUKIMI_SOBA = noodle("tsukimi_soba", "boiled_soba", EffectIds.TSUKIMI, "tsuyu", "minecraft:egg");
    public static final FixedDish WAKAME_SOBA = noodle("wakame_soba", "boiled_soba", EffectIds.WAKAME, "tsuyu", "wakame");
    public static final FixedDish ZARU_SOBA = platedNoodle("zaru_soba", "boiled_soba", EffectIds.IKI, "nori");
    public static final FixedDish TEN_ZARU = platedNoodle("ten_zaru", "boiled_soba", EffectIds.BOUNTIFUL, "nori", "shrimp_tempura");

    public static final FixedDish KAKE_UDON = noodle("kake_udon", "boiled_udon", EffectIds.TACHIGUI, "tsuyu", "scallion");
    public static final FixedDish KITSUNE_UDON = noodle("kitsune_udon", "boiled_udon", EffectIds.INARI, "tsuyu", "inari_age");
    public static final FixedDish TANUKI_UDON = noodle("tanuki_udon", "boiled_udon", EffectIds.BAKASU, "tsuyu", "tempura_crumbs");
    public static final FixedDish TEMPURA_UDON = noodle("tempura_udon", "boiled_udon", EffectIds.BOUNTIFUL, "tsuyu", "shrimp_tempura");
    public static final FixedDish TSUKIMI_UDON = noodle("tsukimi_udon", "boiled_udon", EffectIds.TSUKIMI, "tsuyu", "minecraft:egg");
    public static final FixedDish WAKAME_UDON = noodle("wakame_udon", "boiled_udon", EffectIds.WAKAME, "tsuyu", "wakame");
    public static final FixedDish KAMAAGE_UDON = noodle("kamaage_udon", "boiled_udon", EffectIds.YUAGARI);
    public static final FixedDish KAMATAMA_UDON = noodle("kamatama_udon", "boiled_udon", EffectIds.FLUFFY, "minecraft:egg");
    public static final FixedDish BUKKAKE_UDON = noodle("bukkake_udon", "boiled_udon", EffectIds.BUKKAKE, "tsuyu", "grated_daikon");
    public static final FixedDish NIKU_UDON = noodle("niku_udon", "boiled_udon", EffectIds.USHI_NO_CHIKARA, "tsuyu", "simmered_beef");
    public static final FixedDish NIKU_SOBA = noodle("niku_soba", "boiled_soba", EffectIds.USHI_NO_CHIKARA, "tsuyu", "simmered_beef");
    public static final FixedDish CHIKUWA_TEN_UDON = noodle("chikuwa_ten_udon", "boiled_udon", EffectIds.CHIKUWA, "tsuyu", "chikuwa_tempura");
    public static final FixedDish CHIKUWA_TEN_SOBA = noodle("chikuwa_ten_soba", "boiled_soba", EffectIds.CHIKUWA, "tsuyu", "chikuwa_tempura");

    public static final List<FixedDish> ALL = List.of(
            SHOYU_RAMEN, SHIO_RAMEN, TSUKEMEN, ICHIRAN_RAMEN, JIRO_RAMEN,
            KAKE_SOBA, KITSUNE_SOBA, TANUKI_SOBA, TEMPURA_SOBA, TSUKIMI_SOBA, WAKAME_SOBA,
            ZARU_SOBA, TEN_ZARU,
            KAKE_UDON, KITSUNE_UDON, TANUKI_UDON, TEMPURA_UDON, TSUKIMI_UDON, WAKAME_UDON,
            KAMAAGE_UDON, KAMATAMA_UDON, BUKKAKE_UDON, NIKU_UDON, NIKU_SOBA,
            CHIKUWA_TEN_UDON, CHIKUWA_TEN_SOBA);

    private P3cDishes() {
    }

    private static FixedDish dish(String id, String effect, String... ingredients) {
        return dishIn(id, "donburi", effect, ingredients);
    }

    private static FixedDish dishIn(String id, String vessel, String effect, String... ingredients) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : "rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), vessel, HandWorkType.LIFT,
                ids.subList(1, ids.size()), List.of(effect));
    }

    private static FixedDish noodle(String id, String noodle, String effect, String... toppings) {
        List<String> ingredients = new ArrayList<>();
        ingredients.add(noodle);
        for (String topping : toppings) {
            ingredients.add(topping);
        }
        return dish(id, effect, ingredients.toArray(String[]::new));
    }

    private static FixedDish platedNoodle(String id, String noodle, String effect, String... toppings) {
        List<String> ingredients = new ArrayList<>();
        ingredients.add(noodle);
        for (String topping : toppings) {
            ingredients.add(topping);
        }
        return dishIn(id, "plate", effect, ingredients.toArray(String[]::new));
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
