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

    /** タグ dishes と同じ 204 品。 */
    public static final List<String> ALL = List.of(
            "salmon_nigiri", "matcha", "tonkotsu_ramen", "miso_ramen",
            "shoyu_ramen", "shio_ramen", "tsukemen", "ichiran_ramen",
            "jiro_ramen", "kake_soba", "kitsune_soba", "tanuki_soba",
            "tempura_soba", "tsukimi_soba", "wakame_soba", "zaru_soba",
            "ten_zaru", "kake_udon", "kitsune_udon", "tanuki_udon",
            "tempura_udon", "tsukimi_udon", "wakame_udon", "kamaage_udon",
            "kamatama_udon", "bukkake_udon", "niku_udon", "niku_soba",
            "chikuwa_ten_udon", "chikuwa_ten_soba",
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
            "kinako_mochi", "hojicha_latte", "negi_gyutan_don", "cheese_yaki_onigiri",
            "sukiyaki", "shabu_shabu", "wagyu_garlic_steak", "wagyu_steak_don",
            "karaage", "shogayaki", "gyoza", "yakisoba",
            "nikujaga", "oden", "ebi_fry", "korokke",
            "harakomeshi", "hitsumabushi", "wasabi_don", "matcha_strawberry_parfait",
            "yuba_ankake_don", "mentai_mochi_cheese",
            "blaze_spicy_ramen", "magma_braised_pork", "chorus_daifuku",
            "ender_matcha_warabimochi", "ghast_tear_kohakuto", "amethyst_mizu_shingen",
            "glow_squid_okizuke", "phantom_wing_tempura", "slime_zunda_mochi",
            "golden_apple_anmitsu", "sculk_black_sesame_tantanmen", "nether_wart_yakuzen_nabe",
            "dragon_stone_grill", "botan_nabe", "crab_hamayaki",
            "cheese_katsudon", "wafu_omurice", "butter_corn_miso_ramen",
            "wagyu_wine_doteni", "choco_matcha_taiyaki", "fruit_daifuku_platter",
            "salad_udon", "arcane_starlight_yokan",
            "zombie_miso_doteni", "zombie_charcoal_skewer",
            "detox_potato_tempura", "spider_eye_kanroni"
    );

    /** 料理の一覧には入らないが、MOD が食物として登録する材料・中間食材（{@link IngredientFoods} と同期）。 */
    public static final List<String> EXTRA_EDIBLE = IngredientFoods.ids();

    private DishIds() {
    }
}
