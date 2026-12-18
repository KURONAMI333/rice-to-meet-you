package com.kuronami.ricetomeetyou.gather;

/** 漁の仕掛けの試作値。銛の溜め・届き・威力と、壺・網の待ち時間と上限。 */
public final class GatherRules {

    /** 銛を溜める時間（tick、0.5秒で構え完了）。 */
    public static final int HARPOON_CHARGE_TICKS = 10;
    /** 水中で投げた銛の威力（水棲でない相手）。 */
    public static final float HARPOON_WATER_DAMAGE = 24.0F;
    /** 水中で水棲の相手に当てた時の威力（魚・イカ・ガーディアン等に圧倒的な火力）。 */
    public static final float HARPOON_AQUATIC_DAMAGE = 36.0F;
    /** 陸上、または水中文脈でないときの威力（水棲の魚でも陸ではわずかしか減らない）。 */
    public static final float HARPOON_LAND_DAMAGE = 2.0F;
    /** 水中で投げた銛の初速（水の抵抗をほぼ受けない直線）。 */
    public static final float HARPOON_WATER_VELOCITY = 2.8F;
    /** 陸上で投げた銛の初速（数ブロック先で落ちる程度）。 */
    public static final float HARPOON_LAND_VELOCITY = 0.65F;
    /** 陸上で投げた銛に足す重力（バニラの矢の0.05に加算し、3〜4ブロックで落ちる）。 */
    public static final double HARPOON_LAND_EXTRA_GRAVITY = 0.07D;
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

    /** 水中か陸かで投げる時の初速を選ぶ。 */
    public static float harpoonVelocity(boolean underwater) {
        return underwater ? HARPOON_WATER_VELOCITY : HARPOON_LAND_VELOCITY;
    }

    /** 命中した相手を手元へ引き寄せるか（水中の時だけ）。 */
    public static boolean harpoonPulls(boolean inWaterContext) {
        return inWaterContext;
    }

    /** 命中後にロープで自動的に手元へ戻るか（水中の時だけ。陸では落ちて拾う）。 */
    public static boolean harpoonAutoReturns(boolean inWaterContext) {
        return inWaterContext;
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
