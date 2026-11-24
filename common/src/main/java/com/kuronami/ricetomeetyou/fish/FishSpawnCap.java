package com.kuronami.ricetomeetyou.fish;

/**
 * 魚が入る湧き枠（{@code MobCategory}）の上限。バニラは {@code WATER_AMBIENT} が 20 で、こちらはそれを広げる。
 *
 * <p>上限はカテゴリそのものの値なので、広げるとこちらの7種（エビ・カツオ・マダイ・サバ・ブリ・タコ・ウナギ）だけでなく、
 * 同じ枠を使う他MODの小魚にも同じく効く。マグロの入る {@code WATER_CREATURE}（5）は変えない。
 */
public final class FishSpawnCap {

    /** バニラ 1.21.1 の {@code WATER_AMBIENT} の上限。この値のままの時だけ広げる。 */
    public static final int VANILLA_WATER_AMBIENT_MAX = 20;

    /** こちらの水の小魚が使う枠の上限。 */
    public static final int WATER_AMBIENT_MAX = 28;

    private FishSpawnCap() {
    }
}
