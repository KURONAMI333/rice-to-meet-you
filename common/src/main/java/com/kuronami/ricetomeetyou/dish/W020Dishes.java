package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 0.2.0 の和食 18 品。
 * 4 品（和牛ステーキ丼・ひつまぶし・わさび丼・抹茶いちごパフェ）は {@link BowlAssembly} で器の上から組み上げ、
 * 残り 14 品は鍋・フライパン・揚げ鍋・握り台で直接作る。
 */
public final class W020Dishes {

    public static final FixedDish SUKIYAKI = dish("sukiyaki", "donabe",
            HandWorkType.MIX, List.of(EffectIds.SHIMOFURI), "sukiyaki_prep", "soy_sauce", "sugar");
    public static final FixedDish SHABU_SHABU = dish("shabu_shabu", "donabe",
            HandWorkType.MIX, List.of(EffectIds.CLEANSING), "shabu_prep", "dashi", "grated_daikon");
    public static final FixedDish WAGYU_GARLIC_STEAK = dish("wagyu_garlic_steak", "plate",
            HandWorkType.TURN, List.of(EffectIds.SHIMOFURI), "marbled_beef", "garlic", "wasabi");
    public static final FixedDish WAGYU_STEAK_DON = dish("wagyu_steak_don", "donburi",
            HandWorkType.LIFT, List.of(EffectIds.DOYO_NO_USHI), "cooked_rice", "wagyu_garlic_steak", "soy_sauce");
    public static final FixedDish KARAAGE = dish("karaage", "plate",
            HandWorkType.MIX, List.of(EffectIds.AVIAN), "seasoned_chicken", "katakuriko");
    public static final FixedDish SHOGAYAKI = dish("shogayaki", "plate",
            HandWorkType.TURN, List.of(EffectIds.STOUT), "pork", "ginger", "soy_sauce");
    public static final FixedDish GYOZA = dish("gyoza", "plate",
            HandWorkType.TURN, List.of(EffectIds.TARAFUKU), "raw_gyoza", "wheat_flour");
    public static final FixedDish YAKISOBA = dish("yakisoba", "plate",
            HandWorkType.TURN, List.of(EffectIds.YONAKI_SOBA), "boiled_noodles_medium", "cabbage", "okonomi_sauce");
    public static final FixedDish NIKUJAGA = dish("nikujaga", "plate",
            HandWorkType.MIX, List.of(EffectIds.BOUNTIFUL), "nikujaga_prep", "dashi", "soy_sauce");
    public static final FixedDish ODEN = dish("oden", "donabe",
            HandWorkType.MIX, List.of(EffectIds.SOLSTICE), "oden_prep", "dashi", "soy_sauce");
    public static final FixedDish EBI_FRY = dish("ebi_fry", "plate",
            HandWorkType.MIX, List.of(EffectIds.MIGRATION), "breaded_shrimp");
    public static final FixedDish KOROKKE = dish("korokke", "plate",
            HandWorkType.MIX, List.of(EffectIds.TARAFUKU), "raw_korokke");
    public static final FixedDish HARAKOMESHI = dish("harakomeshi", "donburi",
            HandWorkType.GRIP, List.of(EffectIds.UPSTREAM), "salmon_rice", "ikura");
    public static final FixedDish HITSUMABUSHI = dish("hitsumabushi", "donburi",
            HandWorkType.LIFT, List.of(EffectIds.DOYO_NO_USHI), "cooked_rice", "kabayaki", "wasabi");
    public static final FixedDish WASABI_DON = dish("wasabi_don", "donburi",
            HandWorkType.LIFT, List.of(EffectIds.WASABI), "cooked_rice", "katsuobushi", "wasabi");
    public static final FixedDish MATCHA_STRAWBERRY_PARFAIT = dish("matcha_strawberry_parfait", "chawan",
            HandWorkType.LIFT, List.of(EffectIds.DAIFUKU), "matcha_kanten", "strawberry", "dango");
    public static final FixedDish YUBA_ANKAKE_DON = dish("yuba_ankake_don", "donburi",
            HandWorkType.GRIP, List.of(EffectIds.TEAHOUSE), "cooked_rice", "yuba_ankake");
    public static final FixedDish MENTAI_MOCHI_CHEESE = dish("mentai_mochi_cheese", "plate",
            HandWorkType.TURN, List.of(EffectIds.FLUFFY), "mochi", "mentaiko", "cheese");

    public static final List<FixedDish> ALL = List.of(
            SUKIYAKI, SHABU_SHABU, WAGYU_GARLIC_STEAK, WAGYU_STEAK_DON,
            KARAAGE, SHOGAYAKI, GYOZA, YAKISOBA,
            NIKUJAGA, ODEN, EBI_FRY, KOROKKE,
            HARAKOMESHI, HITSUMABUSHI, WASABI_DON, MATCHA_STRAWBERRY_PARFAIT,
            YUBA_ANKAKE_DON, MENTAI_MOCHI_CHEESE);

    public static final List<FixedDish> BOWL_ASSEMBLED = List.of(
            WAGYU_STEAK_DON, HITSUMABUSHI, WASABI_DON, MATCHA_STRAWBERRY_PARFAIT);

    private static boolean registered;

    private W020Dishes() {
    }

    private static FixedDish dish(String id, String vessel, HandWorkType work, List<String> effects,
                                  String... ingredients) {
        List<String> ids = new ArrayList<>(ingredients.length);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : "rice_to_meet_you:" + ingredient);
        }
        return new FixedDish("rice_to_meet_you:" + id, vessel, work, ids, effects);
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
