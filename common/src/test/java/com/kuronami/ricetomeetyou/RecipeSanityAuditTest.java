package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * 全データパックのレシピとアイテムタグを展開し、
 * (1) 出力アイテムが入力または展開済み入力タグに含まれる自己消費レシピが 0 件であること、
 * (2) 同一器具・同一液体/水量・同一入力集合で別出力になる衝突レシピが 0 件であること、
 * を 4 MC 版すべてで永続検証する。
 */
class RecipeSanityAuditTest {

    private static final String MODID = "rice_to_meet_you";

    @Test
    void noRecipeConsumesItsOwnOutput() throws IOException {
        Path dataRoot = commonRoot().resolve("src/main/resources/data");
        Map<String, Set<String>> tags = loadExpandedItemTags(dataRoot);
        List<String> failures = new ArrayList<>();

        for (Path file : listRecipeFiles(dataRoot)) {
            JsonObject obj = parse(file);
            Set<String> outputs = extractOutputItems(obj);
            if (outputs.isEmpty()) {
                continue;
            }
            List<Set<String>> inputSlots = extractInputSlots(obj, tags);
            for (int i = 0; i < inputSlots.size(); i++) {
                Set<String> expanded = inputSlots.get(i);
                for (String out : outputs) {
                    if (expanded.contains(out)) {
                        failures.add(rel(dataRoot, file) + " outputs " + out
                                + " which is also matched by input slot #" + i);
                    }
                }
            }
        }
        assertTrue(failures.isEmpty(),
                () -> "Self-consuming recipes detected (" + failures.size() + "):\n" + String.join("\n", failures));
    }

    @Test
    void noDeviceOrMachineRecipesCollideWithDifferentOutputs() throws IOException {
        Path dataRoot = commonRoot().resolve("src/main/resources/data");
        Map<String, Set<String>> tags = loadExpandedItemTags(dataRoot);
        Map<String, List<RecipeSig>> byContext = new LinkedHashMap<>();

        for (Path file : listRecipeFiles(dataRoot)) {
            JsonObject obj = parse(file);
            String type = stringField(obj, "type");
            if (type.isEmpty()
                    || type.equals("minecraft:crafting_shaped")
                    || type.equals("minecraft:crafting_shapeless")
                    || type.equals("rice_to_meet_you:dyed_wool_furniture")) {
                continue;
            }
            Set<String> outputs = extractOutputItems(obj);
            if (outputs.isEmpty()) {
                continue;
            }
            List<Set<String>> slots = extractInputSlots(obj, tags);
            if (slots.isEmpty()) {
                continue;
            }
            String fluid = extractFluidKey(obj);
            int water = obj.has("water") && obj.get("water").isJsonPrimitive() ? obj.get("water").getAsInt() : 0;
            String heat = stringField(obj, "heat_requirement");
            String tool = stringField(obj, "tool");
            int strokes = obj.has("strokes") && obj.get("strokes").isJsonPrimitive() ? obj.get("strokes").getAsInt() : 0;
            int matCount = obj.has("material_count") && obj.get("material_count").isJsonPrimitive()
                    ? obj.get("material_count").getAsInt() : 1;
            String ctx = type + "|fluid=" + fluid + "|water=" + water + "|heat=" + heat
                    + "|tool=" + tool + "|strokes=" + strokes + "|count=" + matCount;
            String relPath = rel(dataRoot, file);
            byContext.computeIfAbsent(ctx, k -> new ArrayList<>())
                    .add(new RecipeSig(relPath, outputs, slots));
        }

        List<String> collisions = new ArrayList<>();
        for (Map.Entry<String, List<RecipeSig>> entry : byContext.entrySet()) {
            List<RecipeSig> list = entry.getValue();
            for (int i = 0; i < list.size(); i++) {
                for (int j = i + 1; j < list.size(); j++) {
                    RecipeSig a = list.get(i);
                    RecipeSig b = list.get(j);
                    if (a.outputs().equals(b.outputs())) {
                        continue;
                    }
                    if (slotsCanMatchSameInputs(a.slots(), b.slots())) {
                        collisions.add("[" + entry.getKey() + "] " + a.path() + " (" + a.outputs() + ") <-> "
                                + b.path() + " (" + b.outputs() + ")");
                    }
                }
            }
        }
        assertTrue(collisions.isEmpty(),
                () -> "Colliding recipes detected (" + collisions.size() + "):\n" + String.join("\n", collisions));
    }

    private record RecipeSig(String path, Set<String> outputs, List<Set<String>> slots) {
    }

    /** 順不同の入力スロット群どうしが、同一のアイテム列で同時に成立し得るか（二部マッチング）を厳密判定する。 */
    private static boolean slotsCanMatchSameInputs(List<Set<String>> a, List<Set<String>> b) {
        if (a.size() != b.size()) {
            return false;
        }
        int n = a.size();
        boolean[][] adj = new boolean[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                adj[i][j] = setsOverlap(a.get(i), b.get(j));
            }
        }
        int[] matchB = new int[n];
        for (int j = 0; j < n; j++) {
            matchB[j] = -1;
        }
        for (int i = 0; i < n; i++) {
            boolean[] visited = new boolean[n];
            if (!augment(i, adj, matchB, visited)) {
                return false;
            }
        }
        return true;
    }

    private static boolean augment(int u, boolean[][] adj, int[] matchB, boolean[] visited) {
        for (int v = 0; v < adj.length; v++) {
            if (!adj[u][v] || visited[v]) {
                continue;
            }
            visited[v] = true;
            if (matchB[v] < 0 || augment(matchB[v], adj, matchB, visited)) {
                matchB[v] = u;
                return true;
            }
        }
        return false;
    }

    private static boolean setsOverlap(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return false;
        }
        for (String item : a) {
            if (b.contains(item)) {
                return true;
            }
        }
        return false;
    }

    private static String extractFluidKey(JsonObject obj) {
        if (obj.has("fluid") && obj.get("fluid").isJsonPrimitive()) {
            return obj.get("fluid").getAsString();
        }
        List<String> fluids = new ArrayList<>();
        if (obj.has("ingredients") && obj.get("ingredients").isJsonArray()) {
            for (JsonElement el : obj.getAsJsonArray("ingredients")) {
                if (!el.isJsonObject()) {
                    continue;
                }
                JsonObject ing = el.getAsJsonObject();
                if (ing.has("type") && "fluid_stack".equals(stringField(ing, "type"))) {
                    String f = stringField(ing, "fluid");
                    int amt = ing.has("amount") ? ing.get("amount").getAsInt() : 0;
                    fluids.add(f + ":" + amt);
                } else if (ing.has("fluidTag")) {
                    int amt = ing.has("amount") ? ing.get("amount").getAsInt() : 0;
                    fluids.add("#" + stringField(ing, "fluidTag") + ":" + amt);
                }
            }
        }
        Collections.sort(fluids);
        return String.join(",", fluids);
    }

    private static Set<String> extractOutputItems(JsonObject obj) {
        Set<String> out = new LinkedHashSet<>();
        if (obj.has("result")) {
            JsonElement res = obj.get("result");
            if (res.isJsonPrimitive()) {
                out.add(res.getAsString());
            } else if (res.isJsonObject()) {
                JsonObject ro = res.getAsJsonObject();
                String id = firstNonEmpty(stringField(ro, "id"), stringField(ro, "item"));
                if (!id.isEmpty()) {
                    out.add(id);
                }
            }
        }
        if (obj.has("results") && obj.get("results").isJsonArray()) {
            for (JsonElement el : obj.getAsJsonArray("results")) {
                if (el.isJsonObject()) {
                    JsonObject ro = el.getAsJsonObject();
                    String id = firstNonEmpty(stringField(ro, "id"), stringField(ro, "item"));
                    if (!id.isEmpty()) {
                        out.add(id);
                    }
                }
            }
        }
        return out;
    }

    private static List<Set<String>> extractInputSlots(JsonObject obj, Map<String, Set<String>> tags) {
        List<Set<String>> slots = new ArrayList<>();
        if (obj.has("ingredients") && obj.get("ingredients").isJsonArray()) {
            for (JsonElement el : obj.getAsJsonArray("ingredients")) {
                Set<String> set = expandIngredient(el, tags);
                if (!set.isEmpty()) {
                    slots.add(set);
                }
            }
        }
        if (obj.has("ingredient")) {
            Set<String> set = expandIngredient(obj.get("ingredient"), tags);
            if (!set.isEmpty()) {
                slots.add(set);
            }
        }
        if (obj.has("input")) {
            Set<String> set = expandIngredient(obj.get("input"), tags);
            if (!set.isEmpty()) {
                slots.add(set);
            }
        }
        if (obj.has("second")) {
            Set<String> set = expandIngredient(obj.get("second"), tags);
            if (!set.isEmpty()) {
                slots.add(set);
            }
        }
        if (obj.has("key") && obj.get("key").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : obj.getAsJsonObject("key").entrySet()) {
                Set<String> set = expandIngredient(e.getValue(), tags);
                if (!set.isEmpty()) {
                    slots.add(set);
                }
            }
        }
        return slots;
    }

    private static Set<String> expandIngredient(JsonElement el, Map<String, Set<String>> tags) {
        Set<String> out = new LinkedHashSet<>();
        if (el == null || el.isJsonNull()) {
            return out;
        }
        if (el.isJsonArray()) {
            for (JsonElement child : el.getAsJsonArray()) {
                out.addAll(expandIngredient(child, tags));
            }
            return out;
        }
        if (el.isJsonObject()) {
            JsonObject obj = el.getAsJsonObject();
            if ("fluid_stack".equals(stringField(obj, "type")) || obj.has("fluidTag")) {
                return out;
            }
            String item = stringField(obj, "item");
            if (!item.isEmpty()) {
                out.add(item);
            }
            String tag = stringField(obj, "tag");
            if (!tag.isEmpty()) {
                Set<String> members = tags.get(tag);
                if (members != null && !members.isEmpty()) {
                    out.addAll(members);
                } else {
                    out.add("#" + tag);
                }
            }
        }
        return out;
    }

    private static Map<String, Set<String>> loadExpandedItemTags(Path dataRoot) throws IOException {
        Map<String, List<String>> raw = new HashMap<>();
        try (Stream<Path> namespaces = Files.list(dataRoot)) {
            for (Path nsDir : namespaces.toList()) {
                if (!Files.isDirectory(nsDir)) {
                    continue;
                }
                String ns = nsDir.getFileName().toString();
                for (String sub : List.of("tags/item", "tags/items")) {
                    Path tagRoot = nsDir.resolve(sub);
                    if (!Files.isDirectory(tagRoot)) {
                        continue;
                    }
                    try (Stream<Path> walk = Files.walk(tagRoot)) {
                        for (Path file : walk.filter(p -> p.toString().endsWith(".json")).toList()) {
                            String rel = tagRoot.relativize(file).toString().replace('\\', '/');
                            String tagId = ns + ":" + rel.substring(0, rel.length() - 5);
                            JsonObject obj = parse(file);
                            JsonArray values = obj.getAsJsonArray("values");
                            if (values == null) {
                                continue;
                            }
                            List<String> entries = raw.computeIfAbsent(tagId, k -> new ArrayList<>());
                            for (JsonElement val : values) {
                                if (val.isJsonPrimitive()) {
                                    entries.add(val.getAsString());
                                } else if (val.isJsonObject()) {
                                    String id = stringField(val.getAsJsonObject(), "id");
                                    if (!id.isEmpty()) {
                                        entries.add(id);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Map<String, Set<String>> expanded = new HashMap<>();
        for (String tagId : raw.keySet()) {
            expanded.put(tagId, resolveTag(tagId, raw, new HashSet<>()));
        }
        return expanded;
    }

    private static Set<String> resolveTag(String tagId, Map<String, List<String>> raw, Set<String> visiting) {
        if (!visiting.add(tagId)) {
            return Set.of();
        }
        Set<String> out = new LinkedHashSet<>();
        List<String> entries = raw.get(tagId);
        if (entries != null) {
            for (String entry : entries) {
                if (entry.startsWith("#")) {
                    String ref = entry.substring(1);
                    if (raw.containsKey(ref)) {
                        out.addAll(resolveTag(ref, raw, visiting));
                    } else {
                        out.add(entry);
                    }
                } else {
                    out.add(entry);
                }
            }
        }
        visiting.remove(tagId);
        return out;
    }

    private static List<Path> listRecipeFiles(Path dataRoot) throws IOException {
        List<Path> files = new ArrayList<>();
        try (Stream<Path> namespaces = Files.list(dataRoot)) {
            for (Path nsDir : namespaces.toList()) {
                if (!Files.isDirectory(nsDir)) {
                    continue;
                }
                for (String sub : List.of("recipe", "recipes")) {
                    Path recipeRoot = nsDir.resolve(sub);
                    if (!Files.isDirectory(recipeRoot)) {
                        continue;
                    }
                    try (Stream<Path> walk = Files.walk(recipeRoot)) {
                        walk.filter(p -> p.toString().endsWith(".json")).sorted().forEach(files::add);
                    }
                }
            }
        }
        return files;
    }

    private static JsonObject parse(Path path) throws IOException {
        try (java.io.Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static String stringField(JsonObject obj, String key) {
        return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsString() : "";
    }

    private static String firstNonEmpty(String a, String b) {
        return !a.isEmpty() ? a : b;
    }

    private static String rel(Path root, Path path) {
        return root.relativize(path).toString().replace('\\', '/');
    }

    private static Path commonRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path base = dir.resolve(prefix);
                if (Files.isRegularFile(base.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))
                        && Files.isDirectory(base.resolve("src/main/resources/data/" + MODID + "/recipe"))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }
}
