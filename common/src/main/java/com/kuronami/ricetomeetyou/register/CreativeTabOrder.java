package com.kuronami.ricetomeetyou.register;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/**
 * クリエイティブタブの並び順（2026-12-14 規律）。
 * 進度順に 主役の調理設備・器具(1) → 調理道具・装備(2) → 器(3) → 完成料理(4) → 建築・家具・収納(5)
 * → 食材・作物・バケツ・スポーンエッグ(6) の順で並べる。同順位内は登録順を保つ。
 */
public final class CreativeTabOrder {

    private static final List<String> TIER1 = List.of(
            "washoku_guide",
            "kamado", "prep_table", "kama", "shikomi_daru", "sushi_oke", "pot", "pan",
            "takoyaki_plate", "fryer", "grill", "stone_mill", "drying_basket", "steamer", "mortar",
            "kakigori_shaver", "taiyaki_mold");

    private static final List<String> TIER2 = List.of(
            "knife", "noodle_strainer", "chasen", "makisu",
            "nerikiri_mold_sakura", "nerikiri_mold_asagao", "nerikiri_mold_momiji",
            "nerikiri_mold_tsubaki",
            "iso_chisel", "harpoon", "iso_goggles", "iso_wetsuit");

    private static final List<String> TIER3 = List.of(
            "sushi_geta", "plate", "donburi", "chawan", "isshobin", "sanpou", "donabe");

    private static final List<String> TIER5 = List.of(
            "sushi_counter", "ramen_counter", "yatai", "ticket_machine",
            "noren_sushi", "noren_ramen", "noren_sweets", "noren_plain",
            "red_lantern", "partition", "tatami_block", "tatami", "zataku", "zabuton",
            "endai", "nodate_gasa", "sink", "tool_rack",
            "basket", "rice_bin", "jar", "fish_box", "hanging", "dish_cabinet",
            "fish_tank", "iso_tub", "octopus_pot", "fishing_net",
            "music_disc_rice_to_meet_you");

    // Tier 4（完成料理）: 部分一致による中間素材・家具・種への誤爆を避けるため明示セットで管理する。
    private static final Set<String> DISH_SUSHI = Set.of(
            "salmon_nigiri", "pufferfish_nigiri", "tuna_akami_nigiri", "tuna_toro_nigiri",
            "zuke_nigiri", "hamachi_nigiri", "sea_bream_nigiri", "shime_saba_nigiri",
            "katsuo_tataki_nigiri", "shrimp_nigiri", "squid_nigiri", "octopus_nigiri",
            "scallop_nigiri", "seared_salmon_nigiri", "seared_wagyu_nigiri", "tamago_nigiri",
            "eel_nigiri", "ikura_gunkan", "uni_gunkan", "tarako_gunkan", "tunamayo_gunkan",
            "negitoro_gunkan", "tekka_maki", "futomaki", "temaki", "inari",
            "sashimi", "tessa", "chirashi");

    private static final Set<String> DISH_NOODLES = Set.of(
            "tonkotsu_ramen", "miso_ramen", "shoyu_ramen", "shio_ramen", "tsukemen",
            "ichiran_ramen", "jiro_ramen",
            "kake_soba", "kitsune_soba", "tanuki_soba", "tempura_soba", "tsukimi_soba",
            "wakame_soba", "zaru_soba", "ten_zaru", "niku_soba", "chikuwa_ten_soba",
            "kake_udon", "kitsune_udon", "tanuki_udon", "tempura_udon", "tsukimi_udon",
            "wakame_udon", "kamaage_udon", "kamatama_udon", "bukkake_udon",
            "niku_udon", "chikuwa_ten_udon",
            "blaze_spicy_ramen", "sculk_black_sesame_tantanmen",
            "butter_corn_miso_ramen", "salad_udon");

    private static final Set<String> DISH_RICE_SOUP = Set.of(
            "cooked_rice", "tempura_don", "kaisendon", "unadon", "gyudon", "oyakodon", "katsudon",
            "uni_don", "negi_gyutan_don", "takenoko_gohan", "tai_meshi",
            "salt_onigiri", "salmon_onigiri", "tunamayo_onigiri", "mentaiko_onigiri",
            "kombu_onigiri", "okaka_onigiri", "shigure_onigiri", "yaki_onigiri", "cheese_yaki_onigiri",
            "salmon_chazuke", "mentaiko_chazuke",
            "miso_soup", "tonjiru", "ara_jiru", "asari_miso", "kimo_sui", "zouni", "chawanmushi",
            "kasu_jiru",
            "sukiyaki", "shabu_shabu", "oden", "wagyu_steak_don", "harakomeshi",
            "hitsumabushi", "wasabi_don", "yuba_ankake_don",
            "magma_braised_pork", "nether_wart_yakuzen_nabe", "zombie_miso_doteni",
            "botan_nabe", "cheese_katsudon", "wafu_omurice", "wagyu_wine_doteni");

    private static final Set<String> DISH_GRILLED_FRIED_SIDES = Set.of(
            "shrimp_tempura", "squid_tempura", "pumpkin_tempura", "kakiage",
            "tonkatsu", "gyukatsu", "agedashi_tofu",
            "yakitori_momo", "yakitori_momo_tare",
            "yakitori_negima", "yakitori_negima_tare",
            "yakitori_tsukune", "yakitori_tsukune_tare",
            "yakitori_kawa", "yakitori_kawa_tare",
            "yakitori_reba", "yakitori_reba_tare",
            "yakitori_bonjiri", "yakitori_bonjiri_tare",
            "yakitori_sunagimo", "yakitori_sunagimo_tare",
            "yakitori_hatsu", "yakitori_hatsu_tare",
            "salt_grilled_salmon", "salt_grilled_mackerel", "saikyo_grilled_salmon",
            "grilled_beef_tongue", "dashimaki_tamago", "buri_daikon", "grilled_scallop",
            "takoyaki", "negitako", "cheese_mentaiko_takoyaki", "okonomiyaki",
            "hiyayakko", "yuba_sashi", "itawasa", "ika_shiozuke",
            "salted_edamame", "asari_sake_mushi",
            "wagyu_garlic_steak", "karaage", "shogayaki", "gyoza", "yakisoba",
            "nikujaga", "ebi_fry", "korokke", "mentai_mochi_cheese",
            "glow_squid_okizuke", "phantom_wing_tempura",
            "zombie_charcoal_skewer", "detox_potato_tempura", "spider_eye_kanroni",
            "dragon_stone_grill", "crab_hamayaki");

    private static final Set<String> DISH_SWEETS_DRINKS = Set.of(
            "sanshoku_dango", "mitarashi_dango", "kinako_dango", "an_dango",
            "matcha_dango", "tsukimi_dango",
            "daifuku", "ichigo_daifuku", "sakura_mochi", "yaki_mochi", "isobe_yaki", "kinako_mochi",
            "ohagi", "zenzai", "taiyaki", "dorayaki", "youkan", "anmitsu", "warabi_mochi",
            "nerikiri_sakura", "nerikiri_asagao", "nerikiri_momiji", "nerikiri_tsubaki",
            "kakigori_matcha", "kakigori_azuki", "kakigori_ichigo",
            "green_tea", "hojicha", "genmaicha", "matcha", "amazake", "hojicha_latte", "sake",
            "matcha_strawberry_parfait",
            "chorus_daifuku", "ender_matcha_warabimochi", "ghast_tear_kohakuto",
            "amethyst_mizu_shingen", "slime_zunda_mochi", "golden_apple_anmitsu",
            "choco_matcha_taiyaki", "fruit_daifuku_platter", "arcane_starlight_yokan");

    private static final List<String> SPAWN_EGGS = List.of(
            "wagyu_spawn_egg", "tuna_spawn_egg", "bonito_spawn_egg", "mackerel_spawn_egg",
            "yellowtail_spawn_egg", "sea_bream_spawn_egg", "eel_spawn_egg",
            "octopus_spawn_egg", "shrimp_spawn_egg");

    private static final Set<String> CROPS = Set.of(
            "rice", "edamame", "scallion", "wasabi", "adzuki", "tea_leaves", "daikon",
            "ginger", "cabbage", "glutinous_rice", "chili", "buckwheat", "garlic", "onion",
            "strawberry");

    private static final Set<String> SEAFOOD = Set.of(
            "amanori", "sea_urchin", "scallop", "clam", "wakame", "tengusa", "takenoko");

    private CreativeTabOrder() {
    }

    /** 作業台レシピ必須の調理設備・道具・器・家具の ID 一覧（クリーパードロップ限定のレコードを除く）。 */
    public static List<String> craftableTierIds() {
        List<String> ids = new ArrayList<>();
        ids.addAll(TIER1);
        ids.addAll(TIER2);
        ids.addAll(TIER3);
        for (String id : TIER5) {
            if (!"music_disc_rice_to_meet_you".equals(id)) {
                ids.add(id);
            }
        }
        return List.copyOf(ids);
    }

    public static int tierOf(String id) {
        if (TIER1.contains(id)) {
            return 1;
        }
        if (TIER2.contains(id)) {
            return 2;
        }
        if (TIER3.contains(id)) {
            return 3;
        }
        if (TIER5.contains(id) || id.startsWith("noren_")) {
            return 5;
        }
        if (dishSubOrder(id) >= 0) {
            return 4;
        }
        return 6;
    }

    /** 完成品の細順位。寿司・刺身 → ラーメン・麺 → 米・汁もの → 焼き・揚げ・一品 → 甘味・茶・酒。該当しなければ -1。 */
    private static int dishSubOrder(String id) {
        if (DISH_SUSHI.contains(id)) {
            return 10;
        }
        if (DISH_NOODLES.contains(id)) {
            return 20;
        }
        if (DISH_RICE_SOUP.contains(id)) {
            return 30;
        }
        if (DISH_GRILLED_FRIED_SIDES.contains(id)) {
            return 40;
        }
        if (DISH_SWEETS_DRINKS.contains(id)) {
            return 50;
        }
        return -1;
    }

    private static int subOrder(String id) {
        int tier = tierOf(id);
        if (tier == 4) {
            return dishSubOrder(id);
        }
        if (tier != 6) {
            return 0;
        }
        if (SPAWN_EGGS.contains(id)) {
            return 400;
        }
        if (id.endsWith("_bucket") && !id.equals("hot_water")) {
            return 300;
        }
        if (id.endsWith("_seeds") || CROPS.contains(id)) {
            return 200;
        }
        if (SEAFOOD.contains(id) || id.startsWith("raw_") || id.contains("_fillet")
                || id.equals("ara") || id.equals("eel_liver") || id.equals("squid_guts")) {
            return 100;
        }
        return 0;
    }

    private static int explicitIndex(String id) {
        int index = TIER1.indexOf(id);
        if (index >= 0) {
            return index;
        }
        index = TIER2.indexOf(id);
        if (index >= 0) {
            return index;
        }
        index = TIER3.indexOf(id);
        if (index >= 0) {
            return index;
        }
        index = TIER5.indexOf(id);
        if (index >= 0) {
            return index;
        }
        index = SPAWN_EGGS.indexOf(id);
        return index >= 0 ? index : 50;
    }

    public static int sortKey(String id) {
        return tierOf(id) * 100000 + subOrder(id) * 100 + explicitIndex(id);
    }

    public static List<String> orderedIds(List<String> ids) {
        List<String> ordered = new ArrayList<>(ids);
        ordered.sort(Comparator.comparingInt(CreativeTabOrder::sortKey));
        return ordered;
    }

    public enum TabGroup {
        MAIN,
        DISHES,
        INGREDIENTS
    }

    public static TabGroup tabGroupOf(String id) {
        int tier = tierOf(id);
        if (tier == 4) {
            return TabGroup.DISHES;
        }
        if (tier == 6) {
            return TabGroup.INGREDIENTS;
        }
        return TabGroup.MAIN;
    }

    public static List<Item> orderedItems(List<Item> items) {
        List<Item> ordered = new ArrayList<>(items);
        ordered.sort(Comparator.comparingInt(item -> {
            var key = BuiltInRegistries.ITEM.getKey(item);
            return key != null && key.getNamespace().equals(RiceToMeetYou.MODID)
                    ? sortKey(key.getPath()) : 600000;
        }));
        return ordered;
    }

    public static List<Item> orderedItemsForTab(List<Item> items, TabGroup group) {
        List<Item> filtered = new ArrayList<>();
        for (Item item : items) {
            var key = BuiltInRegistries.ITEM.getKey(item);
            if (key != null && key.getNamespace().equals(RiceToMeetYou.MODID)
                    && tabGroupOf(key.getPath()) == group) {
                filtered.add(item);
            }
        }
        return orderedItems(filtered);
    }
}
