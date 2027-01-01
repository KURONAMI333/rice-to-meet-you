package com.kuronami.ricetomeetyou.serving;

import java.util.Set;

import com.kuronami.ricetomeetyou.register.ModParticles;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 温かい料理の一覧と、その料理から立てる湯気の出し方。
 *
 * <p>判定は登録IDだけで行う。料理ごとの登録表やデータパックを足さずに済み、
 * 器に載せた時に「これは温かい物か」を各所から同じ答えで調べられる。
 * 名前空間は問わずパスだけで判定するので、他MODの同名の温かい料理にも湯気が出る（意図した仕様）。
 */
public final class WarmDishCatalog {

    /** 1回の呼び出しで湯気が立つ確率。器から置くたびに判定する。 */
    public static final double STEAM_CHANCE = 0.08D;

    /** 温かい料理として湯気を立てるものの登録ID。 */
    private static final Set<String> WARM_IDS = Set.of(
            // ラーメン
            "tonkotsu_ramen", "miso_ramen", "shoyu_ramen", "shio_ramen",
            "tsukemen", "ichiran_ramen", "jiro_ramen",
            // そば（ざる・十束は冷製なので除く）
            "kake_soba", "kitsune_soba", "tanuki_soba", "tempura_soba",
            "tsukimi_soba", "wakame_soba", "niku_soba", "chikuwa_ten_soba",
            // うどん（ぶっかけは冷製なので除く）
            "kake_udon", "kitsune_udon", "tanuki_udon", "tempura_udon",
            "tsukimi_udon", "wakame_udon", "kamaage_udon", "kamatama_udon",
            "niku_udon", "chikuwa_ten_udon",
            // 丼ぶり
            "unadon", "gyudon", "oyakodon", "katsudon", "tempura_don", "negi_gyutan_don",
            // ご飯・汁物・茶碗蒸しなど
            "cooked_rice", "miso_soup", "tonjiru", "tonjiru_vegetables",
            "asari_miso", "ara_jiru", "kimo_sui", "chawanmushi", "zouni", "zenzai",
            "takenoko_gohan", "tai_meshi", "kasu_jiru", "salmon_chazuke", "mentaiko_chazuke",
            // 揚げ物・焼き物・煮物・蒸し物
            "agedashi_tofu", "fried_agedashi_tofu", "takoyaki", "grilled_takoyaki",
            "negitako", "cheese_mentaiko_takoyaki",
            "shrimp_tempura", "squid_tempura", "pumpkin_tempura",
            "tonkatsu", "fried_tonkatsu", "gyukatsu", "fried_gyukatsu",
            "yaki_onigiri", "cheese_yaki_onigiri", "yaki_mochi", "kinako_mochi", "taiyaki",
            "okonomiyaki", "kabayaki", "katsu_toji", "isobe_yaki", "tamagoyaki", "chikuwa_tempura",
            "salted_edamame", "buri_daikon", "asari_sake_mushi", "grilled_scallop",
            // 0.2.0 の和食（冷製の抹茶いちごパフェは下の COLD_IDS）
            "sukiyaki", "shabu_shabu", "wagyu_garlic_steak", "wagyu_steak_don",
            "karaage", "shogayaki", "gyoza", "yakisoba", "nikujaga", "oden",
            "ebi_fry", "korokke", "harakomeshi", "hitsumabushi", "wasabi_don",
            "yuba_ankake_don", "mentai_mochi_cheese",
            // Wave 6 温かい料理 13 品
            "blaze_spicy_ramen", "magma_braised_pork", "phantom_wing_tempura",
            "sculk_black_sesame_tantanmen", "nether_wart_yakuzen_nabe",
            "dragon_stone_grill", "botan_nabe", "crab_hamayaki",
            "cheese_katsudon", "wafu_omurice", "butter_corn_miso_ramen",
            "wagyu_wine_doteni", "choco_matcha_taiyaki",
            // Wave 7 (KURA-032) 温かい料理 3 品（蜘蛛目の甘露煮は冷製）
            "zombie_miso_doteni", "zombie_charcoal_skewer", "detox_potato_tempura",
            // 飲み物
            "matcha", "green_tea", "hojicha", "genmaicha", "amazake", "hojicha_latte", "hot_water");

    /** 温かい料理候補だが、冷製として扱うもの。 */
    private static final Set<String> COLD_IDS = Set.of(
            "zaru_soba", "ten_zaru", "bukkake_udon",
            "matcha_strawberry_parfait",
            "chorus_daifuku", "ender_matcha_warabimochi", "ghast_tear_kohakuto",
            "amethyst_mizu_shingen", "glow_squid_okizuke", "slime_zunda_mochi",
            "golden_apple_anmitsu", "fruit_daifuku_platter", "salad_udon",
            "arcane_starlight_yokan", "spider_eye_kanroni");

    private WarmDishCatalog() {
    }

    /** 載せた料理が温かい物かどうか。 */
    public static boolean isWarmDish(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return isWarmDishId(id(stack));
    }

    /** 登録IDだけで判定する。名前空間付き（namespace:path）でも通る。 */
    public static boolean isWarmDishId(String id) {
        String path = path(id);
        if (path.isEmpty()) {
            return false;
        }
        if (COLD_IDS.contains(path)) {
            return false;
        }
        if (WARM_IDS.contains(path)) {
            return true;
        }
        if (isColdByRule(path)) {
            return false;
        }
        return isWarmByRule(path);
    }

    /**
     * 温かい料理から湯気を立てる。出る確率は {@link #STEAM_CHANCE}。
     * 位置は渡した座標の中心に少し散らし、上升はパーティクル側で行う。
     */
    public static void emitDishSteam(Level level, double x, double y, double z, RandomSource random) {
        if (random.nextDouble() >= STEAM_CHANCE) {
            return;
        }
        double dx = (random.nextDouble() - 0.5D) * 0.2D;
        double dz = (random.nextDouble() - 0.5D) * 0.2D;
        level.addParticle(ModParticles.WASHOKU_STEAM.get(), x + dx, y, z + dz, 0.0D, 0.0D, 0.0D);
    }

    private static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static String path(String id) {
        if (id == null) {
            return "";
        }
        int colon = id.indexOf(':');
        return colon >= 0 ? id.substring(colon + 1) : id;
    }

    /** 握り・刺身・巻き物・団子など、載せた状態では温まっていない料理。 */
    private static boolean isColdByRule(String id) {
        return id.endsWith("_nigiri")
                || id.contains("sashimi")
                || id.endsWith("_gunkan")
                || id.endsWith("_maki")
                || id.contains("dango")
                || id.contains("daifuku")
                || id.endsWith("_onigiri")
                || id.equals("kaisendon")
                || id.equals("chirashi")
                || id.equals("kakigori")
                || id.startsWith("kakigori_")
                || id.equals("hiyayakko");
    }

    /** 焼き鳥（生の串を除く）と、炭火で焼いた料理。 */
    private static boolean isWarmByRule(String id) {
        if (id.startsWith("yakitori_")) {
            return !id.endsWith("_raw");
        }
        return id.contains("grilled");
    }
}
