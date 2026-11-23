package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 0.4 の「返す」の族。焼き鳥7部位×タレ塩・焼き魚2品・卵焼き2品・牛タン焼き・お好み焼き。
 * 器は皿、手の型は返す（TURN）。BASE_FIXED は触らず registerFixed で足す。
 *
 * <p>効果は部位ごとに1つ。ねぎま=薬味、つくね=つくね、かわ=とりかわ、れば=れば、
 * ぼんじり=はねる、砂肝=砂肝、ハツ=度胸。塩焼きの鯖は鯖読む、西京焼きの鮭は遡上、
 * 卵焼きはふわふわ、牛タンは舌が変わる、お好み焼きは鉄板。
 */
public final class P4cDishes {

    public static final FixedDish YAKITORI_NEGIMA = yakitori("yakitori_negima", EffectIds.YAKUMI);
    public static final FixedDish YAKITORI_NEGIMA_TARE = yakitori("yakitori_negima_tare", EffectIds.YAKUMI);
    public static final FixedDish YAKITORI_TSUKUNE = yakitori("yakitori_tsukune", EffectIds.TSUKUNE);
    public static final FixedDish YAKITORI_TSUKUNE_TARE = yakitori("yakitori_tsukune_tare", EffectIds.TSUKUNE);
    public static final FixedDish YAKITORI_KAWA = yakitori("yakitori_kawa", EffectIds.TORIKAWA);
    public static final FixedDish YAKITORI_KAWA_TARE = yakitori("yakitori_kawa_tare", EffectIds.TORIKAWA);
    public static final FixedDish YAKITORI_REBA = yakitori("yakitori_reba", EffectIds.REBA);
    public static final FixedDish YAKITORI_REBA_TARE = yakitori("yakitori_reba_tare", EffectIds.REBA);
    public static final FixedDish YAKITORI_BONJIRI = yakitori("yakitori_bonjiri", EffectIds.HANERU);
    public static final FixedDish YAKITORI_BONJIRI_TARE = yakitori("yakitori_bonjiri_tare", EffectIds.HANERU);
    public static final FixedDish YAKITORI_SUNAGIMO = yakitori("yakitori_sunagimo", EffectIds.SUNAGIMO);
    public static final FixedDish YAKITORI_SUNAGIMO_TARE = yakitori("yakitori_sunagimo_tare", EffectIds.SUNAGIMO);
    public static final FixedDish YAKITORI_HATSU = yakitori("yakitori_hatsu", EffectIds.DOKYOU);
    public static final FixedDish YAKITORI_HATSU_TARE = yakitori("yakitori_hatsu_tare", EffectIds.DOKYOU);

    public static final FixedDish SALT_GRILLED_MACKEREL = plated("salt_grilled_mackerel", EffectIds.SABA_YOMU,
            "salt_grilled_mackerel", "grated_daikon");
    public static final FixedDish SAIKYO_GRILLED_SALMON = plated("saikyo_grilled_salmon", EffectIds.UPSTREAM,
            "saikyo_grilled_salmon", "grated_daikon");
    public static final FixedDish DASHIMAKI_TAMAGO = plated("dashimaki_tamago", EffectIds.FLUFFY,
            "dashimaki_tamago");
    public static final FixedDish TAMAGOYAKI = plated("tamagoyaki", EffectIds.FLUFFY, "tamagoyaki");
    public static final FixedDish GRILLED_BEEF_TONGUE = plated("grilled_beef_tongue", EffectIds.SHITAGAKAWARU,
            "grilled_beef_tongue");
    public static final FixedDish OKONOMIYAKI = plated("okonomiyaki", EffectIds.TEPPAN,
            "grilled_okonomiyaki", "okonomi_sauce", "mayonnaise", "katsuobushi");

    public static final List<FixedDish> ALL = List.of(
            YAKITORI_NEGIMA, YAKITORI_NEGIMA_TARE,
            YAKITORI_TSUKUNE, YAKITORI_TSUKUNE_TARE,
            YAKITORI_KAWA, YAKITORI_KAWA_TARE,
            YAKITORI_REBA, YAKITORI_REBA_TARE,
            YAKITORI_BONJIRI, YAKITORI_BONJIRI_TARE,
            YAKITORI_SUNAGIMO, YAKITORI_SUNAGIMO_TARE,
            YAKITORI_HATSU, YAKITORI_HATSU_TARE,
            SALT_GRILLED_MACKEREL, SAIKYO_GRILLED_SALMON,
            DASHIMAKI_TAMAGO, TAMAGOYAKI, GRILLED_BEEF_TONGUE, OKONOMIYAKI);

    private P4cDishes() {
    }

    private static FixedDish yakitori(String id, String effect) {
        return plated(id, effect, id);
    }

    private static FixedDish plated(String id, String effect, String... ingredients) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : "rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), "plate", HandWorkType.TURN,
                ids.subList(1, ids.size()), List.of(effect));
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
