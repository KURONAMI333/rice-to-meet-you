package com.kuronami.ricetomeetyou.dish;

import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.effect.PoisonBinder;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/** 0.2 の料理のうち、丼・汁物・小鉢の9品（P2-5c）。BASE_FIXED は触らず registerFixed で足す。 */
public final class ExtraDishes {

    public static final FixedDish UNADON = new FixedDish("rice_to_meet_you:unadon", "donburi",
            HandWorkType.LIFT, List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:kabayaki"),
            List.of(EffectIds.DOYO_NO_USHI));

    public static final FixedDish CHIRASHI = new FixedDish("rice_to_meet_you:chirashi", "donburi",
            HandWorkType.LIFT, List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:sashimi_piece"),
            List.of());

    public static final FixedDish TESSA = new FixedDish("rice_to_meet_you:tessa", "plate",
            HandWorkType.CUT, List.of("rice_to_meet_you:pufferfish_fillet"), List.of(PoisonBinder.ID));

    public static final FixedDish ARA_JIRU = new FixedDish("rice_to_meet_you:ara_jiru", "chawan",
            HandWorkType.MIX, List.of("rice_to_meet_you:ara", "rice_to_meet_you:miso", "rice_to_meet_you:dashi"),
            List.of(EffectIds.SHIMATSU));

    public static final FixedDish CHAWANMUSHI = new FixedDish("rice_to_meet_you:chawanmushi", "chawan",
            HandWorkType.MIX, List.of("minecraft:egg", "rice_to_meet_you:dashi", "rice_to_meet_you:hot_water"),
            List.of(EffectIds.SAKIZUKE));

    public static final FixedDish ASARI_MISO = new FixedDish("rice_to_meet_you:asari_miso", "chawan",
            HandWorkType.MIX, List.of("rice_to_meet_you:clam", "rice_to_meet_you:miso", "rice_to_meet_you:dashi"),
            List.of(EffectIds.SOBER_UP));

    public static final FixedDish ITAWASA = new FixedDish("rice_to_meet_you:itawasa", "plate",
            HandWorkType.CUT, List.of("rice_to_meet_you:kamaboko", "rice_to_meet_you:wasabi"),
            List.of(EffectIds.WASABI));

    public static final FixedDish KIMO_SUI = new FixedDish("rice_to_meet_you:kimo_sui", "chawan",
            HandWorkType.MIX, List.of("rice_to_meet_you:eel_liver", "rice_to_meet_you:dashi"),
            List.of(EffectIds.STEADY_LIVER));

    public static final FixedDish IKA_SHIOZUKE = new FixedDish("rice_to_meet_you:ika_shiozuke", "plate",
            HandWorkType.MIX,
            List.of("rice_to_meet_you:squid_guts", "rice_to_meet_you:raw_squid", "rice_to_meet_you:salt"),
            List.of(EffectIds.INK));

    /** ちらしは具の効果で決まる可変の料理になったので固定料理の一覧からは外す（定義は握り型レシピ用に残す）。 */
    public static final List<FixedDish> ALL = List.of(UNADON, TESSA, ARA_JIRU, CHAWANMUSHI,
            ASARI_MISO, ITAWASA, KIMO_SUI, IKA_SHIOZUKE);

    private static boolean registered;

    private ExtraDishes() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;
        for (FixedDish dish : ALL) {
            DishCatalog.registerFixed(dish);
        }
    }
}
