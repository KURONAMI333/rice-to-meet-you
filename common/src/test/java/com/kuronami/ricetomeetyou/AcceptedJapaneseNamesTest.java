package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * 受入済みの和名が変わっていないことを見る。一覧は src/test/resources/accepted_ja_names.json。
 * 名前を意図して変える時は、ja_jp.json と一緒にその一覧も直す。
 */
class AcceptedJapaneseNamesTest {

    private static final String MODID = "rice_to_meet_you";

    @Test
    void acceptedJapaneseNamesAreUnchanged() throws IOException {
        Path root = commonRoot();
        JsonObject accepted = parse(root.resolve("src/test/resources/accepted_ja_names.json"))
                .getAsJsonObject("names");
        JsonObject ja = parse(root.resolve("src/main/resources/assets/" + MODID + "/lang/ja_jp.json"));
        List<String> changed = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : accepted.entrySet()) {
            String key = entry.getKey();
            String want = entry.getValue().getAsString();
            String now = ja.has(key) ? ja.get(key).getAsString() : null;
            if (!want.equals(now)) {
                changed.add(key + ": 受入済み「" + want + "」→ 今「" + now + "」");
            }
        }
        assertTrue(accepted.size() > 300, "accepted name list is unexpectedly small");
        assertTrue(changed.isEmpty(), () -> "受入済みの和名が変わった（意図した変更なら accepted_ja_names.json も直す）:\n"
                + String.join("\n", changed));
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
