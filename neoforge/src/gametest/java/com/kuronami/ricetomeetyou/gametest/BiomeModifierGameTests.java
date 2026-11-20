package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 生成定義（魚の湧き・野生作物・アマノリ）が NeoForge に読み込まれていることを確かめる。
 * 2026-11-20 まで置き場所が worldgen/biome_modifier で、13件とも読み込まれず何も生成されていなかった。
 */
@GameTestHolder("rice_to_meet_you")
public class BiomeModifierGameTests {

    private static final List<String> EXPECTED = List.of(
            "add_tuna_spawns", "add_shrimp_spawns", "add_bonito_spawns",
            "add_sea_bream_spawns", "add_mackerel_spawns", "add_yellowtail_spawns",
            "add_octopus_spawns", "add_eel_spawns",
            "add_amanori",
            "add_sea_urchin", "add_scallop", "add_clam_shallow", "add_clam_dry",
            "add_wild_adzuki", "add_wild_cabbage", "add_wild_daikon", "add_wild_ginger", "add_wild_rice",
            "add_wild_scallion", "add_wild_soybean", "add_wild_tea", "add_wild_wasabi",
            "add_wild_chili", "add_wagyu_spawns");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyBiomeModifierIsLoaded(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().registryOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
        List<String> missing = new ArrayList<>();
        for (String name : EXPECTED) {
            if (!registry.containsKey(ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", name))) {
                missing.add(name);
            }
        }
        if (!missing.isEmpty()) {
            helper.fail("biome modifiers not loaded: " + missing);
            return;
        }
        helper.succeed();
    }
}
