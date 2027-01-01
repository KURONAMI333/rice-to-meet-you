package com.kuronami.ricetomeetyou.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kuronami.ricetomeetyou.village.WashokuVillagerTrades.TradeSpec;

class WashokuVillagerTradesTest {

    @Test
    void chefCoversAllFiveLevelsWithBidirectionalEconomy() {
        int chefBuys = 0;
        int chefSells = 0;
        for (int level = 1; level <= 5; level++) {
            List<TradeSpec> list = WashokuVillagerTrades.forProfessionAndLevel(WashokuVillagerTrades.PROF_CHEF, level);
            assertTrue(list.size() >= 4, "Chef Lv" + level + " should have at least 4 trade candidates");
            for (TradeSpec s : list) {
                if ("minecraft:emerald".equals(s.giveId())) chefBuys++;
                if ("minecraft:emerald".equals(s.wantId())) chefSells++;
            }
        }
        assertTrue(chefBuys >= 10, "Chef should buy washoku ingredients/dishes for emeralds");
        assertTrue(chefSells >= 12, "Chef should sell seasonings/vessels/decor/dishes for emeralds");
    }

    @Test
    void existingThreeVanillaProfessionsReceiveAppendOnlyTrades() {
        assertFalse(WashokuVillagerTrades.forProfessionAndLevel(WashokuVillagerTrades.PROF_FARMER, 1).isEmpty());
        assertFalse(WashokuVillagerTrades.forProfessionAndLevel(WashokuVillagerTrades.PROF_FISHERMAN, 1).isEmpty());
        assertFalse(WashokuVillagerTrades.forProfessionAndLevel(WashokuVillagerTrades.PROF_BUTCHER, 1).isEmpty());
    }

    @Test
    void musicDiscIsNotSoldByAnyVillager() {
        boolean sold = WashokuVillagerTrades.ALL.stream()
                .anyMatch(s -> "rice_to_meet_you:music_disc_rice_to_meet_you".equals(s.giveId()));
        assertFalse(sold, "music_disc_rice_to_meet_you must be vanilla creeper-drop only, not a villager trade");
    }

    @Test
    void allTradeIdsAreUniqueAndAllModItemsExistInLang() throws Exception {
        Path jaPath = findResource("assets/rice_to_meet_you/lang/ja_jp.json");
        JsonObject ja = JsonParser.parseString(Files.readString(jaPath)).getAsJsonObject();

        Set<String> uniqueKeys = new HashSet<>();
        for (TradeSpec s : WashokuVillagerTrades.ALL) {
            String fullKey = s.profession() + "/" + s.level() + "/" + s.key();
            assertTrue(uniqueKeys.add(fullKey), "Duplicate trade key: " + fullKey);
            assertTrue(s.wantCount() >= 1 && s.wantCount() <= 64, "Invalid wantCount: " + fullKey);
            assertTrue(s.giveCount() >= 1 && s.giveCount() <= 64, "Invalid giveCount: " + fullKey);
            assertTrue(s.maxUses() >= 1, "Invalid maxUses: " + fullKey);
            assertTrue(s.xp() >= 1, "Invalid xp: " + fullKey);
            assertKnownItem(ja, s.wantId(), fullKey);
            assertKnownItem(ja, s.giveId(), fullKey);
        }
        assertEquals(WashokuVillagerTrades.ALL.size(), uniqueKeys.size());
    }

    private static void assertKnownItem(JsonObject ja, String id, String context) {
        if (id.startsWith("minecraft:")) {
            return;
        }
        assertTrue(id.startsWith("rice_to_meet_you:"), "Unexpected namespace: " + id + " in " + context);
        String path = id.substring("rice_to_meet_you:".length());
        Path modelPath = findResource("assets/rice_to_meet_you/models/item/" + path + ".json");
        assertTrue(Files.isRegularFile(modelPath),
                "Trade references unregistered item (missing item model): " + id + " in " + context);
    }

    private static Path findResource(String rel) {
        Path cur = Path.of("").toAbsolutePath();
        for (int i = 0; i < 12 && cur != null; i++) {
            Path candidate = cur.resolve("common/src/main/resources").resolve(rel);
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
            cur = cur.getParent();
        }
        throw new IllegalStateException("Resource not found: " + rel);
    }
}
