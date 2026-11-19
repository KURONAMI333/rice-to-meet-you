package com.kuronami.ricetomeetyou.slice;

import java.util.List;

import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.work.HandWorkType;

public final class SliceDishes {

    public static final FixedDish PUFFERFISH_NIGIRI = new FixedDish(
            "rice_to_meet_you:pufferfish_nigiri", "sushi_geta", HandWorkType.GRIP,
            List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:pufferfish_fillet"),
            List.of(SliceMobEffects.POISON_BINDER_ID));

    private SliceDishes() {
    }
}
