package com.kuronami.ricetomeetyou.world;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

/**
 * BlockState の Properties 値が文字列になっていることを検証する。
 * 真偽値や数値を書くと Codec が既定値へ黙ってフォールバックするため、worldgen 全体の再発をここで防ぐ。
 */
class WorldgenPropertiesTest {

    @Test
    void blockStatePropertiesInWorldgenAreAlwaysStrings() throws IOException {
        Path worldgen = resourcesRoot().resolve("data/rice_to_meet_you/worldgen");
        List<String> problems = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(worldgen)) {
            List<Path> files = walk.filter(p -> p.toString().endsWith(".json")).sorted().toList();
            assertTrue(files.size() > 0, "expected worldgen json files");
            for (Path file : files) {
                JsonElement root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
                inspect(worldgen.relativize(file).toString(), root, problems);
            }
        }
        assertTrue(problems.isEmpty(), () -> "Non-string BlockState Properties in worldgen: " + problems);
    }

    @Test
    void wildCropsUseRandomPatchAndNoLeavesHeightmap() throws IOException {
        Path worldgen = resourcesRoot().resolve("data/rice_to_meet_you/worldgen");
        Path configuredDir = worldgen.resolve("configured_feature");
        Path placedDir = worldgen.resolve("placed_feature");
        List<String> problems = new ArrayList<>();
        try (Stream<Path> walk = Files.list(placedDir)) {
            List<Path> wildPlaced = walk.filter(p -> p.getFileName().toString().startsWith("wild_")
                    && p.toString().endsWith(".json")).sorted().toList();
            assertTrue(wildPlaced.size() == 14, "expected 14 wild crop placed features, got " + wildPlaced.size());
            for (Path pf : wildPlaced) {
                String name = pf.getFileName().toString();
                JsonObject placed = JsonParser.parseString(Files.readString(pf, StandardCharsets.UTF_8)).getAsJsonObject();
                boolean hasNoLeaves = false;
                for (JsonElement step : placed.getAsJsonArray("placement")) {
                    JsonObject obj = step.getAsJsonObject();
                    if ("minecraft:heightmap".equals(obj.get("type").getAsString())
                            && "MOTION_BLOCKING_NO_LEAVES".equals(obj.get("heightmap").getAsString())) {
                        hasNoLeaves = true;
                    }
                }
                if (!hasNoLeaves) {
                    problems.add("placed_feature/" + name + " missing MOTION_BLOCKING_NO_LEAVES heightmap");
                }
                Path cf = configuredDir.resolve(name);
                JsonObject configured = JsonParser.parseString(Files.readString(cf, StandardCharsets.UTF_8)).getAsJsonObject();
                if (!"minecraft:random_patch".equals(configured.get("type").getAsString())) {
                    problems.add("configured_feature/" + name + " must be minecraft:random_patch");
                }
            }
        }
        assertTrue(problems.isEmpty(), () -> "Wild crop worldgen issues: " + problems);
    }

    private static void inspect(String path, JsonElement element, List<String> problems) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                inspect(path, child, problems);
            }
            return;
        }
        if (!element.isJsonObject()) {
            return;
        }
        JsonObject obj = element.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
            if ("Properties".equals(entry.getKey()) && entry.getValue().isJsonObject()) {
                for (Map.Entry<String, JsonElement> prop : entry.getValue().getAsJsonObject().entrySet()) {
                    JsonElement val = prop.getValue();
                    if (!val.isJsonPrimitive() || !val.getAsJsonPrimitive().isString()) {
                        problems.add(path + ": Properties." + prop.getKey() + "=" + val);
                    }
                }
            } else {
                inspect(path, entry.getValue(), problems);
            }
        }
    }

    private static Path resourcesRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path base = dir.resolve(prefix).resolve("src/main/resources");
                if (Files.isDirectory(base.resolve("data/rice_to_meet_you/worldgen"))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("resources root not found from " + Paths.get("").toAbsolutePath());
    }
}
