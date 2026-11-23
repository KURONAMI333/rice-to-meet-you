package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 0.5 P5-3 の甘味8品（練り切り4種・たい焼き・どら焼き・いちご大福・桜餅）。
 * 効果は EFFECTS の「甘味・茶」どおり。
 * どの品もチェックのある手の作業で作ったアイテムを1つ載せる形にする。
 */
public final class P5dDishes {

    public static final FixedDish NERIKIRI_SAKURA = plated("nerikiri_sakura", List.of(EffectIds.SAKURA));
    public static final FixedDish NERIKIRI_ASAGAO = plated("nerikiri_asagao", List.of(EffectIds.ASAGAO));
    public static final FixedDish NERIKIRI_MOMIJI = plated("nerikiri_momiji", List.of(EffectIds.MOMIJIGARI));
    public static final FixedDish NERIKIRI_TSUBAKI = plated("nerikiri_tsubaki", List.of(EffectIds.TSUBAKI));
    public static final FixedDish TAIYAKI = plated("taiyaki", List.of(EffectIds.NEKO_NO_KOBUTSU));
    public static final FixedDish DORAYAKI = plated("dorayaki", List.of(EffectIds.DORA));
    public static final FixedDish ICHIGO_DAIFUKU = plated("ichigo_daifuku", List.of(EffectIds.DAIFUKU));
    public static final FixedDish SAKURA_MOCHI = plated("sakura_mochi", List.of(EffectIds.HARU_NO_KAORI));

    public static final List<FixedDish> ALL = List.of(NERIKIRI_SAKURA, NERIKIRI_ASAGAO,
            NERIKIRI_MOMIJI, NERIKIRI_TSUBAKI, TAIYAKI, DORAYAKI, ICHIGO_DAIFUKU, SAKURA_MOCHI);

    private P5dDishes() {
    }

    private static FixedDish plated(String id, List<String> effects) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        ids.add("rice_to_meet_you:" + id);
        return new FixedDish(ids.get(0), "plate", HandWorkType.GRIP, ids.subList(1, ids.size()), effects);
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
