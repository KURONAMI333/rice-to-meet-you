package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.MatchaMixing;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.storage.ToolRackBlockEntity;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.IItemHandler;

@GameTestHolder("rice_to_meet_you")
public class MatchaGameTests {

    private static final BlockPos CHAWAN = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chasenHasACraftingRecipeFromBamboo(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING);
        var found = recipes.stream()
                .filter(recipe -> recipe.getId().equals(
                        new net.minecraft.resources.ResourceLocation("rice_to_meet_you:chasen")))
                .findFirst();
        check(helper, found.isPresent(), "there is no crafting recipe for the chasen");
        ItemStack result = found.get().getResultItem(helper.getLevel().registryAccess());
        check(helper, result.getItem() == ModItems.CHASEN.get(), "the chasen recipe yields the wrong item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void potBoilsHotWaterFromGlassBottle(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.POT.get().defaultBlockState());
        helper.setBlock(pos.below(), Blocks.CAMPFIRE.defaultBlockState());
        DeviceBlockEntity device = ForgeTestSupport.blockEntity(helper, pos);
        IItemHandler items = ForgeTestSupport.iitems(helper.getLevel(), abs, Direction.NORTH);
        check(helper, items != null, "no item port on the pot");
        check(helper, items.insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(Items.GLASS_BOTTLE), false).isEmpty(), "glass bottle was not accepted");
        IFluidHandler fluids = ForgeTestSupport.fluids(helper.getLevel(), abs, Direction.NORTH);
        check(helper, fluids != null, "no fluid port on the pot");
        check(helper, fluids.fill(new FluidStack(Fluids.WATER, 250), IFluidHandler.FluidAction.EXECUTE) == 250,
                "the pot did not take the 250 water");

        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
            ItemStack out = device.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, out.getItem() == ModItems.HOT_WATER.get(), "the pot made no hot water bottle");
            ItemStack taken = items.extractItem(DeviceBlockEntity.OUTPUT, 1, false);
            check(helper, taken.getItem() == ModItems.HOT_WATER.get(), "the hot water cannot be taken out");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void pouringHotWaterReturnsEmptyBottleAndPowderCanFollow(GameTestHelper helper) {
        VesselBlockEntity vessel = freshChawan(helper);
        Player pourer = mockPlayer(helper, new ItemStack(ModItems.HOT_WATER.get()), false);
        check(helper, useOn(helper, pourer, 0.1F, 0.1F) == InteractionResult.SUCCESS,
                "the hot water was not poured into the chawan");
        check(helper, vessel.contents().count() == 1, "the chawan did not keep the water");
        check(helper, MatchaMixing.isHotWater(vessel.contents().placedItems().get(0)),
                "the water was not stored as the vessel contents");
        check(helper, hasItem(pourer, Items.GLASS_BOTTLE), "the empty glass bottle was not returned");
        check(helper, !hasItem(pourer, ModItems.HOT_WATER.get()), "the hot water was not consumed");

        Player server = mockPlayer(helper, new ItemStack(ModItems.MATCHA_POWDER.get()), false);
        check(helper, useOn(helper, server, 0.5F, 0.1F) == InteractionResult.SUCCESS,
                "the powder was not placed after the water");
        check(helper, MatchaMixing.hasIngredients(vessel), "water then powder did not make a matcha mixture");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void powderThenHotWaterMakesTheSameMixture(GameTestHelper helper) {
        VesselBlockEntity vessel = freshChawan(helper);
        Player server = mockPlayer(helper, new ItemStack(ModItems.MATCHA_POWDER.get()), false);
        check(helper, useOn(helper, server, 0.1F, 0.1F) == InteractionResult.SUCCESS,
                "the powder was not placed first");
        Player pourer = mockPlayer(helper, new ItemStack(ModItems.HOT_WATER.get()), false);
        check(helper, useOn(helper, pourer, 0.5F, 0.1F) == InteractionResult.SUCCESS,
                "the hot water was not poured second");
        check(helper, MatchaMixing.hasIngredients(vessel), "powder then water did not make a matcha mixture");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sneakingBareHandTakesBackPowderAndWater(GameTestHelper helper) {
        VesselBlockEntity vessel = freshChawan(helper);
        fill(helper);
        Player taker = mockPlayer(helper, ItemStack.EMPTY, true);
        BlockState state = helper.getBlockState(CHAWAN);
        check(helper, ForgeTestSupport.noItemUse(state, helper.getLevel(), taker, hitAt(helper.absolutePos(CHAWAN), 0.1F, 0.1F)) == InteractionResult.SUCCESS,
                "the powder was not taken back");
        check(helper, hasItem(taker, ModItems.MATCHA_POWDER.get()), "the powder did not reach the hand");
        check(helper, vessel.contents().count() == 1, "taking the powder also removed the water");
        taker.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check(helper, ForgeTestSupport.noItemUse(state, helper.getLevel(), taker, hitAt(helper.absolutePos(CHAWAN), 0.5F, 0.1F)) == InteractionResult.SUCCESS,
                "the water was not emptied");
        check(helper, !hasItem(taker, ModItems.HOT_WATER.get()),
                "taking poured hot water must not duplicate a bottle");
        check(helper, vessel.contents().isEmpty(), "the chawan was not emptied");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void whiskMakesMatchaWithQualityAndIsNotConsumed(GameTestHelper helper) {
        mix(helper, List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), Quality.SUPERB,
                ModItems.MATCHA.get(), "superb");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void whiskMakesFineAndRegularMatcha(GameTestHelper helper) {
        mix(helper, List.of(CheckOutcome.GOOD, CheckOutcome.GOOD), Quality.FINE,
                ModItems.MATCHA.get(), "fine");
        mix(helper, List.of(CheckOutcome.GREAT, CheckOutcome.MISS), Quality.REGULAR,
                ModItems.MATCHA.get(), "regular");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorWhiskMakesLumpyMatcha(GameTestHelper helper) {
        mix(helper, List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS), Quality.POOR,
                ModItems.MATCHA.get(), "poor");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void whiskWithoutBothIngredientsStartsNoWork(GameTestHelper helper) {
        VesselBlockEntity vessel = freshChawan(helper);
        Player server = mockPlayer(helper, new ItemStack(ModItems.MATCHA_POWDER.get()), false);
        useOn(helper, server, 0.1F, 0.1F);
        int before = WorkRecordManager.recordCount();
        Player whisk = mockPlayer(helper, new ItemStack(ModItems.CHASEN.get()), false);
        check(helper, useOnStep1(helper, whisk, 0.5F, 0.5F) == InteractionResult.PASS,
                "a whisk without water started the work");
        check(helper, WorkRecordManager.recordCount() == before, "a mix record was created without water");
        check(helper, vessel.contents().count() == 1, "the single ingredient was consumed");
        check(helper, whisk.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ModItems.CHASEN.get(),
                "the whisk was consumed without a work");

        Player pourer = mockPlayer(helper, new ItemStack(ModItems.HOT_WATER.get()), false);
        freshChawan(helper);
        useOn(helper, pourer, 0.1F, 0.1F);
        int beforeWater = WorkRecordManager.recordCount();
        check(helper, useOnStep1(helper, whisk, 0.5F, 0.5F) == InteractionResult.PASS,
                "a whisk without powder started the work");
        check(helper, WorkRecordManager.recordCount() == beforeWater, "a mix record was created without powder");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingChawanDropsItsContents(GameTestHelper helper) {
        freshChawan(helper);
        fill(helper);
        helper.getLevel().destroyBlock(helper.absolutePos(CHAWAN), true);
        int bowls = 0;
        int powder = 0;
        int water = 0;
        for (var drop : ForgeTestSupport.items(helper)) {
            Item item = drop.getItem().getItem();
            if (item == ModItems.CHAWAN.get()) {
                bowls++;
            }
            if (item == ModItems.MATCHA_POWDER.get()) {
                powder += drop.getItem().getCount();
            }
            if (item == ModItems.HOT_WATER.get()) {
                water += drop.getItem().getCount();
            }
        }
        check(helper, bowls == 1, "breaking the chawan did not drop one bowl");
        check(helper, powder == 1, "the powder did not drop from the broken chawan");
        check(helper, water == 0, "the hot water must not drop from the broken chawan: " + water);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chasenHangsOnRackAndSitsOnPrepTable(GameTestHelper helper) {
        BlockPos rackPos = new BlockPos(0, 1, 1);
        helper.setBlock(rackPos, ModBlocks.TOOL_RACK.get().defaultBlockState());
        ToolRackBlockEntity rack = ForgeTestSupport.blockEntity(helper, rackPos);
        check(helper, rack.hang(new ItemStack(ModItems.CHASEN.get()), 0).isEmpty(),
                "the chasen does not hang on the tool rack");

        BlockPos tablePos = new BlockPos(2, 1, 1);
        helper.setBlock(tablePos, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        BlockState state = helper.getBlockState(tablePos);
        BlockPos abs = helper.absolutePos(tablePos);
        Player installer = mockPlayer(helper, new ItemStack(ModItems.CHASEN.get()), true);
        check(helper, ForgeTestSupport.useItemOn(state, installer.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), installer, InteractionHand.MAIN_HAND, toolHit(abs)) == InteractionResult.SUCCESS, "the chasen was not placed on the prep table");
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, tablePos);
        check(helper, table.tool().getItem() == ModItems.CHASEN.get(),
                "the prep table did not hold the chasen");
        Player taker = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, ForgeTestSupport.noItemUse(state, helper.getLevel(), taker, toolHit(abs)) == InteractionResult.SUCCESS, "the chasen was not taken off the prep table");
        check(helper, taker.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ModItems.CHASEN.get(),
                "the chasen did not return to the hand");

        // 茶筅は台に置けるが、包丁ではないので魚は切れない。
        table.setMaterial(new ItemStack(net.minecraft.world.item.Items.SALMON));
        check(helper, !table.canCutHere(new ItemStack(ModItems.CHASEN.get())),
                "the chasen can cut fish like a knife");
        table.setTool(new ItemStack(ModItems.CHASEN.get()));
        check(helper, !table.canCutHere(ItemStack.EMPTY),
                "a chasen resting on the table lets fish be cut");
        helper.succeed();
    }

    private static void mix(GameTestHelper helper, List<CheckOutcome> outcomes, Quality expectedQuality,
                            Item expectedItem, String label) {
        VesselBlockEntity vessel = freshChawan(helper);
        fill(helper);
        Player whisk = mockPlayer(helper, new ItemStack(ModItems.CHASEN.get()), false);
        int before = WorkRecordManager.recordCount();
        check(helper, useOn(helper, whisk, 0.5F, 0.5F) == InteractionResult.SUCCESS,
                "the whisk did not start the " + label + " mix");
        check(helper, WorkRecordManager.recordCount() == before + 1, "no " + label + " mix record was created");
        check(helper, whisk.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ModItems.CHASEN.get(),
                "the whisk was consumed");
        var outcome = WorkRecordManager.complete(whisk.getUUID(), Vec3.atCenterOf(helper.absolutePos(CHAWAN)),
                helper.absolutePos(CHAWAN), outcomes, vessel);
        check(helper, outcome.result() == WorkResult.COMPLETED, "the " + label + " mix was discarded");
        check(helper, outcome.quality() == expectedQuality, "the " + label + " mix has the wrong quality");
        check(helper, vessel.contents().count() == 1, "the " + label + " mix did not leave one dish");
        ItemStack matcha = vessel.contents().placedItems().get(0);
        check(helper, matcha.getItem() == expectedItem, "the " + label + " mix made the wrong item");
        check(helper, ModDataComponents.getQuality(matcha) == expectedQuality,
                "the " + label + " mix lost its quality");
    }

    private static VesselBlockEntity freshChawan(GameTestHelper helper) {
        helper.getLevel().destroyBlock(helper.absolutePos(CHAWAN), false);
        helper.setBlock(CHAWAN, ModBlocks.CHAWAN.get().defaultBlockState());
        return ForgeTestSupport.blockEntity(helper, CHAWAN);
    }

    private static void fill(GameTestHelper helper) {
        Player server = mockPlayer(helper, new ItemStack(ModItems.MATCHA_POWDER.get()), false);
        check(helper, useOn(helper, server, 0.1F, 0.1F) == InteractionResult.SUCCESS,
                "the powder was not placed while filling the chawan");
        Player pourer = mockPlayer(helper, new ItemStack(ModItems.HOT_WATER.get()), false);
        check(helper, useOn(helper, pourer, 0.5F, 0.1F) == InteractionResult.SUCCESS,
                "the water was not poured while filling the chawan");
    }

    private static InteractionResult useOn(GameTestHelper helper, Player player, float u, float v) {
        BlockState state = helper.getBlockState(CHAWAN);
        return ForgeTestSupport.useItemOn(state, player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(CHAWAN), u, v));
    }

    private static InteractionResult useOnStep1(GameTestHelper helper, Player player, float u, float v) {
        BlockState state = helper.getBlockState(CHAWAN);
        BlockPos abs = helper.absolutePos(CHAWAN);
        return ForgeTestSupport.useItemOnOnly(state, abs, player.getItemInHand(InteractionHand.MAIN_HAND),
                helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(abs, u, v));
    }

    private static BlockHitResult hitAt(BlockPos pos, float u, float v) {
        return new BlockHitResult(new Vec3(pos.getX() + (double) u, pos.getY() + 1.0D, pos.getZ() + (double) v),
                Direction.UP, pos, false);
    }

    private static BlockHitResult toolHit(BlockPos pos) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.125D),
                Direction.UP, pos, false);
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static boolean hasItem(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
