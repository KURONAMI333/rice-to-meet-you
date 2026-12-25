package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.loot.TakenokoLootModifier;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.world.ModCropBlock;
import com.kuronami.ricetomeetyou.world.ModCrops;
import com.kuronami.ricetomeetyou.world.UdonDoughBlock;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder("rice_to_meet_you")
public class P3aGameTests {

    private static final String MOD = "rice_to_meet_you";
    private static final BlockPos POS = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void buckwheatPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "buckwheat");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void garlicPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "garlic");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void onionPlantGrowHarvest(GameTestHelper helper) {
        cropCycle(helper, "onion");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wildBuckwheatGrowsInMountainBiomes(GameTestHelper helper) {
        wildTagHasBiome(helper, "wild_buckwheat", "minecraft:meadow");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wildGarlicGrowsInBirchForests(GameTestHelper helper) {
        wildTagHasBiome(helper, "wild_garlic", "minecraft:birch_forest");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wildOnionGrowsInPlains(GameTestHelper helper) {
        wildTagHasBiome(helper, "wild_onion", "minecraft:plains");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wakameClingsToRockUnderwater(GameTestHelper helper) {
        BlockPos rock = new BlockPos(1, 1, 1);
        BlockPos above = rock.above();
        helper.setBlock(rock, Blocks.STONE);
        helper.setBlock(above, Blocks.WATER);
        var state = ModBlocks.WAKAME.get().defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true);
        helper.assertTrue(state.canSurvive(helper.getLevel(), helper.absolutePos(above)),
                "wakame should survive on rock in shallow water");
        helper.setBlock(rock, Blocks.SAND);
        helper.assertTrue(state.canSurvive(helper.getLevel(), helper.absolutePos(above)),
                "wakame should survive on sand in shallow water");
        helper.setBlock(rock, Blocks.DIRT);
        helper.assertFalse(state.canSurvive(helper.getLevel(), helper.absolutePos(above)),
                "wakame should not survive on dirt");
        helper.setBlock(rock, Blocks.STONE);
        helper.setBlock(above, state);
        var drops = Block.getDrops(helper.getBlockState(above), helper.getLevel(),
                helper.absolutePos(above), null);
        helper.assertTrue(drops.stream().anyMatch(stack -> stack.is(ModItems.WAKAME.get())),
                "breaking wakame should drop wakame");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3", timeoutTicks = 100)
    public static void wakameAndTengusaStacksSurviveNeighborUpdates(GameTestHelper helper) {
        var wakame = ModBlocks.WAKAME.get().defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true);
        var tengusa = ModBlocks.TENGUSA.get().defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true);
        BlockPos wakameBase = new BlockPos(1, 1, 1);
        helper.setBlock(wakameBase, Blocks.STONE);
        for (int y = 2; y <= 5; y++) {
            helper.setBlock(new BlockPos(1, y, 1), wakame);
        }
        BlockPos tengusaBase = new BlockPos(2, 1, 1);
        helper.setBlock(tengusaBase, Blocks.STONE);
        for (int y = 2; y <= 3; y++) {
            helper.setBlock(new BlockPos(2, y, 1), tengusa);
        }
        for (int y = 2; y <= 5; y++) {
            helper.assertTrue(wakame.canSurvive(helper.getLevel(), helper.absolutePos(new BlockPos(1, y, 1))),
                    "wakame layer " + y + " should survive on the layer below");
        }
        for (int y = 2; y <= 3; y++) {
            helper.assertTrue(tengusa.canSurvive(helper.getLevel(), helper.absolutePos(new BlockPos(2, y, 1))),
                    "tengusa layer " + y + " should survive on the layer below");
        }
        // 近傍更新を受けても上層が剥がれないこと。
        helper.getLevel().neighborChanged(helper.absolutePos(wakameBase.above()), Blocks.STONE,
                helper.absolutePos(wakameBase.above()));
        helper.getLevel().neighborChanged(helper.absolutePos(tengusaBase.above()), Blocks.STONE,
                helper.absolutePos(tengusaBase.above()));
        helper.runAfterDelay(10, () -> {
            for (int y = 2; y <= 5; y++) {
                check(helper, helper.getBlockState(new BlockPos(1, y, 1)).is(ModBlocks.WAKAME.get()),
                        "wakame layer " + y + " popped off after a neighbor update");
            }
            for (int y = 2; y <= 3; y++) {
                check(helper, helper.getBlockState(new BlockPos(2, y, 1)).is(ModBlocks.TENGUSA.get()),
                        "tengusa layer " + y + " popped off after a neighbor update");
            }
            helper.succeed();
        });
    }


    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3", timeoutTicks = 100)
    public static void wakameDoesNotSurviveOnLandButStacksUnderwater(GameTestHelper helper) {
        var wakameDry = ModBlocks.WAKAME.get().defaultBlockState();
        var wakameWet = wakameDry.setValue(BlockStateProperties.WATERLOGGED, true);
        // 陸上（設置状態は waterlogged=false）では存続できない。
        BlockPos landBase = new BlockPos(0, 1, 1);
        helper.setBlock(landBase, Blocks.STONE);
        helper.assertFalse(wakameDry.canSurvive(helper.getLevel(), helper.absolutePos(landBase.above())),
                "wakame should not survive on land");
        // 水中では多段に積んで存続できる。
        BlockPos waterBase = new BlockPos(2, 1, 1);
        helper.setBlock(waterBase, Blocks.STONE);
        for (int y = 2; y <= 4; y++) {
            helper.setBlock(new BlockPos(2, y, 1), Blocks.WATER);
            helper.assertTrue(wakameWet.canSurvive(helper.getLevel(), helper.absolutePos(new BlockPos(2, y, 1))),
                    "wakame layer " + y + " should survive underwater");
            helper.setBlock(new BlockPos(2, y, 1), wakameWet);
        }
        helper.getLevel().neighborChanged(helper.absolutePos(waterBase.above()), Blocks.STONE,
                helper.absolutePos(waterBase.above()));
        helper.runAfterDelay(10, () -> {
            for (int y = 2; y <= 4; y++) {
                check(helper, helper.getBlockState(new BlockPos(2, y, 1)).is(ModBlocks.WAKAME.get()),
                        "underwater wakame layer " + y + " popped off after a neighbor update");
            }
            helper.succeed();
        });
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wakameLivesInShallowSeaBiomes(GameTestHelper helper) {
        wildTagHasBiome(helper, "wakame_shores", "minecraft:ocean");
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bambooSaplingDropsTakenoko(GameTestHelper helper) {
        var loot = new ObjectArrayList<ItemStack>();
        TakenokoLootModifier.addTakenoko(loot, Blocks.BAMBOO_SAPLING.defaultBlockState());
        check(helper, loot.size() == 1 && loot.get(0).is(ModItems.TAKENOKO.get()),
                "breaking a bamboo sapling did not drop takenoko");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void takenokoLootIgnoresOtherBlocks(GameTestHelper helper) {
        var loot = new ObjectArrayList<ItemStack>();
        TakenokoLootModifier.addTakenoko(loot, Blocks.BAMBOO.defaultBlockState());
        check(helper, loot.isEmpty(), "takenoko dropped from a grown bamboo block");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allP3aDeviceRecipesLoad(GameTestHelper helper) {
        for (String path : List.of("grinding/buckwheat_flour", "pot/chicken_broth", "pot/boiled_takenoko",
                "fermentation/menma", "pot/boiled_egg", "fermentation/ajitama", "steaming/naruto",
                "pot/ichiran_sauce", "pot/simmered_beef", "grill/chikuwa", "fryer/chikuwa_tempura",
                "fermentation/soba_dough", "fermentation/udon_dough", "pot/boiled_soba",
                "pot/boiled_udon", "pot/boiled_noodles_medium")) {
            DeviceRecipe recipe = recipe(helper, path);
            check(helper, recipe.result().getItem() != Items.AIR, "recipe has no result: " + path);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stoneMillGrindsBuckwheatFlour(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.STONE_MILL.get(), false);
        insert(helper, ModCrops.produce("buckwheat").asItem());
        Player player = player(helper);
        try {
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit(helper))
                    .consumesAction(), "stone mill did not start the grind");
            finish(device, player, CheckOutcome.GREAT);
            check(helper, output(device).is(ModItems.BUCKWHEAT_FLOUR.get()),
                    "stone mill did not grind buckwheat into flour");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potBrewsChickenBrothFromCarcass(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, ModItems.CHICKEN_CARCASS.get());
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        try {
            tick(device, 250);
            check(helper, output(device).is(ModItems.CHICKEN_BROTH.get()),
                    "pot did not simmer chicken carcass into broth");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potBoilsBambooShoot(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, ModItems.TAKENOKO.get());
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        try {
            tick(device, 40);
            check(helper, output(device).is(ModItems.BOILED_TAKENOKO.get()),
                    "pot did not boil the bamboo shoot");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void barrelFermentsMenma(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.SHIKOMI_DARU.get(), false);
        insert(helper, ModItems.BOILED_TAKENOKO.get());
        try {
            tick(device, 190);
            check(helper, output(device).is(ModItems.MENMA.get()), "barrel did not pickle menma");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potBoilsEgg(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, Items.EGG);
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        try {
            tick(device, 30);
            check(helper, output(device).is(ModItems.BOILED_EGG.get()), "pot did not boil an egg");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void barrelPicklesAjitama(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.SHIKOMI_DARU.get(), false);
        insert(helper, ModItems.BOILED_EGG.get(), ModItems.SOY_SAUCE.get());
        try {
            tick(device, 100);
            check(helper, output(device).is(ModItems.AJITAMA.get()), "barrel did not pickle ajitama");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void steamerMakesNaruto(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.STEAMER.get(), true);
        insert(helper, ModItems.SURIMI.get(), Items.BEETROOT);
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        try {
            tick(device, 30);
            check(helper, output(device).is(ModItems.NARUTO.get()), "steamer did not make naruto");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potSimmersIchiranSauce(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, ModCrops.produce("chili").asItem(), ModItems.SOY_SAUCE.get(),
                ModCrops.produce("garlic").asItem());
        try {
            tick(device, 40);
            check(helper, output(device).is(ModItems.ICHIRAN_SAUCE.get()),
                    "pot did not simmer the secret sauce");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potSimmersBeef(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, Items.BEEF, ModCrops.produce("onion").asItem(), ModItems.SAUCE.get());
        try {
            tick(device, 70);
            check(helper, output(device).is(ModItems.SIMMERED_BEEF.get()),
                    "pot did not simmer beef with onion and sauce");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void grillMakesChikuwa(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.GRILL.get(), true);
        insert(helper, ModItems.SURIMI.get());
        Player player = player(helper);
        try {
            check(helper, device.startHandWork(player.getUUID()),
                    "grill did not start the turn work (recipe="
                            + (device.currentRecipe() == null ? "none"
                                    : device.currentRecipe().result().getItem())
                            + ", handWork=" + (device.currentRecipe() == null
                                    ? false : device.currentRecipe().requiresHandWork()) + ")");
            finish(device, player, CheckOutcome.GREAT);
            check(helper, output(device).is(ModItems.CHIKUWA.get()), "grill did not make chikuwa");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fryerMakesChikuwaTempura(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.FRYER.get(), true);
        insert(helper, ModItems.BATTERED_CHIKUWA.get());
        device.fillFluid(ResourceLocation.fromNamespaceAndPath(MOD, "soybean_oil"), 1000, false);
        Player player = player(helper);
        try {
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit(helper))
                    .consumesAction(), "fryer did not start the lift work");
            finish(device, player, CheckOutcome.GREAT);
            check(helper, output(device).is(ModItems.CHIKUWA_TEMPURA.get()),
                    "fryer did not make chikuwa tempura");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mixingBowlMakesSobaDough(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.SHIKOMI_DARU.get(), false);
        insert(helper, ModItems.BUCKWHEAT_FLOUR.get());
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        Player player = player(helper);
        try {
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit(helper))
                    .consumesAction(), "mixing bowl did not start the mix work");
            finish(device, player, CheckOutcome.GREAT);
            check(helper, output(device).is(ModItems.SOBA_DOUGH.get()),
                    "mixing bowl did not make soba dough");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mixingBowlMakesUdonDough(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.SHIKOMI_DARU.get(), false);
        insert(helper, ModItems.WHEAT_FLOUR.get(), ModItems.SALT.get());
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        Player player = player(helper);
        try {
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), player, hit(helper))
                    .consumesAction(), "mixing bowl did not start the mix work");
            finish(device, player, CheckOutcome.GREAT);
            check(helper, output(device).is(ModItems.UDON_DOUGH.get()),
                    "mixing bowl did not make udon dough");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTableRecipesAcceptTheirDough(GameTestHelper helper) {
        PrepTableRecipe soba = prepRecipe(helper, "prep_table/soba_noodles");
        check(helper, !soba.matchesInput(new ItemStack(ModItems.UDON_DOUGH.get())),
                "soba cutting accepts udon dough");
        check(helper, soba.matchesInput(new ItemStack(ModItems.SOBA_DOUGH.get()))
                && soba.result().is(ModItems.SOBA_NOODLES.get()),
                "soba dough cannot be cut into soba noodles");
        PrepTableRecipe udon = prepRecipe(helper, "prep_table/udon_noodles");
        check(helper, !udon.matchesInput(new ItemStack(ModItems.UDON_DOUGH.get())),
                "untrodden udon dough can be cut");
        check(helper, udon.matchesInput(new ItemStack(ModItems.KNEADED_UDON_DOUGH.get()))
                && udon.result().is(ModItems.UDON_NOODLES.get()),
                "kneaded udon dough cannot be cut into udon noodles");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potBoilsSobaAndUdonNoodles(GameTestHelper helper) {
        check(helper, deviceResult(helper, "pot/boiled_soba") == ModItems.BOILED_SOBA.get(),
                "boiled soba recipe has the wrong result");
        check(helper, deviceResult(helper, "pot/boiled_udon") == ModItems.BOILED_UDON.get(),
                "boiled udon recipe has the wrong result");
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, ModItems.SOBA_NOODLES.get());
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        Player player = player(helper);
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NOODLE_STRAINER.get()));
            helper.getBlockState(POS).useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND),
                    helper.getLevel(), player, InteractionHand.MAIN_HAND, hit(helper));
            finish(device, player, CheckOutcome.GREAT);
            check(helper, output(device).is(ModItems.BOILED_SOBA.get()), "pot did not boil soba noodles");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potBoilsMediumChineseNoodles(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, ModItems.CHUKA_MEN_MEDIUM.get());
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        Player player = player(helper);
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NOODLE_STRAINER.get()));
            helper.getBlockState(POS).useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND),
                    helper.getLevel(), player, InteractionHand.MAIN_HAND, hit(helper));
            finish(device, player, CheckOutcome.GREAT);
            check(helper, output(device).is(ModItems.BOILED_NOODLES_MEDIUM.get()),
                    "pot did not boil medium chinese noodles");
        } finally {
            reset();
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void udonDoughKneadsAfterThreeSteps(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.UDON_DOUGH.get().defaultBlockState());
        BlockPos absolute = helper.absolutePos(POS);
        UdonDoughBlock block = (UdonDoughBlock) ModBlocks.UDON_DOUGH.get();
        for (int i = 0; i < UdonDoughBlock.REQUIRED_STEPS - 1; i++) {
            block.stepOn(helper.getLevel(), absolute, helper.getLevel().getBlockState(absolute), null);
        }
        check(helper, helper.getBlockState(POS).is(ModBlocks.UDON_DOUGH.get()),
                "udon dough disappeared before it was kneaded");
        check(helper, helper.getLevel().getBlockState(absolute).getValue(BlockStateProperties.AGE_3)
                == UdonDoughBlock.REQUIRED_STEPS - 1, "footsteps were not recorded on the dough");
        block.stepOn(helper.getLevel(), absolute, helper.getLevel().getBlockState(absolute), null);
        check(helper, helper.getBlockState(POS).is(Blocks.AIR), "kneaded dough was not picked up");
        helper.assertItemEntityPresent(ModItems.KNEADED_UDON_DOUGH.get(), POS, 2.0);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stretchedNoodleItemsAreGone(GameTestHelper helper) {
        for (ResourceLocation id : List.of(
                ResourceLocation.fromNamespaceAndPath(MOD, "boiled_noodles_thin_stretched"),
                ResourceLocation.fromNamespaceAndPath(MOD, "boiled_noodles_thick_stretched"))) {
            check(helper, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id) == Items.AIR,
                    "stretched noodle item is still registered: " + id);
        }
        check(helper, !recipe(helper, "pot/boiled_noodles_thin").hasPoorResult()
                && !recipe(helper, "pot/boiled_noodles_thick").hasPoorResult(),
                "boiled noodle recipes still name a separate poor result");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorBoiledMediumNoodlesKeepTheirItemAndQuality(GameTestHelper helper) {
        DeviceBlockEntity device = place(helper, ModBlocks.POT.get(), true);
        insert(helper, ModItems.CHUKA_MEN_MEDIUM.get());
        device.fillWater(DeviceBlockEntity.BUCKET_AMOUNT, false);
        Player player = player(helper);
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.NOODLE_STRAINER.get()));
            helper.getBlockState(POS).useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND),
                    helper.getLevel(), player, InteractionHand.MAIN_HAND, hit(helper));
            finish(device, player, CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS);
            check(helper, output(device).is(ModItems.BOILED_NOODLES_MEDIUM.get()),
                    "poor noodles became a separate item");
            check(helper, ModDataComponents.getQuality(output(device)) == Quality.POOR,
                    "poor noodles did not carry the POOR quality");
        } finally {
            reset();
        }
        helper.succeed();
    }

    private static void cropCycle(GameTestHelper helper, String id) {
        var data = ModCrops.byId(id);
        BlockPos plant = new BlockPos(1, 1, 1);
        helper.setBlock(new BlockPos(1, 0, 1), Blocks.FARMLAND);
        helper.setBlock(plant, ModCrops.BLOCKS.get(id).get().defaultBlockState()
                .setValue(BlockStateProperties.AGE_3, 0));
        BlockPos absolute = helper.absolutePos(plant);
        ModCropBlock crop = (ModCropBlock) ModCrops.BLOCKS.get(id).get();
        for (int i = 0; i < data.maxAge(); i++) {
            crop.growCrops(helper.getLevel(), absolute, helper.getLevel().getBlockState(absolute));
        }
        check(helper, helper.getBlockState(plant).getValue(BlockStateProperties.AGE_3) == data.maxAge(),
                "crop did not reach full age: " + id);
        var drops = Block.getDrops(helper.getLevel().getBlockState(absolute), helper.getLevel(), absolute, null);
        check(helper, drops.stream().anyMatch(stack -> stack.is(ModCrops.produce(id).asItem())),
                "crop produced no " + data.produceId() + " (drops=" + drops + ")");
        helper.succeed();
    }

    private static void wildTagHasBiome(GameTestHelper helper, String path, String expected) {
        TagKey<Biome> tag = TagKey.create(Registries.BIOME,
                ResourceLocation.fromNamespaceAndPath(MOD, path));
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getTag(tag);
        check(helper, biomes.isPresent(), "missing biome tag: " + path);
        check(helper, biomes.get().stream().anyMatch(holder ->
                        holder.unwrapKey().map(key -> key.location().toString().equals(expected)).orElse(false)),
                "biome tag " + path + " does not contain " + expected);
        helper.succeed();
    }

    private static DeviceBlockEntity place(GameTestHelper helper, Block block, boolean heat) {
        helper.setBlock(POS, block.defaultBlockState());
        if (heat) {
            helper.setBlock(POS.below(), Blocks.CAMPFIRE.defaultBlockState());
        }
        WaitTime.setSpeedMultiplierOverride(20.0D);
        return helper.getBlockEntity(POS);
    }

    private static void insert(GameTestHelper helper, Item... items) {
        IItemHandler port = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(POS), Direction.NORTH);
        check(helper, port != null, "no item port on the device");
        for (int i = 0; i < items.length; i++) {
            port.insertItem(DeviceBlockEntity.INPUT_A + i, new ItemStack(items[i]), false);
        }
    }

    private static ItemStack output(DeviceBlockEntity device) {
        return device.stackInSlot(DeviceBlockEntity.OUTPUT);
    }

    private static Item deviceResult(GameTestHelper helper, String path) {
        return recipe(helper, path).result().getItem();
    }

    private static DeviceRecipe recipe(GameTestHelper helper, String path) {
        return (DeviceRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, path)).orElseThrow().value();
    }

    private static PrepTableRecipe prepRecipe(GameTestHelper helper, String path) {
        return (PrepTableRecipe) helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(MOD, path)).orElseThrow().value();
    }

    private static Player player(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(POS)));
        return player;
    }

    private static BlockHitResult hit(GameTestHelper helper) {
        return new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(POS)), Direction.UP,
                helper.absolutePos(POS), false);
    }

    private static void finish(DeviceBlockEntity device, Player player, CheckOutcome... outcomes) {
        com.kuronami.ricetomeetyou.work.WorkRecordManager.complete(player.getUUID(),
                Vec3.atCenterOf(device.getBlockPos()), device.getBlockPos(), List.of(outcomes), device);
        tick(device, 60);
    }

    private static void tick(DeviceBlockEntity device, int times) {
        for (int i = 0; i < times; i++) {
            device.serverTick();
        }
    }

    private static void reset() {
        WaitTime.setSpeedMultiplierOverride(null);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
