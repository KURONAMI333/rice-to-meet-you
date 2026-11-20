package com.kuronami.ricetomeetyou.dish;

import java.util.List;

import com.kuronami.ricetomeetyou.effect.PoisonBinder;
import com.kuronami.ricetomeetyou.prep.NigiriRecipes;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/** フグの握り。縦切りの ID をそのまま本体へ引き継ぐ（DESIGN l.911）。 */
public final class PufferfishNigiri {

    public static final FixedDish DISH = new FixedDish(
            "rice_to_meet_you:pufferfish_nigiri", "sushi_geta", HandWorkType.GRIP,
            List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:pufferfish_fillet"),
            List.of(PoisonBinder.ID));

    private PufferfishNigiri() {
    }

    public static void register() {
        DishCatalog.registerFixed(DISH);
        NigiriRecipes.registerOutput("rice_to_meet_you:pufferfish_fillet", "pufferfish_nigiri");
    }
}
