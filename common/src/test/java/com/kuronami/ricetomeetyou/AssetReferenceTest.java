package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class AssetReferenceTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Pattern REGISTER = Pattern.compile("ITEMS\\.register\\(\"([a-z0-9_]+)\"");
    private static final Pattern BLOCK_ITEM = Pattern.compile(
            "ITEMS\\.register\\(\"([a-z0-9_]+)\",\\s*\\(\\)\\s*->\\s*new\\s+(?:BlockItem|ItemNameBlockItem)");
    private static final Pattern CROP_DATA = Pattern.compile(
            "new CropData\\(\"([a-z0-9_]+)\",\\s*\"([a-z0-9_]+)\",\\s*\"([a-z0-9_]+)\"");

    @Test
    void everyRegisteredItemHasAnItemModelAndBlockItemsReachAModel() throws IOException {
        Path root = commonRoot();
        Path assets = root.resolve("src/main/resources/assets/" + MODID);
        Set<String> ids = registeredItemIds(root);

        List<String> missingItemModels = new ArrayList<>();
        List<String> brokenBlockStates = new ArrayList<>();
        for (String id : ids) {
            if (!Files.isRegularFile(assets.resolve("models/item/" + id + ".json"))) {
                missingItemModels.add(id);
            }
            Path blockState = assets.resolve("blockstates/" + id + ".json");
            if (Files.isRegularFile(blockState)) {
                List<String> refs = new ArrayList<>();
                collectModelRefs(parse(blockState), refs);
                for (String ref : refs) {
                    String path = ref.startsWith(MODID + ":") ? ref.substring(MODID.length() + 1)
                            : ref.startsWith("minecraft:") ? null : ref;
                    if (path == null) {
                        continue;
                    }
                    if (!Files.isRegularFile(assets.resolve("models/" + path + ".json"))) {
                        brokenBlockStates.add(id + " -> " + ref);
                    }
                }
            }
        }

        assertTrue(missingItemModels.isEmpty(),
                () -> "registered items without models/item/<id>.json: " + missingItemModels);
        assertTrue(brokenBlockStates.isEmpty(),
                () -> "block states pointing to missing models: " + brokenBlockStates);
    }

    @Test
    void everyModTextureAndParentReferenceResolves() throws IOException {
        Path root = commonRoot();
        Path assets = root.resolve("src/main/resources/assets/" + MODID);
        Path models = assets.resolve("models");
        List<String> missing = new ArrayList<>();

        try (Stream<Path> files = Files.walk(models)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".json")).toList()) {
                JsonObject model = parse(file).getAsJsonObject();
                JsonElement textures = model.get("textures");
                if (textures != null && textures.isJsonObject()) {
                    for (Map.Entry<String, JsonElement> entry : textures.getAsJsonObject().entrySet()) {
                        for (String ref : stringValues(entry.getValue())) {
                            if (!ref.startsWith(MODID + ":")) {
                                continue;
                            }
                            String path = ref.substring(MODID.length() + 1);
                            if (!Files.isRegularFile(assets.resolve("textures/" + path + ".png"))) {
                                missing.add(rel(root, file) + " texture " + ref);
                            }
                        }
                    }
                }
                JsonElement parent = model.get("parent");
                if (parent != null && parent.isJsonPrimitive() && parent.getAsJsonPrimitive().isString()) {
                    String ref = parent.getAsString();
                    if (ref.startsWith(MODID + ":")) {
                        String path = ref.substring(MODID.length() + 1);
                        if (!Files.isRegularFile(assets.resolve("models/" + path + ".json"))) {
                            missing.add(rel(root, file) + " parent " + ref);
                        }
                    }
                }
            }
        }

        assertTrue(missing.isEmpty(), () -> "unresolved mod asset references: " + missing);
    }

    @Test
    void vanillaSoundFilesReferencedBySoundsJsonExistInTheAssetsIndex() throws IOException {
        Path root = commonRoot();
        Path assets = root.resolve("src/main/resources/assets/" + MODID);
        Path index = vanillaAssetsIndex();
        if (index == null) {
            System.out.println("SKIP vanilla sound file check: no 1.21.1 assets index found under "
                    + Paths.get(System.getProperty("user.home")).resolve(".gradle/caches"));
            return;
        }

        Set<String> objects = parse(index).getAsJsonObject("objects").keySet();
        JsonObject sounds = parse(assets.resolve("sounds.json")).getAsJsonObject();
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, JsonElement> event : sounds.entrySet()) {
            JsonElement value = event.getValue();
            if (!value.isJsonObject()) {
                continue;
            }
            JsonElement entries = value.getAsJsonObject().get("sounds");
            if (entries == null || !entries.isJsonArray()) {
                continue;
            }
            for (JsonElement entry : entries.getAsJsonArray()) {
                if (!entry.isJsonObject()) {
                    continue;
                }
                JsonObject sound = entry.getAsJsonObject();
                JsonElement type = sound.get("type");
                JsonElement name = sound.get("name");
                if (type == null || !type.isJsonPrimitive() || !"file".equals(type.getAsString())) {
                    continue;
                }
                if (name == null || !name.isJsonPrimitive()) {
                    continue;
                }
                String ref = name.getAsString();
                if (!ref.startsWith("minecraft:")) {
                    continue;
                }
                String key = "minecraft/sounds/" + ref.substring("minecraft:".length()) + ".ogg";
                if (!objects.contains(key)) {
                    missing.add(event.getKey() + " -> " + ref + " (" + key + ")");
                }
            }
        }

        assertTrue(missing.isEmpty(), () -> "sounds.json references missing vanilla sound files: " + missing);
    }

    private static Set<String> registeredItemIds(Path root) throws IOException {
        Set<String> ids = new LinkedHashSet<>();
        String items = new String(Files.readAllBytes(
                root.resolve("src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java")),
                StandardCharsets.UTF_8);
        Matcher register = REGISTER.matcher(items);
        while (register.find()) {
            ids.add(register.group(1));
        }
        Matcher blockItem = BLOCK_ITEM.matcher(items);
        while (blockItem.find()) {
            ids.add(blockItem.group(1));
        }
        String crops = new String(Files.readAllBytes(
                root.resolve("src/main/java/com/kuronami/ricetomeetyou/world/ModCrops.java")),
                StandardCharsets.UTF_8);
        Matcher crop = CROP_DATA.matcher(crops);
        while (crop.find()) {
            ids.add(crop.group(2));
            ids.add(crop.group(3));
        }
        return ids;
    }

    private static Path vanillaAssetsIndex() {
        Path home = Paths.get(System.getProperty("user.home"));
        List<Path> candidates = List.of(
                home.resolve(".gradle/caches/neoformruntime/assets/indexes/17.json"),
                home.resolve(".gradle/caches/forge_gradle/assets/indexes/17.json"),
                home.resolve(".gradle/caches/fabric-loom/assets/indexes/1.21.1-17.json"));
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static void collectModelRefs(JsonElement element, List<String> out) {
        if (element.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                if ("model".equals(entry.getKey()) && entry.getValue().isJsonPrimitive()
                        && entry.getValue().getAsJsonPrimitive().isString()) {
                    out.add(entry.getValue().getAsString());
                } else {
                    collectModelRefs(entry.getValue(), out);
                }
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                collectModelRefs(child, out);
            }
        }
    }

    private static List<String> stringValues(JsonElement element) {
        List<String> out = new ArrayList<>();
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            out.add(element.getAsString());
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                out.addAll(stringValues(child));
            }
        }
        return out;
    }

    private static JsonObject parse(Path path) throws IOException {
        try (java.io.Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static String rel(Path root, Path path) {
        return root.relativize(path).toString();
    }

    private static Path commonRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path base = dir.resolve(prefix);
                if (Files.isRegularFile(base.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))
                        && Files.isDirectory(base.resolve("src/main/resources/assets/" + MODID))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }
}
