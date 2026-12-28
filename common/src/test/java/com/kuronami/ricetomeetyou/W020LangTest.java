package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class W020LangTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Map<String, String> JAPANESE = new LinkedHashMap<>();

    static {
        JAPANESE.put("sukiyaki", "すき焼き");
        JAPANESE.put("shabu_shabu", "しゃぶしゃぶ");
        JAPANESE.put("wagyu_garlic_steak", "和牛のガーリックステーキ");
        JAPANESE.put("wagyu_steak_don", "和牛ステーキ丼");
        JAPANESE.put("karaage", "鶏の唐揚げ");
        JAPANESE.put("shogayaki", "豚の生姜焼き");
        JAPANESE.put("gyoza", "餃子");
        JAPANESE.put("yakisoba", "焼きそば");
        JAPANESE.put("nikujaga", "肉じゃが");
        JAPANESE.put("oden", "おでん");
        JAPANESE.put("ebi_fry", "エビフライ");
        JAPANESE.put("korokke", "コロッケ");
        JAPANESE.put("harakomeshi", "はらこ飯");
        JAPANESE.put("hitsumabushi", "ひつまぶし");
        JAPANESE.put("wasabi_don", "わさび丼");
        JAPANESE.put("matcha_strawberry_parfait", "抹茶いちごパフェ");
        JAPANESE.put("yuba_ankake_don", "湯葉あんかけ丼");
        JAPANESE.put("mentai_mochi_cheese", "明太餅チーズ");
        JAPANESE.put("sukiyaki_prep", "すき焼きの具");
        JAPANESE.put("shabu_prep", "しゃぶしゃぶの具");
        JAPANESE.put("seasoned_chicken", "下味をつけた鶏肉");
        JAPANESE.put("raw_gyoza", "包んだ生餃子");
        JAPANESE.put("nikujaga_prep", "肉じゃがの具");
        JAPANESE.put("oden_prep", "おでんの具");
        JAPANESE.put("breaded_shrimp", "パン粉をつけたエビ");
        JAPANESE.put("raw_korokke", "衣をつけたコロッケ種");
        JAPANESE.put("salmon_rice", "鮭ご飯");
        JAPANESE.put("matcha_kanten", "抹茶寒天");
        JAPANESE.put("yuba_ankake", "湯葉あんかけ");
    }

    @Test
    void w020ItemsHaveTheAgreedJapaneseNamesAndEnglishKeys() throws IOException {
        Path lang = commonRoot().resolve("src/main/resources/assets/" + MODID + "/lang");
        JsonObject en = parse(lang.resolve("en_us.json"));
        JsonObject ja = parse(lang.resolve("ja_jp.json"));
        for (Map.Entry<String, String> entry : JAPANESE.entrySet()) {
            String key = "item." + MODID + "." + entry.getKey();
            assertTrue(en.has(key) && !en.get(key).getAsString().isBlank(),
                    () -> "missing en_us name for " + key);
            assertEquals(entry.getValue(), ja.get(key).getAsString(), "ja_jp name for " + key);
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
            for (String prefix : new String[] { "", "common" }) {
                Path base = dir.resolve(prefix);
                if (Files.isRegularFile(base.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found");
    }
}
