package com.kuronami.ricetomeetyou.dish;

import java.util.List;

/**
 * 料理・飲み物の item id 一覧（MOD 名前空間の path）。
 *
 * <p>タグ {@code rice_to_meet_you:dishes} と同じ品を持つ。タグの読み込みより前に既定の成分を決める必要が
 * あるため、コード側にも同じ一覧を持つ。3 ローダーが同じ一覧を使い、タグとの一致と喫食時間は
 * common の {@code DishEatTimeTest} で確かめる。
 *
 * <p>並びに依存する処理は無い。
 */
public final class DishIds {

    /** タグ dishes と同じ 133 品。 */
    public static final List<String> ALL = List.of(
            "salmon_nigiri", "matcha", "tonkotsu_ramen", "miso_ramen",
            "shrimp_tempura", "tempura_don", "yakitori_momo", "salt_grilled_salmon",
            "tuna_akami_nigiri", "tuna_toro_nigiri", "salt_onigiri", "salmon_onigiri",
            "sanshoku_dango", "daifuku", "sashimi", "kaisendon",
            "sake", "yakitori_momo_tare", "pufferfish_nigiri", "tekka_maki",
            "temaki", "inari", "ikura_gunkan", "uni_gunkan",
            "tarako_gunkan", "tunamayo_gunkan", "tamago_nigiri", "zuke_nigiri",
            "hamachi_nigiri", "sea_bream_nigiri", "shime_saba_nigiri", "katsuo_tataki_nigiri",
            "shrimp_nigiri", "squid_nigiri", "octopus_nigiri", "scallop_nigiri",
            "seared_salmon_nigiri", "seared_wagyu_nigiri", "negitoro_gunkan", "eel_nigiri",
            "unadon", "chirashi", "tessa", "ara_jiru",
            "chawanmushi", "asari_miso", "itawasa", "kimo_sui",
            "ika_shiozuke", "takoyaki", "negitako", "cheese_mentaiko_takoyaki",
            "yakitori_negima", "yakitori_negima_tare", "yakitori_tsukune", "yakitori_tsukune_tare",
            "yakitori_kawa", "yakitori_kawa_tare", "yakitori_reba", "yakitori_reba_tare",
            "yakitori_bonjiri", "yakitori_bonjiri_tare", "yakitori_sunagimo", "yakitori_sunagimo_tare",
            "yakitori_hatsu", "yakitori_hatsu_tare", "salt_grilled_mackerel", "saikyo_grilled_salmon",
            "dashimaki_tamago", "grilled_beef_tongue", "okonomiyaki", "squid_tempura",
            "pumpkin_tempura", "kakiage", "tonkatsu", "gyukatsu",
            "agedashi_tofu", "yuba_sashi", "tunamayo_onigiri", "mentaiko_onigiri",
            "kombu_onigiri", "okaka_onigiri", "shigure_onigiri", "yaki_onigiri",
            "futomaki", "hiyayakko", "gyudon", "oyakodon",
            "miso_soup", "tonjiru", "salmon_chazuke", "mentaiko_chazuke",
            "katsudon", "yaki_mochi", "isobe_yaki", "zouni",
            "mitarashi_dango", "kinako_dango", "an_dango", "matcha_dango",
            "tsukimi_dango", "ohagi", "zenzai", "green_tea",
            "hojicha", "genmaicha", "amazake", "nerikiri_sakura",
            "nerikiri_asagao", "nerikiri_momiji", "nerikiri_tsubaki", "taiyaki",
            "dorayaki", "ichigo_daifuku", "sakura_mochi", "kakigori_matcha",
            "kakigori_azuki", "kakigori_ichigo", "youkan", "anmitsu",
            "warabi_mochi",
            "salted_edamame", "takenoko_gohan", "buri_daikon", "tai_meshi",
            "asari_sake_mushi", "grilled_scallop", "uni_don", "kasu_jiru",
            "kinako_mochi", "hojicha_latte", "negi_gyutan_don", "cheese_yaki_onigiri"
    );

    /** 料理の一覧には入らないが、MOD が食物として登録する材料・中間食材（{@link IngredientFoods} と同期）。 */
    public static final List<String> EXTRA_EDIBLE = IngredientFoods.ids();

    private DishIds() {
    }
}
