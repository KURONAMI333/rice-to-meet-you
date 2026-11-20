package com.kuronami.ricetomeetyou.gather;

/** 漁の仕掛けの試作値。銛の溜め・届き・威力と、壺・網の待ち時間と上限。 */
public final class GatherRules {

    /** 銛を水中で溜める時間（tick）。 */
    public static final int HARPOON_CHARGE_TICKS = 30;
    /** 溜めきった水中の一撃の威力（大物を一撃で仕留める）。 */
    public static final float HARPOON_WATER_DAMAGE = 30.0F;
    /** 陸上、または溜め不足のときの威力（普通の近接程度）。 */
    public static final float HARPOON_LAND_DAMAGE = 2.0F;
    /** 銛の届く距離（通常の近接3より長い）。 */
    public static final double HARPOON_REACH = 4.5D;

    /** 仕掛けに1匹入るまでに待つ間隔（tick、試作値1分。網は上限4匹で約4分で満杯）。仕掛けて待つ遊びなので短くしすぎない。 */
    public static final int TRAP_INTERVAL_TICKS = 1200;
    /** タコ壺に入るタコの上限（試作値）。 */
    public static final int OCTOPUS_POT_CAPACITY = 1;
    /** 仕掛けの網に掛かる魚の上限（試作値）。 */
    public static final int FISHING_NET_CAPACITY = 4;

    private GatherRules() {
    }
}
