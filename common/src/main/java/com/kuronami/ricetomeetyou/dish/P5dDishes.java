package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 0.5 P5-3 の甘味8品（練り切り4種・たい焼き・どら焼き・いちご大福・桜餅）。
 * 効果は P5-6 で割り当てるので、この単位では空のままにする。
 * どの品もチェックのある手の作業で作ったアイテムを1つ載せる形にする。
 */
public final class P5dDishes {

    public static final FixedDish NERIKIRI_SAKURA = plated("nerikiri_sakura", HandWorkType.GRIP);
    public static final FixedDish NERIKIRI_ASAGAO = plated("nerikiri_asagao", HandWorkType.GRIP);
    public static final FixedDish NERIKIRI_MOMIJI = plated("nerikiri_momiji", HandWorkType.GRIP);
    public static final FixedDish NERIKIRI_TSUBAKI = plated("nerikiri_tsubaki", HandWorkType.GRIP);
    public static final FixedDish TAIYAKI = plated("taiyaki", HandWorkType.TURN);
    public static final FixedDish DORAYAKI = plated("dorayaki", HandWorkType.TURN);
    public static final FixedDish ICHIGO_DAIFUKU = plated("ichigo_daifuku", HandWorkType.GRIP);
    public static final FixedDish SAKURA_MOCHI = plated("sakura_mochi", HandWorkType.GRIP);

    public static final List<FixedDish> ALL = List.of(NERIKIRI_SAKURA, NERIKIRI_ASAGAO,
            NERIKIRI_MOMIJI, NERIKIRI_TSUBAKI, TAIYAKI, DORAYAKI, ICHIGO_DAIFUKU, SAKURA_MOCHI);

    private P5dDishes() {
    }

    private static FixedDish plated(String id, HandWorkType work) {
        List<String> ids = new ArrayList<>();
        ids.add("rice_to_meet_you:" + id);
        ids.add("rice_to_meet_you:" + id);
        return new FixedDish(ids.get(0), "plate", work, ids.subList(1, ids.size()), List.of());
    }

    public static void register() {
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
