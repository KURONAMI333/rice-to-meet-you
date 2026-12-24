package com.kuronami.ricetomeetyou.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class AdvancementCatalogTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Pattern REGISTER = Pattern.compile("ITEMS\\.register\\(\"([a-z0-9_]+)\"");
    private static final Pattern CROP_DATA = Pattern.compile(
            "new CropData\\(\"([a-z0-9_]+)\",\\s*\"([a-z0-9_]+)\",\\s*\"([a-z0-9_]+)\"");

    private static final List<String> LEGACY_REQUIRED_IDS = List.of(
            "root", "rice/kamado", "rice/cooked_rice", "rice/prep_table", "rice/knife",
            "rice/sushi_rice", "rice/nigiri", "rice/pot", "rice/flour", "rice/ramen",
            "rice/mortar", "rice/dango");

    @Test
    void treeHasAll38AdvancementsValidItemsParentsAndTranslations() throws IOException {
        Path root = commonRoot();
        Path advDir = root.resolve("src/main/resources/data/" + MODID + "/advancement");
        JsonObject ja = parse(root.resolve("src/main/resources/assets/" + MODID + "/lang/ja_jp.json")).getAsJsonObject();
        JsonObject en = parse(root.resolve("src/main/resources/assets/" + MODID + "/lang/en_us.json")).getAsJsonObject();
        Set<String> registered = registeredItemIds(root);
        Set<String> definedTags = definedItemTags(root);

        Map<String, JsonObject> catalog = new HashMap<>();
        Path rootFile = advDir.resolve("root.json");
        assertTrue(Files.isRegularFile(rootFile), "missing root.json");
        catalog.put("root", parse(rootFile).getAsJsonObject());

        try (Stream<Path> walk = Files.list(advDir.resolve("rice"))) {
            for (Path file : walk.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                String rel = advDir.relativize(file).toString().replace('\\', '/');
                String id = rel.substring(0, rel.length() - ".json".length());
                catalog.put(id, parse(file).getAsJsonObject());
            }
        }

        assertTrue(catalog.size() >= 38, "expected at least 38 advancements, found " + catalog.size());
        for (String legacy : LEGACY_REQUIRED_IDS) {
            assertTrue(catalog.containsKey(legacy), "missing legacy advancement: " + legacy);
        }

        // Root background must exist
        String bg = catalog.get("root").getAsJsonObject("display").get("background").getAsString();
        assertEquals(MODID + ":textures/block/prep_table_top.png", bg);
        assertTrue(Files.isRegularFile(root.resolve("src/main/resources/assets/" + MODID
                + "/textures/block/prep_table_top.png")), "root background texture missing");

        List<String> problems = new ArrayList<>();
        for (Map.Entry<String, JsonObject> entry : catalog.entrySet()) {
            String id = entry.getKey();
            JsonObject obj = entry.getValue();

            // Parent chain reaches root without cycle
            if (!id.equals("root")) {
                Set<String> seen = new HashSet<>();
                String cur = id;
                while (!cur.equals("root")) {
                    if (!seen.add(cur)) {
                        problems.add(id + ": parent cycle");
                        break;
                    }
                    JsonObject curObj = catalog.get(cur);
                    if (curObj == null || !curObj.has("parent")) {
                        problems.add(id + ": broken parent at " + cur);
                        break;
                    }
                    String parent = curObj.get("parent").getAsString();
                    if (!parent.startsWith(MODID + ":")) {
                        problems.add(id + ": non-mod parent " + parent);
                        break;
                    }
                    cur = parent.substring(MODID.length() + 1);
                }
            }

            JsonObject display = obj.getAsJsonObject("display");
            String iconId = display.getAsJsonObject("icon").get("id").getAsString();
            checkItemRef(id + " icon", iconId, registered, problems);

            String titleKey = display.getAsJsonObject("title").get("translate").getAsString();
            String descKey = display.getAsJsonObject("description").get("translate").getAsString();
            for (String key : List.of(titleKey, descKey)) {
                if (!ja.has(key) || ja.get(key).getAsString().isBlank()) {
                    problems.add(id + ": missing/blank ja_jp key " + key);
                }
                if (!en.has(key) || en.get(key).getAsString().isBlank()) {
                    problems.add(id + ": missing/blank en_us key " + key);
                }
            }

            JsonObject criteria = obj.getAsJsonObject("criteria");
            assertTrue(criteria.size() > 0, id + ": empty criteria");
            for (Map.Entry<String, JsonElement> c : criteria.entrySet()) {
                JsonObject cond = c.getValue().getAsJsonObject().getAsJsonObject("conditions");
                if (cond != null && cond.has("items")) {
                    for (JsonElement predEl : cond.getAsJsonArray("items")) {
                        JsonElement itemsField = predEl.getAsJsonObject().get("items");
                        if (itemsField.isJsonArray()) {
                            JsonArray arr = itemsField.getAsJsonArray();
                            assertFalse(arr.isEmpty(), id + ": empty items predicate");
                            for (JsonElement itemEl : arr) {
                                checkItemRef(id + " criteria", itemEl.getAsString(), registered, problems);
                            }
                        } else if (itemsField.isJsonPrimitive()) {
                            String tag = itemsField.getAsString();
                            if (!tag.startsWith("#" + MODID + ":") || !definedTags.contains(tag.substring(1))) {
                                problems.add(id + ": unknown tag " + tag);
                            }
                        }
                    }
                }
            }
        }
        assertTrue(problems.isEmpty(), () -> "advancement catalog problems:\n" + String.join("\n", problems));
    }

    @Test
    void fineAndSuperbIngredientLabelsStayConciseWithoutMechanicExplanations() throws IOException {
        Path root = commonRoot();
        JsonObject ja = parse(root.resolve("src/main/resources/assets/" + MODID + "/lang/ja_jp.json")).getAsJsonObject();
        JsonObject en = parse(root.resolve("src/main/resources/assets/" + MODID + "/lang/en_us.json")).getAsJsonObject();
        assertEquals("上物", ja.get("quality.rice_to_meet_you.fine_ingredient").getAsString());
        assertEquals("特上物", ja.get("quality.rice_to_meet_you.superb_ingredient").getAsString());
        assertEquals("Fine", en.get("quality.rice_to_meet_you.fine_ingredient").getAsString());
        assertEquals("Superb", en.get("quality.rice_to_meet_you.superb_ingredient").getAsString());
    }

    private static void checkItemRef(String where, String itemId, Set<String> registered, List<String> problems) {
        if (itemId.startsWith(MODID + ":")) {
            String path = itemId.substring(MODID.length() + 1);
            if (!registered.contains(path)) {
                problems.add(where + ": unregistered item " + itemId);
            }
        }
    }

    private static Set<String> registeredItemIds(Path root) throws IOException {
        Set<String> ids = new LinkedHashSet<>();
        String items = Files.readString(
                root.resolve("src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"),
                StandardCharsets.UTF_8);
        Matcher register = REGISTER.matcher(items);
        while (register.find()) {
            ids.add(register.group(1));
        }
        String crops = Files.readString(
                root.resolve("src/main/java/com/kuronami/ricetomeetyou/world/ModCrops.java"),
                StandardCharsets.UTF_8);
        Matcher crop = CROP_DATA.matcher(crops);
        while (crop.find()) {
            ids.add(crop.group(2));
            ids.add(crop.group(3));
        }
        return ids;
    }

    private static Set<String> definedItemTags(Path root) throws IOException {
        Path base = root.resolve("src/main/resources/data/" + MODID + "/tags/item");
        Set<String> tags = new HashSet<>();
        try (Stream<Path> walk = Files.walk(base)) {
            for (Path file : walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".json")).toList()) {
                String rel = base.relativize(file).toString().replace('\\', '/');
                tags.add(MODID + ":" + rel.substring(0, rel.length() - ".json".length()));
            }
        }
        return tags;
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
        throw new IOException("common project root not found");
    }

    private static JsonElement parse(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
    }
}
