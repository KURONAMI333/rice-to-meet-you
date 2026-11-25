package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 生成定義（魚の湧き・野生作物・アマノリ）が Forge に読み込まれていることを確かめる。
 * 2026-11-20 まで置き場所が worldgen/biome_modifier で、13件とも読み込まれず何も生成されていなかった。
 *
 * <p>0.7 で各 biome modifier の {@code biomes} を「こちらのタグ OR（共通タグ AND バニラでない）」へ広げた。
 * 広げた分が他MODのバイオームだけに効き、バニラのバイオームの出現場所が変わっていないことを下の2本で確かめる。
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

    private static final ResourceLocation VANILLA_OVERWORLD_ID =
            new ResourceLocation("rice_to_meet_you", "vanilla_overworld");

    /**
     * 各 biome modifier が元から使っていたタグ。共通タグを足す前の「効くバイオーム」はこのタグの中身だけだった。
     * バニラのバイオームでは、足した後もこのタグの中身と一致しなければならない。
     */
    private static final Map<String, String> BASE_TAGS = new LinkedHashMap<>();

    static {
        BASE_TAGS.put("add_amanori", "rice_to_meet_you:amanori_shores");
        BASE_TAGS.put("add_bonito_spawns", "rice_to_meet_you:spawns_bonito");
        BASE_TAGS.put("add_tuna_spawns", "rice_to_meet_you:spawns_tuna");
        BASE_TAGS.put("add_eel_spawns", "rice_to_meet_you:spawns_eel");
        BASE_TAGS.put("add_wild_wasabi", "rice_to_meet_you:wild_wasabi");
        BASE_TAGS.put("add_clam_dry", "minecraft:is_beach");
        BASE_TAGS.put("add_clam_shallow", "minecraft:is_beach");
        BASE_TAGS.put("add_scallop", "minecraft:is_ocean");
        BASE_TAGS.put("add_sea_urchin", "minecraft:is_ocean");
        BASE_TAGS.put("add_mackerel_spawns", "rice_to_meet_you:spawns_mackerel");
        BASE_TAGS.put("add_wakame", "rice_to_meet_you:wakame_shores");
        BASE_TAGS.put("add_octopus_spawns", "rice_to_meet_you:spawns_octopus");
        BASE_TAGS.put("add_sea_bream_spawns", "rice_to_meet_you:spawns_sea_bream");
        BASE_TAGS.put("add_shrimp_spawns", "rice_to_meet_you:spawns_shrimp");
        BASE_TAGS.put("add_tengusa", "rice_to_meet_you:tengusa_shores");
        BASE_TAGS.put("add_yellowtail_spawns", "rice_to_meet_you:spawns_yellowtail");
        BASE_TAGS.put("add_wagyu_spawns", "rice_to_meet_you:spawns_wagyu");
        BASE_TAGS.put("add_wild_adzuki", "rice_to_meet_you:wild_adzuki");
        BASE_TAGS.put("add_wild_buckwheat", "rice_to_meet_you:wild_buckwheat");
        BASE_TAGS.put("add_wild_cabbage", "rice_to_meet_you:wild_cabbage");
        BASE_TAGS.put("add_wild_chili", "rice_to_meet_you:wild_chili");
        BASE_TAGS.put("add_wild_daikon", "rice_to_meet_you:wild_daikon");
        BASE_TAGS.put("add_wild_garlic", "rice_to_meet_you:wild_garlic");
        BASE_TAGS.put("add_wild_ginger", "rice_to_meet_you:wild_ginger");
        BASE_TAGS.put("add_wild_onion", "rice_to_meet_you:wild_onion");
        BASE_TAGS.put("add_wild_scallion", "rice_to_meet_you:wild_scallion");
        BASE_TAGS.put("add_wild_soybean", "rice_to_meet_you:wild_soybean");
        BASE_TAGS.put("add_wild_rice", "rice_to_meet_you:wild_rice");
        BASE_TAGS.put("add_wild_strawberry", "rice_to_meet_you:wild_strawberry");
        BASE_TAGS.put("add_wild_tea", "rice_to_meet_you:wild_tea");
        BASE_TAGS.put("add_kelp_cold_reduced", "rice_to_meet_you:cold_ocean_shores");
        BASE_TAGS.put("add_kelp_normal_reduced", "rice_to_meet_you:normal_ocean_shores");
        BASE_TAGS.put("remove_vanilla_kelp_cold", "rice_to_meet_you:vanilla_kelp_cold_shores");
        BASE_TAGS.put("remove_vanilla_kelp_warm", "rice_to_meet_you:vanilla_kelp_warm_shores");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyBiomeModifierIsLoaded(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().registryOrThrow(ForgeRegistries.Keys.BIOME_MODIFIERS);
        List<String> missing = new ArrayList<>();
        for (String name : EXPECTED) {
            if (!registry.containsKey(new ResourceLocation("rice_to_meet_you", name))) {
                missing.add(name);
            }
        }
        if (!missing.isEmpty()) {
            helper.fail("biome modifiers not loaded: " + missing);
            return;
        }
        helper.succeed();
    }

    /**
     * バニラのバイオーム（オーバーワールド・ネザー・エンドの全部）に対して、各 biome modifier が効くかどうかが
     * 共通タグを足す前と同じであること。共通タグをバニラ除外なしで直接つなぐと、バニラの海・森にまで増える。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vanillaBiomeTargetsAreUnchanged(GameTestHelper helper) {
        Registry<Biome> biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        Registry<BiomeModifier> modifiers =
                helper.getLevel().registryAccess().registryOrThrow(ForgeRegistries.Keys.BIOME_MODIFIERS);

        List<String> problems = new ArrayList<>();

        // vanilla_overworld は「バニラのオーバーワールド」の一覧そのもの。抜けがあるとそのバイオームが
        // 他MOD扱いになり、共通タグ経由で生成物が増える。
        TagKey<Biome> listed = TagKey.create(Registries.BIOME, VANILLA_OVERWORLD_ID);
        TagKey<Biome> overworldTag = TagKey.create(Registries.BIOME, new ResourceLocation("minecraft", "is_overworld"));
        Set<String> listedIds = tagIds(biomes, listed);
        Set<String> overworldIds = tagIds(biomes, overworldTag);
        if (!listedIds.equals(overworldIds)) {
            Set<String> missing = new TreeSet<>(overworldIds);
            missing.removeAll(listedIds);
            Set<String> extra = new TreeSet<>(listedIds);
            extra.removeAll(overworldIds);
            problems.add("vanilla_overworld does not match #minecraft:is_overworld (missing " + missing + ", extra " + extra + ")");
        }

        for (Map.Entry<String, String> entry : BASE_TAGS.entrySet()) {
            String name = entry.getKey();
            ResourceLocation id = new ResourceLocation("rice_to_meet_you", name);
            BiomeModifier modifier = modifiers.get(id);
            if (modifier == null) {
                problems.add(name + ": biome modifier is not loaded");
                continue;
            }
            HolderSet<Biome> actual = biomesOf(modifier);
            if (actual == null) {
                problems.add(name + ": biome modifier has no readable biomes holder set");
                continue;
            }
            HolderSet<Biome> expected = tagSet(biomes, TagKey.create(Registries.BIOME, new ResourceLocation(entry.getValue())));
            if (expected == null) {
                problems.add(name + ": tag " + entry.getValue() + " is not loaded");
                continue;
            }
            for (Holder<Biome> biome : biomes.holders().toList()) {
                ResourceLocation biomeId = biome.unwrapKey().map(ResourceKey::location).orElse(null);
                if (biomeId == null || !biomeId.getNamespace().equals("minecraft")) {
                    continue;
                }
                boolean want = expected.contains(biome);
                boolean got = actual.contains(biome);
                if (want != got) {
                    problems.add(name + " " + biomeId + " (before " + want + ", now " + got + ")");
                }
            }
        }

        if (!problems.isEmpty()) {
            helper.fail("vanilla biomes changed where this mod generates: " + problems);
            return;
        }
        helper.succeed();
    }

    /**
     * 共通タグにだけ入っているバイオームは拾い、そのバイオームがバニラの一覧にも入っている場合は拾わないこと。
     * 1.20.1 は c: の慣習タグを供給しないため、慣習タグは rice_to_meet_you:is_* へ展開してある。
     * 検証用に {@code rice_to_meet_you_gametest:deep_ocean_probe}（deep_ocean の写し）を rice_to_meet_you:is_deep_ocean へ足してある。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void commonTagOnlyBiomeIsPickedUp(GameTestHelper helper) {
        Registry<Biome> biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        Registry<BiomeModifier> modifiers =
                helper.getLevel().registryAccess().registryOrThrow(ForgeRegistries.Keys.BIOME_MODIFIERS);

        ResourceKey<Biome> probeKey = ResourceKey.create(Registries.BIOME,
                new ResourceLocation("rice_to_meet_you_gametest", "deep_ocean_probe"));
        if (biomes.getHolder(probeKey).isEmpty()) {
            helper.fail("the gametest probe biome rice_to_meet_you_gametest:deep_ocean_probe is not registered");
            return;
        }
        Holder<Biome> probe = biomes.getHolderOrThrow(probeKey);
        Holder<Biome> deepFrozenOcean = biomes.getHolderOrThrow(Biomes.DEEP_FROZEN_OCEAN);

        HolderSet<Biome> vanillaOverworld = tagSet(biomes, TagKey.create(Registries.BIOME, VANILLA_OVERWORLD_ID));
        HolderSet<Biome> deepOcean = tagSet(biomes, TagKey.create(Registries.BIOME,
                new ResourceLocation("rice_to_meet_you", "is_deep_ocean")));
        if (vanillaOverworld == null || deepOcean == null) {
            helper.fail("vanilla_overworld or rice_to_meet_you:is_deep_ocean is not loaded");
            return;
        }
        helper.assertTrue(!vanillaOverworld.contains(probe), "the probe biome must not count as a vanilla biome");
        helper.assertTrue(deepOcean.contains(probe), "rice_to_meet_you:is_deep_ocean should hold the probe biome");
        helper.assertTrue(deepOcean.contains(deepFrozenOcean), "rice_to_meet_you:is_deep_ocean should still hold minecraft:deep_frozen_ocean");

        var modifier = modifiers.get(new ResourceLocation("rice_to_meet_you", "add_tuna_spawns"));
        HolderSet<Biome> tuna = modifier == null ? null : biomesOf(modifier);
        if (tuna == null) {
            helper.fail("add_tuna_spawns has no readable biomes holder set");
            return;
        }
        helper.assertTrue(tuna.contains(probe), "a biome claimed only by rice_to_meet_you:is_deep_ocean should get tuna");
        helper.assertTrue(!tuna.contains(deepFrozenOcean), "a vanilla deep ocean biome should not get tuna");
        helper.succeed();
    }

    private static HolderSet<Biome> biomesOf(BiomeModifier modifier) {
        if (modifier instanceof ForgeBiomeModifiers.AddFeaturesBiomeModifier addFeatures) {
            return addFeatures.biomes();
        }
        if (modifier instanceof ForgeBiomeModifiers.AddSpawnsBiomeModifier addSpawns) {
            return addSpawns.biomes();
        }
        if (modifier instanceof ForgeBiomeModifiers.RemoveFeaturesBiomeModifier removeFeatures) {
            return removeFeatures.biomes();
        }
        return null;
    }

    private static HolderSet<Biome> tagSet(Registry<Biome> biomes, TagKey<Biome> tag) {
        return biomes.getTag(tag).orElse(null);
    }

    private static Set<String> tagIds(Registry<Biome> biomes, TagKey<Biome> tag) {
        Set<String> ids = new TreeSet<>();
        HolderSet<Biome> set = tagSet(biomes, tag);
        if (set == null) {
            return ids;
        }
        for (Holder<Biome> holder : set) {
            holder.unwrapKey().map(ResourceKey::location).ifPresent(location -> ids.add(location.toString()));
        }
        return ids;
    }
}
