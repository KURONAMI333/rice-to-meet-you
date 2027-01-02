package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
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
import com.kuronami.ricetomeetyou.register.CreativeTabOrder;

/**
 * 作業台クラフトレシピの網羅性と衝突ゼロを 4 MC 版すべてで永続検証する。
 *
 * <ul>
 *   <li>{@link CreativeTabOrder#craftableTierIds()} の全アイテムが作業台レシピを持つこと（{@code fish_tank} 欠落等の再発防止）</li>
 *   <li>自 MOD の全 shaped レシピ同士（左右反転含む）に衝突が無いこと</li>
 *   <li>自 MOD の全 shaped レシピがバニラ主要作業台レシピ（左右反転含む）と衝突しないこと</li>
 *   <li>自 MOD の shapeless レシピ同士・shapeless と shaped（材料集合一致）に衝突が無いこと</li>
 * </ul>
 */
class RecipeCollisionTest {

    private static final String MODID = "rice_to_meet_you";
    private static final List<String> PLANKS = List.of(
            "oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
            "mangrove", "cherry", "bamboo", "crimson", "warped");
    private static final List<String> WOOL_COLORS = List.of(
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");
    private static final List<String> SANDS = List.of("sand", "red_sand");
    /** 羊毛の色ごとの定形レシピ（グリッド上の羊毛が同じ色の時だけ成立する）。 */
    private static final String DYED_WOOL_TYPE = "rice_to_meet_you:dyed_wool_furniture";

    @Test
    void everyCraftableCreativeTabOrderItemHasACraftingRecipe() throws IOException {
        Path recipesDir = commonRoot().resolve("src/main/resources/data/" + MODID + "/recipe");
        Set<String> craftableOutputs = new LinkedHashSet<>();
        try (Stream<Path> files = Files.list(recipesDir)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                JsonObject json = parse(file);
                JsonElement type = json.get("type");
                if (type == null) {
                    continue;
                }
                String typeId = type.getAsString();
                if (!"minecraft:crafting_shaped".equals(typeId)
                        && !"minecraft:crafting_shapeless".equals(typeId)
                        && !DYED_WOOL_TYPE.equals(typeId)) {
                    continue;
                }
                JsonObject result = json.getAsJsonObject("result");
                if (result == null) {
                    continue;
                }
                String outId = result.has("id") ? result.get("id").getAsString()
                        : result.has("item") ? result.get("item").getAsString() : "";
                if (outId.startsWith(MODID + ":")) {
                    craftableOutputs.add(outId.substring((MODID + ":").length()));
                }
            }
        }
        List<String> missing = new ArrayList<>();
        for (String id : CreativeTabOrder.craftableTierIds()) {
            if (!craftableOutputs.contains(id)) {
                missing.add(id);
            }
        }
        assertTrue(missing.isEmpty(),
                () -> "Craftable CreativeTabOrder items missing crafting recipes: " + missing);
    }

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

    @Test
    void shapelessRecipesDoNotCollideWithEachOtherOrShapedRecipes() throws IOException {
        Map<String, List<Ingredient>> shapeless = modShapelessRecipes();
        Map<String, Shaped> shaped = modShapedRecipes();
        Map<String, Shaped> vanilla = vanillaRecipes();
        List<String> collisions = new ArrayList<>();

        List<String> names = new ArrayList<>(shapeless.keySet());
        for (int i = 0; i < names.size(); i++) {
            for (int j = i + 1; j < names.size(); j++) {
                if (ingredientMultisetsCollide(shapeless.get(names.get(i)), shapeless.get(names.get(j)))) {
                    collisions.add(names.get(i) + " <-> " + names.get(j));
                }
            }
            for (Map.Entry<String, Shaped> entry : shaped.entrySet()) {
                if (ingredientMultisetsCollide(shapeless.get(names.get(i)), entry.getValue().flattenedIngredients())) {
                    collisions.add(names.get(i) + " (shapeless) <-> " + entry.getKey() + " (shaped)");
                }
            }
            for (Map.Entry<String, Shaped> entry : vanilla.entrySet()) {
                if (ingredientMultisetsCollide(shapeless.get(names.get(i)), entry.getValue().flattenedIngredients())) {
                    collisions.add(names.get(i) + " (shapeless) <-> minecraft:" + entry.getKey() + " (vanilla)");
                }
            }
        }
        assertTrue(collisions.isEmpty(), () -> "shapeless recipe collisions:\n" + String.join("\n", collisions));
    }

    @Test
    void dyedWoolRecipesAreCheckedAsShapedRecipes() throws IOException {
        Map<String, Shaped> recipes = modShapedRecipes();
        for (String name : List.of("nodate_gasa", "zabuton", "noren_plain", "yatai", "ramen_counter")) {
            assertTrue(recipes.containsKey(name + ".json"), name + " must be a checked shaped recipe");
        }
    }

    /** 無地のれんは羊毛の全色を受けるので、同じ形の柄のれん（赤・青・桃）を除外色で避ける。 */
    @Test
    void plainNorenExcludesTheColorsOfThePatternedNoren() throws IOException {
        Map<String, Shaped> recipes = modShapedRecipes();
        Shaped plain = recipes.get("noren_plain.json");
        for (String patterned : List.of("noren_ramen.json", "noren_sushi.json", "noren_sweets.json")) {
            assertTrue(!plain.collidesWith(recipes.get(patterned)),
                    "noren_plain must not collide with " + patterned);
        }
        // 除外色を外すと、この検査が赤・青・桃の衝突を実際に見つけることを確かめる。
        JsonObject unrestricted = parse(commonRoot().resolve(
                "src/main/resources/data/" + MODID + "/recipe/noren_plain.json"));
        unrestricted.remove("excluded_colors");
        Shaped open = Shaped.of(unrestricted);
        for (String patterned : List.of("noren_ramen.json", "noren_sushi.json", "noren_sweets.json")) {
            assertTrue(open.collidesWith(recipes.get(patterned)),
                    "the collision check must notice noren_plain without excluded_colors vs " + patterned);
        }
    }

    private static Map<String, Shaped> modShapedRecipes() throws IOException {
        Path recipes = commonRoot().resolve("src/main/resources/data/" + MODID + "/recipe");
        Map<String, Shaped> shaped = new LinkedHashMap<>();
        try (Stream<Path> files = Files.walk(recipes)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                JsonObject json = parse(file);
                JsonElement type = json.get("type");
                if (type == null) {
                    continue;
                }
                String typeId = type.getAsString();
                if (!"minecraft:crafting_shaped".equals(typeId) && !DYED_WOOL_TYPE.equals(typeId)) {
                    continue;
                }
                shaped.put(rel(recipes, file), Shaped.of(json));
            }
        }
        return shaped;
    }

    private static Map<String, List<Ingredient>> modShapelessRecipes() throws IOException {
        Path recipes = commonRoot().resolve("src/main/resources/data/" + MODID + "/recipe");
        Map<String, List<Ingredient>> shapeless = new LinkedHashMap<>();
        try (Stream<Path> files = Files.walk(recipes)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                JsonObject json = parse(file);
                JsonElement type = json.get("type");
                if (type == null || !"minecraft:crafting_shapeless".equals(type.getAsString())) {
                    continue;
                }
                List<Ingredient> list = new ArrayList<>();
                for (JsonElement el : json.getAsJsonArray("ingredients")) {
                    list.add(Ingredient.parse(el.getAsJsonObject()));
                }
                shapeless.put(rel(recipes, file), list);
            }
        }
        return shapeless;
    }

    private static boolean ingredientMultisetsCollide(List<Ingredient> a, List<Ingredient> b) {
        if (a.size() != b.size()) {
            return false;
        }
        int n = a.size();
        boolean[][] adj = new boolean[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                adj[i][j] = a.get(i).overlaps(b.get(j));
            }
        }
        int[] matchB = new int[n];
        for (int j = 0; j < n; j++) {
            matchB[j] = -1;
        }
        for (int i = 0; i < n; i++) {
            if (!augment(i, adj, matchB, new boolean[n])) {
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

    private static Map<String, Shaped> vanillaRecipes() {
        Ingredient planks = Ingredient.tag("minecraft:planks");
        Ingredient slabs = Ingredient.tag("minecraft:wooden_slabs");
        Ingredient wool = Ingredient.tag("minecraft:wool");
        Ingredient sand = Ingredient.tag("minecraft:sand");
        Ingredient stick = Ingredient.item("minecraft:stick");
        Ingredient iron = Ingredient.item("minecraft:iron_ingot");
        Ingredient ironNugget = Ingredient.item("minecraft:iron_nugget");
        Ingredient ironBlock = Ingredient.item("minecraft:iron_block");
        Ingredient string = Ingredient.item("minecraft:string");
        Ingredient paper = Ingredient.item("minecraft:paper");
        Ingredient leather = Ingredient.item("minecraft:leather");
        Ingredient glass = Ingredient.item("minecraft:glass");
        Ingredient driedKelp = Ingredient.item("minecraft:dried_kelp");
        Ingredient brick = Ingredient.item("minecraft:brick");
        Ingredient stone = Ingredient.item("minecraft:stone");
        Ingredient cobble = Ingredient.item("minecraft:cobblestone");
        Ingredient bamboo = Ingredient.item("minecraft:bamboo");
        Ingredient wheat = Ingredient.item("minecraft:wheat");
        Ingredient book = Ingredient.item("minecraft:book");

        Map<String, Shaped> vanilla = new LinkedHashMap<>();
        // 木材・家具・基本建築
        vanilla.put("crafting_table", recipe(new String[]{"PP", "PP"}, Map.of("P", planks)));
        vanilla.put("chest", recipe(new String[]{"PPP", "P P", "PPP"}, Map.of("P", planks)));
        vanilla.put("barrel", recipe(new String[]{"PSP", "P P", "PSP"}, Map.of("P", planks, "S", slabs)));
        vanilla.put("sign", recipe(new String[]{"PPP", "PPP", " S "}, Map.of("P", planks, "S", stick)));
        vanilla.put("boat", recipe(new String[]{"P P", "PPP"}, Map.of("P", planks)));
        vanilla.put("bowl", recipe(new String[]{"P P", " P "}, Map.of("P", planks)));
        vanilla.put("stick", recipe(new String[]{"P", "P"}, Map.of("P", planks)));
        vanilla.put("wooden_door", recipe(new String[]{"PP", "PP", "PP"}, Map.of("P", planks)));
        vanilla.put("wooden_trapdoor", recipe(new String[]{"PPP", "PPP"}, Map.of("P", planks)));
        vanilla.put("wooden_slab", recipe(new String[]{"PPP"}, Map.of("P", planks)));
        vanilla.put("wooden_stairs", recipe(new String[]{"P  ", "PP ", "PPP"}, Map.of("P", planks)));
        vanilla.put("wooden_fence", recipe(new String[]{"PSP", "PSP"}, Map.of("P", planks, "S", stick)));
        vanilla.put("wooden_fence_gate", recipe(new String[]{"SPS", "SPS"}, Map.of("P", planks, "S", stick)));
        vanilla.put("wooden_pressure_plate", recipe(new String[]{"PP"}, Map.of("P", planks)));
        vanilla.put("bed", recipe(new String[]{"WWW", "PPP"}, Map.of("W", wool, "P", planks)));
        vanilla.put("bookshelf", recipe(new String[]{"PPP", "BBB", "PPP"}, Map.of("P", planks, "B", book)));
        vanilla.put("chiseled_bookshelf", recipe(new String[]{"PPP", "SSS", "PPP"}, Map.of("P", planks, "S", slabs)));
        vanilla.put("loom", recipe(new String[]{"TT", "PP"}, Map.of("T", string, "P", planks)));
        vanilla.put("cartography_table", recipe(new String[]{"AA", "PP", "PP"}, Map.of("A", paper, "P", planks)));
        vanilla.put("fletching_table", recipe(new String[]{"FF", "PP", "PP"},
                Map.of("F", Ingredient.item("minecraft:flint"), "P", planks)));
        vanilla.put("smithing_table", recipe(new String[]{"II", "PP", "PP"}, Map.of("I", iron, "P", planks)));
        vanilla.put("lectern", recipe(new String[]{"SSS", " B ", " S "},
                Map.of("S", slabs, "B", Ingredient.item("minecraft:bookshelf"))));
        vanilla.put("composter", recipe(new String[]{"S S", "S S", "SSS"}, Map.of("S", slabs)));
        vanilla.put("jukebox", recipe(new String[]{"PPP", "PDP", "PPP"},
                Map.of("P", planks, "D", Ingredient.item("minecraft:diamond"))));
        vanilla.put("note_block", recipe(new String[]{"PPP", "PRP", "PPP"},
                Map.of("P", planks, "R", Ingredient.item("minecraft:redstone"))));
        vanilla.put("piston", recipe(new String[]{"PPP", "CIC", "CRC"},
                Map.of("P", planks, "C", cobble, "I", iron, "R", Ingredient.item("minecraft:redstone"))));
        vanilla.put("shield", recipe(new String[]{"PIP", "PPP", " P "}, Map.of("P", planks, "I", iron)));
        vanilla.put("ladder", recipe(new String[]{"S S", "SSS", "S S"}, Map.of("S", stick)));
        vanilla.put("painting", recipe(new String[]{"SSS", "SWS", "SSS"}, Map.of("S", stick, "W", wool)));
        vanilla.put("item_frame", recipe(new String[]{"SSS", "SLS", "SSS"}, Map.of("S", stick, "L", leather)));
        vanilla.put("banner", recipe(new String[]{"WWW", "WWW", " S "}, Map.of("W", wool, "S", stick)));
        vanilla.put("carpet", recipe(new String[]{"WW"}, Map.of("W", wool)));

        // 道具・武器・防具
        vanilla.put("wooden_sword", recipe(new String[]{"P", "P", "S"}, Map.of("P", planks, "S", stick)));
        vanilla.put("wooden_pickaxe", recipe(new String[]{"PPP", " S ", " S "}, Map.of("P", planks, "S", stick)));
        vanilla.put("wooden_axe", recipe(new String[]{"PP", "PS", " S"}, Map.of("P", planks, "S", stick)));
        vanilla.put("wooden_shovel", recipe(new String[]{"P", "S", "S"}, Map.of("P", planks, "S", stick)));
        vanilla.put("wooden_hoe", recipe(new String[]{"PP", " S", " S"}, Map.of("P", planks, "S", stick)));
        vanilla.put("iron_sword", recipe(new String[]{"I", "I", "S"}, Map.of("I", iron, "S", stick)));
        vanilla.put("iron_pickaxe", recipe(new String[]{"III", " S ", " S "}, Map.of("I", iron, "S", stick)));
        vanilla.put("iron_axe", recipe(new String[]{"II", "IS", " S"}, Map.of("I", iron, "S", stick)));
        vanilla.put("iron_shovel", recipe(new String[]{"I", "S", "S"}, Map.of("I", iron, "S", stick)));
        vanilla.put("iron_hoe", recipe(new String[]{"II", " S", " S"}, Map.of("I", iron, "S", stick)));
        vanilla.put("fishing_rod", recipe(new String[]{"  S", " ST", "S T"}, Map.of("S", stick, "T", string)));
        vanilla.put("bow", recipe(new String[]{" ST", "S T", " ST"}, Map.of("S", stick, "T", string)));
        vanilla.put("shears", recipe(new String[]{" I", "I "}, Map.of("I", iron)));
        vanilla.put("iron_helmet", recipe(new String[]{"III", "I I"}, Map.of("I", iron)));
        vanilla.put("iron_chestplate", recipe(new String[]{"I I", "III", "III"}, Map.of("I", iron)));
        vanilla.put("iron_leggings", recipe(new String[]{"III", "I I", "I I"}, Map.of("I", iron)));
        vanilla.put("iron_boots", recipe(new String[]{"I I", "I I"}, Map.of("I", iron)));
        vanilla.put("leather_helmet", recipe(new String[]{"LLL", "L L"}, Map.of("L", leather)));
        vanilla.put("leather_chestplate", recipe(new String[]{"L L", "LLL", "LLL"}, Map.of("L", leather)));
        vanilla.put("leather_leggings", recipe(new String[]{"LLL", "L L", "L L"}, Map.of("L", leather)));
        vanilla.put("leather_boots", recipe(new String[]{"L L", "L L"}, Map.of("L", leather)));

        // 鉄・石・レンガ・ガラス・竹・小麦・砂
        vanilla.put("bucket", recipe(new String[]{"I I", " I "}, Map.of("I", iron)));
        vanilla.put("cauldron", recipe(new String[]{"I I", "I I", "III"}, Map.of("I", iron)));
        vanilla.put("minecart", recipe(new String[]{"I I", "III"}, Map.of("I", iron)));
        vanilla.put("hopper", recipe(new String[]{"I I", "ICI", " I "},
                Map.of("I", iron, "C", Ingredient.item("minecraft:chest"))));
        vanilla.put("iron_bars", recipe(new String[]{"III", "III"}, Map.of("I", iron)));
        vanilla.put("iron_block", recipe(new String[]{"III", "III", "III"}, Map.of("I", iron)));
        vanilla.put("iron_ingot_from_nuggets", recipe(new String[]{"NNN", "NNN", "NNN"}, Map.of("N", ironNugget)));
        vanilla.put("lantern", recipe(new String[]{"NNN", "NTN", "NNN"},
                Map.of("N", ironNugget, "T", Ingredient.item("minecraft:torch"))));
        vanilla.put("chain", recipe(new String[]{"N", "I", "N"}, Map.of("N", ironNugget, "I", iron)));
        vanilla.put("anvil", recipe(new String[]{"BBB", " I ", "III"}, Map.of("B", ironBlock, "I", iron)));
        vanilla.put("rail", recipe(new String[]{"I I", "ISI", "I I"}, Map.of("I", iron, "S", stick)));
        vanilla.put("iron_door", recipe(new String[]{"II", "II", "II"}, Map.of("I", iron)));
        vanilla.put("iron_trapdoor", recipe(new String[]{"II", "II"}, Map.of("I", iron)));
        vanilla.put("heavy_weighted_pressure_plate", recipe(new String[]{"II"}, Map.of("I", iron)));
        vanilla.put("glass_pane", recipe(new String[]{"GGG", "GGG"}, Map.of("G", glass)));
        vanilla.put("glass_bottle", recipe(new String[]{"G G", " G "}, Map.of("G", glass)));
        vanilla.put("dried_kelp_block", recipe(new String[]{"KKK", "KKK", "KKK"}, Map.of("K", driedKelp)));
        vanilla.put("stonecutter", recipe(new String[]{" I ", "SSS"}, Map.of("I", iron, "S", stone)));
        vanilla.put("daylight_detector", recipe(new String[]{"GGG", "QQQ", "SSS"},
                Map.of("G", glass, "Q", Ingredient.item("minecraft:quartz"), "S", slabs)));
        vanilla.put("bricks", recipe(new String[]{"BB", "BB"}, Map.of("B", brick)));
        vanilla.put("flower_pot", recipe(new String[]{"B B", " B "}, Map.of("B", brick)));
        vanilla.put("furnace", recipe(new String[]{"CCC", "C C", "CCC"}, Map.of("C", cobble)));
        vanilla.put("stone_bricks", recipe(new String[]{"SS", "SS"}, Map.of("S", stone)));
        vanilla.put("bamboo_block", recipe(new String[]{"BBB", "BBB", "BBB"}, Map.of("B", bamboo)));
        vanilla.put("scaffolding", recipe(new String[]{"BSB", "B B", "B B"}, Map.of("B", bamboo, "S", string)));
        vanilla.put("hay_block", recipe(new String[]{"WWW", "WWW", "WWW"}, Map.of("W", wheat)));
        vanilla.put("bread", recipe(new String[]{"WWW"}, Map.of("W", wheat)));
        vanilla.put("sandstone", recipe(new String[]{"SS", "SS"}, Map.of("S", sand)));
        vanilla.put("tnt", recipe(new String[]{"GSG", "SGS", "GSG"},
                Map.of("G", Ingredient.item("minecraft:gunpowder"), "S", sand)));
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

    /** excluded は、タグの展開から外すアイテム（染め色レシピの excluded_colors の羊毛）。 */
    private record Ingredient(boolean tag, String id, Set<String> excluded) {

        static Ingredient item(String id) {
            return new Ingredient(false, id, Set.of());
        }

        static Ingredient tag(String id) {
            return new Ingredient(true, id, Set.of());
        }

        static Ingredient parse(JsonObject json) {
            return parse(json, Set.of());
        }

        static Ingredient parse(JsonObject json, Set<String> excluded) {
            if (json.has("item")) {
                return item(json.get("item").getAsString());
            }
            if (json.has("tag")) {
                return new Ingredient(true, json.get("tag").getAsString(), excluded);
            }
            throw new IllegalArgumentException("ingredient has neither item nor tag: " + json);
        }

        private Set<String> items() {
            if (!this.tag) {
                return Set.of(this.id);
            }
            Set<String> items = new LinkedHashSet<>(concreteItems(this.id));
            items.removeAll(this.excluded);
            return items;
        }

        boolean overlaps(Ingredient other) {
            if (this.tag && other.tag && this.id.equals(other.id) && this.excluded.equals(other.excluded)) {
                return true;
            }
            return !Collections.disjoint(this.items(), other.items());
        }

        private static Set<String> concreteItems(String tagId) {
            if ("minecraft:planks".equals(tagId)) {
                Set<String> ids = new LinkedHashSet<>();
                for (String plank : PLANKS) {
                    ids.add("minecraft:" + plank + "_planks");
                }
                return ids;
            }
            if ("minecraft:wool".equals(tagId)) {
                Set<String> ids = new LinkedHashSet<>();
                for (String color : WOOL_COLORS) {
                    ids.add("minecraft:" + color + "_wool");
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
            if ("minecraft:sand".equals(tagId)) {
                Set<String> ids = new LinkedHashSet<>();
                for (String sand : SANDS) {
                    ids.add("minecraft:" + sand);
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
            Set<String> excluded = new LinkedHashSet<>();
            if (json.has("excluded_colors")) {
                for (JsonElement color : json.getAsJsonArray("excluded_colors")) {
                    excluded.add("minecraft:" + color.getAsString() + "_wool");
                }
            }
            Map<String, Ingredient> key = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("key").entrySet()) {
                key.put(entry.getKey(), Ingredient.parse(entry.getValue().getAsJsonObject(), excluded));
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

        List<Ingredient> flattenedIngredients() {
            List<Ingredient> out = new ArrayList<>();
            for (String[] row : this.grid) {
                for (String cell : row) {
                    if (cell != null) {
                        out.add(this.key.get(cell));
                    }
                }
            }
            return out;
        }

        boolean collidesWith(Shaped other) {
            return collidesDirect(other, false) || collidesDirect(other, true);
        }

        private boolean collidesDirect(Shaped other, boolean mirrorOther) {
            if (this.grid.length != other.grid.length
                    || this.grid.length == 0
                    || this.grid[0].length != other.grid[0].length) {
                return false;
            }
            int width = this.grid[0].length;
            for (int y = 0; y < this.grid.length; y++) {
                for (int x = 0; x < width; x++) {
                    String a = this.grid[y][x];
                    String b = other.grid[y][mirrorOther ? (width - 1 - x) : x];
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
