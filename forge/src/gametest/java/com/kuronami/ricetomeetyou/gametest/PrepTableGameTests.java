package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.prep.CuttingRules;
import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.prep.PrepTableActions;
import com.kuronami.ricetomeetyou.prep.PrepTableActions.Action;
import com.kuronami.ricetomeetyou.prep.PrepTableActions.Held;
import com.kuronami.ricetomeetyou.prep.PrepTableActions.Hit;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class PrepTableGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void blockAndKnifeAreRegistered(GameTestHelper helper) {
        Item blockItem = ModItems.PREP_TABLE_ITEM.get();
        check(helper, blockItem instanceof BlockItem, "prep table has no BlockItem");
        check(helper, ((BlockItem) blockItem).getBlock() == ModBlocks.PREP_TABLE.get(),
                "prep table BlockItem points at the wrong block");
        check(helper, ModItems.KNIFE.get() != null, "knife item is missing");
        check(helper, PrepTags.isKnife(new ItemStack(ModItems.KNIFE.get())), "knife is not in the knives tag");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bigFishNeedsALongerRun(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.PREP_TABLE.get());
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, pos);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        ItemStack fish = new ItemStack(Items.SALMON);
        FishSizes.attach(fish, new FishSizeData(1.9f, FishTier.LARGE));
        table.setMaterial(fish);
        check(helper, !table.canCutHere(), "large fish was accepted on a single block");
        helper.setBlock(new BlockPos(2, 1, 1), ModBlocks.PREP_TABLE.get());
        check(helper, table.canCutHere(), "large fish was rejected on a two-block run");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingTheMiddleDropsOnlyItsOwnContents(GameTestHelper helper) {
        BlockPos left = new BlockPos(0, 1, 1);
        BlockPos middle = new BlockPos(1, 1, 1);
        BlockPos right = new BlockPos(2, 1, 1);
        for (BlockPos pos : List.of(left, middle, right)) {
            helper.setBlock(pos, ModBlocks.PREP_TABLE.get());
        }
        PrepTableBlockEntity center = ForgeTestSupport.blockEntity(helper, middle);
        center.setMaterial(new ItemStack(Items.SALMON));
        center.setTool(new ItemStack(ModItems.KNIFE.get()));
        PrepTableBlockEntity leftTable = ForgeTestSupport.blockEntity(helper, left);
        leftTable.setMaterial(new ItemStack(Items.COD));
        helper.destroyBlock(middle);
        check(helper, leftTable.material().getItem() == Items.COD,
                "neighbour lost its material");
        PrepTableBlockEntity rightTable = ForgeTestSupport.blockEntity(helper, right);
        check(helper, rightTable.material().isEmpty(), "neighbour gained material");
        int fishDrops = 0;
        int knifeDrops = 0;
        for (var drop : ForgeTestSupport.items(helper)) {
            if (drop.getItem().getItem() == Items.SALMON) {
                fishDrops += drop.getItem().getCount();
            }
            if (drop.getItem().getItem() == ModItems.KNIFE.get()) {
                knifeDrops += drop.getItem().getCount();
            }
        }
        check(helper, fishDrops == 1, "middle fish was duplicated or lost");
        check(helper, knifeDrops == 1, "middle knife was duplicated or lost");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void largeFishGivesThreeFillets(GameTestHelper helper) {
        ForgeTestSupport.clearDroppedItems(helper);
        BlockPos pos = new BlockPos(1, 1, 1);
        for (int x = 0; x < 4; x++) {
            helper.setBlock(new BlockPos(x, 1, 1), ModBlocks.PREP_TABLE.get());
        }
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, pos);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        ItemStack fish = new ItemStack(Items.SALMON);
        FishSizes.attach(fish, new FishSizeData(1.9f, FishTier.LARGE));
        table.setMaterial(fish);
        UUID worker = UUID.randomUUID();
        BlockPos absolute = helper.absolutePos(pos);
        WorkRecordManager.start(worker, absolute, PrepTableBlock.CUT_RECIPE,
                table.currentMaterials(), HandWorkType.CUT);
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(absolute), absolute,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT), table);
        check(helper, outcome.result() == WorkResult.COMPLETED, "cutting was not completed");
        int fillets = 0;
        for (var drop : ForgeTestSupport.items(helper)) {
            if (drop.getItem().getItem() == ModItems.SALMON_FILLET.get()) {
                fillets += drop.getItem().getCount();
            }
        }
        check(helper, fillets == CuttingRules.cut(FishTier.LARGE, Quality.SUPERB, false,
                com.kuronami.ricetomeetyou.fish.FishParams.get()).fillets(), "wrong fillet count");
        check(helper, table.material().isEmpty(), "fish was not consumed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void pufferfishPoisonOnlyOnPoorWork(GameTestHelper helper) {
        check(helper, CuttingRules.cut(FishTier.MEDIUM, Quality.POOR, true,
                com.kuronami.ricetomeetyou.fish.FishParams.get()).poison(), "poor work should leave poison");
        check(helper, !CuttingRules.cut(FishTier.MEDIUM, Quality.REGULAR, true,
                com.kuronami.ricetomeetyou.fish.FishParams.get()).poison(), "regular work should clear poison");
        check(helper, !CuttingRules.cut(FishTier.MEDIUM, Quality.POOR, false,
                com.kuronami.ricetomeetyou.fish.FishParams.get()).poison(), "non-toxic fish gained poison");
        BlockPos pos = new BlockPos(1, 1, 1);
        for (int x = 0; x < 4; x++) {
            helper.setBlock(new BlockPos(x, 1, 1), ModBlocks.PREP_TABLE.get());
        }
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, pos);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        table.setMaterial(new ItemStack(Items.PUFFERFISH));
        UUID worker = UUID.randomUUID();
        BlockPos absolute = helper.absolutePos(pos);
        WorkRecordManager.start(worker, absolute, PrepTableBlock.CUT_RECIPE,
                table.currentMaterials(), HandWorkType.CUT);
        WorkRecordManager.complete(worker, Vec3.atCenterOf(absolute), absolute,
                List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS), table);
        boolean poisoned = false;
        boolean clean = false;
        for (var drop : ForgeTestSupport.items(helper)) {
            if (drop.getItem().getItem() == ModItems.PUFFERFISH_FILLET.get()) {
                if (ModDataComponents.get(drop.getItem(), ModDataComponents.POISON) != null) {
                    poisoned = true;
                } else {
                    clean = true;
                }
            }
        }
        check(helper, poisoned, "poor work did not mark the fillet");
        check(helper, !clean, "a fillet was left unmarked");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void placingMaterialOnlyFillsAnEmptySlot(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        face(helper, local, Direction.SOUTH);
        BlockState state = helper.getBlockState(local);
        ItemStack held = new ItemStack(Items.SALMON, 2);
        Player player = mockPlayer(helper, held, false);
        InteractionResult result = ForgeTestSupport.useItemOnOnly(state, absolute, held, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute, false, Direction.SOUTH));
        check(helper, result == InteractionResult.SUCCESS, "placing material on an empty table failed");
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        check(helper, table.material().getItem() == Items.SALMON, "wrong material was placed");
        check(helper, table.material().getCount() == 1, "more than one material was placed");
        check(helper, held.getCount() == 1, "the hand stack was not reduced by exactly one");

        ItemStack second = new ItemStack(Items.COD, 2);
        Player secondPlayer = mockPlayer(helper, second, true);
        InteractionResult again = ForgeTestSupport.useItemOnOnly(state, absolute, second, helper.getLevel(), secondPlayer, InteractionHand.MAIN_HAND, hitAt(absolute, false, Direction.SOUTH));
        check(helper, again == InteractionResult.PASS,
                "placing onto an occupied material slot was accepted");
        check(helper, table.material().getItem() == Items.SALMON, "the previous material was overwritten");
        check(helper, second.getCount() == 2, "the hand stack lost an item on a blocked placement");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void placingToolOnlyFillsAnEmptySlot(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        face(helper, local, Direction.SOUTH);
        BlockState state = helper.getBlockState(local);
        ItemStack held = new ItemStack(ModItems.KNIFE.get(), 2);
        Player player = mockPlayer(helper, held, true);
        InteractionResult result = ForgeTestSupport.useItemOnOnly(state, absolute, held, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute, true, Direction.SOUTH));
        check(helper, result == InteractionResult.SUCCESS, "placing a knife on the tool area failed");
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        check(helper, PrepTags.isKnife(table.tool()), "the knife was not placed on the table");
        check(helper, table.tool().getCount() == 1, "more than one knife was placed");
        check(helper, held.getCount() == 1, "the hand stack was not reduced by exactly one");

        ItemStack second = new ItemStack(ModItems.KNIFE.get(), 2);
        Player secondPlayer = mockPlayer(helper, second, true);
        InteractionResult again = ForgeTestSupport.useItemOnOnly(state, absolute, second, helper.getLevel(), secondPlayer, InteractionHand.MAIN_HAND, hitAt(absolute, true, Direction.SOUTH));
        check(helper, again == InteractionResult.PASS,
                "placing onto an occupied tool slot was accepted");
        check(helper, table.tool().getCount() == 1, "the previous knife was overwritten");
        check(helper, second.getCount() == 2, "the hand stack lost a knife on a blocked placement");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void normalRightClickPlacesToolOnEmptyTable(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        face(helper, local, Direction.SOUTH);
        BlockState state = helper.getBlockState(local);
        ItemStack held = new ItemStack(ModItems.KNIFE.get(), 2);
        Player player = mockPlayer(helper, held, false);
        InteractionResult result = ForgeTestSupport.useItemOnOnly(state, absolute, held, helper.getLevel(),
                player, InteractionHand.MAIN_HAND, hitAt(absolute, false, Direction.SOUTH));
        check(helper, result == InteractionResult.SUCCESS,
                "normal right-click did not place a tool on the empty table");
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        check(helper, PrepTags.isKnife(table.tool()), "the knife was not placed on the table");
        check(helper, table.tool().getCount() == 1, "more than one knife was placed");
        check(helper, held.getCount() == 1, "the hand stack was not reduced by exactly one");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void normalRightClickOnSecondAreaOfEmptyTablePlacesTool(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        face(helper, local, Direction.SOUTH);
        BlockState state = helper.getBlockState(local);
        ItemStack held = new ItemStack(ModItems.KNIFE.get(), 2);
        Player player = mockPlayer(helper, held, false);
        BlockHitResult secondArea = new BlockHitResult(
                new Vec3(absolute.getX() + 0.5D, absolute.getY() + 1.0D, absolute.getZ() + 0.875D),
                Direction.UP, absolute, false);
        InteractionResult result = ForgeTestSupport.useItemOnOnly(state, absolute, held, helper.getLevel(),
                player, InteractionHand.MAIN_HAND, secondArea);
        check(helper, result == InteractionResult.SUCCESS,
                "second area of an empty table did not behave like an empty table");
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        check(helper, PrepTags.isKnife(table.tool()), "the knife was not placed from the second area");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tableKnifeAndBareHandStartCutting(GameTestHelper helper) {
        for (int x = 0; x < 4; x++) {
            face(helper, new BlockPos(x, 1, 1), Direction.SOUTH);
        }
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        BlockState state = helper.getBlockState(local);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        table.setMaterial(new ItemStack(Items.SALMON));
        int before = WorkRecordManager.recordCount();
        Player player = mockPlayer(helper, ItemStack.EMPTY, false);
        InteractionResult result = ForgeTestSupport.noItemUse(state, helper.getLevel(), player, hitAt(absolute, false, Direction.SOUTH));
        check(helper, result == InteractionResult.SUCCESS, "bare hand on the material area did not start work");
        check(helper, WorkRecordManager.recordCount() == before + 1, "no work record was created");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bareHandTakesKnifeFromTheToolArea(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        face(helper, local, Direction.SOUTH);
        BlockState state = helper.getBlockState(local);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        Player player = mockPlayer(helper, ItemStack.EMPTY, false);
        InteractionResult result = ForgeTestSupport.noItemUse(state, helper.getLevel(), player, hitAt(absolute, true, Direction.SOUTH));
        check(helper, result == InteractionResult.SUCCESS, "bare hand on the tool area did not return the knife");
        check(helper, PrepTags.isKnife(player.getItemInHand(InteractionHand.MAIN_HAND)),
                "the knife did not return to the hand");
        check(helper, table.tool().isEmpty(), "the tool slot was not emptied");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void heldKnifeStartsWorkWithoutATableKnife(GameTestHelper helper) {
        for (int x = 0; x < 4; x++) {
            face(helper, new BlockPos(x, 1, 1), Direction.SOUTH);
        }
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        BlockState state = helper.getBlockState(local);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setMaterial(new ItemStack(Items.SALMON));
        check(helper, table.tool().isEmpty(), "the table was supposed to have no knife");
        int before = WorkRecordManager.recordCount();
        ItemStack held = new ItemStack(ModItems.KNIFE.get());
        Player player = mockPlayer(helper, held, false);
        InteractionResult result = ForgeTestSupport.useItemOn(state, held, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute, false, Direction.SOUTH));
        check(helper, result == InteractionResult.SUCCESS, "holding a knife did not start the cut");
        check(helper, WorkRecordManager.recordCount() == before + 1, "no work record was created");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sneakingBareHandTakesTheMaterialBack(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        face(helper, local, Direction.SOUTH);
        BlockState state = helper.getBlockState(local);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setMaterial(new ItemStack(Items.SALMON));
        Player player = mockPlayer(helper, ItemStack.EMPTY, true);
        InteractionResult result = ForgeTestSupport.noItemUse(state, helper.getLevel(), player, hitAt(absolute, false, Direction.SOUTH));
        check(helper, result == InteractionResult.SUCCESS, "sneaking on the material area did not take the material");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Items.SALMON,
                "the material did not return to the hand");
        check(helper, table.material().isEmpty(), "the material slot was not emptied");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void updateTagCarriesMaterialAndTool(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local, Direction.SOUTH);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setMaterial(new ItemStack(Items.SALMON));
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        var tag = table.getUpdateTag();
        check(helper, tag.contains("material"), "update tag has no material");
        check(helper, tag.contains("tool"), "update tag has no tool");
        check(helper, tag.getCompound("material").getString("id").contains("salmon"),
                "update tag material is wrong");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void emptyUpdateTagIsNonEmptyAndClearsClientState(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local, Direction.SOUTH);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setMaterial(new ItemStack(ModItems.RAW_SQUID.get()));
        table.finish(com.kuronami.ricetomeetyou.quality.Quality.REGULAR);
        check(helper, table.material().isEmpty(), "finish did not clear raw_squid on server");
        var emptyTag = table.getUpdateTag();
        check(helper, !emptyTag.isEmpty(),
                "empty update tag would be ignored by client packet handler and leave a ghost item");
        table.setMaterial(new ItemStack(ModItems.RAW_SQUID.get()));
        table.load(emptyTag);
        check(helper, table.material().isEmpty(),
                "loading the empty update tag did not clear the client-side ghost material");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hitAreasFollowThePlacedFacing(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        face(helper, local, Direction.EAST);
        BlockState state = helper.getBlockState(local);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        Player player = mockPlayer(helper, ItemStack.EMPTY, false);
        InteractionResult result = ForgeTestSupport.noItemUse(state, helper.getLevel(), player, hitAt(absolute, true, Direction.EAST));
        check(helper, result == InteractionResult.SUCCESS, "the east-facing tool area was not found");
        check(helper, PrepTags.isKnife(player.getItemInHand(InteractionHand.MAIN_HAND)),
                "the knife did not come back from the east-facing tool area");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow01(GameTestHelper helper) { row(helper, Held.EMPTY, false, Hit.EMPTY, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow02(GameTestHelper helper) { row(helper, Held.EMPTY, false, Hit.MATERIAL, Action.START_WORK); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow03(GameTestHelper helper) { row(helper, Held.EMPTY, false, Hit.TOOL, Action.TAKE_TOOL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow04(GameTestHelper helper) { row(helper, Held.EMPTY, false, Hit.VESSEL, Action.VESSEL_INTERACT); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow05(GameTestHelper helper) { row(helper, Held.EMPTY, true, Hit.EMPTY, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow06(GameTestHelper helper) { row(helper, Held.EMPTY, true, Hit.MATERIAL, Action.TAKE_MATERIAL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow07(GameTestHelper helper) { row(helper, Held.EMPTY, true, Hit.TOOL, Action.TAKE_TOOL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow08(GameTestHelper helper) { row(helper, Held.EMPTY, true, Hit.VESSEL, Action.TAKE_FROM_VESSEL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow09(GameTestHelper helper) { row(helper, Held.MATERIAL, false, Hit.EMPTY, Action.PLACE_MATERIAL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow10(GameTestHelper helper) { row(helper, Held.MATERIAL, false, Hit.MATERIAL, Action.START_WORK); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow11(GameTestHelper helper) { row(helper, Held.MATERIAL, false, Hit.TOOL, Action.START_WORK); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow12(GameTestHelper helper) { row(helper, Held.MATERIAL, false, Hit.VESSEL, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow13(GameTestHelper helper) { row(helper, Held.MATERIAL, true, Hit.EMPTY, Action.PLACE_MATERIAL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow14(GameTestHelper helper) { row(helper, Held.MATERIAL, true, Hit.MATERIAL, Action.PLACE_MATERIAL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow15(GameTestHelper helper) { row(helper, Held.MATERIAL, true, Hit.TOOL, Action.PLACE_MATERIAL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow16(GameTestHelper helper) { row(helper, Held.MATERIAL, true, Hit.VESSEL, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow17(GameTestHelper helper) { row(helper, Held.TOOL, false, Hit.EMPTY, Action.PLACE_TOOL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow18(GameTestHelper helper) { row(helper, Held.TOOL, false, Hit.MATERIAL, Action.START_WORK); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow19(GameTestHelper helper) { row(helper, Held.TOOL, false, Hit.TOOL, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow20(GameTestHelper helper) { row(helper, Held.TOOL, false, Hit.VESSEL, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow21(GameTestHelper helper) { row(helper, Held.TOOL, true, Hit.EMPTY, Action.PLACE_TOOL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow22(GameTestHelper helper) { row(helper, Held.TOOL, true, Hit.MATERIAL, Action.PLACE_TOOL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow23(GameTestHelper helper) { row(helper, Held.TOOL, true, Hit.TOOL, Action.PLACE_TOOL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow24(GameTestHelper helper) { row(helper, Held.TOOL, true, Hit.VESSEL, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow25(GameTestHelper helper) { row(helper, Held.DISH, false, Hit.EMPTY, Action.EAT_HELD); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow26(GameTestHelper helper) { row(helper, Held.DISH, false, Hit.MATERIAL, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow27(GameTestHelper helper) { row(helper, Held.DISH, false, Hit.TOOL, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow28(GameTestHelper helper) { row(helper, Held.DISH, false, Hit.VESSEL, Action.PLACE_ON_VESSEL); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow29(GameTestHelper helper) { row(helper, Held.DISH, true, Hit.EMPTY, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow30(GameTestHelper helper) { row(helper, Held.DISH, true, Hit.MATERIAL, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow31(GameTestHelper helper) { row(helper, Held.DISH, true, Hit.TOOL, Action.NONE); }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void actionTableRow32(GameTestHelper helper) { row(helper, Held.DISH, true, Hit.VESSEL, Action.NONE); }


    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bareHandNonSneakTakesMaterialBack(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        face(helper, local, Direction.SOUTH);
        BlockState state = helper.getBlockState(local);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setMaterial(new ItemStack(Items.SALMON));
        Player player = mockPlayer(helper, ItemStack.EMPTY, false);
        InteractionResult result = ForgeTestSupport.noItemUse(state, helper.getLevel(), player,
                hitAt(absolute, false, Direction.SOUTH));
        check(helper, result == InteractionResult.SUCCESS, "bare hand without sneaking did not take the fish back");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Items.SALMON,
                "the fish did not return to the hand");
        check(helper, table.material().isEmpty(), "the material slot was not emptied");

        table.setMaterial(new ItemStack(ModItems.COOKED_RICE.get()));
        Player second = mockPlayer(helper, ItemStack.EMPTY, false);
        InteractionResult again = ForgeTestSupport.noItemUse(state, helper.getLevel(), second,
                hitAt(absolute, false, Direction.SOUTH));
        check(helper, again == InteractionResult.SUCCESS, "bare hand without sneaking did not take the rice back");
        check(helper, second.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ModItems.COOKED_RICE.get(),
                "the rice did not return to the hand");
        check(helper, table.material().isEmpty(), "the rice slot was not emptied");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bareHandNonSneakTakesRiceFromUnstartedKama(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        helper.setBlock(local, ModBlocks.KAMA.get());
        BlockState state = helper.getBlockState(local);
        com.kuronami.ricetomeetyou.device.DeviceBlockEntity device = ForgeTestSupport.blockEntity(helper, local);
        device.insertItem(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.INPUT_A,
                new ItemStack(ModItems.COOKED_RICE.get()), false);
        check(helper, device.progress() == 0, "the kama was supposed to be unstarted");
        Player player = mockPlayer(helper, ItemStack.EMPTY, false);
        InteractionResult result = ForgeTestSupport.noItemUse(state, helper.getLevel(), player,
                hitAt(absolute, false, Direction.SOUTH));
        check(helper, result == InteractionResult.SUCCESS, "bare hand without sneaking did not take the rice from the kama");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ModItems.COOKED_RICE.get(),
                "the rice did not return to the hand");
        check(helper, device.stackInSlot(com.kuronami.ricetomeetyou.device.DeviceBlockEntity.INPUT_A).isEmpty(),
                "the kama input slot was not emptied");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void heldKnifeCutsOnSingleBlockFromFrontEdge(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        face(helper, local, Direction.SOUTH);
        BlockState state = helper.getBlockState(local);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setMaterial(new ItemStack(Items.SALMON));
        int before = WorkRecordManager.recordCount();
        ItemStack held = new ItemStack(ModItems.KNIFE.get());
        Player player = mockPlayer(helper, held, false);
        InteractionResult result = ForgeTestSupport.useItemOn(state, held, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute, true, Direction.SOUTH));
        check(helper, result == InteractionResult.SUCCESS, "holding a knife on the front edge did not start the cut");
        check(helper, WorkRecordManager.recordCount() == before + 1, "no work record was created on a single block");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void largeFishStartsOnlyOnTwoConnectedBlocks(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        face(helper, local, Direction.SOUTH);
        BlockState state = helper.getBlockState(local);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        ItemStack fish = new ItemStack(Items.SALMON);
        FishSizes.attach(fish, new FishSizeData(1.9f, FishTier.LARGE));
        table.setMaterial(fish);
        int before = WorkRecordManager.recordCount();
        ItemStack held = new ItemStack(ModItems.KNIFE.get());
        Player player = mockPlayer(helper, held, false);
        InteractionResult rejected = ForgeTestSupport.useItemOn(state, held, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute, false, Direction.SOUTH));
        check(helper, rejected == InteractionResult.SUCCESS, "a too-short table should still report the click");
        check(helper, WorkRecordManager.recordCount() == before, "large fish started on a single block");

        face(helper, new BlockPos(2, 1, 1), Direction.SOUTH);
        Player second = mockPlayer(helper, held, false);
        InteractionResult accepted = ForgeTestSupport.useItemOn(state, held, helper.getLevel(), second, InteractionHand.MAIN_HAND, hitAt(absolute, false, Direction.SOUTH));
        check(helper, accepted == InteractionResult.SUCCESS, "holding a knife did not start the cut on two blocks");
        check(helper, WorkRecordManager.recordCount() == before + 1, "large fish did not start on two connected blocks");
        helper.succeed();
    }

    private static void face(GameTestHelper helper, BlockPos local, Direction facing) {
        helper.setBlock(local, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, facing));
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static BlockHitResult hitAt(BlockPos pos, boolean toolArea, Direction facing) {
        double baseX = 0.5D;
        double baseZ = toolArea ? 0.125D : 0.625D;
        double angle = switch (facing) {
            case SOUTH -> 0.0D;
            case EAST -> 90.0D;
            case NORTH -> 180.0D;
            case WEST -> 270.0D;
            default -> 0.0D;
        };
        double radians = Math.toRadians(angle);
        double dx = baseX - 0.5D;
        double dz = baseZ - 0.5D;
        double x = 0.5D + dx * Math.cos(radians) + dz * Math.sin(radians);
        double z = 0.5D - dx * Math.sin(radians) + dz * Math.cos(radians);
        Vec3 location = new Vec3(pos.getX() + x, pos.getY() + 1.0D, pos.getZ() + z);
        return new BlockHitResult(location, Direction.UP, pos, false);
    }

    private static void row(GameTestHelper helper, Held held, boolean sneaking, Hit hit, Action expected) {
        Action actual = PrepTableActions.actionFor(held, sneaking, hit);
        check(helper, actual == expected, held + "/" + sneaking + "/" + hit + " expected " + expected
                + " but got " + actual);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
