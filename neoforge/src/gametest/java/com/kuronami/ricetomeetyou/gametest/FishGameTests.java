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
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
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
    public static void squidDropIncludesCookingSquid(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        var squid = helper.spawn(EntityType.SQUID, pos);
        squid.kill();
        ItemStack drop = findDrop(helper, pos, ModItems.RAW_SQUID.get());
        verify(helper, drop != null, "squid did not drop cooking squid meat");
        verify(helper, !drop.has(com.kuronami.ricetomeetyou.register.ModDataComponents.FISH_SIZE),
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
        verify(helper, items.getTag(FishTags.COMMON_RAW_FISH).isPresent(), "common raw fish tag is missing");
        verifyTag(helper, items, FishTags.RAW_TUNA, ModItems.RAW_TUNA.get());
        verifyTag(helper, items, FishTags.RAW_SHRIMP, ModItems.RAW_SHRIMP.get());
        verifyTag(helper, items, FishTags.RAW_BONITO, ModItems.RAW_BONITO.get());
        verifyTag(helper, items, FishTags.COMMON_RAW_FISH, ModItems.RAW_TUNA.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void spawnBiomeTagsAreLoaded(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        verify(helper, biomes.getTag(FishTags.SPAWNS_TUNA).isPresent(), "tuna biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_BONITO).isPresent(), "bonito biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_SHRIMP).isPresent(), "shrimp biome tag is missing");
        verify(helper, biomes.getTag(FishTags.SPAWNS_TUNA).get()
                .contains(biomes.getHolderOrThrow(net.minecraft.world.level.biome.Biomes.DEEP_OCEAN)),
                "deep ocean is not tagged for tuna");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishingAndSquidLootModifiersAreRegistered(GameTestHelper helper) {
        verify(helper, NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS.containsKey(
                ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "fish_size")),
                "fish size loot modifier is not registered");
        verify(helper, NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS.containsKey(
                ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "fishing_catch")),
                "fishing loot modifier is not registered");
        verify(helper, NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS.containsKey(
                ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "squid_meat")),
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
        var table = level.getServer().reloadableRegistries()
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
                if (stack.is(ModItems.RAW_TUNA.get()) || stack.is(ModItems.RAW_SHRIMP.get())
                        || stack.is(ModItems.RAW_BONITO.get())) {
                    mod++;
                    modFishHasSize &= stack.get(com.kuronami.ricetomeetyou.register.ModDataComponents.FISH_SIZE) != null;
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
        verify(helper, FishSizes.data(drop).size() == size, "drop lost the individual size");
        verify(helper, FishSizes.tier(drop) == tier, "drop lost the tier");
        helper.succeed();
    }

    private static void assertBucketRoundTrip(GameTestHelper helper,
                                              net.minecraft.world.entity.EntityType<RiceFish> type,
                                              FishSpecies species, net.minecraft.world.item.Item bucketItem,
                                              float size, FishTier tier) {
        BlockPos pos = new BlockPos(1, 2, 1);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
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
