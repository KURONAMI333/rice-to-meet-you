package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/**
 * 器に置いた料理（{@code DishItem}）には、器の上で描くモデル
 * （{@code models/placed/<id>.json} か {@code models/placed/whole/<id>.json}）が要る。
 * 無いと置いた料理が通常のアイテム描画に戻ってしまう。
 */
class PlacedDishModelCoverageTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Pattern DISH_ITEM = Pattern.compile(
            "ITEMS\\.register\\(\"([a-z0-9_]+)\",\\s*\\(\\)\\s*->\\s*new\\s+DishItem");

    @Test
    void everyDishItemHasAPlacedOrWholeModel() throws IOException {
        Path root = commonRoot();
        String source = Files.readString(
                root.resolve("src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"),
                StandardCharsets.UTF_8);
        List<String> ids = new ArrayList<>();
        Matcher matcher = DISH_ITEM.matcher(source);
        while (matcher.find()) {
            ids.add(matcher.group(1));
        }
        assertTrue(!ids.isEmpty(), "no DishItem registrations found in ModItems.java");

        Path placed = root.resolve("src/main/resources/assets/" + MODID + "/models/placed");
        List<String> missing = new ArrayList<>();
        for (String id : ids) {
            if (!Files.isRegularFile(placed.resolve(id + ".json"))
                    && !Files.isRegularFile(placed.resolve("whole/" + id + ".json"))) {
                missing.add(id);
            }
        }
        assertTrue(missing.isEmpty(),
                () -> "DishItem without models/placed/<id>.json or models/placed/whole/<id>.json: " + missing);
    }

    private static Path commonRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path basePath = dir.resolve(prefix);
                if (Files.isRegularFile(basePath.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))
                        && Files.isDirectory(basePath.resolve("src/main/resources/assets/" + MODID))) {
                    return basePath;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }
}
