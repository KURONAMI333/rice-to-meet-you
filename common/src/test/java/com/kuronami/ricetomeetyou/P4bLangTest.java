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

class P4bLangTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Map<String, String> JAPANESE = new LinkedHashMap<>();

    static {
        JAPANESE.put("takoyaki_plate", "たこ焼き器");
        JAPANESE.put("takoyaki_batter", "たこ焼きの生地");
        JAPANESE.put("chopped_octopus", "刻んだタコ");
        JAPANESE.put("grilled_takoyaki", "焼いたたこ焼き");
        JAPANESE.put("takoyaki", "たこ焼き");
        JAPANESE.put("negitako", "ねぎだこ");
        JAPANESE.put("cheese_mentaiko_takoyaki", "明太チーズたこ焼き");
    }

    @Test
    void p4bNamesAreInBothLanguagesWithTheSameKeys() throws IOException {
        Path lang = commonRoot().resolve("src/main/resources/assets/" + MODID + "/lang");
        JsonObject en = parse(lang.resolve("en_us.json"));
        JsonObject ja = parse(lang.resolve("ja_jp.json"));
        for (Map.Entry<String, String> entry : JAPANESE.entrySet()) {
            String itemKey = "item." + MODID + "." + entry.getKey();
            assertTrue(hasText(en, itemKey) && hasText(ja, itemKey),
                    () -> "missing item name in both languages: " + itemKey);
            assertEquals(entry.getValue(), ja.get(itemKey).getAsString(), "ja_jp name for " + itemKey);
        }
        String blockKey = "block." + MODID + ".takoyaki_plate";
        assertTrue(hasText(en, blockKey) && hasText(ja, blockKey), "missing takoyaki plate block name");
        assertEquals("たこ焼き器", ja.get(blockKey).getAsString(), "ja_jp block name for the takoyaki plate");
    }

    private static boolean hasText(JsonObject lang, String key) {
        return lang.has(key) && lang.get(key).isJsonPrimitive() && !lang.get(key).getAsString().isBlank();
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
