package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class DishPortionsTest {

    @Test
    void multiPieceAndLargePlatesHaveFourPortions() {
        for (String id : List.of(
                "tonkatsu", "gyukatsu", "gyoza", "takoyaki", "negitako", "cheese_mentaiko_takoyaki",
                "karaage", "ebi_fry", "korokke", "shrimp_tempura", "squid_tempura", "pumpkin_tempura",
                "kakiage", "detox_potato_tempura", "phantom_wing_tempura", "sashimi", "tessa",
                "dashimaki_tamago", "okonomiyaki", "yakisoba", "shogayaki", "nikujaga", "buri_daikon",
                "wagyu_garlic_steak", "mentai_mochi_cheese", "agedashi_tofu", "dragon_stone_grill",
                "crab_hamayaki", "fruit_daifuku_platter", "grilled_beef_tongue", "salt_grilled_salmon",
                "salt_grilled_mackerel", "saikyo_grilled_salmon", "grilled_scallop", "asari_sake_mushi")) {
            assertEquals(4, DishPortions.maxPortions("rice_to_meet_you:" + id), id);
            assertEquals(4, DishPortions.maxPortionsOn("plate", "rice_to_meet_you:" + id), id);
        }
    }

    @Test
    void noodlesBowlsParfaitsAndPlatedNabeHaveThreePortions() {
        for (String ramen : RamenStyles.ALL) {
            assertEquals(3, DishPortions.maxPortions(ramen), ramen);
        }
        for (String id : List.of(
                "blaze_spicy_ramen", "sculk_black_sesame_tantanmen", "butter_corn_miso_ramen",
                "mazesoba", "abura_soba", "hiyashi_chuka",
                "kake_soba", "zaru_soba", "ten_zaru", "kake_udon", "kitsune_udon", "salad_udon",
                "tempura_don", "kaisendon", "unadon", "chirashi", "gyudon", "oyakodon", "katsudon",
                "wagyu_steak_don", "hitsumabushi", "wasabi_don", "cheese_katsudon",
                "kakigori_ichigo", "kakigori_matcha", "kakigori_azuki",
                "matcha_strawberry_parfait", "wafu_omurice", "anmitsu", "golden_apple_anmitsu",
                "sukiyaki", "shabu_shabu", "oden", "botan_nabe")) {
            assertEquals(3, DishPortions.maxPortions("rice_to_meet_you:" + id), id);
        }
    }

    @Test
    void soupsChazukeRiceAndSmallSweetsHaveTwoPortions() {
        for (String id : List.of(
                "miso_soup", "tonjiru", "ara_jiru", "asari_miso", "kimo_sui", "zouni",
                "chawanmushi", "kasu_jiru", "salmon_chazuke", "mentaiko_chazuke",
                "takenoko_gohan", "tai_meshi", "cooked_rice", "zenzai", "ohagi", "warabi_mochi")) {
            assertEquals(2, DishPortions.maxPortions("rice_to_meet_you:" + id), id);
        }
    }

    @Test
    void singleBiteDishesAndDrinksHaveOnePortion() {
        for (String id : List.of(
                "salmon_nigiri", "ikura_gunkan", "tekka_maki", "temaki", "inari", "futomaki",
                "salt_onigiri", "yaki_onigiri", "yakitori_momo", "yakitori_negima_tare",
                "sanshoku_dango", "tsukimi_dango", "daifuku", "taiyaki", "dorayaki",
                "ika_shiozuke", "matcha", "green_tea", "sake")) {
            assertEquals(1, DishPortions.maxPortions("rice_to_meet_you:" + id), id);
        }
        assertEquals(1, DishPortions.maxPortions("minecraft:bread"));
        assertEquals(1, DishPortions.maxPortions(""));
        assertEquals(1, DishPortions.maxPortions((String) null));
    }

    @Test
    void donabeDishesAlwaysHaveFourPortionsOnDonabe() {
        for (String id : List.of(
                "rice_to_meet_you:tonjiru",
                "rice_to_meet_you:sukiyaki",
                "rice_to_meet_you:shabu_shabu",
                "rice_to_meet_you:oden",
                "rice_to_meet_you:magma_braised_pork",
                "rice_to_meet_you:nether_wart_yakuzen_nabe",
                "rice_to_meet_you:botan_nabe",
                "rice_to_meet_you:wagyu_wine_doteni",
                "rice_to_meet_you:zombie_miso_doteni")) {
            assertEquals(4, DishPortions.maxPortionsOn("donabe", id), id);
        }
        // 豚汁は茶碗で2口、土鍋で4杯
        assertEquals(2, DishPortions.maxPortions("rice_to_meet_you:tonjiru"));
        assertEquals(2, DishPortions.maxPortionsOn("chawan", "rice_to_meet_you:tonjiru"));
        assertEquals(4, DishPortions.maxPortionsOn("donabe", "rice_to_meet_you:tonjiru"));
    }

    @Test
    void allCatalogDishIdsResolveWithinExpectedRange() {
        for (String id : DishIds.ALL) {
            int portions = DishPortions.maxPortions("rice_to_meet_you:" + id);
            assertTrue(portions >= 1 && portions <= 4,
                    () -> "Unexpected portions " + portions + " for " + id);
        }
    }
}
