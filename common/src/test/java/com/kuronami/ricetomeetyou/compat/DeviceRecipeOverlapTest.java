package com.kuronami.ricetomeetyou.compat;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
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

/** 0.2.0 で足したレシピが、既存レシピや互いと同じ材料で取り合わないことを確かめる。 */
class DeviceRecipeOverlapTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Set<String> NEW_IDS = Set.of(
            "sukiyaki_prep", "shabu_prep", "seasoned_chicken", "raw_gyoza",
            "nikujaga_prep", "oden_prep", "breaded_shrimp", "raw_korokke", "matcha_kanten",
            "salmon_rice", "yuba_ankake", "sukiyaki", "shabu_shabu", "nikujaga", "oden",
            "wagyu_garlic_steak", "shogayaki", "gyoza", "yakisoba", "mentai_mochi_cheese",
            "karaage", "ebi_fry", "korokke", "harakomeshi", "yuba_ankake_don",
            "blaze_spicy_ramen", "magma_braised_pork", "chorus_daifuku",
            "ender_matcha_warabimochi", "ghast_tear_kohakuto", "amethyst_mizu_shingen",
            "glow_squid_okizuke", "phantom_wing_tempura", "slime_zunda_mochi",
            "golden_apple_anmitsu", "sculk_black_sesame_tantanmen", "nether_wart_yakuzen_nabe",
            "dragon_stone_grill", "botan_nabe", "crab_hamayaki",
            "cheese_katsudon", "wafu_omurice", "butter_corn_miso_ramen",
            "wagyu_wine_doteni", "choco_matcha_taiyaki", "fruit_daifuku_platter",
            "salad_udon", "arcane_starlight_yokan");

    @Test
    void w020RecipesDoNotOverlapOlderOrEachOther() throws IOException {
        Path root = commonRoot();
        Map<String, Set<String>> tags = loadTags(root.resolve("src/main/resources/data/" + MODID + "/tags/item"));
        Map<String, Recipe> recipes = new LinkedHashMap<>();
        Path dir = root.resolve("src/main/resources/data/" + MODID + "/recipe");
        try (Stream<Path> files = Files.walk(dir)) {
            for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".json"))::iterator) {
                JsonObject json;
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    json = JsonParser.parseReader(reader).getAsJsonObject();
                }
                String type = json.get("type").getAsString();
                if (!type.startsWith(MODID + ":")) {
                    continue;
                }
                String recipeId = dir.relativize(file).toString().replace('\\', '/').replace(".json", "");
                String result = json.getAsJsonObject("result").get("id").getAsString();
                if (type.endsWith(":grip")) {
                    recipes.put(recipeId, new Recipe("grip", new ArrayList<>(),
                            resolve(json.getAsJsonObject("input"), tags),
                            resolve(json.getAsJsonObject("second"), tags), toolOf(json)));
                } else if (type.endsWith(":pot") || type.endsWith(":pan")
                        || type.endsWith(":fryer") || type.endsWith(":steamer")
                        || type.endsWith(":mill") || type.endsWith(":grill")
                        || type.endsWith(":drying") || type.endsWith(":fermentation")
                        || type.endsWith(":pounding") || type.endsWith(":taiyaki")) {
                    List<Set<String>> ingredients = new ArrayList<>();
                    for (JsonElement e : json.getAsJsonArray("ingredients")) {
                        ingredients.add(resolve(e.getAsJsonObject(), tags));
                    }
                    recipes.put(recipeId, new Recipe(type.substring(MODID.length() + 1), ingredients, null, null, ""));
                }
                assertTrue(result.startsWith(MODID + ":"), "unexpected result " + result);
            }
        }
        List<String> problems = new ArrayList<>();
        List<Map.Entry<String, Recipe>> entries = new ArrayList<>(recipes.entrySet());
        entries.sort(Comparator.comparing(Map.Entry::getKey));
        for (int i = 0; i < entries.size(); i++) {
            for (int j = i + 1; j < entries.size(); j++) {
                boolean newer = isNew(entries.get(i).getKey()) || isNew(entries.get(j).getKey());
                if (!newer) {
                    continue;
                }
                if (overlaps(entries.get(i).getValue(), entries.get(j).getValue())) {
                    problems.add(entries.get(i).getKey() + " <-> " + entries.get(j).getKey());
                }
            }
        }
        assertTrue(problems.isEmpty(), () -> "overlapping recipes: " + problems);
    }

    private static boolean isNew(String recipeId) {
        String name = recipeId.substring(recipeId.lastIndexOf('/') + 1);
        return NEW_IDS.contains(name);
    }

    private static String toolOf(JsonObject json) {
        return json.has("tool") ? json.get("tool").toString() : "";
    }

    private static boolean overlaps(Recipe a, Recipe b) {
        if (!a.type.equals(b.type)) {
            return false;
        }
        if (a.type.equals("grip")) {
            if (!a.tool.equals(b.tool)) {
                return false;
            }
            return (hits(a.ingredients.get(0), b.ingredients.get(0))
                    && hits(a.second, b.second))
                    || (hits(a.ingredients.get(0), b.second)
                    && hits(a.second, b.ingredients.get(0)));
        }
        if (a.ingredients.size() != b.ingredients.size()) {
            return false;
        }
        return perfectMatch(a.ingredients, b.ingredients, 0, new boolean[b.ingredients.size()]);
    }

    private static boolean perfectMatch(List<Set<String>> a, List<Set<String>> b, int index, boolean[] used) {
        if (index == a.size()) {
            return true;
        }
        for (int j = 0; j < b.size(); j++) {
            if (!used[j] && hits(a.get(index), b.get(j))) {
                used[j] = true;
                if (perfectMatch(a, b, index + 1, used)) {
                    return true;
                }
                used[j] = false;
            }
        }
        return false;
    }

    private static boolean hits(Set<String> a, Set<String> b) {
        for (String item : a) {
            if (b.contains(item)) {
                return true;
            }
        }
        return false;
    }

    private static Set<String> resolve(JsonObject spec, Map<String, Set<String>> tags) {
        Set<String> out = new LinkedHashSet<>();
        if (spec == null) {
            return out;
        }
        if (spec.has("tag")) {
            String tag = normalizeTag(spec.get("tag").getAsString());
            Set<String> values = tags.get(tag);
            if (values != null) {
                out.addAll(values);
            } else {
                out.add("#" + tag);
            }
        } else if (spec.has("item")) {
            out.add(spec.get("item").getAsString());
        }
        return out;
    }

    private static String normalizeTag(String tag) {
        return tag.startsWith("#") ? tag.substring(1) : tag;
    }

    private static Map<String, Set<String>> loadTags(Path dir) throws IOException {
        Map<String, Set<String>> raw = new LinkedHashMap<>();
        try (Stream<Path> files = Files.walk(dir)) {
            for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".json"))::iterator) {
                String id = dir.relativize(file).toString().replace('\\', '/').replace(".json", "");
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                    Set<String> values = new LinkedHashSet<>();
                    for (JsonElement e : json.getAsJsonArray("values")) {
                        values.add(e.isJsonObject() ? e.getAsJsonObject().get("id").getAsString() : e.getAsString());
                    }
                    raw.put(id, values);
                }
            }
        }
        Map<String, Set<String>> resolved = new HashMap<>();
        for (String id : raw.keySet()) {
            resolveTag(id, raw, resolved, new HashSet<>());
        }
        return resolved;
    }

    private static Set<String> resolveTag(String id, Map<String, Set<String>> raw,
                                          Map<String, Set<String>> resolved, Set<String> visiting) {
        Set<String> done = resolved.get(id);
        if (done != null) {
            return done;
        }
        Set<String> values = raw.get(id);
        Set<String> out = new LinkedHashSet<>();
        if (values != null && visiting.add(id)) {
            for (String value : values) {
                if (value.startsWith("#")) {
                    out.addAll(resolveTag(normalizeTag(value), raw, resolved, visiting));
                } else {
                    out.add(value);
                }
            }
            visiting.remove(id);
        }
        resolved.put(id, out);
        return out;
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

    private static final class Recipe {
        final String type;
        final List<Set<String>> ingredients;
        final Set<String> second;
        final String tool;

        Recipe(String type, List<Set<String>> ingredients, Set<String> input, Set<String> second, String tool) {
            this.type = type;
            this.ingredients = ingredients;
            this.second = second;
            this.tool = tool;
            if (input != null) {
                this.ingredients.add(input);
            }
        }
    }
}
