package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 0.4 P4-D の「上げる」の族。いか天・かぼちゃ天・かき揚げ・とんかつ・牛カツ・揚げ出し豆腐・湯葉刺し。
 * 器は皿か汁椀、手の型は上げる（LIFT）。BASE_FIXED は触らず registerFixed で足す。
 *
 * <p>効果は1品1つ。いか天=墨、かぼちゃ天=冬至、かき揚げ=かき集める、とんかつ・牛カツ=げんだん、
 * 揚げ出し豆腐=ころも、湯葉刺し=膜。
 * 揚げ鍋は揚げた中間品（fried_*）を作り、皿・汁椀の上で添えと合わせて料理に組み上がる。
 * 天ぷら・かき揚げは器具が料理そのものを作るので器の上で組み立てない。
 */
public final class P4dDishes {

    public static final FixedDish SQUID_TEMPURA = plated("squid_tempura", EffectIds.INK, "squid_tempura");
    public static final FixedDish PUMPKIN_TEMPURA = plated("pumpkin_tempura", EffectIds.SOLSTICE, "pumpkin_tempura");
    public static final FixedDish KAKIAGE = plated("kakiage", EffectIds.KAKIATSUMERU, "kakiage");
    public static final FixedDish TONKATSU = plated("tonkatsu", EffectIds.GENDAN,
            "fried_tonkatsu", "shredded_cabbage", "okonomi_sauce");
    public static final FixedDish GYUKATSU = plated("gyukatsu", EffectIds.GENDAN,
            "fried_gyukatsu", "shredded_cabbage", "okonomi_sauce");
    public static final FixedDish AGEDASHI_TOFU = new FixedDish("rice_to_meet_you:agedashi_tofu", "chawan",
            HandWorkType.LIFT, List.of("rice_to_meet_you:fried_agedashi_tofu", "rice_to_meet_you:tsuyu",
                    "rice_to_meet_you:grated_daikon"), List.of(EffectIds.KOROMO));
    public static final FixedDish YUBA_SASHI = plated("yuba_sashi", EffectIds.MAKU,
            "yuba", "soy_sauce", "wasabi");

    public static final List<FixedDish> ALL = List.of(SQUID_TEMPURA, PUMPKIN_TEMPURA, KAKIAGE,
            TONKATSU, GYUKATSU, AGEDASHI_TOFU, YUBA_SASHI);

    private P4dDishes() {
    }

    private static FixedDish plated(String id, String effect, String... ingredients) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : "rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), "plate", HandWorkType.LIFT,
                ids.subList(1, ids.size()), List.of(effect));
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
