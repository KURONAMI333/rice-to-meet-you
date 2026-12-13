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

class P4cLangTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Map<String, String> JAPANESE = new LinkedHashMap<>();

    static {
        JAPANESE.put("negima_skewer_raw", "生のねぎま串");
        JAPANESE.put("tsukune_mix", "つくねのたね");
        JAPANESE.put("tsukune_skewer_raw", "生のつくね串");
        JAPANESE.put("kawa_skewer_raw", "生の皮串");
        JAPANESE.put("reba_skewer_raw", "生のレバー串");
        JAPANESE.put("bonjiri_skewer_raw", "生のぼんじり串");
        JAPANESE.put("sunagimo_skewer_raw", "生の砂肝串");
        JAPANESE.put("hatsu_skewer_raw", "生のハツ串");
        JAPANESE.put("yakitori_negima", "ねぎま塩");
        JAPANESE.put("yakitori_negima_tare", "ねぎまタレ");
        JAPANESE.put("yakitori_tsukune", "つくね塩");
        JAPANESE.put("yakitori_tsukune_tare", "つくねタレ");
        JAPANESE.put("yakitori_kawa", "皮塩");
        JAPANESE.put("yakitori_kawa_tare", "皮タレ");
        JAPANESE.put("yakitori_reba", "レバー塩");
        JAPANESE.put("yakitori_reba_tare", "レバータレ");
        JAPANESE.put("yakitori_bonjiri", "ぼんじり塩");
        JAPANESE.put("yakitori_bonjiri_tare", "ぼんじりタレ");
        JAPANESE.put("yakitori_sunagimo", "砂肝塩");
        JAPANESE.put("yakitori_sunagimo_tare", "砂肝タレ");
        JAPANESE.put("yakitori_hatsu", "ハツ塩");
        JAPANESE.put("yakitori_hatsu_tare", "ハツタレ");
        JAPANESE.put("salt_grilled_mackerel", "サバの塩焼き");
        JAPANESE.put("grilled_mackerel", "焼いたサバ");
        JAPANESE.put("saikyo_salmon", "鮭の味噌漬け");
        JAPANESE.put("saikyo_grilled_salmon", "鮭の西京焼き");
        JAPANESE.put("grilled_saikyo_salmon", "焼いた鮭の味噌漬け");
        JAPANESE.put("dashimaki_tamago", "だし巻き卵");
        JAPANESE.put("tamagoyaki", "玉子焼き");
        JAPANESE.put("grilled_beef_tongue", "牛タン焼き");
        JAPANESE.put("okonomiyaki_batter", "お好み焼きの生地");
        JAPANESE.put("grilled_okonomiyaki", "焼いたお好み焼き");
        JAPANESE.put("okonomiyaki", "お好み焼き");
    }

    @Test
    void p4cItemsHaveTheAgreedJapaneseNamesAndEnglishKeys() throws IOException {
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
