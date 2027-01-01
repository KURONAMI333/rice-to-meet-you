package com.kuronami.ricetomeetyou.register;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

class CreativeTabOrderTest {

    private static final Pattern REGISTER = Pattern.compile("ITEMS\\.register\\(\"([a-z0-9_]+)\"");
    private static final Pattern CROP_DATA = Pattern.compile(
            "new CropData\\(\"([a-z0-9_]+)\",\\s*\"([a-z0-9_]+)\",\\s*\"([a-z0-9_]+)\"");
    private static final List<String> SPAWN_EGGS = List.of(
            "wagyu_spawn_egg", "tuna_spawn_egg", "bonito_spawn_egg", "mackerel_spawn_egg",
            "yellowtail_spawn_egg", "sea_bream_spawn_egg", "eel_spawn_egg",
            "octopus_spawn_egg", "shrimp_spawn_egg");

    @Test
    void orderedIdsKeepEveryRegisteredItemExactlyOnce() throws IOException {
        List<String> source = registeredItemIds(commonRoot());
        List<String> ordered = CreativeTabOrder.orderedIds(source);
        assertEquals(source.size(), ordered.size(), "ordering dropped or duplicated an item");
        assertEquals(new HashSet<>(source), new HashSet<>(ordered), "ordering changed the item set");
        assertEquals(ordered.size(), new HashSet<>(ordered).size(), "ordering duplicated an item");
    }

    @Test
    void tiersNeverGoBackwardsAndSpawnEggsComeLast() throws IOException {
        List<String> ordered = CreativeTabOrder.orderedIds(registeredItemIds(commonRoot()));
        int previous = 0;
        for (String id : ordered) {
            int tier = CreativeTabOrder.tierOf(id);
            assertTrue(tier >= previous, id + " tier " + tier + " goes backwards after tier " + previous);
            previous = tier;
        }
        assertEquals(SPAWN_EGGS, ordered.subList(ordered.size() - SPAWN_EGGS.size(), ordered.size()),
                "the last entries must be the nine spawn eggs");
        for (String egg : SPAWN_EGGS) {
            assertEquals(6, CreativeTabOrder.tierOf(egg), egg + " must stay in the material tier");
        }
    }

    @Test
    void furnitureIngredientsAndRepresentativeDishesLandInIntendedTiers() throws IOException {
        assertEquals(3, CreativeTabOrder.tierOf("donabe"), "donabe must be in tier 3 (vessels)");
        assertEquals(CreativeTabOrder.TabGroup.MAIN, CreativeTabOrder.tabGroupOf("donabe"));
        for (String furniture : List.of("noren_ramen", "noren_sushi", "ramen_counter", "sushi_counter", "yatai",
                "music_disc_rice_to_meet_you")) {
            assertEquals(5, CreativeTabOrder.tierOf(furniture), furniture + " must stay in tier 5 (furniture)");
            assertEquals(CreativeTabOrder.TabGroup.MAIN, CreativeTabOrder.tabGroupOf(furniture));
        }
        assertTrue(CreativeTabOrder.sortKey("music_disc_rice_to_meet_you")
                        > CreativeTabOrder.sortKey("fishing_net"),
                "music_disc_rice_to_meet_you must appear immediately after fishing_net in tier 5");
        for (String material : List.of("tea_seeds", "tea_leaves", "udon_dough", "soba_dough", "tempura_batter",
                "ramen_broth", "takoyaki_batter", "okonomiyaki_batter", "raw_dango", "dried_tea_leaves",
                "sakura_mochi_base", "tempura_crumbs", "rice_seeds")) {
            assertEquals(6, CreativeTabOrder.tierOf(material), material + " must stay in tier 6 (material)");
            assertEquals(CreativeTabOrder.TabGroup.INGREDIENTS, CreativeTabOrder.tabGroupOf(material));
        }
        for (String dish : List.of("miso_soup", "tonjiru", "ara_jiru", "agedashi_tofu", "kakiage", "ten_zaru",
                "tessa", "kimo_sui", "itawasa", "hojicha", "genmaicha", "shoyu_ramen", "ichiran_ramen",
                "jiro_ramen", "salmon_nigiri", "takoyaki")) {
            assertEquals(4, CreativeTabOrder.tierOf(dish), dish + " must stay in tier 4 (finished dish)");
            assertEquals(CreativeTabOrder.TabGroup.DISHES, CreativeTabOrder.tabGroupOf(dish));
        }

        // Verify all registered items partition cleanly into MAIN / DISHES / INGREDIENTS with 0 dropped & 0 duplicated
        List<String> all = registeredItemIds(commonRoot());
        List<String> main = CreativeTabOrder.orderedIds(
                all.stream().filter(id -> CreativeTabOrder.tabGroupOf(id) == CreativeTabOrder.TabGroup.MAIN).toList());
        List<String> dishes = CreativeTabOrder.orderedIds(
                all.stream().filter(id -> CreativeTabOrder.tabGroupOf(id) == CreativeTabOrder.TabGroup.DISHES).toList());
        List<String> ingredients = CreativeTabOrder.orderedIds(
                all.stream().filter(id -> CreativeTabOrder.tabGroupOf(id) == CreativeTabOrder.TabGroup.INGREDIENTS).toList());

        assertEquals(all.size(), main.size() + dishes.size() + ingredients.size(),
                "3 tabs must partition every registered item with zero omissions or duplicates");
        Set<String> union = new HashSet<>();
        union.addAll(main);
        union.addAll(dishes);
        union.addAll(ingredients);
        assertEquals(new HashSet<>(all), union, "union of 3 tabs must equal all registered items");
        assertEquals("washoku_guide", main.get(0), "washoku_guide must be first in MAIN tab");
        assertEquals("music_disc_rice_to_meet_you", main.get(main.size() - 1),
                "music_disc_rice_to_meet_you must be last in MAIN tab");
        assertTrue(main.contains("donabe"), "donabe must be in MAIN tab");
    }

    private static List<String> registeredItemIds(Path root) throws IOException {
        Set<String> ids = new LinkedHashSet<>();
        String items = new String(Files.readAllBytes(
                root.resolve("src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java")),
                StandardCharsets.UTF_8);
        Matcher register = REGISTER.matcher(items);
        while (register.find()) {
            ids.add(register.group(1));
        }
        String crops = new String(Files.readAllBytes(
                root.resolve("src/main/java/com/kuronami/ricetomeetyou/world/ModCrops.java")),
                StandardCharsets.UTF_8);
        Matcher crop = CROP_DATA.matcher(crops);
        while (crop.find()) {
            ids.add(crop.group(2));
            ids.add(crop.group(3));
        }
        return new ArrayList<>(ids);
    }

    private static Path commonRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path base = dir.resolve(prefix);
                if (Files.isRegularFile(base.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }
}
