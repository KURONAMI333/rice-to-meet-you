package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.Optional;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.prep.TableItemDrop;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.village.ModVillagers;
import com.kuronami.ricetomeetyou.village.VillageFarmSavedData;
import com.kuronami.ricetomeetyou.village.VillageFarmWorldHook;
import com.kuronami.ricetomeetyou.world.ModCrops;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 村の料理人POI・職業・取引、調理台前方ポップドロップ、村畑変換フックの統合GameTest（NeoForge 1.21.1）。 */
@GameTestHolder("rice_to_meet_you")
public class VillageIntegrationGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void washokuChefPoiAndProfessionRegistered(GameTestHelper helper) {
        Optional<Holder<PoiType>> poi = PoiTypes.forState(ModBlocks.PREP_TABLE.get().defaultBlockState());
        helper.assertTrue(poi.isPresent(), "prep_table has no registered POI type");
        helper.assertTrue(poi.get().is(ModVillagers.WASHOKU_CHEF_POI_KEY),
                "prep_table POI does not match WASHOKU_CHEF_POI_KEY");
        helper.assertTrue(poi.get().is(PoiTypeTags.ACQUIRABLE_JOB_SITE),
                "washoku_chef POI is not in ACQUIRABLE_JOB_SITE tag");

        ResourceLocation expected = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, ModVillagers.CHEF_ID);
        ResourceLocation actual = BuiltInRegistries.VILLAGER_PROFESSION.getKey(ModVillagers.WASHOKU_CHEF.get());
        helper.assertTrue(expected.equals(actual), "unexpected washoku_chef profession key: " + actual);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void washokuChefTradesAllFiveLevelsResolve(GameTestHelper helper) {
        Int2ObjectMap<VillagerTrades.ItemListing[]> trades =
                VillagerTrades.TRADES.get(ModVillagers.WASHOKU_CHEF.get());
        helper.assertTrue(trades != null, "washoku_chef has no entry in VillagerTrades.TRADES");

        ServerLevel level = helper.getLevel();
        Villager villager = createVillager(helper, level);
        for (int tradeLevel = 1; tradeLevel <= 5; tradeLevel++) {
            VillagerTrades.ItemListing[] listings = trades.get(tradeLevel);
            helper.assertTrue(listings != null && listings.length > 0,
                    "washoku_chef missing trades at level " + tradeLevel);
            for (VillagerTrades.ItemListing listing : listings) {
                MerchantOffer offer = listing.getOffer(villager, level.getRandom());
                helper.assertTrue(offer != null, "washoku_chef trade returned null offer at level " + tradeLevel);
                helper.assertTrue(!offer.getResult().isEmpty(),
                        "washoku_chef trade returned empty result at level " + tradeLevel);
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void existingProfessionsKeepVanillaAndAddWashokuTrades(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Villager villager = createVillager(helper, level);
        assertExistingProfessionTrades(helper, villager, level, VillagerProfession.FARMER, 5);
        assertExistingProfessionTrades(helper, villager, level, VillagerProfession.FISHERMAN, 4);
        assertExistingProfessionTrades(helper, villager, level, VillagerProfession.BUTCHER, 4);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tableItemDropPopsAboveAndTowardFront(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        BlockState state = ModBlocks.PREP_TABLE.get().defaultBlockState();
        helper.setBlock(pos, state);

        ServerLevel level = helper.getLevel();
        BlockPos absPos = helper.absolutePos(pos);
        AABB searchBox = new AABB(absPos).inflate(2.0D);
        for (ItemEntity existing : level.getEntitiesOfClass(ItemEntity.class, searchBox)) {
            existing.discard();
        }

        TableItemDrop.popTowardFront(level, absPos, state, new ItemStack(ModItems.SALT_ONIGIRI.get()));

        List<ItemEntity> spawned = level.getEntitiesOfClass(ItemEntity.class, searchBox,
                entity -> entity.getItem().is(ModItems.SALT_ONIGIRI.get()));
        helper.assertTrue(!spawned.isEmpty(), "popTowardFront did not spawn salt_onigiri ItemEntity");

        ItemEntity drop = spawned.get(0);
        helper.assertTrue(drop.getY() >= absPos.getY() + 0.95D,
                "expected drop y >= " + (absPos.getY() + 0.95D) + ", got " + drop.getY());

        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        double offsetX = drop.getX() - (absPos.getX() + 0.5D);
        double offsetZ = drop.getZ() - (absPos.getZ() + 0.5D);
        double dot = offsetX * facing.getStepX() + offsetZ * facing.getStepZ();
        helper.assertTrue(dot > 0.1D,
                "expected positive horizontal dot product along " + facing + ", got " + dot);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void villageFarmHookIgnoresNonVanillaCropsAndSavesProcessedChunk(GameTestHelper helper) {
        helper.assertTrue(VillageFarmWorldHook.isVanillaVillageCrop(Blocks.WHEAT.defaultBlockState()),
                "WHEAT should be recognized as vanilla village crop");
        helper.assertTrue(VillageFarmWorldHook.isVanillaVillageCrop(Blocks.CARROTS.defaultBlockState()),
                "CARROTS should be recognized as vanilla village crop");
        helper.assertTrue(VillageFarmWorldHook.isVanillaVillageCrop(Blocks.POTATOES.defaultBlockState()),
                "POTATOES should be recognized as vanilla village crop");
        helper.assertTrue(VillageFarmWorldHook.isVanillaVillageCrop(Blocks.BEETROOTS.defaultBlockState()),
                "BEETROOTS should be recognized as vanilla village crop");
        helper.assertFalse(
                VillageFarmWorldHook.isVanillaVillageCrop(ModCrops.BLOCKS.get("rice").get().defaultBlockState()),
                "rice should not be treated as vanilla village crop");
        helper.assertFalse(VillageFarmWorldHook.isVanillaVillageCrop(Blocks.PUMPKIN.defaultBlockState()),
                "PUMPKIN should not be treated as vanilla village crop");

        ServerLevel level = helper.getLevel();
        VillageFarmSavedData saved = VillageFarmSavedData.get(level);
        long testKey = ChunkPos.asLong(level.getRandom().nextInt(), 0x5249_4345);
        helper.assertTrue(saved.markProcessedIfAbsent(testKey), "first markProcessedIfAbsent should return true");
        helper.assertFalse(saved.markProcessedIfAbsent(testKey), "second markProcessedIfAbsent should return false");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void octopusCutDoesNotLeaveStrandedOctopusOnTable(GameTestHelper helper) {
        BlockPos relPos = new BlockPos(1, 1, 1);
        BlockPos absPos = helper.absolutePos(relPos);
        BlockState state = ModBlocks.PREP_TABLE.get().defaultBlockState();
        helper.setBlock(relPos, state);
        ServerLevel level = helper.getLevel();
        var table = (com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity) helper.getBlockEntity(relPos);

        // 1. Live octopus must not preview sashimi slices before ikejime
        ItemStack liveOctopus = com.kuronami.ricetomeetyou.fish.LiveFish.fishFromBucket(
                new ItemStack(ModItems.OCTOPUS_BUCKET.get()));
        helper.assertTrue(com.kuronami.ricetomeetyou.prep.PrepTablePreview.resolveCut(liveOctopus) == null,
                "live octopus should not preview sashimi slices before ikejime");

        // 2. Cutting raw_octopus empties material cleanly (and promotes any second item instead of stranding it)
        table.setMaterial(new ItemStack(ModItems.RAW_OCTOPUS.get()));
        table.setSecond(new ItemStack(ModItems.RAW_OCTOPUS.get()));
        table.finish(com.kuronami.ricetomeetyou.quality.Quality.REGULAR);
        helper.assertTrue(!table.material().isEmpty() && table.second().isEmpty(),
                "second octopus should promote into material so it can be cut immediately");
        table.finish(com.kuronami.ricetomeetyou.quality.Quality.REGULAR);
        helper.assertTrue(table.material().isEmpty() && table.second().isEmpty(),
                "table should be completely empty after cutting remaining octopus");

        // 3. Reverse-order red_ginger + raw_octopus chops cleanly into chopped_octopus
        table.setMaterial(new ItemStack(ModItems.RED_GINGER.get()));
        table.setSecond(new ItemStack(ModItems.RAW_OCTOPUS.get()));
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var hit = new net.minecraft.world.phys.BlockHitResult(
                net.minecraft.world.phys.Vec3.atCenterOf(absPos), net.minecraft.core.Direction.UP, absPos, false);
        var res = state.useItemOn(new ItemStack(ModItems.KNIFE.get()), level, player,
                net.minecraft.world.InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(res == net.minecraft.world.ItemInteractionResult.SUCCESS,
                "reverse-order red_ginger + raw_octopus should chop cleanly");
        helper.assertTrue(table.material().isEmpty() && table.second().isEmpty(),
                "both slots should clear after chopping red_ginger + raw_octopus");
        helper.succeed();
    }

    private static Villager createVillager(GameTestHelper helper, ServerLevel level) {
        Villager villager = EntityType.VILLAGER.create(level);
        helper.assertTrue(villager != null, "could not create villager entity");
        return villager;
    }

    private static void assertExistingProfessionTrades(
            GameTestHelper helper,
            Villager villager,
            ServerLevel level,
            VillagerProfession profession,
            int minVanillaLv1) {
        Int2ObjectMap<VillagerTrades.ItemListing[]> trades = VillagerTrades.TRADES.get(profession);
        helper.assertTrue(trades != null, "missing trades for " + profession);

        VillagerTrades.ItemListing[] lv1 = trades.get(1);
        helper.assertTrue(lv1 != null && lv1.length >= minVanillaLv1,
                "expected at least " + minVanillaLv1 + " level-1 trades for " + profession);

        boolean hasVanillaOffer = false;
        boolean hasWashokuOffer = false;
        for (int tradeLevel = 1; tradeLevel <= 5; tradeLevel++) {
            VillagerTrades.ItemListing[] listings = trades.get(tradeLevel);
            if (listings == null) {
                continue;
            }
            for (VillagerTrades.ItemListing listing : listings) {
                MerchantOffer offer = listing.getOffer(villager, level.getRandom());
                if (offer == null) {
                    continue;
                }
                if (containsItemFromNamespace(offer, RiceToMeetYou.MODID)) {
                    hasWashokuOffer = true;
                }
                if (isVanillaOffer(offer)) {
                    hasVanillaOffer = true;
                }
            }
        }
        helper.assertTrue(hasVanillaOffer, "vanilla trades missing for " + profession);
        helper.assertTrue(hasWashokuOffer, "washoku trades missing for " + profession);
    }

    private static boolean containsItemFromNamespace(MerchantOffer offer, String namespace) {
        return isItemFromNamespace(offer.getBaseCostA(), namespace)
                || isItemFromNamespace(offer.getCostB(), namespace)
                || isItemFromNamespace(offer.getResult(), namespace);
    }

    private static boolean isVanillaOffer(MerchantOffer offer) {
        return !offer.getBaseCostA().isEmpty()
                && isItemFromNamespace(offer.getBaseCostA(), "minecraft")
                && (offer.getCostB().isEmpty() || isItemFromNamespace(offer.getCostB(), "minecraft"))
                && !offer.getResult().isEmpty()
                && isItemFromNamespace(offer.getResult(), "minecraft");
    }

    private static boolean isItemFromNamespace(ItemStack stack, String namespace) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key != null && namespace.equals(key.getNamespace());
    }
}
