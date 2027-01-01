package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.KamadoBlock;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishPortions;
import com.kuronami.ricetomeetyou.furniture.SinkBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.DonabeBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselStyle;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** Wave 10 総合 GameTest（KURA-045 / 047 / 053 / 055 / 056）。 */
@GameTestHolder("rice_to_meet_you")
public class Wave10GameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void multiBiteTonkatsuAndAntiDupAndRamenBroth(GameTestHelper helper) {
        BlockPos platePos = new BlockPos(0, 2, 1);
        helper.setBlock(platePos, ModBlocks.PLATE.get().defaultBlockState());
        VesselBlockEntity plate = helper.getBlockEntity(platePos);

        // とんかつを盛る（4回食べ分け）
        ItemStack tonkatsu = new ItemStack(ModItems.TONKATSU.get());
        Player placer = mockPlayer(helper, tonkatsu, false);
        check(helper, helper.getBlockState(platePos).useItemOn(tonkatsu, helper.getLevel(), placer,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(platePos), 0.15F, 0.15F))
                == ItemInteractionResult.SUCCESS, "failed to place tonkatsu");
        int cell = plate.contents().cellsForPersistence().keySet().iterator().next();
        check(helper, plate.contents().maxPortions(cell) == 4, "tonkatsu maxPortions != 4");
        check(helper, plate.contents().bitesRemaining(cell) == 4, "tonkatsu initial bites != 4");

        // 1口目: 4 -> 3（盤面に残り、食べかけは回収・ホッパー搬出・破壊ドロップ不可）
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        eater.getFoodData().setFoodLevel(10);
        check(helper, helper.getBlockState(platePos).useWithoutItem(helper.getLevel(), eater,
                hitAt(helper.absolutePos(platePos), 0.15F, 0.15F)) == InteractionResult.SUCCESS,
                "1st bite failed");
        check(helper, plate.contents().bitesRemaining(cell) == 3, "bites after 1st != 3");
        check(helper, plate.contents().isPartiallyEaten(cell), "cell not marked partially eaten");
        check(helper, eater.getFoodData().getFoodLevel() > 10, "1st bite did not restore food");

        // しゃがみ回収不可
        Player sneaker = mockPlayer(helper, ItemStack.EMPTY, true);
        helper.getBlockState(platePos).useWithoutItem(helper.getLevel(), sneaker,
                hitAt(helper.absolutePos(platePos), 0.15F, 0.15F));
        check(helper, plate.contents().bitesRemaining(cell) == 3, "sneak took partially eaten dish");
        check(helper, sneaker.getMainHandItem().isEmpty(), "sneak duplicated partially eaten dish");

        // ホッパー搬出不可
        IItemHandler port = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(platePos), Direction.DOWN);
        check(helper, port != null && port.extractItem(0, 1, false).isEmpty(),
                "hopper extracted partially eaten dish");

        // 残り3口（3->2->1->空）
        for (int expect : new int[]{2, 1, 0}) {
            check(helper, helper.getBlockState(platePos).useWithoutItem(helper.getLevel(), eater,
                    hitAt(helper.absolutePos(platePos), 0.15F, 0.15F)) == InteractionResult.SUCCESS,
                    "bite toward " + expect + " failed");
            check(helper, plate.contents().bitesRemaining(cell) == expect,
                    "expected bites " + expect + " got " + plate.contents().bitesRemaining(cell));
        }
        check(helper, plate.contents().isEmpty(), "plate not empty after 4th bite");

        // ラーメン3回食べ分け -> 最後の一口でのみ残汁（brothRemnant）へ変化
        BlockPos bowlPos = new BlockPos(2, 2, 1);
        helper.setBlock(bowlPos, ModBlocks.DONBURI.get().defaultBlockState());
        VesselBlockEntity bowl = helper.getBlockEntity(bowlPos);
        ItemStack ramen = new ItemStack(ModItems.TONKOTSU_RAMEN.get());
        Player ramenPlacer = mockPlayer(helper, ramen, false);
        check(helper, helper.getBlockState(bowlPos).useItemOn(ramen, helper.getLevel(), ramenPlacer,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(bowlPos), 0.5F, 0.5F))
                == ItemInteractionResult.SUCCESS, "failed to place ramen");
        int ramenCell = bowl.contents().cellsForPersistence().keySet().iterator().next();
        check(helper, DishPortions.maxPortionsOn("donburi", new ItemStack(ModItems.TONKOTSU_RAMEN.get())) == 3,
                "ramen portions != 3");
        check(helper, bowl.contents().bitesRemaining(ramenCell) == 3, "ramen initial bites != 3");

        helper.getBlockState(bowlPos).useWithoutItem(helper.getLevel(), eater,
                hitAt(helper.absolutePos(bowlPos), 0.5F, 0.5F));
        check(helper, bowl.contents().bitesRemaining(ramenCell) == 2, "ramen bites after 1st != 2");
        check(helper, !BowlAssembly.isBrothOnly(bowl.contents().placedItems()), "ramen turned into broth too early");

        helper.getBlockState(bowlPos).useWithoutItem(helper.getLevel(), eater,
                hitAt(helper.absolutePos(bowlPos), 0.5F, 0.5F));
        check(helper, bowl.contents().bitesRemaining(ramenCell) == 1, "ramen bites after 2nd != 1");

        helper.getBlockState(bowlPos).useWithoutItem(helper.getLevel(), eater,
                hitAt(helper.absolutePos(bowlPos), 0.5F, 0.5F));
        check(helper, BowlAssembly.isBrothOnly(bowl.contents().placedItems()),
                "ramen did not leave broth remnant on final bite");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselStyleSwapPreservesPlatedDishAndDropsStyle(GameTestHelper helper) {
        BlockPos platePos = new BlockPos(0, 2, 1);
        helper.setBlock(platePos, ModBlocks.PLATE.get().defaultBlockState());
        VesselBlockEntity plate = helper.getBlockEntity(platePos);

        // とんかつを盛った状態で着せ替え
        ItemStack tonkatsu = new ItemStack(ModItems.TONKATSU.get());
        Player p = mockPlayer(helper, tonkatsu, false);
        helper.getBlockState(platePos).useItemOn(tonkatsu, helper.getLevel(), p,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(platePos), 0.2F, 0.2F));
        check(helper, plate.contents().count() == 1, "dish not placed before style swap");

        // ハサミで4色サイクル（耐久消費なし・中身保持）
        ItemStack shears = new ItemStack(Items.SHEARS);
        Player shearPlayer = mockPlayer(helper, shears, false);
        helper.getBlockState(platePos).useItemOn(shears, helper.getLevel(), shearPlayer,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(platePos), 0.5F, 0.5F));
        check(helper, helper.getBlockState(platePos).getValue(VesselStyle.STYLE) == VesselStyle.BLACK,
                "shears did not switch plate to BLACK");
        check(helper, shears.getDamageValue() == 0, "shears lost durability");
        check(helper, ((VesselBlockEntity) helper.getBlockEntity(platePos)).contents().count() == 1,
                "dish lost during shears style swap");

        // 赤染料で VERMILION へ（1個消費・中身保持）
        ItemStack redDye = new ItemStack(Items.RED_DYE, 2);
        Player dyePlayer = mockPlayer(helper, redDye, false);
        helper.getBlockState(platePos).useItemOn(redDye, helper.getLevel(), dyePlayer,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(platePos), 0.5F, 0.5F));
        check(helper, helper.getBlockState(platePos).getValue(VesselStyle.STYLE) == VesselStyle.VERMILION,
                "red dye did not switch plate to VERMILION");
        check(helper, redDye.getCount() == 1, "red dye was not consumed by 1");
        check(helper, ((VesselBlockEntity) helper.getBlockEntity(platePos)).contents().count() == 1,
                "dish lost during dye style swap");

        // getDrops でスタイルがアイテムに引き継がれる
        ServerLevel level = helper.getLevel();
        BlockState vermilionState = helper.getBlockState(platePos);
        LootParams.Builder loot = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(platePos)))
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY);
        List<ItemStack> drops = vermilionState.getDrops(loot);
        check(helper, !drops.isEmpty(), "no drops from styled plate");
        check(helper, VesselStyle.readFrom(drops.get(0)) == VesselStyle.VERMILION,
                "dropped plate did not preserve VERMILION style");

        // 土鍋も閉蓋のまま着せ替え可能
        BlockPos donabePos = new BlockPos(2, 2, 1);
        helper.setBlock(donabePos, ModBlocks.DONABE.get().defaultBlockState());
        ItemStack whiteDye = new ItemStack(Items.WHITE_DYE, 1);
        Player donabeDyePlayer = mockPlayer(helper, whiteDye, false);
        helper.getBlockState(donabePos).useItemOn(whiteDye, helper.getLevel(), donabeDyePlayer,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(donabePos), 0.5F, 0.5F));
        check(helper, helper.getBlockState(donabePos).getValue(VesselStyle.STYLE) == VesselStyle.CREAM,
                "white dye did not switch closed donabe to CREAM");
        check(helper, !helper.getBlockState(donabePos).getValue(DonabeBlock.OPEN),
                "dyeing closed donabe accidentally opened lid");
        check(helper, ModDataComponents.get(VesselStyle.styledStack(ModBlocks.PLATE.get().defaultBlockState()),
                ModDataComponents.VESSEL_STYLE) == null,
                "DEFAULT style should omit VESSEL_STYLE component");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sinkConnectsHorizontallyWithExactlyOneFaucet(GameTestHelper helper) {
        BlockPos p0 = new BlockPos(0, 2, 1);
        BlockPos p1 = new BlockPos(1, 2, 1);
        BlockPos p2 = new BlockPos(2, 2, 1);
        BlockState north = ModBlocks.SINK.get().defaultBlockState().setValue(SinkBlock.FACING, Direction.NORTH);

        helper.setBlock(p0, north);
        check(helper, helper.getBlockState(p0).getValue(SinkBlock.PART) == SinkBlock.SinkPart.SINGLE,
                "1 sink not SINGLE");
        check(helper, helper.getBlockState(p0).getValue(SinkBlock.HAS_FAUCET),
                "1 sink has no faucet");

        // 2連結 -> 蛇口はちょうど1個
        helper.setBlock(p1, north);
        check(helper, countFaucets(helper, p0, p1) == 1,
                "2 connected sinks must have exactly 1 faucet, got " + countFaucets(helper, p0, p1));
        check(helper, helper.getBlockState(p0).getValue(SinkBlock.PART) != SinkBlock.SinkPart.SINGLE
                && helper.getBlockState(p1).getValue(SinkBlock.PART) != SinkBlock.SinkPart.SINGLE,
                "2 sinks did not connect");

        // 3連結 -> 中央が MIDDLE かつ蛇口ちょうど1個
        helper.setBlock(p2, north);
        check(helper, helper.getBlockState(p1).getValue(SinkBlock.PART) == SinkBlock.SinkPart.MIDDLE,
                "middle of 3 sinks is not MIDDLE");
        check(helper, countFaucets(helper, p0, p1, p2) == 1,
                "3 connected sinks must have exactly 1 faucet, got " + countFaucets(helper, p0, p1, p2));
        check(helper, helper.getBlockState(p1).getValue(SinkBlock.HAS_FAUCET),
                "middle of 3 sinks should carry the single faucet");

        // 中央を壊すと両端が SINGLE に戻りそれぞれ蛇口が復活
        helper.getLevel().removeBlock(helper.absolutePos(p1), false);
        check(helper, helper.getBlockState(p0).getValue(SinkBlock.PART) == SinkBlock.SinkPart.SINGLE
                && helper.getBlockState(p0).getValue(SinkBlock.HAS_FAUCET),
                "left sink did not revert to SINGLE with faucet");
        check(helper, helper.getBlockState(p2).getValue(SinkBlock.PART) == SinkBlock.SinkPart.SINGLE
                && helper.getBlockState(p2).getValue(SinkBlock.HAS_FAUCET),
                "right sink did not revert to SINGLE with faucet");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void deviceSingleInsertVsSneakStackAndAutoMergeOnRetrieve(GameTestHelper helper) {
        BlockPos kamadoPos = new BlockPos(1, 1, 1);
        BlockPos fryerPos = new BlockPos(1, 2, 1);
        helper.setBlock(kamadoPos, ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        helper.setBlock(fryerPos, ModBlocks.FRYER.get().defaultBlockState());
        DeviceBlockEntity fryer = helper.getBlockEntity(fryerPos);
        fryer.fillFluid(DeviceBlockEntity.OIL_ID, 2000, false);

        // KURA-055: 通常右クリックは1個ずつ投入（2回目も同一スロットへ積む）
        ItemStack chicken = new ItemStack(ModItems.SEASONED_CHICKEN.get(), 16);
        Player normal = mockPlayer(helper, chicken, false);
        helper.getBlockState(fryerPos).useItemOn(chicken, helper.getLevel(), normal,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(fryerPos), 0.5F, 0.5F));
        check(helper, chicken.getCount() == 15, "normal click should consume 1, left=" + chicken.getCount());
        check(helper, fryer.stackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 1,
                "INPUT_A count should be 1");
        check(helper, fryer.stackInSlot(DeviceBlockEntity.INPUT_B).isEmpty(),
                "INPUT_B should stay empty");

        helper.getBlockState(fryerPos).useItemOn(chicken, helper.getLevel(), normal,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(fryerPos), 0.5F, 0.5F));
        check(helper, chicken.getCount() == 14, "2nd normal click should consume 1, left=" + chicken.getCount());
        check(helper, fryer.stackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 2,
                "2nd normal click should stack into INPUT_A");
        check(helper, fryer.stackInSlot(DeviceBlockEntity.INPUT_B).isEmpty(),
                "2nd normal click polluted INPUT_B");

        // しゃがみ右クリックで残り全スタックまとめて投入
        Player sneak = mockPlayer(helper, chicken, true);
        helper.getBlockState(fryerPos).useItemOn(chicken, helper.getLevel(), sneak,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(fryerPos), 0.5F, 0.5F));
        check(helper, sneak.getMainHandItem().isEmpty(), "sneak click should insert full stack");
        check(helper, fryer.stackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 16,
                "INPUT_A should have all 16 after sneak insert");

        // KURA-056: 同じ料理を素手で2回連続回収しても1スロット2個へ自動合流する
        fryer.setStackInSlot(DeviceBlockEntity.INPUT_A, ItemStack.EMPTY);
        Player retriever = mockPlayer(helper, ItemStack.EMPTY, false);
        // 既存スロット(slot 5)に1個ある状態で、メインハンドが空でも既存スタックへ合流する！
        retriever.getInventory().setItem(5, new ItemStack(ModItems.TONKATSU.get(), 1));
        fryer.setStackInSlot(DeviceBlockEntity.OUTPUT, new ItemStack(ModItems.TONKATSU.get(), 1));
        helper.getBlockState(fryerPos).useWithoutItem(helper.getLevel(), retriever,
                hitAt(helper.absolutePos(fryerPos), 0.5F, 0.5F));
        check(helper, retriever.getInventory().getItem(5).getCount() == 2,
                "retrieved dish did not auto-merge into existing stack at slot 5: got "
                        + retriever.getInventory().getItem(5).getCount());
        check(helper, retriever.getMainHandItem().isEmpty(),
                "main hand should remain empty when merged into existing stack");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cloneStackOnPartiallyEatenOrBrothReturnsStyledVessel(GameTestHelper helper) {
        // 1. 食べかけ(3/4)とんかつを載せた黒漆皿の中クリック → 新品とんかつではなく黒漆皿本体を返す
        BlockPos platePos = new BlockPos(0, 2, 1);
        helper.setBlock(platePos, ModBlocks.PLATE.get().defaultBlockState()
                .setValue(VesselStyle.STYLE, VesselStyle.BLACK));
        ItemStack tonkatsu = new ItemStack(ModItems.TONKATSU.get());
        Player placer = mockPlayer(helper, tonkatsu, false);
        helper.getBlockState(platePos).useItemOn(tonkatsu, helper.getLevel(), placer,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(platePos), 0.2F, 0.2F));
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        helper.getBlockState(platePos).useWithoutItem(helper.getLevel(), eater,
                hitAt(helper.absolutePos(platePos), 0.2F, 0.2F));

        ItemStack clonedPlate = helper.getBlockState(platePos).getCloneItemStack(
                hitAt(helper.absolutePos(platePos), 0.5F, 0.5F),
                helper.getLevel(), helper.absolutePos(platePos), eater);
        check(helper, clonedPlate.is(ModBlocks.PLATE.get().asItem()),
                "partially eaten plate clone must return plate item, got " + clonedPlate);
        check(helper, VesselStyle.readFrom(clonedPlate) == VesselStyle.BLACK,
                "partially eaten plate clone must keep BLACK style, got " + VesselStyle.readFrom(clonedPlate));

        // 2. 残汁(ramen_broth)のみの黒織部丼の中クリック → 残汁ではなく黒織部丼本体を返す
        BlockPos bowlPos = new BlockPos(2, 2, 1);
        helper.setBlock(bowlPos, ModBlocks.DONBURI.get().defaultBlockState()
                .setValue(VesselStyle.STYLE, VesselStyle.BLACK));
        ItemStack ramen = new ItemStack(ModItems.TONKOTSU_RAMEN.get());
        Player rPlacer = mockPlayer(helper, ramen, false);
        helper.getBlockState(bowlPos).useItemOn(ramen, helper.getLevel(), rPlacer,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(bowlPos), 0.5F, 0.5F));
        for (int i = 0; i < 3; i++) {
            helper.getBlockState(bowlPos).useWithoutItem(helper.getLevel(), eater,
                    hitAt(helper.absolutePos(bowlPos), 0.5F, 0.5F));
        }
        VesselBlockEntity bowl = helper.getBlockEntity(bowlPos);
        check(helper, BowlAssembly.isBrothOnly(bowl.contents().placedItems()),
                "expected broth-only bowl after 3 bites");

        ItemStack clonedBowl = helper.getBlockState(bowlPos).getCloneItemStack(
                hitAt(helper.absolutePos(bowlPos), 0.5F, 0.5F),
                helper.getLevel(), helper.absolutePos(bowlPos), eater);
        check(helper, clonedBowl.is(ModBlocks.DONBURI.get().asItem()),
                "broth-only donburi clone must return donburi item, got " + clonedBowl);
        check(helper, VesselStyle.readFrom(clonedBowl) == VesselStyle.BLACK,
                "broth-only donburi clone must keep BLACK style, got " + VesselStyle.readFrom(clonedBowl));
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tableSurfaceTakeVesselAbovePreservesVesselStyle(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        BlockPos platePos = tablePos.above();
        helper.setBlock(tablePos, ModBlocks.ZATAKU.get().defaultBlockState());
        helper.setBlock(platePos, ModBlocks.PLATE.get().defaultBlockState()
                .setValue(VesselStyle.STYLE, VesselStyle.VERMILION));

        Player player = mockPlayer(helper, ItemStack.EMPTY, true);
        boolean taken = com.kuronami.ricetomeetyou.serving.TableSurface.takeVesselAbove(
                helper.getLevel(), helper.absolutePos(tablePos), player);
        check(helper, taken, "TableSurface.takeVesselAbove returned false");
        check(helper, helper.getBlockState(platePos).isAir(), "plate above zataku was not removed");
        ItemStack held = player.getMainHandItem();
        check(helper, held.is(ModBlocks.PLATE.get().asItem()), "player did not receive plate, got " + held);
        check(helper, VesselStyle.readFrom(held) == VesselStyle.VERMILION,
                "taken plate lost VERMILION style, got " + VesselStyle.readFrom(held));
        helper.succeed();
    }

    private static int countFaucets(GameTestHelper helper, BlockPos... positions) {
        int count = 0;
        for (BlockPos p : positions) {
            if (helper.getBlockState(p).getValue(SinkBlock.HAS_FAUCET)) {
                count++;
            }
        }
        return count;
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack mainHand, boolean crouching) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, mainHand);
        player.setShiftKeyDown(crouching);
        if (crouching) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static BlockHitResult hitAt(BlockPos absPos, float u, float v) {
        return new BlockHitResult(
                new Vec3(absPos.getX() + u, absPos.getY() + 0.5D, absPos.getZ() + v),
                Direction.UP, absPos, false);
    }

    private static void check(GameTestHelper helper, boolean cond, String msg) {
        if (!cond) {
            helper.fail(msg);
        }
    }
}
