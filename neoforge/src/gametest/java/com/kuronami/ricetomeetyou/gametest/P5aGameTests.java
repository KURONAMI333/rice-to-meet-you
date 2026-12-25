package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@GameTestHolder("rice_to_meet_you")
public class P5aGameTests {

    private static final String MOD = "rice_to_meet_you";

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void strawberryPlantGrowHarvest(GameTestHelper helper) {
        BlockPos plant = new BlockPos(1, 1, 1);
        helper.setBlock(new BlockPos(1, 0, 1), Blocks.FARMLAND);
        helper.setBlock(plant, ModCrops.BLOCKS.get("strawberry").get().defaultBlockState()
                .setValue(BlockStateProperties.AGE_3, 0));
        BlockPos absolute = helper.absolutePos(plant);
        var crop = (net.minecraft.world.level.block.CropBlock) ModCrops.BLOCKS.get("strawberry").get();
        for (int i = 0; i < 3; i++) {
            crop.growCrops(helper.getLevel(), absolute, helper.getLevel().getBlockState(absolute));
        }
        check(helper, helper.getBlockState(plant).getValue(BlockStateProperties.AGE_3) == 3,
                "strawberry did not reach full age");
        List<ItemStack> drops = Block.getDrops(helper.getLevel().getBlockState(absolute),
                helper.getLevel(), absolute, null);
        check(helper, drops.stream().anyMatch(s -> s.is(ModCrops.produce("strawberry").asItem())),
                "strawberry crop did not drop fruit: " + drops);
        check(helper, drops.stream().anyMatch(s -> s.is(ModCrops.seed("strawberry").asItem())),
                "strawberry crop did not drop seeds: " + drops);
        check(helper, ModCrops.produce("strawberry").asItem().getDefaultInstance().getFoodProperties(null) != null,
                "strawberry fruit is not edible");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tengusaGrowsOnRockUnderwaterOnly(GameTestHelper helper) {
        BlockPos rock = new BlockPos(1, 1, 1);
        BlockPos above = rock.above();
        var wet = ModBlocks.TENGUSA.get().defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true);
        helper.setBlock(rock, Blocks.STONE);
        helper.setBlock(above, Blocks.WATER);
        check(helper, wet.canSurvive(helper.getLevel(), helper.absolutePos(above)),
                "tengusa should survive on stone in water");
        helper.setBlock(above, wet);
        var drops = Block.getDrops(helper.getBlockState(above), helper.getLevel(),
                helper.absolutePos(above), null);
        check(helper, drops.stream().anyMatch(s -> s.is(ModItems.TENGUSA.get())),
                "breaking tengusa should drop tengusa");
        helper.setBlock(rock, Blocks.SAND);
        check(helper, wet.canSurvive(helper.getLevel(), helper.absolutePos(above)),
                "tengusa should survive on sand in water");
        helper.setBlock(rock, Blocks.DIRT);
        check(helper, !wet.canSurvive(helper.getLevel(), helper.absolutePos(above)),
                "tengusa should not survive on dirt");
        helper.setBlock(rock, Blocks.STONE);
        var dry = ModBlocks.TENGUSA.get().defaultBlockState();
        check(helper, !dry.canSurvive(helper.getLevel(), helper.absolutePos(above)),
                "tengusa should not survive in air");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wakameIsTwoToFourBlocksTall(GameTestHelper helper) {
        var features = helper.getLevel().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        var feature = features.get(rl("wakame"));
        check(helper, feature != null, "wakame configured feature is not registered");
        check(helper, feature.config() instanceof BlockColumnConfiguration,
                "wakame should be a block column, got " + feature.config().getClass().getSimpleName());
        var layer = ((BlockColumnConfiguration) feature.config()).layers().get(0);
        check(helper, layer.height() instanceof UniformInt, "wakame height should be a uniform int provider");
        var uniform = (UniformInt) layer.height();
        check(helper, uniform.getMinValue() == 2 && uniform.getMaxValue() == 4,
                "wakame height should be 2-4, got " + uniform.getMinValue() + "-" + uniform.getMaxValue());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void p5PlacedFeaturesAreRegistered(GameTestHelper helper) {
        var placed = helper.getLevel().registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        for (String name : List.of("wakame", "tengusa", "kelp_cold_reduced", "kelp_normal_reduced",
                "wild_strawberry")) {
            check(helper, placed.containsKey(rl(name)), "missing placed feature: " + name);
        }
        var configured = helper.getLevel().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        for (String name : List.of("wakame", "tengusa", "tengusa_patch", "wild_strawberry")) {
            check(helper, configured.containsKey(rl(name)), "missing configured feature: " + name);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kelpRemovalBiomeModifiersAreRegistered(GameTestHelper helper) {
        var modifiers = helper.getLevel().registryAccess().registryOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
        for (String name : List.of("remove_vanilla_kelp_cold", "remove_vanilla_kelp_warm",
                "add_kelp_cold_reduced", "add_kelp_normal_reduced", "add_tengusa",
                "add_wild_strawberry", "add_wakame")) {
            check(helper, modifiers.containsKey(rl(name)), "missing biome modifier: " + name);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kelpRemovalTargetsOnlyAssignedBiomes(GameTestHelper helper) {
        // 深い海（deep_*）はバニラのコンブのまま（DESIGN l.882「深い海の底はコンブのまま」）。浅い海だけ置き換える。
        assertBiomes(helper, "vanilla_kelp_cold_shores", Set.of("minecraft:cold_ocean", "minecraft:ocean"));
        assertBiomes(helper, "vanilla_kelp_warm_shores", Set.of());
        assertBiomes(helper, "wakame_shores", Set.of("minecraft:cold_ocean", "minecraft:ocean", "minecraft:lukewarm_ocean"));
        assertBiomes(helper, "tengusa_shores", Set.of("minecraft:ocean", "minecraft:lukewarm_ocean"));
        assertBiomes(helper, "wild_strawberry", Set.of("minecraft:flower_forest", "minecraft:meadow", "minecraft:forest"));
        helper.succeed();
    }

    private static void assertBiomes(GameTestHelper helper, String path, Set<String> expected) {
        TagKey<Biome> tag = TagKey.create(Registries.BIOME, rl(path));
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getTag(tag);
        check(helper, biomes.isPresent(), "missing biome tag: " + path);
        Set<String> actual = biomes.get().stream()
                .map(holder -> holder.unwrapKey().map(key -> key.location().toString()).orElse(""))
                .collect(Collectors.toSet());
        check(helper, actual.equals(expected), "biome tag " + path + " = " + actual + ", expected " + expected);
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD, path);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
