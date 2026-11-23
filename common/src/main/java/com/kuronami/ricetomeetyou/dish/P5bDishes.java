package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 0.5 P5-2 の甘味11品。効果は EFFECTS の「甘味・茶」どおり。
 * BASE_FIXED は触らず registerFixed で足す。
 */
public final class P5bDishes {

    public static final FixedDish MOCHI = plated("mochi", List.of(EffectIds.NIGORIKOSHI),
            HandWorkType.POUND, "mochi");
    public static final FixedDish YAKI_MOCHI = plated("yaki_mochi", List.of(EffectIds.YAKIMOCHI),
            HandWorkType.TURN, "yaki_mochi");
    public static final FixedDish ISOBE_YAKI = plated("isobe_yaki", List.of(EffectIds.ISOBE),
            HandWorkType.TURN, "yaki_mochi", "soy_sauce", "nori");
    public static final FixedDish ZOUNI = new FixedDish("rice_to_meet_you:zouni", "chawan",
            HandWorkType.POUND, List.of("rice_to_meet_you:mochi", "rice_to_meet_you:dashi",
                    "rice_to_meet_you:scallion"), List.of(EffectIds.OTOSHIDAMA));
    public static final FixedDish MITARASHI_DANGO = plated("mitarashi_dango", List.of(EffectIds.MITARASHI),
            HandWorkType.GRIP, "mitarashi_dango");
    public static final FixedDish KINAKO_DANGO = plated("kinako_dango", List.of(EffectIds.KINAKO),
            HandWorkType.GRIP, "kinako_dango");
    public static final FixedDish AN_DANGO = plated("an_dango", List.of(EffectIds.AMATOU),
            HandWorkType.GRIP, "an_dango");
    public static final FixedDish MATCHA_DANGO = plated("matcha_dango", List.of(EffectIds.TEAHOUSE),
            HandWorkType.GRIP, "matcha_dango");
    public static final FixedDish TSUKIMI_DANGO = new FixedDish("rice_to_meet_you:tsukimi_dango", "sanpou",
            HandWorkType.GRIP, List.of("rice_to_meet_you:tsukimi_dango"), List.of(EffectIds.TSUKIMI));
    public static final FixedDish OHAGI = plated("ohagi", List.of(EffectIds.TANABOTA),
            HandWorkType.GRIP, "ohagi");
    public static final FixedDish ZENZAI = new FixedDish("rice_to_meet_you:zenzai", "chawan",
            HandWorkType.TURN, List.of("rice_to_meet_you:yaki_mochi", "rice_to_meet_you:adzuki_paste",
                    "rice_to_meet_you:hot_water"), List.of(EffectIds.MAYOKEN));

    public static final List<FixedDish> ALL = List.of(MOCHI, YAKI_MOCHI, ISOBE_YAKI, ZOUNI,
            MITARASHI_DANGO, KINAKO_DANGO, AN_DANGO, MATCHA_DANGO, TSUKIMI_DANGO, OHAGI, ZENZAI);

    private P5bDishes() {
    }

    private static FixedDish plated(String id, List<String> effects, HandWorkType work, String... ingredients) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : "rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), "plate", work, ids.subList(1, ids.size()), effects);
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
