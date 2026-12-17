package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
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
 * 加熱レシピの解禁きっかけを作るクラフト形状が、別のレシピと同じ形・同じ材料の組になっていないことを確かめる。
 * 形（空の行と列を除いた模様）が一致し、同じ位置の材料が両方に当てはまるレシピは、材料の並べ方次第で
 * どちらになるかが実装の探索順に左右される。バニラの代表的なレシピと、この MOD の全 shaped レシピを対象にする。
 */
class RecipeCollisionTest {

    private static final String MODID = "rice_to_meet_you";
    private static final List<String> PLANKS = List.of(
            "oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
            "mangrove", "cherry", "bamboo", "crimson", "warped");

    @Test
    void shapedRecipesDoNotCollideWithEachOther() throws IOException {
        Map<String, Shaped> recipes = modShapedRecipes();
        List<String> collisions = new ArrayList<>();
        List<String> names = new ArrayList<>(recipes.keySet());
        for (int i = 0; i < names.size(); i++) {
            for (int j = i + 1; j < names.size(); j++) {
                Shaped a = recipes.get(names.get(i));
                Shaped b = recipes.get(names.get(j));
                if (a.collidesWith(b)) {
                    collisions.add(names.get(i) + " <-> " + names.get(j)
                            + " shape " + a.pattern() + " / " + b.pattern());
                }
            }
        }
        assertTrue(collisions.isEmpty(), () -> "shaped recipe collisions:\n" + String.join("\n", collisions));
    }

    @Test
    void shapedRecipesDoNotCollideWithVanillaRecipes() throws IOException {
        Map<String, Shaped> vanilla = vanillaRecipes();
        List<String> collisions = new ArrayList<>();
        for (Map.Entry<String, Shaped> entry : modShapedRecipes().entrySet()) {
            for (Map.Entry<String, Shaped> other : vanilla.entrySet()) {
                if (entry.getValue().collidesWith(other.getValue())) {
                    collisions.add(entry.getKey() + " <-> minecraft:" + other.getKey()
                            + " shape " + entry.getValue().pattern() + " / " + other.getValue().pattern());
                }
            }
        }
        assertTrue(collisions.isEmpty(), () -> "vanilla recipe collisions:\n" + String.join("\n", collisions));
    }

    private static Map<String, Shaped> modShapedRecipes() throws IOException {
        Path recipes = commonRoot().resolve("src/main/resources/data/" + MODID + "/recipe");
        Map<String, Shaped> shaped = new LinkedHashMap<>();
        try (Stream<Path> files = Files.walk(recipes)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                JsonObject json = parse(file);
                JsonElement type = json.get("type");
                if (type == null || !"minecraft:crafting_shaped".equals(type.getAsString())) {
                    continue;
                }
                shaped.put(rel(recipes, file), Shaped.of(json));
            }
        }
        return shaped;
    }

    private static Map<String, Shaped> vanillaRecipes() {
        Map<String, Shaped> vanilla = new LinkedHashMap<>();
        vanilla.put("iron_shovel", recipe(
                new String[]{"X", "#", "#"},
                Map.of("X", Ingredient.item("minecraft:iron_ingot"),
                        "#", Ingredient.item("minecraft:stick"))));
        vanilla.put("cauldron", recipe(
                new String[]{"I I", "I I", "III"},
                Map.of("I", Ingredient.item("minecraft:iron_ingot"))));
        vanilla.put("chest", recipe(
                new String[]{"PPP", "P P", "PPP"},
                Map.of("P", Ingredient.tag("minecraft:planks"))));
        vanilla.put("wooden_sword", recipe(
                new String[]{"X", "X", "#"},
                Map.of("X", Ingredient.tag("minecraft:planks"),
                        "#", Ingredient.item("minecraft:stick"))));
        vanilla.put("boat", recipe(
                new String[]{"P P", "PPP"},
                Map.of("P", Ingredient.tag("minecraft:planks"))));
        vanilla.put("iron_hoe", recipe(
                new String[]{"XX", " #", " #"},
                Map.of("X", Ingredient.item("minecraft:iron_ingot"),
                        "#", Ingredient.item("minecraft:stick"))));
        return vanilla;
    }

    private static Shaped recipe(String[] pattern, Map<String, Ingredient> key) {
        String[][] grid = new String[pattern.length][];
        for (int y = 0; y < pattern.length; y++) {
            String row = pattern[y];
            grid[y] = new String[row.length()];
            for (int x = 0; x < row.length(); x++) {
                char symbol = row.charAt(x);
                grid[y][x] = symbol == ' ' ? null : symbol + "";
            }
        }
        return new Shaped(trim(grid), key);
    }

    private static String[][] trim(String[][] grid) {
        int top = 0;
        int bottom = grid.length;
        while (top < bottom && rowIsEmpty(grid[top])) {
            top++;
        }
        while (bottom > top && rowIsEmpty(grid[bottom - 1])) {
            bottom--;
        }
        int left = Integer.MAX_VALUE;
        int right = -1;
        for (int y = top; y < bottom; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] != null) {
                    left = Math.min(left, x);
                    right = Math.max(right, x);
                }
            }
        }
        if (right < left) {
            return new String[0][];
        }
        String[][] trimmed = new String[bottom - top][right - left + 1];
        for (int y = top; y < bottom; y++) {
            System.arraycopy(grid[y], left, trimmed[y - top], 0, right - left + 1);
        }
        return trimmed;
    }

    private static boolean rowIsEmpty(String[] row) {
        for (String cell : row) {
            if (cell != null) {
                return false;
            }
        }
        return true;
    }

    private record Ingredient(boolean tag, String id) {

        static Ingredient item(String id) {
            return new Ingredient(false, id);
        }

        static Ingredient tag(String id) {
            return new Ingredient(true, id);
        }

        static Ingredient parse(JsonObject json) {
            if (json.has("item")) {
                return item(json.get("item").getAsString());
            }
            if (json.has("tag")) {
                return tag(json.get("tag").getAsString());
            }
            throw new IllegalArgumentException("ingredient has neither item nor tag: " + json);
        }

        boolean overlaps(Ingredient other) {
            if (!this.tag && !other.tag) {
                return this.id.equals(other.id);
            }
            if (this.tag && other.tag) {
                return this.id.equals(other.id)
                        || !java.util.Collections.disjoint(concreteItems(this.id), concreteItems(other.id));
            }
            Ingredient tag = this.tag ? this : other;
            Ingredient item = this.tag ? other : this;
            return concreteItems(tag.id).contains(item.id);
        }

        private static Set<String> concreteItems(String tagId) {
            if ("minecraft:planks".equals(tagId)) {
                Set<String> ids = new LinkedHashSet<>();
                for (String plank : PLANKS) {
                    ids.add("minecraft:" + plank + "_planks");
                }
                return ids;
            }
            if ("minecraft:wooden_slabs".equals(tagId)) {
                Set<String> ids = new LinkedHashSet<>();
                for (String plank : PLANKS) {
                    ids.add("minecraft:" + plank + "_slab");
                }
                return ids;
            }
            return Set.of();
        }
    }

    private record Shaped(String[][] grid, Map<String, Ingredient> key) {

        static Shaped of(JsonObject json) {
            JsonArray pattern = json.getAsJsonArray("pattern");
            String[][] grid = new String[pattern.size()][];
            for (int y = 0; y < pattern.size(); y++) {
                String row = pattern.get(y).getAsString();
                grid[y] = new String[row.length()];
                for (int x = 0; x < row.length(); x++) {
                    char symbol = row.charAt(x);
                    grid[y][x] = symbol == ' ' ? null : symbol + "";
                }
            }
            Map<String, Ingredient> key = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("key").entrySet()) {
                key.put(entry.getKey(), Ingredient.parse(entry.getValue().getAsJsonObject()));
            }
            return new Shaped(trim(grid), key);
        }

        String pattern() {
            StringBuilder out = new StringBuilder();
            for (String[] row : this.grid) {
                if (out.length() > 0) {
                    out.append('/');
                }
                for (String cell : row) {
                    out.append(cell == null ? ' ' : cell);
                }
            }
            return out.toString();
        }

        boolean collidesWith(Shaped other) {
            if (this.grid.length != other.grid.length
                    || this.grid.length == 0
                    || this.grid[0].length != other.grid[0].length) {
                return false;
            }
            for (int y = 0; y < this.grid.length; y++) {
                for (int x = 0; x < this.grid[y].length; x++) {
                    String a = this.grid[y][x];
                    String b = other.grid[y][x];
                    if ((a == null) != (b == null)) {
                        return false;
                    }
                    if (a != null && !this.key.get(a).overlaps(other.key.get(b))) {
                        return false;
                    }
                }
            }
            return true;
        }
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
                        && Files.isDirectory(base.resolve("src/main/resources/data/" + MODID + "/recipe"))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }
}
