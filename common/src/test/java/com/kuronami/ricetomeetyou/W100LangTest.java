package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kuronami.ricetomeetyou.dish.DishIds;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

class W100LangTest {

    private static final String MODID = "rice_to_meet_you";

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    private static final Map<String, String> EXPECTED_JA = createExpectedJa();

    private static Map<String, String> createExpectedJa() {
        Map<String, String> map = new LinkedHashMap<>();
        // バニラ幻想和食 12 品
        map.put("blaze_spicy_ramen", "ブレイズ辛味らーめん");
        map.put("magma_braised_pork", "溶岩とろとろ角煮");
        map.put("chorus_daifuku", "コーラス大福");
        map.put("ender_matcha_warabimochi", "エンダー抹茶わらび餅");
        map.put("ghast_tear_kohakuto", "ガスト涙の琥珀糖");
        map.put("amethyst_mizu_shingen", "アメジスト水信玄餅");
        map.put("glow_squid_okizuke", "ヒカリイカの沖漬け");
        map.put("phantom_wing_tempura", "ファントム羽根の天ぷら");
        map.put("slime_zunda_mochi", "スライムずんだ餅");
        map.put("golden_apple_anmitsu", "金リンゴの白玉あんみつ");
        map.put("sculk_black_sesame_tantanmen", "スカルク黒胡麻担々麺");
        map.put("nether_wart_yakuzen_nabe", "ネザー薬膳土鍋");
        // Wave 7 (KURA-032): バニラ忌避食材の珍味 4 品（表記「ゾンビ肉」厳守）
        map.put("zombie_miso_doteni", "ゾンビ肉の味噌どて煮");
        map.put("zombie_charcoal_skewer", "ゾンビ肉の炭火ホルモン串");
        map.put("detox_potato_tempura", "青じゃがの毒抜きいも天");
        map.put("spider_eye_kanroni", "蜘蛛目の甘露煮");
        // 互換隠し和食 11 品
        map.put("dragon_stone_grill", "龍肉の溶岩石焼き御膳");
        map.put("botan_nabe", "猟師のぼたん鍋");
        map.put("crab_hamayaki", "蟹と貝の豪快浜焼き盛り");
        map.put("cheese_katsudon", "とろ〜りチーズかつ丼");
        map.put("wafu_omurice", "洋食屋のふわとろ和風オムライス");
        map.put("butter_corn_miso_ramen", "北海道バターコーン味噌らーめん");
        map.put("wagyu_wine_doteni", "銘酒仕込みの和牛土手煮");
        map.put("choco_matcha_taiyaki", "生チョコ抹茶たい焼き");
        map.put("fruit_daifuku_platter", "彩り季節のフルーツ大福盛り");
        map.put("salad_udon", "豚しゃぶ彩り和風サラダうどん");
        map.put("arcane_starlight_yokan", "天の川・霊菓ようかん");
        return Map.copyOf(map);
    }

    @Test
    void dishIdsTotalIs204() {
        assertEquals(204, DishIds.ALL.size(), "DishIds.ALL must hold 204 dishes");
    }

    @Test
    void all27Wave6And7DishesHaveEnUsAndExpectedJaJpNames() throws IOException {
        Path langDir = commonRoot().resolve("src/main/resources/assets/" + MODID + "/lang");
        JsonObject en = parse(langDir.resolve("en_us.json"));
        JsonObject ja = parse(langDir.resolve("ja_jp.json"));

        assertEquals(27, EXPECTED_JA.size());
        for (Map.Entry<String, String> entry : EXPECTED_JA.entrySet()) {
            String key = "item." + MODID + "." + entry.getKey();
            JsonElement enVal = en.get(key);
            JsonElement jaVal = ja.get(key);
            assertNotNull(enVal, "missing en_us key: " + key);
            assertFalse(enVal.getAsString().isBlank(), "blank en_us key: " + key);
            assertNotNull(jaVal, "missing ja_jp key: " + key);
            assertEquals(entry.getValue(), jaVal.getAsString(), "ja_jp mismatch for " + key);
            assertFalse(jaVal.getAsString().contains("腐肉"), "forbidden wording 腐肉 in " + key);
        }
        assertTrue(DishIds.ALL.containsAll(EXPECTED_JA.keySet()), "DishIds.ALL missing W100/W7 dishes");
    }

    @Test
    void musicDiscResourcesLangSoundAndSongAreComplete() throws IOException {
        Path res = commonRoot().resolve("src/main/resources");
        Path langDir = res.resolve("assets/" + MODID + "/lang");
        JsonObject en = parse(langDir.resolve("en_us.json"));
        JsonObject ja = parse(langDir.resolve("ja_jp.json"));

        assertEquals("Music Disc", en.get("item." + MODID + ".music_disc_rice_to_meet_you").getAsString());
        assertEquals("レコード", ja.get("item." + MODID + ".music_disc_rice_to_meet_you").getAsString());
        assertEquals("KURONAMI - Rice to Meet You",
                en.get("item." + MODID + ".music_disc_rice_to_meet_you.desc").getAsString());
        assertEquals("KURONAMI - 一日の食卓",
                ja.get("item." + MODID + ".music_disc_rice_to_meet_you.desc").getAsString());
        assertEquals("KURONAMI - Rice to Meet You",
                en.get("jukebox_song." + MODID + ".rice_to_meet_you").getAsString());
        assertEquals("KURONAMI - 一日の食卓",
                ja.get("jukebox_song." + MODID + ".rice_to_meet_you").getAsString());

        Path songPath = res.resolve("data/" + MODID + "/jukebox_song/rice_to_meet_you.json");
        assertTrue(Files.isRegularFile(songPath), "missing jukebox_song json");
        JsonObject song = parse(songPath);
        assertEquals(12, song.get("comparator_output").getAsInt());
        assertEquals(60.0, song.get("length_in_seconds").getAsDouble(), 0.01);
        assertEquals(MODID + ":music_disc.rice_to_meet_you", song.get("sound_event").getAsString());
        assertEquals("jukebox_song." + MODID + ".rice_to_meet_you",
                song.getAsJsonObject("description").get("translate").getAsString());

        JsonObject sounds = parse(res.resolve("assets/" + MODID + "/sounds.json"));
        JsonObject discEvent = sounds.getAsJsonObject("music_disc.rice_to_meet_you");
        assertNotNull(discEvent, "missing music_disc.rice_to_meet_you in sounds.json");
        JsonObject entry = discEvent.getAsJsonArray("sounds").get(0).getAsJsonObject();
        assertEquals(MODID + ":music_disc_rice_to_meet_you", entry.get("name").getAsString());
        assertTrue(entry.get("stream").getAsBoolean(), "music disc sound must set stream=true");

        Path ogg = res.resolve("assets/" + MODID + "/sounds/music_disc_rice_to_meet_you.ogg");
        assertTrue(Files.isRegularFile(ogg) && Files.size(ogg) > 100_000L, "missing or empty music disc ogg");

        // KURA-036: hidden easter egg (not mentioned in guidebook) & tagged in minecraft:creeper_drop_music_discs
        Path creeperTag = res.resolve("data/minecraft/tags/item/creeper_drop_music_discs.json");
        assertTrue(Files.isRegularFile(creeperTag), "missing minecraft:creeper_drop_music_discs tag");
        assertTrue(Files.readString(creeperTag).contains("rice_to_meet_you:music_disc_rice_to_meet_you"));
        for (String langFile : List.of("ja_jp.json", "en_us.json")) {
            String guideText = Files.readString(res.resolve("data/" + MODID + "/kuronami_guide/lang/" + langFile));
            assertFalse(guideText.contains("music_disc_rice_to_meet_you"),
                    "music_disc_rice_to_meet_you must stay hidden from guidebook (" + langFile + ")");
        }
    }

    private static JsonObject parse(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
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
