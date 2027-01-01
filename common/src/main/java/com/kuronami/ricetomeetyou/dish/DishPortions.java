package com.kuronami.ricetomeetyou.dish;

import java.util.Set;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/**
 * 器に盛り付けた料理の食数（食べ分け回数）を定義する。
 *
 * <p>大皿・複数個料理は 4 回、麺類・丼物・大盛り甘味・土鍋外の鍋料理は 3 回、
 * 汁物・茶漬け・ご飯・一部甘味は 2 回、握り・串・おにぎり・小鉢・飲料・非食品は 1 回。
 * 土鍋（{@code donabe}）は 1 品を 4 杯分に分けて食べる大鍋なので常に 4 回とする。
 */
public final class DishPortions {

    private static final Set<String> FOUR_PORTIONS = Set.of(
            "tonkatsu",
            "gyukatsu",
            "gyoza",
            "takoyaki",
            "negitako",
            "cheese_mentaiko_takoyaki",
            "karaage",
            "ebi_fry",
            "korokke",
            "shrimp_tempura",
            "squid_tempura",
            "pumpkin_tempura",
            "kakiage",
            "detox_potato_tempura",
            "phantom_wing_tempura",
            "sashimi",
            "tessa",
            "dashimaki_tamago",
            "tamagoyaki",
            "okonomiyaki",
            "yakisoba",
            "shogayaki",
            "nikujaga",
            "buri_daikon",
            "wagyu_garlic_steak",
            "mentai_mochi_cheese",
            "agedashi_tofu",
            "dragon_stone_grill",
            "crab_hamayaki",
            "fruit_daifuku_platter",
            "grilled_beef_tongue",
            "salt_grilled_salmon",
            "salt_grilled_mackerel",
            "saikyo_grilled_salmon",
            "grilled_scallop",
            "asari_sake_mushi"
    );

    private static final Set<String> THREE_PORTIONS = Set.of(
            // ラーメン・つけ麺系
            "tonkotsu_ramen",
            "miso_ramen",
            "shoyu_ramen",
            "shio_ramen",
            "tsukemen",
            "ichiran_ramen",
            "jiro_ramen",
            "blaze_spicy_ramen",
            "sculk_black_sesame_tantanmen",
            "butter_corn_miso_ramen",
            "mazesoba",
            "abura_soba",
            "hiyashi_chuka",
            // そば・うどん
            "kake_soba",
            "kitsune_soba",
            "tanuki_soba",
            "tempura_soba",
            "tsukimi_soba",
            "wakame_soba",
            "zaru_soba",
            "ten_zaru",
            "niku_soba",
            "chikuwa_ten_soba",
            "kake_udon",
            "kitsune_udon",
            "tanuki_udon",
            "tempura_udon",
            "tsukimi_udon",
            "wakame_udon",
            "kamaage_udon",
            "kamatama_udon",
            "bukkake_udon",
            "niku_udon",
            "chikuwa_ten_udon",
            "salad_udon",
            // 丼物（cooked_rice 除く）
            "tempura_don",
            "kaisendon",
            "unadon",
            "chirashi",
            "gyudon",
            "oyakodon",
            "katsudon",
            "uni_don",
            "negi_gyutan_don",
            "harakomeshi",
            "wagyu_steak_don",
            "hitsumabushi",
            "wasabi_don",
            "yuba_ankake_don",
            "cheese_katsudon",
            // かき氷・パフェ・オムライス・あんみつ
            "kakigori_ichigo",
            "kakigori_matcha",
            "kakigori_azuki",
            "matcha_strawberry_parfait",
            "wafu_omurice",
            "anmitsu",
            "golden_apple_anmitsu",
            // 鍋料理（土鍋外に置かれた場合）
            "sukiyaki",
            "shabu_shabu",
            "oden",
            "magma_braised_pork",
            "nether_wart_yakuzen_nabe",
            "botan_nabe",
            "wagyu_wine_doteni",
            "zombie_miso_doteni"
    );

    private static final Set<String> TWO_PORTIONS = Set.of(
            // 汁物
            "miso_soup",
            "tonjiru",
            "ara_jiru",
            "asari_miso",
            "kimo_sui",
            "zouni",
            "chawanmushi",
            "kasu_jiru",
            // 茶漬け・炊き込みご飯・ご飯
            "salmon_chazuke",
            "mentaiko_chazuke",
            "takenoko_gohan",
            "tai_meshi",
            "cooked_rice",
            "sushi_rice",
            // 甘味・小盛り複数品
            "zenzai",
            "ohagi",
            "warabi_mochi",
            "ender_matcha_warabimochi",
            "youkan",
            "arcane_starlight_yokan",
            "slime_zunda_mochi",
            "kinako_mochi",
            "hiyayakko",
            "yuba_sashi",
            "itawasa",
            "salted_edamame",
            "glow_squid_okizuke"
    );

    private DishPortions() {
    }

    public static int maxPortions(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 1;
        }
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return maxPortions(id);
    }

    public static int maxPortions(String itemId) {
        String path = normalizePath(itemId);
        if (path.isEmpty()) {
            return 1;
        }
        if (FOUR_PORTIONS.contains(path)) {
            return 4;
        }
        if (THREE_PORTIONS.contains(path) || isRamenLikePath(path)) {
            return 3;
        }
        if (TWO_PORTIONS.contains(path)) {
            return 2;
        }
        return 1;
    }

    public static int maxPortionsOn(String vesselId, ItemStack stack) {
        if ("donabe".equals(vesselId)) {
            return stack == null || stack.isEmpty() ? 1 : 4;
        }
        return maxPortions(stack);
    }

    public static int maxPortionsOn(String vesselId, String itemId) {
        if ("donabe".equals(vesselId)) {
            return itemId == null || itemId.isEmpty() ? 1 : 4;
        }
        return maxPortions(itemId);
    }

    private static boolean isRamenLikePath(String path) {
        return path.contains("ramen") || path.contains("tantanmen")
                || path.equals("tsukemen") || path.equals("mazesoba")
                || path.equals("abura_soba") || path.equals("hiyashi_chuka");
    }

    private static String normalizePath(String itemId) {
        if (itemId == null || itemId.isEmpty()) {
            return "";
        }
        String prefix = RiceToMeetYou.MODID + ":";
        if (itemId.startsWith(prefix)) {
            return itemId.substring(prefix.length());
        }
        return itemId.indexOf(':') < 0 ? itemId : "";
    }
}
