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

class P4dLangTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Map<String, String> JAPANESE = new LinkedHashMap<>();

    static {
        JAPANESE.put("squid_tempura", "イカの天ぷら");
        JAPANESE.put("pumpkin_tempura", "カボチャの天ぷら");
        JAPANESE.put("kakiage_vegetables", "かき揚げの具");
        JAPANESE.put("battered_kakiage", "衣をつけたかき揚げ");
        JAPANESE.put("kakiage", "かき揚げ");
        JAPANESE.put("shredded_cabbage", "千切りキャベツ");
        JAPANESE.put("breaded_pork", "パン粉をつけた豚肉");
        JAPANESE.put("tonkatsu", "とんかつ");
        JAPANESE.put("fried_tonkatsu", "揚げたとんかつ");
        JAPANESE.put("breaded_beef", "パン粉をつけた牛肉");
        JAPANESE.put("gyukatsu", "牛カツ");
        JAPANESE.put("fried_gyukatsu", "揚げた牛カツ");
        JAPANESE.put("dusted_tofu", "粉をまぶした豆腐");
        JAPANESE.put("agedashi_tofu", "揚げ出し豆腐");
        JAPANESE.put("fried_agedashi_tofu", "揚げた豆腐");
        JAPANESE.put("yuba_sashi", "湯葉刺し");
    }

    @Test
    void p4dItemsHaveTheAgreedJapaneseNamesAndEnglishKeys() throws IOException {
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
