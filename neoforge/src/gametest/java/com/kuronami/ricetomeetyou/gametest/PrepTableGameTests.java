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
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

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
        helper.setBlock(new BlockPos(0, 1, 1), ModBlocks.PREP_TABLE.get());
        helper.setBlock(pos, ModBlocks.PREP_TABLE.get());
        helper.setBlock(new BlockPos(2, 1, 1), ModBlocks.PREP_TABLE.get());
        PrepTableBlockEntity table = helper.getBlockEntity(pos);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        ItemStack fish = new ItemStack(Items.SALMON);
        FishSizes.attach(fish, new FishSizeData(1.9f, FishTier.LARGE));
        table.setMaterial(fish);
        check(helper, !table.canCutHere(), "large fish was accepted on a three-block run");
        helper.setBlock(new BlockPos(3, 1, 1), ModBlocks.PREP_TABLE.get());
        check(helper, table.canCutHere(), "large fish was rejected on a four-block run");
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
        PrepTableBlockEntity center = helper.getBlockEntity(middle);
        center.setMaterial(new ItemStack(Items.SALMON));
        center.setTool(new ItemStack(ModItems.KNIFE.get()));
        PrepTableBlockEntity leftTable = helper.getBlockEntity(left);
        leftTable.setMaterial(new ItemStack(Items.COD));
        helper.destroyBlock(middle);
        check(helper, leftTable.material().getItem() == Items.COD,
                "neighbour lost its material");
        PrepTableBlockEntity rightTable = helper.getBlockEntity(right);
        check(helper, rightTable.material().isEmpty(), "neighbour gained material");
        int fishDrops = 0;
        int knifeDrops = 0;
        for (var drop : helper.getEntities(EntityType.ITEM)) {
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
        BlockPos pos = new BlockPos(1, 1, 1);
        for (int x = 0; x < 4; x++) {
            helper.setBlock(new BlockPos(x, 1, 1), ModBlocks.PREP_TABLE.get());
        }
        PrepTableBlockEntity table = helper.getBlockEntity(pos);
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
        for (var drop : helper.getEntities(EntityType.ITEM)) {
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
        PrepTableBlockEntity table = helper.getBlockEntity(pos);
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
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == ModItems.PUFFERFISH_FILLET.get()) {
                if (drop.getItem().get(ModDataComponents.POISON) != null) {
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
    public static void actionTableRow06(GameTestHelper helper) { row(helper, Held.EMPTY, true, Hit.MATERIAL, Action.NONE); }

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
    public static void actionTableRow17(GameTestHelper helper) { row(helper, Held.TOOL, false, Hit.EMPTY, Action.NONE); }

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
