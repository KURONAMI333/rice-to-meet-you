package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 使い道が少ない食材を活かす定番和食 12 品。
 * 丼 2 品（ウニ丼・ねぎ塩牛タン丼）は {@link BowlAssembly} で器の上から組み上げ、
 * 残り 10 品は器具・調理台で直接作る。
 */
public final class R12Dishes {

    public static final FixedDish SALTED_EDAMAME = dish("salted_edamame", "plate",
            HandWorkType.MIX, List.of(EffectIds.HARU_NO_KAORI), "edamame", "salt");
    public static final FixedDish TAKENOKO_GOHAN = dish("takenoko_gohan", "chawan",
            HandWorkType.MIX, List.of(EffectIds.HARU_NO_KAORI), "rice", "boiled_takenoko", "dashi");
    public static final FixedDish BURI_DAIKON = dish("buri_daikon", "plate",
            HandWorkType.MIX, List.of(EffectIds.SHUSSE), "yellowtail_fillet", "daikon", "soy_sauce");
    public static final FixedDish TAI_MESHI = dish("tai_meshi", "chawan",
            HandWorkType.MIX, List.of(EffectIds.MEDETAI), "rice", "sea_bream_fillet", "dashi");
    public static final FixedDish ASARI_SAKE_MUSHI = dish("asari_sake_mushi", "plate",
            HandWorkType.MIX, List.of(EffectIds.SOBER_UP), "clam", "sake");
    public static final FixedDish GRILLED_SCALLOP = dish("grilled_scallop", "plate",
            HandWorkType.TURN, List.of(EffectIds.HOTATE), "scallop", "soy_sauce");
    public static final FixedDish UNI_DON = dish("uni_don", "donburi",
            HandWorkType.LIFT, List.of(EffectIds.TOGE), "cooked_rice", "sea_urchin", "nori");
    public static final FixedDish KASU_JIRU = dish("kasu_jiru", "chawan",
            HandWorkType.MIX, List.of(EffectIds.YUAGARI), "sake_lees", "daikon", "miso");
    public static final FixedDish KINAKO_MOCHI = dish("kinako_mochi", "plate",
            HandWorkType.GRIP, List.of(EffectIds.KINAKO), "mochi", "kinako");
    public static final FixedDish HOJICHA_LATTE = dish("hojicha_latte", "chawan",
            HandWorkType.MIX, List.of(EffectIds.HOTTO_SURU), "hojicha_leaves", "soy_milk", "hot_water");
    public static final FixedDish NEGI_GYUTAN_DON = dish("negi_gyutan_don", "donburi",
            HandWorkType.LIFT, List.of(EffectIds.SHITAGAKAWARU), "cooked_rice", "grilled_beef_tongue", "scallion");
    public static final FixedDish CHEESE_YAKI_ONIGIRI = dish("cheese_yaki_onigiri", "plate",
            HandWorkType.TURN, List.of(EffectIds.KOUBASHII), "salt_onigiri", "cheese");

    public static final List<FixedDish> ALL = List.of(
            SALTED_EDAMAME, TAKENOKO_GOHAN, BURI_DAIKON, TAI_MESHI,
            ASARI_SAKE_MUSHI, GRILLED_SCALLOP, UNI_DON, KASU_JIRU,
            KINAKO_MOCHI, HOJICHA_LATTE, NEGI_GYUTAN_DON, CHEESE_YAKI_ONIGIRI);

    public static final List<FixedDish> BOWL_ASSEMBLED = List.of(UNI_DON, NEGI_GYUTAN_DON);

    private static boolean registered;

    private R12Dishes() {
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
