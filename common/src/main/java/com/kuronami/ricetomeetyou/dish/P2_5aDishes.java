package com.kuronami.ricetomeetyou.dish;

import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/** 0.2 の寿司の残り（鉄火巻・手巻き・軍艦・いなり・玉子の握り）。効果は P2-7a で付けた。 */
public final class P2_5aDishes {

    public static final FixedDish TEKKA_MAKI = sushi("tekka_maki", EffectIds.TEKKABA,
            "maki_base", "tuna_akami_fillet");
    public static final FixedDish TEMAKI = sushi("temaki", EffectIds.TEMAKI_PARTY,
            "gunkan_base", "salmon_fillet");
    public static final FixedDish INARI = sushi("inari", EffectIds.INARI,
            "sushi_rice", "inari_age");
    public static final FixedDish IKURA_GUNKAN = sushi("ikura_gunkan", EffectIds.KODAKARA,
            "gunkan_base", "ikura");
    public static final FixedDish UNI_GUNKAN = sushi("uni_gunkan", EffectIds.TOGE,
            "gunkan_base", "sea_urchin");
    public static final FixedDish TARAKO_GUNKAN = sushi("tarako_gunkan", EffectIds.TARAFUKU,
            "gunkan_base", "tarako");
    public static final FixedDish TUNAMAYO_GUNKAN = sushi("tunamayo_gunkan", EffectIds.EMERGENCY_RATION,
            "gunkan_base", "tuna_mayo");
    public static final FixedDish TAMAGO_NIGIRI = sushi("tamago_nigiri", EffectIds.FLUFFY,
            "sushi_rice", "tamagoyaki");

    public static final List<FixedDish> ALL = List.of(TEKKA_MAKI, TEMAKI, INARI,
            IKURA_GUNKAN, UNI_GUNKAN, TARAKO_GUNKAN, TUNAMAYO_GUNKAN, TAMAGO_NIGIRI);

    private P2_5aDishes() {
    }

    private static FixedDish sushi(String path, String effectId, String... ingredients) {
        java.util.List<String> ids = new java.util.ArrayList<>();
        ids.add("rice_to_meet_you:" + path);
        for (String ingredient : ingredients) {
            ids.add("rice_to_meet_you:" + ingredient);
        }
        return new FixedDish(ids.get(0), "sushi_geta", HandWorkType.GRIP,
                ids.subList(1, ids.size()), List.of(effectId));
    }

    public static void register() {
        for (FixedDish dish : ALL) {
            DishCatalog.registerFixed(dish);
        }
    }
}
