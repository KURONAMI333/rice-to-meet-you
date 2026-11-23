package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 0.5 P5-5 のかき氷3品・羊羹・あんみつ・わらび餅。効果は EFFECTS の「甘味・茶」どおり。
 * 掛け物ごとに別アイテム（#133）。出来は、削る・切る・練るのチェックを持つ部品から器の上で引き継ぐ。
 */
public final class P5eDishes {

    public static final FixedDish KAKIGORI_MATCHA = chawan("kakigori_matcha", List.of(EffectIds.KIIN),
            HandWorkType.SPIN, "shaved_ice", "matcha_powder");
    public static final FixedDish KAKIGORI_AZUKI = chawan("kakigori_azuki", List.of(EffectIds.KIIN),
            HandWorkType.SPIN, "shaved_ice", "adzuki_paste");
    public static final FixedDish KAKIGORI_ICHIGO = chawan("kakigori_ichigo", List.of(EffectIds.KIIN),
            HandWorkType.SPIN, "shaved_ice", "strawberry");
    public static final FixedDish YOUKAN = plated("youkan", List.of(EffectIds.JINJUUSHOKU),
            HandWorkType.CUT, "youkan");
    /** あんみつは寒天・あん・いちご・黒蜜の4品が載るので、容量3の茶碗ではなく丼（容量6）を使う。 */
    public static final FixedDish ANMITSU = new FixedDish("rice_to_meet_you:anmitsu", "donburi",
            HandWorkType.CUT, List.of("rice_to_meet_you:kanten_cut", "rice_to_meet_you:adzuki_paste",
                    "rice_to_meet_you:strawberry", "rice_to_meet_you:kuromitsu"),
            List.of(EffectIds.HITOYASUMI));
    public static final FixedDish WARABI_MOCHI = plated("warabi_mochi", List.of(EffectIds.PURUPUU),
            HandWorkType.MIX, "warabi_mochi_base", "kinako", "kuromitsu");

    public static final List<FixedDish> ALL = List.of(KAKIGORI_MATCHA, KAKIGORI_AZUKI, KAKIGORI_ICHIGO,
            YOUKAN, ANMITSU, WARABI_MOCHI);

    private P5eDishes() {
    }

    private static FixedDish chawan(String id, List<String> effects, HandWorkType work, String... ingredients) {
        return dish(id, "chawan", effects, work, ingredients);
    }

    private static FixedDish plated(String id, List<String> effects, HandWorkType work, String... ingredients) {
        return dish(id, "plate", effects, work, ingredients);
    }

    private static FixedDish dish(String id, String vessel, List<String> effects, HandWorkType work,
                                  String... ingredients) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : "rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), vessel, work, ids.subList(1, ids.size()), effects);
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
