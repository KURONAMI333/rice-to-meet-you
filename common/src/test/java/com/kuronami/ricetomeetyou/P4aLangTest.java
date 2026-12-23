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

class P4aLangTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Map<String, String> JAPANESE = new LinkedHashMap<>();

    static {
        JAPANESE.put("sauce_base", "煮込んだ野菜と果物");
        JAPANESE.put("okonomi_sauce", "ソース");
        JAPANESE.put("mentaiko", "明太子");
        JAPANESE.put("cheese", "チーズ");
        JAPANESE.put("panko", "パン粉");
        JAPANESE.put("beef_tongue", "牛タン");
        JAPANESE.put("chicken_skin", "鶏皮");
        JAPANESE.put("chicken_liver", "鶏レバー");
        JAPANESE.put("chicken_bonjiri", "ぼんじり");
        JAPANESE.put("chicken_gizzard", "砂肝");
        JAPANESE.put("chicken_heart", "ハツ");
        JAPANESE.put("kombu_tsukudani", "昆布のつくだ煮");
        JAPANESE.put("soy_milk", "豆乳");
        JAPANESE.put("yuba", "湯葉");
    }

    @Test
    void p4aItemsHaveTheAgreedJapaneseNamesAndEnglishKeys() throws IOException {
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
