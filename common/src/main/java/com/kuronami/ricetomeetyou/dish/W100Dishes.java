package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.effect.PoisonBinder;
import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * Wave 6 拡張和食 23 品（幻想和食 12 品 + 互換隠し和食 11 品）。
 */
public final class W100Dishes {

    public record VanillaBonus(String effectId, int durationTicks, int amplifier) {
    }

    // バニラ幻想和食 12 品
    public static final FixedDish BLAZE_SPICY_RAMEN = dish("blaze_spicy_ramen", "donburi",
            HandWorkType.LIFT, List.of(EffectIds.KARAKUCHI),
            "minecraft:blaze_powder", "boiled_noodles_medium", "chili");
    public static final FixedDish MAGMA_BRAISED_PORK = dish("magma_braised_pork", "donabe",
            HandWorkType.MIX, List.of(EffectIds.STOUT),
            "minecraft:magma_cream", "pork", "soy_sauce", "minecraft:sugar");
    public static final FixedDish CHORUS_DAIFUKU = dish("chorus_daifuku", "plate",
            HandWorkType.GRIP, List.of(EffectIds.DAIFUKU),
            "minecraft:chorus_fruit", "mochi", "adzuki_paste");
    public static final FixedDish ENDER_MATCHA_WARABIMOCHI = dish("ender_matcha_warabimochi", "plate",
            HandWorkType.MIX, List.of(EffectIds.TEAHOUSE),
            "minecraft:ender_pearl", "matcha_powder", "minecraft:sugar");
    public static final FixedDish GHAST_TEAR_KOHAKUTO = dish("ghast_tear_kohakuto", "plate",
            HandWorkType.MIX, List.of(EffectIds.CLEANSING),
            "minecraft:ghast_tear", "kanten", "minecraft:sugar");
    public static final FixedDish AMETHYST_MIZU_SHINGEN = dish("amethyst_mizu_shingen", "plate",
            HandWorkType.MIX, List.of(EffectIds.DAIFUKU),
            "minecraft:amethyst_shard", "kanten", "minecraft:sugar");
    public static final FixedDish GLOW_SQUID_OKIZUKE = dish("glow_squid_okizuke", "plate",
            HandWorkType.MIX, List.of(EffectIds.MIGRATION),
            "minecraft:glow_ink_sac", "raw_squid", "soy_sauce");
    public static final FixedDish PHANTOM_WING_TEMPURA = dish("phantom_wing_tempura", "plate",
            HandWorkType.MIX, List.of(EffectIds.AVIAN),
            "minecraft:phantom_membrane", "tempura_batter");
    public static final FixedDish SLIME_ZUNDA_MOCHI = dish("slime_zunda_mochi", "plate",
            HandWorkType.MIX, List.of(EffectIds.PURUPUU),
            "minecraft:slime_ball", "edamame", "mochi");
    public static final FixedDish GOLDEN_APPLE_ANMITSU = dish("golden_apple_anmitsu", "chawan",
            HandWorkType.MIX, List.of(EffectIds.DAIFUKU),
            "minecraft:golden_apple", "kanten_cut", "adzuki_paste");
    public static final FixedDish SCULK_BLACK_SESAME_TANTANMEN = dish("sculk_black_sesame_tantanmen", "donburi",
            HandWorkType.LIFT, List.of(EffectIds.WASABI),
            "minecraft:sculk", "boiled_noodles_medium", "pork", "chili");
    public static final FixedDish NETHER_WART_YAKUZEN_NABE = dish("nether_wart_yakuzen_nabe", "donabe",
            HandWorkType.MIX, List.of(EffectIds.SHIMOFURI),
            "minecraft:nether_wart", "chicken", "dashi");

    // Wave 7 (KURA-032): バニラ忌避食材の毒抜き・臭み抜き珍味 4 品（バニラ単体開放）
    public static final FixedDish ZOMBIE_MISO_DOTENI = dish("zombie_miso_doteni", "donabe",
            HandWorkType.MIX, List.of(EffectIds.STOUT),
            "minecraft:rotten_flesh", "miso", "ginger");
    public static final FixedDish ZOMBIE_CHARCOAL_SKEWER = dish("zombie_charcoal_skewer", "plate",
            HandWorkType.TURN, List.of(EffectIds.KARAKUCHI),
            "minecraft:rotten_flesh", "sauce", "garlic");
    public static final FixedDish DETOX_POTATO_TEMPURA = dish("detox_potato_tempura", "plate",
            HandWorkType.LIFT, List.of(EffectIds.KOROMO),
            "minecraft:poisonous_potato", "wheat_flour");
    public static final FixedDish SPIDER_EYE_KANRONI = dish("spider_eye_kanroni", "plate",
            HandWorkType.TURN, List.of(PoisonBinder.ID),
            "minecraft:spider_eye", "soy_sauce", "minecraft:sugar");

    // 互換隠し和食 11 品
    public static final FixedDish DRAGON_STONE_GRILL = dish("dragon_stone_grill", "plate",
            HandWorkType.TURN, List.of(EffectIds.SHIMOFURI),
            "wasabi", "grated_daikon");
    public static final FixedDish BOTAN_NABE = dish("botan_nabe", "donabe",
            HandWorkType.MIX, List.of(EffectIds.STOUT),
            "miso", "dashi");
    public static final FixedDish CRAB_HAMAYAKI = dish("crab_hamayaki", "plate",
            HandWorkType.TURN, List.of(EffectIds.BOUNTIFUL),
            "soy_sauce", "sake");
    public static final FixedDish CHEESE_KATSUDON = dish("cheese_katsudon", "donburi",
            HandWorkType.TURN, List.of(EffectIds.TARAFUKU),
            "cooked_rice", "pork");
    public static final FixedDish WAFU_OMURICE = dish("wafu_omurice", "plate",
            HandWorkType.TURN, List.of(EffectIds.FLUFFY),
            "cooked_rice", "minecraft:egg");
    public static final FixedDish BUTTER_CORN_MISO_RAMEN = dish("butter_corn_miso_ramen", "donburi",
            HandWorkType.LIFT, List.of(EffectIds.SNOWLAND),
            "miso", "boiled_noodles_thick");
    public static final FixedDish WAGYU_WINE_DOTENI = dish("wagyu_wine_doteni", "donabe",
            HandWorkType.MIX, List.of(EffectIds.SHIMOFURI),
            "marbled_beef", "miso");
    public static final FixedDish CHOCO_MATCHA_TAIYAKI = dish("choco_matcha_taiyaki", "plate",
            HandWorkType.TURN, List.of(EffectIds.TEAHOUSE),
            "matcha_powder", "wheat_flour");
    public static final FixedDish FRUIT_DAIFUKU_PLATTER = dish("fruit_daifuku_platter", "plate",
            HandWorkType.GRIP, List.of(EffectIds.DAIFUKU),
            "mochi");
    public static final FixedDish SALAD_UDON = dish("salad_udon", "donburi",
            HandWorkType.MIX, List.of(EffectIds.CLEANSING),
            "boiled_noodles_thick", "pork");
    public static final FixedDish ARCANE_STARLIGHT_YOKAN = dish("arcane_starlight_yokan", "plate",
            HandWorkType.MIX, List.of(EffectIds.HANAMI),
            "kanten", "minecraft:sugar");

    public static final List<FixedDish> FANTASY = List.of(
            BLAZE_SPICY_RAMEN, MAGMA_BRAISED_PORK, CHORUS_DAIFUKU, ENDER_MATCHA_WARABIMOCHI,
            GHAST_TEAR_KOHAKUTO, AMETHYST_MIZU_SHINGEN, GLOW_SQUID_OKIZUKE, PHANTOM_WING_TEMPURA,
            SLIME_ZUNDA_MOCHI, GOLDEN_APPLE_ANMITSU, SCULK_BLACK_SESAME_TANTANMEN, NETHER_WART_YAKUZEN_NABE,
            ZOMBIE_MISO_DOTENI, ZOMBIE_CHARCOAL_SKEWER, DETOX_POTATO_TEMPURA, SPIDER_EYE_KANRONI);

    public static final List<FixedDish> COMPAT = List.of(
            DRAGON_STONE_GRILL, BOTAN_NABE, CRAB_HAMAYAKI, CHEESE_KATSUDON,
            WAFU_OMURICE, BUTTER_CORN_MISO_RAMEN, WAGYU_WINE_DOTENI, CHOCO_MATCHA_TAIYAKI,
            FRUIT_DAIFUKU_PLATTER, SALAD_UDON, ARCANE_STARLIGHT_YOKAN);

    public static final List<FixedDish> ALL = concatAll();

    private static final Map<String, List<VanillaBonus>> VANILLA_BONUSES = Map.ofEntries(
            Map.entry("blaze_spicy_ramen", List.of(
                    new VanillaBonus("minecraft:fire_resistance", 3600, 0),
                    new VanillaBonus("minecraft:strength", 2400, 0))),
            Map.entry("magma_braised_pork", List.of(
                    new VanillaBonus("minecraft:fire_resistance", 4800, 0),
                    new VanillaBonus("minecraft:regeneration", 400, 0))),
            Map.entry("chorus_daifuku", List.of(
                    new VanillaBonus("minecraft:slow_falling", 900, 0))),
            Map.entry("ender_matcha_warabimochi", List.of(
                    new VanillaBonus("minecraft:speed", 2400, 0),
                    new VanillaBonus("minecraft:night_vision", 2400, 0))),
            Map.entry("ghast_tear_kohakuto", List.of(
                    new VanillaBonus("minecraft:regeneration", 400, 1))),
            Map.entry("amethyst_mizu_shingen", List.of(
                    new VanillaBonus("minecraft:haste", 3600, 0),
                    new VanillaBonus("minecraft:luck", 3600, 0))),
            Map.entry("glow_squid_okizuke", List.of(
                    new VanillaBonus("minecraft:night_vision", 3600, 0),
                    new VanillaBonus("minecraft:water_breathing", 3600, 0))),
            Map.entry("phantom_wing_tempura", List.of(
                    new VanillaBonus("minecraft:slow_falling", 1800, 0),
                    new VanillaBonus("minecraft:jump_boost", 2400, 0))),
            Map.entry("slime_zunda_mochi", List.of(
                    new VanillaBonus("minecraft:jump_boost", 2400, 0))),
            Map.entry("golden_apple_anmitsu", List.of(
                    new VanillaBonus("minecraft:absorption", 2400, 1),
                    new VanillaBonus("minecraft:regeneration", 400, 0))),
            Map.entry("sculk_black_sesame_tantanmen", List.of(
                    new VanillaBonus("minecraft:night_vision", 3600, 0))),
            Map.entry("nether_wart_yakuzen_nabe", List.of(
                    new VanillaBonus("minecraft:resistance", 2400, 0))),
            Map.entry("zombie_miso_doteni", List.of(
                    new VanillaBonus("minecraft:resistance", 3000, 0),
                    new VanillaBonus("minecraft:regeneration", 400, 0))),
            Map.entry("zombie_charcoal_skewer", List.of(
                    new VanillaBonus("minecraft:strength", 2400, 0),
                    new VanillaBonus("minecraft:speed", 2400, 0))),
            Map.entry("detox_potato_tempura", List.of(
                    new VanillaBonus("minecraft:haste", 3600, 0),
                    new VanillaBonus("minecraft:absorption", 2400, 0))),
            Map.entry("spider_eye_kanroni", List.of(
                    new VanillaBonus("minecraft:night_vision", 3600, 0),
                    new VanillaBonus("minecraft:jump_boost", 2400, 0))),
            Map.entry("dragon_stone_grill", List.of(
                    new VanillaBonus("minecraft:strength", 3600, 0),
                    new VanillaBonus("minecraft:fire_resistance", 3600, 0))),
            Map.entry("botan_nabe", List.of(
                    new VanillaBonus("minecraft:resistance", 2400, 0),
                    new VanillaBonus("minecraft:regeneration", 400, 0))),
            Map.entry("crab_hamayaki", List.of(
                    new VanillaBonus("minecraft:water_breathing", 3600, 0),
                    new VanillaBonus("minecraft:luck", 2400, 0))),
            Map.entry("cheese_katsudon", List.of(
                    new VanillaBonus("minecraft:strength", 2400, 0),
                    new VanillaBonus("minecraft:absorption", 1800, 0))),
            Map.entry("wafu_omurice", List.of(
                    new VanillaBonus("minecraft:regeneration", 400, 0),
                    new VanillaBonus("minecraft:speed", 2400, 0))),
            Map.entry("butter_corn_miso_ramen", List.of(
                    new VanillaBonus("minecraft:resistance", 2400, 0))),
            Map.entry("wagyu_wine_doteni", List.of(
                    new VanillaBonus("minecraft:strength", 2400, 0),
                    new VanillaBonus("minecraft:regeneration", 400, 0))),
            Map.entry("choco_matcha_taiyaki", List.of(
                    new VanillaBonus("minecraft:speed", 2400, 0),
                    new VanillaBonus("minecraft:haste", 2400, 0))),
            Map.entry("fruit_daifuku_platter", List.of(
                    new VanillaBonus("minecraft:luck", 3600, 0),
                    new VanillaBonus("minecraft:regeneration", 300, 0))),
            Map.entry("salad_udon", List.of(
                    new VanillaBonus("minecraft:speed", 2400, 0),
                    new VanillaBonus("minecraft:haste", 2400, 0))),
            Map.entry("arcane_starlight_yokan", List.of(
                    new VanillaBonus("minecraft:night_vision", 3600, 0),
                    new VanillaBonus("minecraft:luck", 3600, 0),
                    new VanillaBonus("minecraft:slow_falling", 1200, 0))));

    private static final Map<String, List<VanillaBonus>> POOR_PENALTIES = Map.of(
            "zombie_miso_doteni", List.of(new VanillaBonus("minecraft:hunger", 160, 0)),
            "zombie_charcoal_skewer", List.of(new VanillaBonus("minecraft:hunger", 200, 0)),
            "detox_potato_tempura", List.of(new VanillaBonus("minecraft:poison", 100, 0)),
            "spider_eye_kanroni", List.of(new VanillaBonus("minecraft:poison", 100, 0)));

    private static boolean registered;

    private W100Dishes() {
    }

    public static List<VanillaBonus> bonusEffectsFor(String itemId) {
        String path = normalizePath(itemId);
        if (path.isEmpty()) {
            return List.of();
        }
        return VANILLA_BONUSES.getOrDefault(path, List.of());
    }

    public static List<VanillaBonus> poorPenaltiesFor(String itemId) {
        String path = normalizePath(itemId);
        if (path.isEmpty()) {
            return List.of();
        }
        return POOR_PENALTIES.getOrDefault(path, List.of());
    }

    public static boolean cleansesHarmful(String itemId) {
        return "ghast_tear_kohakuto".equals(normalizePath(itemId));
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

    private static FixedDish dish(String id, String vessel, HandWorkType work, List<String> effects,
                                  String... ingredients) {
        List<String> ids = new ArrayList<>(ingredients.length);
        for (String ingredient : ingredients) {
            ids.add(ingredient.startsWith("minecraft:") ? ingredient : RiceToMeetYou.MODID + ":" + ingredient);
        }
        return new FixedDish(RiceToMeetYou.MODID + ":" + id, vessel, work, ids, effects);
    }

    private static List<FixedDish> concatAll() {
        List<FixedDish> all = new ArrayList<>(FANTASY.size() + COMPAT.size());
        all.addAll(FANTASY);
        all.addAll(COMPAT);
        return List.copyOf(all);
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;
        for (FixedDish fixed : ALL) {
            DishCatalog.registerFixed(fixed);
        }
    }
}
