package com.kuronami.ricetomeetyou.dish;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.compat.Numeric;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

/**
 * バニラの生肉・生魚・野菜と同じ感覚で食べられる材料・中間食材の食物成分定義。
 *
 * <p>完成料理（{@link DishFood#PROPERTIES}: 栄養 6・飽和度 0.4 + 効能）より控えめな数値に抑え、
 * 料理へ仕上げる価値を保ちつつ、空腹時にそのまま口にできるようにする。
 * 粉類・乾燥穀物・茶葉・調味料・スープ・生生地・生串・骨/ワタ・種・道具はここに入れず非喫食とする。
 */
public final class IngredientFoods {

    private static final Map<String, FoodProperties> BY_ID;

    static {
        Map<String, FoodProperties> m = new LinkedHashMap<>();

        // 野菜・果物（バニラ スイートベリー 2/0.1・ニンジン 3/0.6・ジャガイモ 1/0.3 基準）
        put(m, 2, 0.1F, "strawberry");
        put(m, 2, 0.3F, "cabbage", "daikon", "onion", "edamame");
        put(m, 1, 0.3F, "scallion");
        put(m, 1, 0.2F, "garlic", "ginger", "chili", "wasabi");

        // 生魚・魚介（バニラ 生タラ/生サケ 2/0.1・熱帯魚 1/0.1 基準）
        put(m, 2, 0.1F, "raw_tuna", "raw_bonito", "raw_mackerel", "raw_yellowtail",
                "raw_sea_bream", "raw_eel", "raw_octopus", "raw_squid");
        put(m, 1, 0.1F, "raw_shrimp");

        // 切り身・魚卵・貝・海藻（バニラ 乾燥昆布 1/0.3 基準）
        put(m, 2, 0.2F, "salmon_fillet", "pufferfish_fillet", "tuna_akami_fillet", "tuna_toro_fillet",
                "yellowtail_fillet", "sea_bream_fillet", "mackerel_fillet", "eel_fillet",
                "chopped_octopus", "sashimi_piece");
        put(m, 3, 0.4F, "zuke_tuna_fillet", "shime_saba_fillet", "katsuo_tataki_fillet", "seared_salmon_fillet");
        put(m, 2, 0.3F, "ikura", "tarako", "mentaiko", "negitoro", "tuna_flakes", "tuna_mayo");
        put(m, 1, 0.2F, "clam", "scallop", "sea_urchin");
        put(m, 1, 0.3F, "wakame", "nori");
        put(m, 2, 0.3F, "kombu_tsukudani");

        // 生肉・鶏部位・加熱済み肉/魚中間品（バニラ 生牛肉 3/0.3 基準）
        put(m, 3, 0.3F, "marbled_beef");
        put(m, 2, 0.3F, "beef_tongue");
        put(m, 2, 0.2F, "chicken_skin", "chicken_liver", "chicken_bonjiri", "chicken_gizzard", "chicken_heart");
        put(m, 4, 0.5F, "seared_marbled_beef", "chashu", "simmered_beef", "beef_shigureni", "kabayaki",
                "grilled_salmon", "grilled_mackerel", "grilled_saikyo_salmon");

        // ご飯・餅・甘味中間品
        put(m, 3, 0.4F, "cooked_rice", "sushi_rice", "steamed_glutinous_rice");
        put(m, 3, 0.3F, "mochi", "dango", "gyuhi", "dorayaki_shell");
        put(m, 2, 0.2F, "adzuki_paste", "koshi_an", "white_an", "ichigo_an", "kanten", "kanten_cut");
        put(m, 1, 0.1F, "shaved_ice");

        // 卵・豆腐・練り物・副菜・ゆで麺・揚げ/焼き中間品
        put(m, 3, 0.5F, "boiled_egg", "ajitama");
        put(m, 4, 0.5F, "tamagoyaki");
        put(m, 2, 0.3F, "tofu", "fried_tofu", "yuba", "naruto",
                "boiled_takenoko", "menma", "roasted_rice", "roasted_soybean");
        put(m, 3, 0.4F, "inari_age", "kamaboko", "chikuwa", "cheese");
        put(m, 1, 0.2F, "red_ginger", "grated_daikon", "shredded_cabbage", "bean_sprouts",
                "tempura_crumbs", "katsuobushi");
        put(m, 2, 0.2F, "soy_milk");
        put(m, 3, 0.3F, "boiled_soba", "boiled_udon",
                "boiled_noodles_thin", "boiled_noodles_medium", "boiled_noodles_thick");
        put(m, 4, 0.5F, "chikuwa_tempura", "fried_tonkatsu", "fried_gyukatsu", "fried_agedashi_tofu",
                "grilled_takoyaki", "grilled_okonomiyaki", "oyako_toji", "katsu_toji");

        // 0.2.0 の食べられる下ごしらえ中間品
        put(m, 2, 0.2F, "matcha_kanten");
        put(m, 3, 0.4F, "yuba_ankake");
        put(m, 4, 0.5F, "salmon_rice");

        BY_ID = Collections.unmodifiableMap(m);
    }

    private static void put(Map<String, FoodProperties> map, int nutrition, float saturation, String... ids) {
        FoodProperties props = Numeric.food(nutrition, saturation);
        for (String id : ids) {
            if (map.put(id, props) != null) {
                throw new IllegalStateException("Duplicate IngredientFoods id: " + id);
            }
        }
    }

    private IngredientFoods() {
    }

    public static FoodProperties of(String path) {
        return BY_ID.get(path);
    }

    public static Item.Properties apply(String path, Item.Properties properties) {
        FoodProperties food = BY_ID.get(path);
        return food != null ? properties.food(food) : properties;
    }

    public static List<String> ids() {
        return List.copyOf(BY_ID.keySet());
    }

    public static Map<String, FoodProperties> all() {
        return BY_ID;
    }
}
