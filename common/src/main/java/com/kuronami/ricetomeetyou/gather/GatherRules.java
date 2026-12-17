package com.kuronami.ricetomeetyou.gather;

/** 漁の仕掛けの試作値。銛の溜め・届き・威力と、壺・網の待ち時間と上限。 */
public final class GatherRules {

    /** 銛を溜める時間（tick、0.5秒で構え完了）。 */
    public static final int HARPOON_CHARGE_TICKS = 10;
    /** 水中で投げた銛の威力（水棲でない相手）。 */
    public static final float HARPOON_WATER_DAMAGE = 24.0F;
    /** 水中で水棲の相手に当てた時の威力（魚・イカ・ガーディアン等に圧倒的な火力）。 */
    public static final float HARPOON_AQUATIC_DAMAGE = 36.0F;
    /** 陸上、または水中文脈でないときの威力（普通の近接程度）。 */
    public static final float HARPOON_LAND_DAMAGE = 6.0F;
    /** 水中で近接した時の追加ダメージ。 */
    public static final float HARPOON_WATER_MELEE_BONUS = 10.0F;
    /** 投げた銛が戻り始めるまでの飛行時間（tick）。 */
    public static final int HARPOON_MAX_FLIGHT_TICKS = 40;
    /** 銛の届く距離（通常の近接3より長い）。 */
    public static final double HARPOON_REACH = 4.5D;

    /** 水中文脈かと水棲かから、投げた銛の当たった時の威力を選ぶ。 */
    public static float harpoonDamage(boolean inWaterContext, boolean aquatic) {
        if (inWaterContext && aquatic) {
            return HARPOON_AQUATIC_DAMAGE;
        }
        if (inWaterContext) {
            return HARPOON_WATER_DAMAGE;
        }
        return HARPOON_LAND_DAMAGE;
    }

    /** 仕掛けに1匹入るまでに待つ間隔（tick、試作値1分。網は上限4匹で約4分で満杯）。仕掛けて待つ遊びなので短くしすぎない。 */
    public static final int TRAP_INTERVAL_TICKS = 1200;
    /** タコ壺に入るタコの上限（試作値）。 */
    public static final int OCTOPUS_POT_CAPACITY = 1;
    /** 仕掛けの網に掛かる魚の上限（試作値）。 */
    public static final int FISHING_NET_CAPACITY = 4;

    private GatherRules() {
    }
}
