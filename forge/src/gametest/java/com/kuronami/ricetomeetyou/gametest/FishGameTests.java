package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.fish.FishBucket;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.FishTags;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.register.ModEntities;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.entity.SpawnPlacements;

@GameTestHolder("rice_to_meet_you")
public class FishGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tunaDropCarriesIndividualSize(GameTestHelper helper) {
        assertDrop(helper, ModEntities.TUNA.get(), ModItems.RAW_TUNA.get(), 1.9f, FishTier.LARGE);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shrimpDropCarriesIndividualSize(GameTestHelper helper) {
        assertDrop(helper, ModEntities.SHRIMP.get(), ModItems.RAW_SHRIMP.get(), 0.4f, FishTier.SMALL);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bonitoDropCarriesIndividualSize(GameTestHelper helper) {
        assertDrop(helper, ModEntities.BONITO.get(), ModItems.RAW_BONITO.get(), 1.2f, FishTier.MEDIUM);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void seaBreamDropCarriesIndividualSize(GameTestHelper helper) {
        assertDrop(helper, ModEntities.SEA_BREAM.get(), ModItems.RAW_SEA_BREAM.get(), 1.2f, FishTier.MEDIUM);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mackerelDropCarriesIndividualSize(GameTestHelper helper) {
        assertDrop(helper, ModEntities.MACKEREL.get(), ModItems.RAW_MACKEREL.get(), 1.5f, FishTier.LARGE);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void yellowtailDropCarriesIndividualSize(GameTestHelper helper) {
        assertDrop(helper, ModEntities.YELLOWTAIL.get(), ModItems.RAW_YELLOWTAIL.get(), 1.7f, FishTier.LARGE);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void octopusDropCarriesIndividualSize(GameTestHelper helper) {
        assertDrop(helper, ModEntities.OCTOPUS.get(), ModItems.RAW_OCTOPUS.get(), 0.9f, FishTier.MEDIUM);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void eelDropCarriesIndividualSize(GameTestHelper helper) {
        assertDrop(helper, ModEntities.EEL.get(), ModItems.RAW_EEL.get(), 1.8f, FishTier.LARGE);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tunaBucketKeepsSizeThroughRightClick(GameTestHelper helper) {
        assertBucketRoundTrip(helper, ModEntities.TUNA.get(), FishSpecies.TUNA,
                ModItems.TUNA_BUCKET.get(), 1.8f, FishTier.LARGE);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shrimpBucketKeepsSizeThroughRightClick(GameTestHelper helper) {
        assertBucketRoundTrip(helper, ModEntities.SHRIMP.get(), FishSpecies.SHRIMP,
                ModItems.SHRIMP_BUCKET.get(), 0.8f, FishTier.MEDIUM);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bonitoBucketKeepsSizeThroughRightClick(GameTestHelper helper) {
        assertBucketRoundTrip(helper, ModEntities.BONITO.get(), FishSpecies.BONITO,
                ModItems.BONITO_BUCKET.get(), 1.7f, FishTier.LARGE);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void seaBreamBucketKeepsSizeThroughRightClick(GameTestHelper helper) {
        assertBucketRoundTrip(helper, ModEntities.SEA_BREAM.get(), FishSpecies.SEA_BREAM,
                ModItems.SEA_BREAM_BUCKET.get(), 1.1f, FishTier.MEDIUM);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mackerelBucketKeepsSizeThroughRightClick(GameTestHelper helper) {
        assertBucketRoundTrip(helper, ModEntities.MACKEREL.get(), FishSpecies.MACKEREL,
                ModItems.MACKEREL_BUCKET.get(), 1.6f, FishTier.LARGE);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void yellowtailBucketKeepsSizeThroughRightClick(GameTestHelper helper) {
        assertBucketRoundTrip(helper, ModEntities.YELLOWTAIL.get(), FishSpecies.YELLOWTAIL,
                ModItems.YELLOWTAIL_BUCKET.get(), 1.2f, FishTier.MEDIUM);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void octopusBucketKeepsSizeThroughRightClick(GameTestHelper helper) {
        assertBucketRoundTrip(helper, ModEntities.OCTOPUS.get(), FishSpecies.OCTOPUS,
                ModItems.OCTOPUS_BUCKET.get(), 0.8f, FishTier.MEDIUM);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void eelBucketKeepsSizeThroughRightClick(GameTestHelper helper) {
        assertBucketRoundTrip(helper, ModEntities.EEL.get(), FishSpecies.EEL,
                ModItems.EEL_BUCKET.get(), 0.7f, FishTier.MEDIUM);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void squidDropIncludesCookingSquid(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        var squid = helper.spawn(EntityType.SQUID, pos);
        squid.kill();
        ItemStack drop = findDrop(helper, pos, ModItems.RAW_SQUID.get());
        verify(helper, drop != null, "squid did not drop cooking squid meat");
        verify(helper, !com.kuronami.ricetomeetyou.register.ModDataComponents.has(drop, com.kuronami.ricetomeetyou.register.ModDataComponents.FISH_SIZE),
                "squid meat must not carry a fish size tier");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishTagsIncludeOurFish(GameTestHelper helper) {
        var items = helper.getLevel().registryAccess().registryOrThrow(Registries.ITEM);
        verify(helper, items.getTag(FishTags.RAW_TUNA).isPresent(), "tuna tag is missing");
        verify(helper, items.getTag(FishTags.RAW_SHRIMP).isPresent(), "shrimp tag is missing");
        verify(helper, items.getTag(FishTags.RAW_BONITO).isPresent(), "bonito tag is missing");
        verify(helper, items.getTag(FishTags.RAW_SQUID).isPresent(), "squid tag is missing");
        verify(helper, items.getTag(FishTags.RAW_SEA_BREAM).isPresent(), "sea bream tag is missing");
        verify(helper, items.getTag(FishTags.RAW_MACKEREL).isPresent(), "mackerel tag is missing");
        verify(helper, items.getTag(FishTags.RAW_YELLOWTAIL).isPresent(), "yellowtail tag is missing");
        verify(helper, items.getTag(FishTags.RAW_OCTOPUS).isPresent(), "octopus tag is missing");
        verify(helper, items.getTag(FishTags.RAW_EEL).isPresent(), "eel tag is missing");
        verify(helper, items.getTag(FishTags.COMMON_RAW_FISH).isPresent(), "common raw fish tag is missing");
        verify(helper, items.getTag(FishTags.LIVE_FISH_BUCKETS).isPresent(), "live fish bucket tag is missing");
        verifyTag(helper, items, FishTags.RAW_TUNA, ModItems.RAW_TUNA.get());
        verifyTag(helper, items, FishTags.RAW_SHRIMP, ModItems.RAW_SHRIMP.get());
        verifyTag(helper, items, FishTags.RAW_BONITO, ModItems.RAW_BONITO.get());
        verifyTag(helper, items, FishTags.RAW_SEA_BREAM, ModItems.RAW_SEA_BREAM.get());
        verifyTag(helper, items, FishTags.RAW_MACKEREL, ModItems.RAW_MACKEREL.get());
        verifyTag(helper, items, FishTags.RAW_YELLOWTAIL, ModItems.RAW_YELLOWTAIL.get());
        verifyTag(helper, items, FishTags.RAW_OCTOPUS, ModItems.RAW_OCTOPUS.get());
        verifyTag(helper, items, FishTags.RAW_EEL, ModItems.RAW_EEL.get());
        verifyTag(helper, items, FishTags.COMMON_RAW_FISH, ModItems.RAW_TUNA.get());
        verifyTag(helper, items, FishTags.COMMON_RAW_FISH, ModItems.RAW_SEA_BREAM.get());
        verifyTag(helper, items, FishTags.COMMON_RAW_FISH, ModItems.RAW_MACKEREL.get());
        verifyTag(helper, items, FishTags.COMMON_RAW_FISH, ModItems.RAW_YELLOWTAIL.get());
        verifyTag(helper, items, FishTags.COMMON_RAW_FISH, ModItems.RAW_OCTOPUS.get());
        verifyTag(helper, items, FishTags.COMMON_RAW_FISH, ModItems.RAW_EEL.get());
        verifyTag(helper, items, FishTags.LIVE_FISH_BUCKETS, ModItems.TUNA_BUCKET.get());
        verifyTag(helper, items, FishTags.LIVE_FISH_BUCKETS, ModItems.SEA_BREAM_BUCKET.get());
        verifyTag(helper, items, FishTags.LIVE_FISH_BUCKETS, ModItems.MACKEREL_BUCKET.get());
        verifyTag(helper, items, FishTags.LIVE_FISH_BUCKETS, ModItems.YELLOWTAIL_BUCKET.get());
        verifyTag(helper, items, FishTags.LIVE_FISH_BUCKETS, ModItems.OCTOPUS_BUCKET.get());
        verifyTag(helper, items, FishTags.LIVE_FISH_BUCKETS, ModItems.EEL_BUCKET.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void spawnBiomeTagsAreLoaded(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        verify(helper, biomes.getTag(FishTags.SPAWNS_TUNA).isPresent(), "tuna biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_BONITO).isPresent(), "bonito biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_SHRIMP).isPresent(), "shrimp biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_SEA_BREAM).isPresent(), "sea bream biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_MACKEREL).isPresent(), "mackerel biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_YELLOWTAIL).isPresent(), "yellowtail biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_OCTOPUS).isPresent(), "octopus biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_EEL).isPresent(), "eel biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_TUNA).get()
                .contains(biomes.getHolderOrThrow(net.minecraft.world.level.biome.Biomes.DEEP_OCEAN)),
                "deep ocean is not tagged for tuna");
        verifyBiomeTag(helper, biomes, FishTags.SPAWNS_SEA_BREAM,
                net.minecraft.world.level.biome.Biomes.LUKEWARM_OCEAN,
                net.minecraft.world.level.biome.Biomes.DEEP_LUKEWARM_OCEAN,
                net.minecraft.world.level.biome.Biomes.WARM_OCEAN);
        verifyBiomeTag(helper, biomes, FishTags.SPAWNS_MACKEREL,
                net.minecraft.world.level.biome.Biomes.OCEAN,
                net.minecraft.world.level.biome.Biomes.COLD_OCEAN,
                net.minecraft.world.level.biome.Biomes.DEEP_COLD_OCEAN);
        verifyBiomeTag(helper, biomes, FishTags.SPAWNS_YELLOWTAIL,
                net.minecraft.world.level.biome.Biomes.OCEAN,
                net.minecraft.world.level.biome.Biomes.COLD_OCEAN);
        verifyBiomeTag(helper, biomes, FishTags.SPAWNS_OCTOPUS,
                net.minecraft.world.level.biome.Biomes.WARM_OCEAN,
                net.minecraft.world.level.biome.Biomes.LUKEWARM_OCEAN);
        verifyBiomeTag(helper, biomes, FishTags.SPAWNS_EEL,
                net.minecraft.world.level.biome.Biomes.RIVER);
        helper.succeed();
    }

    /**
     * 各海域の魚種分布を検証する（深い海系にマグロ・カツオ、暖かい/ぬるい海に鯛・エビ・タコ、通常/冷たい海にサバ・ブリ、川にうなぎ）。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ourFishLiveOnlyInTheirDesignedBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var B = new java.util.LinkedHashMap<net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>, java.util.Set<String>>();
        B.put(net.minecraft.world.level.biome.Biomes.OCEAN, java.util.Set.of("mackerel", "yellowtail"));
        B.put(net.minecraft.world.level.biome.Biomes.DEEP_OCEAN, java.util.Set.of("tuna", "bonito"));
        B.put(net.minecraft.world.level.biome.Biomes.LUKEWARM_OCEAN, java.util.Set.of("sea_bream", "shrimp", "octopus"));
        B.put(net.minecraft.world.level.biome.Biomes.DEEP_LUKEWARM_OCEAN, java.util.Set.of("sea_bream", "shrimp", "tuna", "bonito"));
        B.put(net.minecraft.world.level.biome.Biomes.WARM_OCEAN, java.util.Set.of("sea_bream", "shrimp", "octopus"));
        B.put(net.minecraft.world.level.biome.Biomes.COLD_OCEAN, java.util.Set.of("mackerel", "yellowtail"));
        B.put(net.minecraft.world.level.biome.Biomes.DEEP_COLD_OCEAN, java.util.Set.of("mackerel", "tuna"));
        B.put(net.minecraft.world.level.biome.Biomes.FROZEN_OCEAN, java.util.Set.of());
        B.put(net.minecraft.world.level.biome.Biomes.RIVER, java.util.Set.of("eel"));
        StringBuilder wrong = new StringBuilder();
        for (var entry : B.entrySet()) {
            var settings = biomes.getHolderOrThrow(entry.getKey()).value().getMobSettings();
            java.util.Set<String> ours = new java.util.TreeSet<>();
            for (var category : net.minecraft.world.entity.MobCategory.values()) {
                for (var spawner : settings.getMobs(category).unwrap()) {
                    var id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(spawner.type);
                    if (id.getNamespace().equals("rice_to_meet_you")) {
                        ours.add(id.getPath());
                    }
                }
            }
            if (!ours.equals(new java.util.TreeSet<>(entry.getValue()))) {
                wrong.append(entry.getKey().location()).append(" has ").append(ours)
                        .append(" expected ").append(new java.util.TreeSet<>(entry.getValue())).append("; ");
            }
        }
        verify(helper, wrong.isEmpty(), "fish biomes differ from DESIGN: " + wrong);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void newFishSpawnersReachTheirBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.OCEAN,
                ModEntities.MACKEREL.get(), 5, 3, 6);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.COLD_OCEAN,
                ModEntities.MACKEREL.get(), 5, 3, 6);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.DEEP_COLD_OCEAN,
                ModEntities.MACKEREL.get(), 5, 3, 6);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.OCEAN,
                ModEntities.YELLOWTAIL.get(), 3, 1, 2);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.COLD_OCEAN,
                ModEntities.YELLOWTAIL.get(), 3, 1, 2);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.LUKEWARM_OCEAN,
                ModEntities.SEA_BREAM.get(), 7, 1, 3);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.DEEP_LUKEWARM_OCEAN,
                ModEntities.SEA_BREAM.get(), 7, 1, 3);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.WARM_OCEAN,
                ModEntities.SEA_BREAM.get(), 7, 1, 3);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.WARM_OCEAN,
                ModEntities.SHRIMP.get(), 8, 2, 4);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.WARM_OCEAN,
                ModEntities.OCTOPUS.get(), 6, 1, 2);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.LUKEWARM_OCEAN,
                ModEntities.OCTOPUS.get(), 6, 1, 2);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.DEEP_COLD_OCEAN,
                ModEntities.TUNA.get(), 2, 1, 2);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.DEEP_LUKEWARM_OCEAN,
                ModEntities.TUNA.get(), 2, 1, 2);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.DEEP_LUKEWARM_OCEAN,
                ModEntities.BONITO.get(), 6, 1, 2);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.RIVER,
                ModEntities.EEL.get(), 4, 1, 2);
        verifySpawner(helper, biomes, net.minecraft.world.level.biome.Biomes.PLAINS,
                ModEntities.WAGYU.get(), 6, 2, 3);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishingAndSquidLootModifiersAreRegistered(GameTestHelper helper) {
        verify(helper, ForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS.get().containsKey(
                new ResourceLocation("rice_to_meet_you", "fish_size")),
                "fish size loot modifier is not registered");
        verify(helper, ForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS.get().containsKey(
                new ResourceLocation("rice_to_meet_you", "fishing_catch")),
                "fishing loot modifier is not registered");
        verify(helper, ForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS.get().containsKey(
                new ResourceLocation("rice_to_meet_you", "squid_meat")),
                "squid loot modifier is not registered");
        helper.succeed();
    }

    /**
     * Rolls the real fishing table through LootTable.getRandomItems, the path that runs global
     * loot modifiers. A registration check alone missed that the modifier never matched.
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishingTableCatchesModFishAndKeepsVanillaFish(GameTestHelper helper) {
        var level = helper.getLevel();
        var table = level.getServer().getLootData()
                .getLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.FISHING);
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,
                        Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL,
                        new ItemStack(Items.FISHING_ROD))
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.FISHING);
        int mod = 0;
        int vanilla = 0;
        boolean modFishHasSize = true;
        for (int i = 0; i < 600; i++) {
            for (ItemStack stack : table.getRandomItems(params, 1000L + i)) {
                if (FishSpecies.forFishItem(stack.getItem()).isPresent()) {
                    mod++;
                    modFishHasSize &= com.kuronami.ricetomeetyou.register.ModDataComponents.get(stack, com.kuronami.ricetomeetyou.register.ModDataComponents.FISH_SIZE) != null;
                } else if (stack.is(Items.COD) || stack.is(Items.SALMON)) {
                    vanilla++;
                }
            }
        }
        verify(helper, mod > 0, "fishing never caught a mod fish in 600 casts");
        verify(helper, vanilla > mod, "mod fish pushed out vanilla cod and salmon: mod=" + mod + " vanilla=" + vanilla);
        verify(helper, modFishHasSize, "a fished mod fish had no size");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishHaveWaterSpawnPlacements(GameTestHelper helper) {
        verify(helper, SpawnPlacements.getPlacementType(ModEntities.TUNA.get()) != null,
                "tuna has no spawn placement");
        verify(helper, SpawnPlacements.getPlacementType(ModEntities.SHRIMP.get()) != null,
                "shrimp has no spawn placement");
        verify(helper, SpawnPlacements.getPlacementType(ModEntities.BONITO.get()) != null,
                "bonito has no spawn placement");
        verify(helper, SpawnPlacements.getPlacementType(ModEntities.SEA_BREAM.get()) != null,
                "sea bream has no spawn placement");
        verify(helper, SpawnPlacements.getPlacementType(ModEntities.MACKEREL.get()) != null,
                "mackerel has no spawn placement");
        verify(helper, SpawnPlacements.getPlacementType(ModEntities.YELLOWTAIL.get()) != null,
                "yellowtail has no spawn placement");
        verify(helper, SpawnPlacements.getPlacementType(ModEntities.OCTOPUS.get()) != null,
                "octopus has no spawn placement");
        verify(helper, SpawnPlacements.getPlacementType(ModEntities.EEL.get()) != null,
                "eel has no spawn placement");
        helper.succeed();
    }

    private static void verifyBiomeTag(GameTestHelper helper,
                                       net.minecraft.core.Registry<net.minecraft.world.level.biome.Biome> biomes,
                                       net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome> tag,
                                       net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>... expected) {
        var holderSet = biomes.getTag(tag);
        verify(helper, holderSet.isPresent(), "biome tag " + tag.location() + " is missing");
        for (var key : expected) {
            verify(helper, holderSet.get().contains(biomes.getHolderOrThrow(key)),
                    "biome " + key.location() + " is not in tag " + tag.location());
        }
    }

    private static void verifySpawner(GameTestHelper helper,
                                      net.minecraft.core.Registry<net.minecraft.world.level.biome.Biome> biomes,
                                      net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> biomeKey,
                                      net.minecraft.world.entity.EntityType<?> type,
                                      int weight, int minCount, int maxCount) {
        var category = type.getCategory();
        var spawners = biomes.getHolderOrThrow(biomeKey).value().getMobSettings()
                .getMobs(category).unwrap();
        net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData found = null;
        for (var spawner : spawners) {
            if (spawner.type == type) {
                found = spawner;
            }
        }
        if (found == null) {
            StringBuilder present = new StringBuilder();
            for (var spawner : spawners) {
                present.append(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(spawner.type)).append(' ');
            }
            var modifiers = helper.getLevel().registryAccess()
                    .registryOrThrow(ForgeRegistries.Keys.BIOME_MODIFIERS);
            helper.fail(type.toShortString() + " has no " + category + " spawner in " + biomeKey.location()
                    + " | " + category + ": [" + present + "]"
                    + " | categories: " + biomes.getHolderOrThrow(biomeKey).value().getMobSettings().getSpawnerTypes()
                    + " | our biome modifiers: " + modifiers.keySet().stream()
                    .filter(key -> key.getNamespace().equals("rice_to_meet_you")).toList());
        }
        verify(helper, found.getWeight().asInt() == weight,
                type.toShortString() + " weight in " + biomeKey.location() + " is " + found.getWeight().asInt());
        verify(helper, found.minCount == minCount,
                type.toShortString() + " minCount in " + biomeKey.location() + " is " + found.minCount);
        verify(helper, found.maxCount == maxCount,
                type.toShortString() + " maxCount in " + biomeKey.location() + " is " + found.maxCount);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vanillaSalmonStacksWithoutSizeAndModFishStacksByTier(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        var salmon = helper.spawn(EntityType.SALMON, pos);
        salmon.kill();
        ItemStack vanillaDrop = findDrop(helper, pos, Items.SALMON);
        verify(helper, vanillaDrop != null, "vanilla salmon dropped nothing");
        verify(helper, !com.kuronami.ricetomeetyou.register.ModDataComponents.has(
                vanillaDrop, com.kuronami.ricetomeetyou.register.ModDataComponents.FISH_SIZE),
                "vanilla salmon drop must not carry FISH_SIZE component");
        verify(helper, ItemStack.isSameItemSameTags(vanillaDrop, new ItemStack(Items.SALMON)),
                "vanilla salmon drop must stack with plain vanilla salmon");

        ItemStack modA = FishSpecies.MACKEREL.fishStack(new FishSizeData(0.82f, FishTier.MEDIUM));
        ItemStack modB = FishSpecies.MACKEREL.fishStack(new FishSizeData(1.27f, FishTier.MEDIUM));
        ItemStack modLarge = FishSpecies.MACKEREL.fishStack(new FishSizeData(1.72f, FishTier.LARGE));
        verify(helper, ItemStack.isSameItemSameTags(modA, modB),
                "same-tier mod fish drops must stack: " + FishSizes.data(modA) + " vs " + FishSizes.data(modB));
        verify(helper, !ItemStack.isSameItemSameTags(modA, modLarge),
                "different-tier mod fish must stay distinct");
        helper.succeed();
    }

    private static void assertDrop(GameTestHelper helper, net.minecraft.world.entity.EntityType<RiceFish> type,
                                   net.minecraft.world.item.Item expected, float size, FishTier tier) {
        BlockPos pos = new BlockPos(1, 2, 1);
        RiceFish fish = helper.spawn(type, pos);
        fish.setSizeData(new FishSizeData(size, tier));
        fish.kill();
        ItemStack drop = findDrop(helper, pos, expected);
        verify(helper, drop != null, "fish did not drop " + expected);
        float expectedCanonical = com.kuronami.ricetomeetyou.fish.FishSizeRules.canonicalSize(
                tier, com.kuronami.ricetomeetyou.fish.FishParams.get());
        verify(helper, FishSizes.data(drop).size() == expectedCanonical,
                "drop did not normalize to canonical tier size: got " + FishSizes.data(drop).size() + " expected " + expectedCanonical);
        verify(helper, FishSizes.tier(drop) == tier, "drop lost the tier");
        helper.succeed();
    }

    private static void assertBucketRoundTrip(GameTestHelper helper,
                                              net.minecraft.world.entity.EntityType<RiceFish> type,
                                              FishSpecies species, net.minecraft.world.item.Item bucketItem,
                                              float size, FishTier tier) {
        BlockPos pos = new BlockPos(1, 2, 1);
        Player player = helper.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        RiceFish fish = helper.spawn(type, pos);
        fish.setSizeData(new FishSizeData(size, tier));

        fish.interact(player, InteractionHand.MAIN_HAND);
        ItemStack bucket = player.getItemInHand(InteractionHand.MAIN_HAND);
        verify(helper, bucket.getItem() == bucketItem, "right click did not produce the fish bucket");
        verify(helper, FishBucket.stored(bucket).size() == size, "bucket lost the individual size");
        verify(helper, FishBucket.stored(bucket).tier() == tier, "bucket lost the tier");

        BlockPos absolute = helper.absolutePos(pos);
        helper.setBlock(pos, Blocks.WATER);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
        UseOnContext context = new UseOnContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, bucket, hit);
        bucket.getItem().useOn(context);

        RiceFish released = null;
        for (RiceFish candidate : helper.getLevel().getEntitiesOfClass(RiceFish.class,
                new AABB(absolute).inflate(3))) {
            if (candidate.species() == species) {
                released = candidate;
            }
        }
        verify(helper, released != null, "placing the bucket did not release the fish");
        verify(helper, released.sizeData().size() == size, "released fish lost the individual size");
        verify(helper, released.sizeData().tier() == tier, "released fish lost the tier");
        helper.succeed();
    }

    private static ItemStack findDrop(GameTestHelper helper, BlockPos pos, net.minecraft.world.item.Item expected) {
        BlockPos absolute = helper.absolutePos(pos);
        for (ItemEntity entity : helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(absolute).inflate(4))) {
            if (entity.getItem().is(expected)) {
                return entity.getItem();
            }
        }
        return null;
    }

    private static void verifyTag(GameTestHelper helper,
                                  net.minecraft.core.Registry<net.minecraft.world.item.Item> items,
                                  net.minecraft.tags.TagKey<net.minecraft.world.item.Item> tag,
                                  net.minecraft.world.item.Item item) {
        verify(helper, items.getTag(tag).get().contains(items.wrapAsHolder(item)),
                "item " + item + " is not in tag " + tag.location());
    }

    private static void verify(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
