package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.event.WandererTrades;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCropBlock;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class CropGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ricePlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "rice");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void riceSurvivesBesideGroundLevelWater(GameTestHelper helper) {
        BlockPos soil = new BlockPos(1, 0, 1);
        BlockPos plant = new BlockPos(1, 1, 1);
        BlockPos adjacentWater = new BlockPos(2, 0, 1);
        helper.setBlock(soil, Blocks.GRASS_BLOCK);
        var state = ModCrops.BLOCKS.get("rice").get().defaultBlockState()
                .setValue(BlockStateProperties.AGE_3, 3);
        check(helper, !state.canSurvive(helper.getLevel(), helper.absolutePos(plant)),
                "rice should not survive without adjacent water");
        helper.setBlock(adjacentWater, Blocks.WATER);
        check(helper, state.canSurvive(helper.getLevel(), helper.absolutePos(plant)),
                "rice should survive on shoreline soil beside ground-level water");
        helper.setBlock(soil, Blocks.FARMLAND);
        helper.setBlock(plant, state.setValue(BlockStateProperties.AGE_3, 0));
        ModCropBlock crop = (ModCropBlock) ModCrops.BLOCKS.get("rice").get();
        BlockPos abs = helper.absolutePos(plant);
        crop.growCrops(helper.getLevel(), abs, helper.getLevel().getBlockState(abs));
        check(helper, helper.getBlockState(plant).getValue(BlockStateProperties.AGE_3) > 0,
                "rice beside ground-level water should grow");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void soybeanPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "soybean");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void scallionPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "scallion");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wasabiPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "wasabi");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void adzukiPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "adzuki");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void teaPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "tea");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void daikonPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "daikon");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void gingerPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "ginger");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cabbagePlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "cabbage");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void glutinousRicePlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "glutinous_rice");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chiliPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "chili");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void riceHarvestSometimesDropsGlutinousSeeds(GameTestHelper helper) {
        CropData data = ModCrops.byId("rice");
        BlockPos plant = prepare(helper, data, data.maxAge());
        BlockPos absolute = helper.absolutePos(plant);
        int found = 0;
        for (int i = 0; i < 256; i++) {
            List<ItemStack> drops = Block.getDrops(helper.getLevel().getBlockState(absolute),
                    helper.getLevel(), absolute, null);
            if (drops.stream().anyMatch(stack -> stack.getItem() == ModCrops.seed("glutinous_rice").asItem())) {
                found++;
            }
        }
        check(helper, found > 0, "rice harvest never dropped glutinous rice seeds");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void riceIsInRiceTag(GameTestHelper helper) {
        ItemStack rice = ModCrops.produce("rice").asItem().getDefaultInstance();
        check(helper, rice.is(ModCrops.RICE_TAG), "rice is missing from #rice_to_meet_you:rice");
        check(helper, rice.is(ModCrops.COMMON_CROPS_TAG), "rice is missing from #c:crops");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wanderingTraderSellsAllCropSeeds(GameTestHelper helper) {
        List<VillagerTrades.ItemListing> listings = WandererTrades.seedListings();
        check(helper, listings.size() == ModCrops.ALL.size(), "wrong number of seed trades");
        Entity trader = EntityType.WANDERING_TRADER.create(helper.getLevel());
        check(helper, trader != null, "could not create a wandering trader for the trade check");
        for (CropData crop : ModCrops.ALL) {
            boolean found = false;
            for (VillagerTrades.ItemListing listing : listings) {
                MerchantOffer offer = listing.getOffer(trader, helper.getLevel().getRandom());
                if (offer != null && offer.getResult().getItem() == ModCrops.seed(crop.id()).asItem()) {
                    found = true;
                    break;
                }
            }
            check(helper, found, "wandering trader has no trade for " + crop.seedId());
        }
        helper.succeed();
    }

    private static void cropCycle(GameTestHelper helper, String id) {
        CropData data = ModCrops.byId(id);
        BlockPos plant = prepare(helper, data, 0);
        Block block = ModCrops.BLOCKS.get(id).get();
        helper.assertBlockPresent(block, plant);
        helper.assertBlockProperty(plant, BlockStateProperties.AGE_3, 0);
        BlockPos absolute = helper.absolutePos(plant);
        ModCropBlock crop = (ModCropBlock) block;
        for (int i = 0; i < data.maxAge(); i++) {
            crop.growCrops(helper.getLevel(), absolute, helper.getLevel().getBlockState(absolute));
        }
        helper.assertBlockProperty(plant, BlockStateProperties.AGE_3, data.maxAge());
        List<ItemStack> drops = Block.getDrops(helper.getLevel().getBlockState(absolute),
                helper.getLevel(), absolute, null);
        check(helper, drops.stream().anyMatch(stack -> stack.getItem() == ModCrops.produce(id).asItem()),
                "crop " + id + " produced no " + data.produceId() + " (drops=" + drops + ")");
        helper.succeed();
    }

    private static BlockPos prepare(GameTestHelper helper, CropData data, int age) {
        BlockPos soil = new BlockPos(1, 0, 1);
        BlockPos plant = new BlockPos(1, 1, 1);
        helper.setBlock(soil, Blocks.FARMLAND);
        if (data.needsWater()) {
            helper.setBlock(new BlockPos(2, 1, 1), Blocks.WATER);
        }
        Block block = ModCrops.BLOCKS.get(data.id()).get();
        helper.setBlock(plant, block.defaultBlockState().setValue(BlockStateProperties.AGE_3, age));
        return plant;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void amanoriClingsToStoneOnly(GameTestHelper helper) {
        BlockPos stone = new BlockPos(1, 1, 1);
        BlockPos above = stone.above();
        helper.setBlock(stone, Blocks.STONE);
        helper.setBlock(above, Blocks.WATER);
        var state = ModBlocks.AMANORI.get().defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true);
        helper.assertTrue(state.canSurvive(helper.getLevel(), helper.absolutePos(above)),
                "amanori should survive on stone in water");
        helper.setBlock(stone, Blocks.SAND);
        helper.assertFalse(state.canSurvive(helper.getLevel(), helper.absolutePos(above)),
                "amanori should not survive on sand");
        helper.setBlock(stone, Blocks.STONE);
        helper.setBlock(above, state);
        var drops = Block.getDrops(helper.getBlockState(above), helper.getLevel(),
                helper.absolutePos(above), null);
        helper.assertTrue(drops.stream().anyMatch(s -> s.is(ModItems.AMANORI.get())),
                "breaking amanori should drop amanori");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void placeableThingsHaveBlockItems(GameTestHelper helper) {
        for (CropData crop : ModCrops.ALL) {
            var seed = ModCrops.seed(crop.id()).asItem();
            helper.assertTrue(seed instanceof net.minecraft.world.item.BlockItem bi
                    && bi.getBlock() == ModCrops.BLOCKS.get(crop.id()).get(),
                    "seed does not plant its crop: " + crop.id());
        }
        for (var item : java.util.List.of(ModItems.AMANORI.get(), ModItems.KAMADO.get(), ModItems.KAMA.get(),
                ModItems.SHIKOMI_DARU.get(), ModItems.SUSHI_OKE.get())) {
            helper.assertTrue(item instanceof net.minecraft.world.item.BlockItem,
                    "not placeable: " + item);
        }
        helper.succeed();
    }
}
