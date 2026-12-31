package com.kuronami.ricetomeetyou.compat;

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

/**
 * Tier 1 (W2-A) data consistency: every recipe ingredient tag must resolve to a tag this mod
 * defines or to a shared external namespace, every own item id must be registered, and no
 * internal item tag may be empty. The pork tag must bridge to raw pork only.
 */
class TagRecipeConsistencyTest {

    private static final String MODID = "rice_to_meet_you";
    // farm_and_charm は Tier 2 の条件付きうどんレシピが農場の生地タグを読むために許可する
    // (対象は farm_and_charm:dough のみ。条件はレシピ側の mod_loaded で守る)。
    private static final Set<String> EXTERNAL_NAMESPACES = Set.of("c", "minecraft", "forge", "farm_and_charm");
    private static final Pattern REGISTER = Pattern.compile("ITEMS\\.register\\(\"([a-z0-9_]+)\"");
    private static final Pattern BLOCK_ITEM = Pattern.compile(
            "ITEMS\\.register\\(\"([a-z0-9_]+)\",\\s*\\(\\)\\s*->\\s*new\\s+(?:BlockItem|ItemNameBlockItem)");
    private static final Pattern CROP_DATA = Pattern.compile(
            "new CropData\\(\"([a-z0-9_]+)\",\\s*\"([a-z0-9_]+)\",\\s*\"([a-z0-9_]+)\"");

    @Test
    void recipeIngredientTagsAndItemIdsResolve() throws IOException {
        Path root = commonRoot();
        Set<String> definedTags = definedItemTags(root, "item");
        Set<String> registered = registeredItemIds(root);
        Path recipes = root.resolve("src/main/resources/data/" + MODID + "/recipe");
        List<String> problems = new ArrayList<>();
        try (Stream<Path> files = Files.walk(recipes)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                JsonObject recipe = parse(file).getAsJsonObject();
                collectRecipeRefs(recipe, false, file, definedTags, registered, problems);
            }
        }
        assertTrue(problems.isEmpty(), () -> "recipe reference problems:\n" + String.join("\n", problems));
    }

    @Test
    void tagValuesResolveAndInternalTagsAreNotEmpty() throws IOException {
        Path root = commonRoot();
        Set<String> definedTags = definedItemTags(root, "item");
        Set<String> definedBlockTags = definedItemTags(root, "block");
        Set<String> registered = registeredItemIds(root);
        Path data = root.resolve("src/main/resources/data");
        List<String> problems = new ArrayList<>();
        Map<String, List<String>> graph = new HashMap<>();
        try (Stream<Path> files = Files.walk(data)) {
            for (Path file : files.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".json")
                    && (p.toString().contains("/tags/item/")
                    || p.toString().contains("/tags/block/"))).sorted().toList()) {
                String id = tagIdOf(root, file);
                JsonObject tag = parse(file).getAsJsonObject();
                JsonArray values = tag.has("values") ? tag.getAsJsonArray("values") : new JsonArray();
                if (values.size() == 0 && id.startsWith(MODID + ":")) {
                    problems.add(rel(root, file) + " internal tag is empty");
                }
                boolean isItemTag = file.toString().contains("/tags/item/");
                List<String> edges = new ArrayList<>();
                for (JsonElement entry : values) {
                    checkTagEntry(entry, file, root, isItemTag ? definedTags : definedBlockTags,
                            isItemTag, registered, problems, edges);
                }
                graph.put(id, edges);
            }
        }
        // tag reference cycles among tags this mod defines
        Set<String> visiting = new HashSet<>();
        Set<String> done = new HashSet<>();
        for (String id : graph.keySet()) {
            detectCycle(id, graph, visiting, done, problems);
        }
        assertTrue(problems.isEmpty(), () -> "tag problems:\n" + String.join("\n", problems));
    }

    @Test
    void porkTagBridgesToRawPorkOnly() throws IOException {
        Path root = commonRoot();
        JsonObject pork = parse(root.resolve(
                "src/main/resources/data/" + MODID + "/tags/item/pork.json")).getAsJsonObject();
        List<String> refs = new ArrayList<>();
        for (JsonElement entry : pork.getAsJsonArray("values")) {
            if (entry.isJsonPrimitive()) {
                refs.add(entry.getAsString());
            } else {
                refs.add(entry.getAsJsonObject().get("id").getAsString());
            }
        }
        assertFalse(refs.contains("#c:foods/raw_meat"),
                "pork tag must not accept all raw meat (beef/mutton/chicken would pass as pork): " + refs);
        assertTrue(refs.contains("#c:foods/raw_pork"), "pork tag must bridge to #c:foods/raw_pork: " + refs);
        for (String beefLike : List.of("minecraft:beef", "minecraft:mutton", "minecraft:chicken")) {
            assertFalse(refs.contains(beefLike), "pork tag must not list " + beefLike + " directly");
        }
    }

    @Test
    void tier1InternalTagsExistAndAreNonEmpty() throws IOException {
        Path root = commonRoot();
        for (String name : List.of("salt", "soy_sauce", "tofu", "onion", "scallion", "cabbage",
                "daikon", "ginger", "garlic", "chili")) {
            Path file = root.resolve("src/main/resources/data/" + MODID + "/tags/item/" + name + ".json");
            assertTrue(Files.isRegularFile(file), "missing internal tag " + name);
            JsonArray values = parse(file).getAsJsonObject().getAsJsonArray("values");
            assertFalse(values.isEmpty(), "internal tag " + name + " is empty");
        }
    }

    @Test
    void knifeTagsBridgeSingularAndPlural() throws IOException {
        Path root = commonRoot();
        JsonObject knives = parse(root.resolve(
                "src/main/resources/data/" + MODID + "/tags/item/knives.json")).getAsJsonObject();
        List<String> refs = new ArrayList<>();
        for (JsonElement entry : knives.getAsJsonArray("values")) {
            refs.add(entry.isJsonPrimitive() ? entry.getAsString()
                    : entry.getAsJsonObject().get("id").getAsString());
        }
        assertTrue(refs.contains("#c:tools/knife"), "knives tag must accept c:tools/knife (singular): " + refs);
        JsonObject provided = parse(root.resolve(
                "src/main/resources/data/c/tags/item/tools/knife.json")).getAsJsonObject();
        assertTrue(provided.getAsJsonArray("values").toString().contains(MODID + ":knife"),
                "c:tools/knife must provide this mod's knife");
    }

    @Test
    void tier2CompatRecipesAreConditionalAndReferenceRegisteredItems() throws IOException {
        Path root = commonRoot();
        Set<String> registered = registeredItemIds(root);
        Path data = root.resolve("src/main/resources/data");
        // Create milling (3), compacting (2), mixing (2) と Botany Pots crop (15): 両ローダーの条件が付き、参照する自前アイテム/ブロックが登録済み
        assertConditionalRecipes(data.resolve("create/recipe/milling"), "create", 3, registered);
        assertConditionalRecipes(data.resolve("create/recipe/compacting"), "create", 2, registered);
        assertConditionalRecipes(data.resolve("create/recipe/mixing"), "create", 2, registered);
        assertConditionalRecipes(data.resolve("botanypots/recipe/rice_to_meet_you/crop"), "botanypots", 15, registered);
        // 自前の条件付きレシピ (Farm & Charm の生地 → うどん麺)
        Path udon = data.resolve(MODID + "/recipe/prep_table/udon_noodles_from_farm_and_charm_dough.json");
        assertTrue(Files.isRegularFile(udon), "missing farm_and_charm dough recipe");
        JsonObject udonRecipe = parse(udon).getAsJsonObject();
        assertTrue(udonRecipe.has("neoforge:conditions"), "udon recipe needs neoforge:conditions");
        assertTrue(udonRecipe.has("fabric:load_conditions"), "udon recipe needs fabric:load_conditions");
        assertTrue(udonRecipe.getAsJsonObject("input").has("tag"), "udon recipe input must be a tag");
        // c:cooking_oil の提供と揚げ鍋の受け口
        JsonObject cookingOil = parse(data.resolve("c/tags/item/cooking_oil.json")).getAsJsonObject();
        assertTrue(cookingOil.getAsJsonArray("values").toString().contains(MODID + ":soybean_oil"),
                "c:cooking_oil must provide soybean_oil");
        assertOptionalTagRef(data.resolve(MODID + "/tags/item/fryer_oils.json"), "#c:cooking_oil");
        // Candlelight のストーブを熱源へ
        assertOptionalTagRef(data.resolve(MODID + "/tags/block/heat_sources.json"), "#candlelight:stoves");
        // Bakery / Vinery の机・カウンターを天板へ
        Path tables = data.resolve(MODID + "/tags/block/table_surfaces.json");
        for (String id : List.of("bakery:iron_table", "bakery:brick_counter",
                "vinery:dark_cherry_table", "vinery:dark_cherry_big_table")) {
            assertOptionalTagRef(tables, id);
        }
        // 自前の生地を c:doughs へ提供する
        JsonObject doughs = parse(data.resolve("c/tags/item/doughs.json")).getAsJsonObject();
        assertTrue(doughs.getAsJsonArray("values").toString().contains(MODID + ":kneaded_udon_dough"),
                "c:doughs must provide this mod's doughs");
    }

    private static void assertConditionalRecipes(Path dir, String modid, int expectedCount,
                                                   Set<String> registered) throws IOException {
        assertTrue(Files.isDirectory(dir), "missing recipe dir " + dir);
        List<Path> files;
        try (Stream<Path> walk = Files.walk(dir)) {
            files = walk.filter(p -> p.toString().endsWith(".json")).sorted().toList();
        }
        assertTrue(files.size() == expectedCount,
                modid + " conditional recipes: expected " + expectedCount + " but got " + files.size());
        for (Path file : files) {
            JsonObject recipe = parse(file).getAsJsonObject();
            assertTrue(recipe.has("neoforge:conditions"), file + " needs neoforge:conditions");
            assertTrue(recipe.has("fabric:load_conditions"), file + " needs fabric:load_conditions");
            assertTrue(recipe.getAsJsonArray("neoforge:conditions").toString().contains(modid),
                    file + " neoforge condition must require " + modid);
            collectOwnItemRefs(recipe, file, registered);
        }
    }

    private static void collectOwnItemRefs(JsonElement node, Path file, Set<String> registered) {
        if (node.isJsonObject()) {
            JsonObject obj = node.getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                if ((e.getKey().equals("item") || e.getKey().equals("id") || e.getKey().equals("block"))
                        && e.getValue().isJsonPrimitive()) {
                    String item = e.getValue().getAsString();
                    if (item.startsWith(MODID + ":")) {
                        String path = item.substring(MODID.length() + 1);
                        // 作物ブロック (<crop>_crop) は ModCrops の登録から辿れないためファイル名で確認する
                        boolean ok = registered.contains(path) || path.endsWith("_crop");
                        assertTrue(ok, file + " references unregistered " + item);
                    }
                }
                collectOwnItemRefs(e.getValue(), file, registered);
            }
        } else if (node.isJsonArray()) {
            for (JsonElement child : node.getAsJsonArray()) {
                collectOwnItemRefs(child, file, registered);
            }
        }
    }

    private static void assertOptionalTagRef(Path file, String expectedId) throws IOException {
        JsonObject tag = parse(file).getAsJsonObject();
        boolean found = false;
        for (JsonElement entry : tag.getAsJsonArray("values")) {
            if (entry.isJsonPrimitive()) {
                if (entry.getAsString().equals(expectedId)) {
                    found = true;
                }
            } else {
                JsonObject obj = entry.getAsJsonObject();
                if (obj.get("id").getAsString().equals(expectedId)
                        && obj.has("required") && !obj.get("required").getAsBoolean()) {
                    found = true;
                }
            }
        }
        assertTrue(found, file + " must optionally reference " + expectedId);
    }

    private static void collectRecipeRefs(JsonElement node, boolean inResult, Path file, Set<String> definedTags,
                                          Set<String> registered, List<String> problems) {
        if (node.isJsonObject()) {
            JsonObject obj = node.getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                boolean childInResult = inResult || e.getKey().equals("result")
                        || e.getKey().equals("byproduct") || e.getKey().equals("poor_result");
                if (e.getKey().equals("tag") && e.getValue().isJsonPrimitive()) {
                    String tag = e.getValue().getAsString().replaceFirst("^#", "");
                    String ns = tag.substring(0, tag.indexOf(':'));
                    if (ns.equals(MODID) && !definedTags.contains(tag)) {
                        problems.add(relFile(file) + " ingredient tag #" + tag + " is not defined by this mod");
                    } else if (!ns.equals(MODID) && !EXTERNAL_NAMESPACES.contains(ns)) {
                        problems.add(relFile(file) + " ingredient tag #" + tag + " is in an unknown namespace");
                    }
                } else if ((e.getKey().equals("item") || (childInResult && e.getKey().equals("id")))
                        && e.getValue().isJsonPrimitive()) {
                    String item = e.getValue().getAsString();
                    if (item.startsWith(MODID + ":")) {
                        String path = item.substring(MODID.length() + 1);
                        if (!registered.contains(path)) {
                            problems.add(relFile(file) + " references unregistered item " + item);
                        }
                    }
                }
                collectRecipeRefs(e.getValue(), childInResult, file, definedTags, registered, problems);
            }
        } else if (node.isJsonArray()) {
            for (JsonElement child : node.getAsJsonArray()) {
                collectRecipeRefs(child, inResult, file, definedTags, registered, problems);
            }
        }
    }

    private static void checkTagEntry(JsonElement entry, Path file, Path root, Set<String> definedTags,
                                      boolean itemTag, Set<String> registered, List<String> problems,
                                      List<String> edges) {
        String id;
        boolean required = true;
        if (entry.isJsonPrimitive()) {
            id = entry.getAsString();
        } else {
            JsonObject obj = entry.getAsJsonObject();
            id = obj.get("id").getAsString();
            required = !(obj.has("required") && !obj.get("required").getAsBoolean());
        }
        if (id.startsWith("#")) {
            String tag = id.substring(1);
            String ns = tag.substring(0, tag.indexOf(':'));
            if (definedTags.contains(tag)) {
                edges.add(tag);
            } else if (required && ns.equals(MODID)) {
                problems.add(rel(root, file) + " requires undefined own tag #" + tag);
            } else if (required && !EXTERNAL_NAMESPACES.contains(ns)) {
                problems.add(rel(root, file) + " requires tag #" + tag + " in an unknown namespace");
            }
        } else if (itemTag && id.startsWith(MODID + ":")) {
            String path = id.substring(MODID.length() + 1);
            if (!registered.contains(path)) {
                problems.add(rel(root, file) + " lists unregistered item " + id);
            }
        }
    }

    private static void detectCycle(String id, Map<String, List<String>> graph, Set<String> visiting,
                                    Set<String> done, List<String> problems) {
        if (done.contains(id)) {
            return;
        }
        if (visiting.contains(id)) {
            problems.add("tag cycle reaches " + id);
            return;
        }
        visiting.add(id);
        for (String next : graph.getOrDefault(id, List.of())) {
            if (graph.containsKey(next)) {
                detectCycle(next, graph, visiting, done, problems);
            }
        }
        visiting.remove(id);
        done.add(id);
    }

    private static Set<String> definedItemTags(Path root, String kind) throws IOException {
        Path data = root.resolve("src/main/resources/data");
        Set<String> tags = new HashSet<>();
        try (Stream<Path> files = Files.walk(data)) {
            for (Path file : files.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".json")
                    && p.toString().contains("/tags/" + kind + "/")).toList()) {
                tags.add(tagIdOf(root, file));
            }
        }
        return tags;
    }

    private static String tagIdOf(Path root, Path file) {
        String rel = root.resolve("src/main/resources/data").relativize(file).toString().replace('\\', '/');
        String[] parts = rel.split("/");
        String rest = String.join("/", java.util.Arrays.copyOfRange(parts, 3, parts.length));
        return parts[0] + ":" + rest.substring(0, rest.length() - ".json".length());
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

    private static JsonElement parse(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
    }

    private static String rel(Path root, Path file) {
        return root.relativize(file).toString();
    }

    private static String relFile(Path file) {
        return file.getFileName().toString();
    }
}
