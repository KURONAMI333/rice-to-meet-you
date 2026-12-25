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

class P4eLangTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Map<String, String> JAPANESE = new LinkedHashMap<>();

    static {
        JAPANESE.put("tunamayo_onigiri", "ツナマヨおにぎり");
        JAPANESE.put("mentaiko_onigiri", "明太子おにぎり");
        JAPANESE.put("kombu_onigiri", "昆布おにぎり");
        JAPANESE.put("okaka_onigiri", "おかかおにぎり");
        JAPANESE.put("beef_shigureni", "牛しぐれ煮");
        JAPANESE.put("shigure_onigiri", "牛しぐれ煮おにぎり");
        JAPANESE.put("yaki_onigiri", "焼きおにぎり");
        JAPANESE.put("futomaki_base_1", "玉子焼きをのせた巻きの台");
        JAPANESE.put("futomaki_base_2", "エビ天をのせた巻きの台");
        JAPANESE.put("futomaki_base_3", "うなぎをのせた巻きの台");
        JAPANESE.put("futomaki", "太巻き");
        JAPANESE.put("hiyayakko", "冷奴");
        JAPANESE.put("gyudon", "牛丼");
        JAPANESE.put("chicken_and_onion", "鶏肉と玉ねぎ");
        JAPANESE.put("oyako_toji", "親子丼の具");
        JAPANESE.put("oyakodon", "親子丼");
        JAPANESE.put("katsu_toji", "カツ丼の具");
        JAPANESE.put("katsudon", "カツ丼");
        JAPANESE.put("miso_soup", "味噌汁");
        JAPANESE.put("tonjiru_vegetables", "豚汁の具");
        JAPANESE.put("tonjiru", "豚汁");
        JAPANESE.put("salmon_chazuke", "鮭茶漬け");
        JAPANESE.put("mentaiko_chazuke", "明太子茶漬け");
    }

    @Test
    void p4eItemsHaveTheAgreedJapaneseNamesAndEnglishKeys() throws IOException {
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
