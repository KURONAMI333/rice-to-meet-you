package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

class WarmDishCatalogTest {

    private static final Pattern REGISTER = Pattern.compile("ITEMS\\.register\\(\"([a-z0-9_]+)\"");

    /** 温かい料理として湯気を立てるものの登録ID。 */
    private static final List<String> WARM = List.of(
            "tonkotsu_ramen", "miso_ramen", "shoyu_ramen", "shio_ramen",
            "tsukemen", "ichiran_ramen", "jiro_ramen",
            "kake_soba", "kitsune_soba", "tanuki_soba", "tempura_soba",
            "tsukimi_soba", "wakame_soba", "niku_soba", "chikuwa_ten_soba",
            "kake_udon", "kitsune_udon", "tanuki_udon", "tempura_udon",
            "tsukimi_udon", "wakame_udon", "kamaage_udon", "kamatama_udon",
            "niku_udon", "chikuwa_ten_udon",
            "unadon", "gyudon", "oyakodon", "katsudon", "tempura_don",
            "cooked_rice", "miso_soup", "tonjiru", "tonjiru_vegetables",
            "asari_miso", "ara_jiru", "kimo_sui", "chawanmushi", "zouni", "zenzai",
            "agedashi_tofu", "fried_agedashi_tofu", "takoyaki", "grilled_takoyaki",
            "negitako", "cheese_mentaiko_takoyaki",
            "shrimp_tempura", "squid_tempura", "pumpkin_tempura",
            "tonkatsu", "fried_tonkatsu", "gyukatsu", "fried_gyukatsu",
            "yaki_onigiri", "cheese_yaki_onigiri", "yaki_mochi", "kinako_mochi", "taiyaki",
            "okonomiyaki", "kabayaki", "katsu_toji", "isobe_yaki", "tamagoyaki", "chikuwa_tempura",
            "salted_edamame", "takenoko_gohan", "buri_daikon", "tai_meshi",
            "asari_sake_mushi", "grilled_scallop", "kasu_jiru", "negi_gyutan_don",
            "salmon_chazuke", "mentaiko_chazuke",
            "matcha", "green_tea", "hojicha", "genmaicha", "amazake", "hojicha_latte", "hot_water",
            "yakitori_momo", "yakitori_momo_tare", "yakitori_negima",
            "yakitori_tsukune", "yakitori_kawa", "yakitori_reba",
            "yakitori_bonjiri", "yakitori_sunagimo", "yakitori_hatsu",
            "grilled_salmon", "salt_grilled_salmon", "grilled_mackerel",
            "saikyo_grilled_salmon", "grilled_okonomiyaki", "grilled_beef_tongue",
            "sukiyaki", "shabu_shabu", "wagyu_garlic_steak", "wagyu_steak_don",
            "karaage", "shogayaki", "gyoza", "yakisoba", "nikujaga", "oden",
            "ebi_fry", "korokke", "harakomeshi", "hitsumabushi", "wasabi_don",
            "yuba_ankake_don", "mentai_mochi_cheese",
            // Wave 6 温かい料理 13 品
            "blaze_spicy_ramen", "magma_braised_pork", "phantom_wing_tempura",
            "sculk_black_sesame_tantanmen", "nether_wart_yakuzen_nabe",
            "dragon_stone_grill", "botan_nabe", "crab_hamayaki",
            "cheese_katsudon", "wafu_omurice", "butter_corn_miso_ramen",
            "wagyu_wine_doteni", "choco_matcha_taiyaki");

    /** 冷製として扱う料理。 */
    private static final List<String> COLD = List.of(
            "zaru_soba", "ten_zaru", "bukkake_udon",
            "matcha_strawberry_parfait",
            "salmon_nigiri", "tuna_akami_nigiri", "tamago_nigiri", "eel_nigiri",
            "sashimi", "sashimi_piece",
            "ikura_gunkan", "uni_gunkan", "tarako_gunkan", "tunamayo_gunkan",
            "negitoro_gunkan", "tekka_maki",
            "raw_dango", "dango", "sanshoku_dango", "mitarashi_dango",
            "kinako_dango", "an_dango", "matcha_dango", "tsukimi_dango", "ohagi",
            "daifuku", "ichigo_daifuku",
            "salt_onigiri", "salmon_onigiri", "tunamayo_onigiri", "mentaiko_onigiri",
            "kombu_onigiri", "okaka_onigiri", "shigure_onigiri",
            "kaisendon", "chirashi", "hiyayakko",
            "kakigori_matcha", "kakigori_azuki", "kakigori_ichigo",
            "yakitori_skewer_raw",
            // Wave 6 冷製料理 10 品
            "chorus_daifuku", "ender_matcha_warabimochi", "ghast_tear_kohakuto",
            "amethyst_mizu_shingen", "glow_squid_okizuke", "slime_zunda_mochi",
            "golden_apple_anmitsu", "fruit_daifuku_platter", "salad_udon",
            "arcane_starlight_yokan");

    @Test
    void warmDishesAreRecognised() {
        for (String id : WARM) {
            assertTrue(WarmDishCatalog.isWarmDishId(id), id);
        }
    }

    @Test
    void warmDishesAddedFromReviewAreRecognised() {
        for (String id : List.of("okonomiyaki", "kabayaki", "katsu_toji", "isobe_yaki", "tamagoyaki",
                "chikuwa_tempura")) {
            assertTrue(WarmDishCatalog.isWarmDishId(id), id);
            assertTrue(WarmDishCatalog.isWarmDishId("rice_to_meet_you:" + id), id);
        }
    }

    @Test
    void coldDishesAreNotWarm() {
        for (String id : COLD) {
            assertFalse(WarmDishCatalog.isWarmDishId(id), id);
        }
    }

    @Test
    void namespacedIdsAndUnknownIdsBehave() {
        assertTrue(WarmDishCatalog.isWarmDishId("rice_to_meet_you:gyudon"));
        assertFalse(WarmDishCatalog.isWarmDishId("minecraft:beef"));
        assertFalse(WarmDishCatalog.isWarmDishId(""));
        assertFalse(WarmDishCatalog.isWarmDishId((String) null));
        assertFalse(WarmDishCatalog.isWarmDishId("not_a_dish"));
    }

    @Test
    void everyListedDishIsActuallyRegistered() throws IOException {
        Set<String> registered = registeredItemIds();
        for (String id : WARM) {
            assertTrue(registered.contains(id), () -> "warm dish not registered: " + id);
        }
        for (String id : COLD) {
            assertTrue(registered.contains(id), () -> "cold dish not registered: " + id);
        }
    }

    @Test
    void noRegisteredItemIsBothWarmAndCold() throws IOException {
        Set<String> registered = registeredItemIds();
        for (String id : registered) {
            if (id.equals("yaki_onigiri") || id.equals("cheese_yaki_onigiri")) {
                // 焼きおにぎりは温かい
                continue;
            }
            boolean warm = WarmDishCatalog.isWarmDishId(id);
            if (id.endsWith("_nigiri") || id.contains("sashimi") || id.endsWith("_gunkan")
                    || id.endsWith("_maki") || id.contains("dango") || id.contains("daifuku")
                    || id.endsWith("_onigiri") || id.equals("kaisendon") || id.equals("chirashi")
                    || id.startsWith("kakigori") || id.equals("hiyayakko")) {
                assertFalse(warm, () -> "cold dish classified as warm: " + id);
            }
        }
    }

    private static Set<String> registeredItemIds() throws IOException {
        Path file = commonRoot().resolve(
                "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java");
        String source = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        Set<String> ids = new LinkedHashSet<>();
        Matcher matcher = REGISTER.matcher(source);
        while (matcher.find()) {
            ids.add(matcher.group(1));
        }
        return ids;
    }

    private static Path commonRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path base = dir.resolve(prefix);
                if (Files.isRegularFile(base.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }
}
