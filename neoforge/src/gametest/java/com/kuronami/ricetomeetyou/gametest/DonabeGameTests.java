package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.KamadoBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.DonabeBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;
import com.kuronami.ricetomeetyou.serving.VesselStyle;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 土鍋（DonabeBlock）と 0.2.0 Wave 1 新規 18 品の代表レシピ GameTest。 */
@GameTestHolder("rice_to_meet_you")
public class DonabeGameTests {

    private static final BlockPos POS = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void donabeClosedRejectsHopperInsertAndExtract(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState());
        VesselBlockEntity vessel = helper.getBlockEntity(POS);
        check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN), "donabe did not start closed");

        for (Direction side : new Direction[]{Direction.UP, Direction.NORTH, Direction.DOWN}) {
            IItemHandler port = itemPort(helper, POS, side);
            check(helper, port != null, "donabe has no item port from " + side);
            ItemStack remainder = port.insertItem(0, new ItemStack(ModItems.SUKIYAKI.get()), false);
            check(helper, remainder.getCount() == 1, "closed donabe accepted hopper insert from " + side);
            check(helper, vessel.contents().isEmpty(), "closed donabe stored dish from " + side);
        }

        vessel.contents().cellsForPersistence().put(0, new ItemStack(ModItems.SUKIYAKI.get()));
        vessel.markChanged();
        for (Direction side : new Direction[]{Direction.UP, Direction.NORTH, Direction.DOWN}) {
            IItemHandler port = itemPort(helper, POS, side);
            check(helper, port.extractItem(0, 1, false).isEmpty(),
                    "closed donabe allowed hopper extract from " + side);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void donabeClosedRightClickOpensLidWithoutEating(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState().setValue(DonabeBlock.OPEN, true));
        VesselBlockEntity vessel = helper.getBlockEntity(POS);
        placeOnDonabe(helper, POS, new ItemStack(ModItems.SUKIYAKI.get()), 0);
        helper.setBlock(POS, helper.getBlockState(POS).setValue(DonabeBlock.OPEN, false));
        vessel = helper.getBlockEntity(POS);
        vessel.contents().cellsForPersistence().put(0, new ItemStack(ModItems.SUKIYAKI.get()));

        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), bare,
                hitAt(helper.absolutePos(POS), new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                "closed donabe did not respond to bare right click");
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN),
                "bare right click did not open closed donabe");
        check(helper, vessel.contents().count() == 1,
                "opening closed donabe ate the dish inside");

        helper.setBlock(POS, helper.getBlockState(POS).setValue(DonabeBlock.OPEN, false));
        vessel = helper.getBlockEntity(POS);
        vessel.contents().cellsForPersistence().put(0, new ItemStack(ModItems.SUKIYAKI.get()));
        ItemStack held = new ItemStack(ModItems.SUKIYAKI.get());
        Player withDish = mockPlayer(helper, held, false);
        check(helper, helper.getBlockState(POS).useItemOn(held, helper.getLevel(), withDish,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(POS), new float[]{0.5F, 0.5F}))
                == ItemInteractionResult.SUCCESS, "closed donabe did not open on item click");
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN),
                "item right click did not open closed donabe");
        check(helper, vessel.contents().count() == 1 && held.getCount() == 1,
                "opening closed donabe with item placed a second dish");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void donabeAcceptsOneDishForFourServingsRejectsSecondAndLeavesEmptyAfterEating(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState().setValue(DonabeBlock.OPEN, true));
        VesselBlockEntity vessel = helper.getBlockEntity(POS);
        placeOnDonabe(helper, POS, new ItemStack(ModItems.SUKIYAKI.get()), 0);
        check(helper, vessel.contents().count() == 1, "donabe should hold 1 dish entity");
        check(helper, vessel.contents().maxPortions(0) == 4, "donabe dish maxPortions != 4");
        check(helper, vessel.contents().bitesRemaining(0) == 4, "donabe dish initial bites != 4");

        ItemStack second = new ItemStack(ModItems.SUKIYAKI.get());
        Player secondPlayer = mockPlayer(helper, second, false);
        check(helper, helper.getBlockState(POS).useItemOn(second, helper.getLevel(), secondPlayer,
                InteractionHand.MAIN_HAND, hitOnPot(helper.absolutePos(POS), 0))
                == ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION,
                "donabe accepted a 2nd sukiyaki");
        check(helper, vessel.contents().count() == 1 && second.getCount() == 1,
                "2nd sukiyaki mutated donabe or stack");

        ItemStack oden = new ItemStack(ModItems.ODEN.get());
        Player mixer = mockPlayer(helper, oden, false);
        check(helper, helper.getBlockState(POS).useItemOn(oden, helper.getLevel(), mixer,
                InteractionHand.MAIN_HAND, hitOnPot(helper.absolutePos(POS), 0))
                == ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION,
                "donabe allowed mixing oden into sukiyaki");
        check(helper, vessel.contents().count() == 1 && oden.getCount() == 1,
                "mixed dish mutated donabe or stack");

        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        for (int expect : new int[]{3, 2, 1, 0}) {
            eater.getFoodData().setFoodLevel(10);
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                    hitOnPot(helper.absolutePos(POS), 0)) == InteractionResult.SUCCESS,
                    "donabe refused to serve bite toward " + expect);
            check(helper, eater.getFoodData().getFoodLevel() > 10,
                    "donabe bite toward " + expect + " did not restore hunger");
            check(helper, vessel.contents().bitesRemaining(0) == expect,
                    "expected donabe bites " + expect + " got " + vessel.contents().bitesRemaining(0));
        }
        check(helper, vessel.contents().isEmpty(), "donabe was not empty after 4 bites");
        check(helper, helper.getBlockState(POS).is(ModBlocks.DONABE.get()),
                "empty donabe disappeared after eating");
        check(helper, countInInventory(eater, ModItems.DONABE.get()) == 0,
                "eating from donabe duplicated donabe item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void donabeOpenLidRejectsUnacceptedItemClickWithoutConsuming(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState().setValue(DonabeBlock.OPEN, true));
        VesselBlockEntity vessel = helper.getBlockEntity(POS);
        BlockPos abs = helper.absolutePos(POS);

        ItemStack stick = new ItemStack(Items.STICK);
        Player clicker = mockPlayer(helper, stick, false);
        check(helper, helper.getBlockState(POS).useItemOn(stick, helper.getLevel(), clicker,
                InteractionHand.MAIN_HAND, hitAt(abs, new float[]{0.5F, 0.5F}))
                == ItemInteractionResult.SUCCESS,
                "open donabe did not reject an unaccepted item click");
        check(helper, stick.getCount() == 1, "rejecting an unaccepted item consumed the stack");
        check(helper, vessel.contents().isEmpty(), "rejecting an unaccepted item stored it in donabe");
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN),
                "rejecting an unaccepted item closed the donabe lid");

        ItemStack sneakStack = new ItemStack(Items.STICK);
        Player sneaker = mockPlayer(helper, sneakStack, true);
        check(helper, helper.getBlockState(POS).useItemOn(sneakStack, helper.getLevel(), sneaker,
                InteractionHand.MAIN_HAND, hitAt(abs, new float[]{0.5F, 0.5F}))
                == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION,
                "sneaking click on donabe was swallowed instead of falling through to vanilla placement");
        check(helper, sneakStack.getCount() == 1 && vessel.contents().isEmpty(),
                "sneaking rejected click mutated dish or stack");

        placeOnDonabe(helper, POS, new ItemStack(ModItems.SUKIYAKI.get()), 0);
        ItemStack stickWithDish = new ItemStack(Items.STICK);
        Player mixedClicker = mockPlayer(helper, stickWithDish, false);
        check(helper, helper.getBlockState(POS).useItemOn(stickWithDish, helper.getLevel(), mixedClicker,
                InteractionHand.MAIN_HAND, hitAt(abs, new float[]{0.5F, 0.5F}))
                == ItemInteractionResult.SUCCESS,
                "open donabe with dish did not reject an unaccepted item click");
        check(helper, stickWithDish.getCount() == 1 && vessel.contents().count() == 1,
                "rejecting an unaccepted item with dish mutated dish or stack");

        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        for (int b = 0; b < 4; b++) {
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                    hitOnPot(abs, 0)) == InteractionResult.SUCCESS,
                    "bare-hand eating broke on bite " + b);
        }
        check(helper, vessel.contents().isEmpty(), "bare-hand eating left the dish inside after 4 bites");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void donabePartiallyEatenAntiDupAndLidCycle(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState()
                .setValue(DonabeBlock.OPEN, true)
                .setValue(VesselStyle.STYLE, VesselStyle.BLACK));
        VesselBlockEntity vessel = helper.getBlockEntity(POS);
        BlockPos abs = helper.absolutePos(POS);
        placeOnDonabe(helper, POS, new ItemStack(ModItems.SUKIYAKI.get()), 0);

        // 1口目: 4 -> 3（食べかけ Anti-Dup 全経路検証）
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                hitOnPot(abs, 0)) == InteractionResult.SUCCESS, "1st bite failed");
        check(helper, vessel.contents().bitesRemaining(0) == 3, "expected 3/4 after 1st bite");

        // 食べかけ 3/4 でホッパー搬出不可・中クリックは黒土鍋本体
        IItemHandler port = itemPort(helper, POS, Direction.DOWN);
        check(helper, port != null && port.extractItem(0, 1, false).isEmpty(),
                "hopper extracted partially eaten donabe dish (3/4)");
        ItemStack clonedPartial = helper.getBlockState(POS).getCloneItemStack(
                hitOnPot(abs, 0), helper.getLevel(), abs, eater);
        check(helper, clonedPartial.is(ModItems.DONABE.get())
                        && VesselStyle.readFrom(clonedPartial) == VesselStyle.BLACK,
                "middle click on 3/4 donabe must return BLACK donabe, got " + clonedPartial);

        // 2口目: 3 -> 2
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                hitOnPot(abs, 0)) == InteractionResult.SUCCESS, "2nd bite failed");
        check(helper, vessel.contents().bitesRemaining(0) == 2, "expected 2/4 after 2nd bite");

        // 食べかけ中に鍋をしゃがみ右クリック -> 回収されず蓋外し (OPEN=true, LID_OFF=true)
        Player sneaker = mockPlayer(helper, ItemStack.EMPTY, true);
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), sneaker,
                hitOnPot(abs, 0)) == InteractionResult.SUCCESS,
                "sneak pot click did not lift lid off open donabe mid-meal");
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                "donabe did not enter lid_off=true state on sneak click while partially eaten");
        check(helper, vessel.contents().bitesRemaining(0) == 2
                        && countInInventory(sneaker, ModItems.SUKIYAKI.get()) == 0,
                "lid-off transition must preserve 2/4 servings without taking");

        // 蓋外し中に3口目 (2 -> 1)、その後しゃがみクリック -> 閉蓋 (OPEN=false, LID_OFF=false)
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                hitOnPot(abs, 0)) == InteractionResult.SUCCESS,
                "failed to eat 3rd serving while lid is off");
        check(helper, vessel.contents().bitesRemaining(0) == 1, "expected 1/4 before closing");

        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), sneaker,
                hitOnPot(abs, 0)) == InteractionResult.SUCCESS,
                "sneak click on lid-off donabe did not close lid");
        check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && !helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                "donabe must be closed (open=false, lid_off=false)");
        check(helper, vessel.contents().bitesRemaining(0) == 1
                        && countInInventory(sneaker, ModItems.SUKIYAKI.get()) == 0,
                "closing lid-off donabe must preserve 1/4 serving inside");

        // 1/4 食べかけのまま破壊しても料理はドロップせず、土鍋本体のみドロップ
        helper.getLevel().destroyBlock(abs, true);
        int droppedDonabe = 0;
        int droppedSukiyaki = 0;
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == ModItems.DONABE.get()) {
                droppedDonabe += drop.getItem().getCount();
                check(helper, VesselStyle.readFrom(drop.getItem()) == VesselStyle.BLACK,
                        "dropped donabe lost BLACK style");
            }
            if (drop.getItem().getItem() == ModItems.SUKIYAKI.get()) {
                droppedSukiyaki += drop.getItem().getCount();
            }
        }
        check(helper, droppedDonabe == 1, "breaking partially eaten donabe dropped " + droppedDonabe + " donabes");
        check(helper, droppedSukiyaki == 0,
                "breaking partially eaten donabe (1/4) must NOT drop sukiyaki, got " + droppedSukiyaki);

        // 未飲食満タン (4/4) 閉蓋のまま破壊すると土鍋 + すき焼きが1個ずつドロップ
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState().setValue(DonabeBlock.OPEN, true));
        placeOnDonabe(helper, POS, new ItemStack(ModItems.SUKIYAKI.get()), 0);
        helper.getLevel().setBlock(abs, helper.getBlockState(POS).setValue(DonabeBlock.OPEN, false), Block.UPDATE_ALL);
        helper.getLevel().destroyBlock(abs, true);
        int untouchedSukiyaki = 0;
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == ModItems.SUKIYAKI.get()) {
                untouchedSukiyaki += drop.getItem().getCount();
            }
        }
        check(helper, untouchedSukiyaki == 1,
                "breaking untouched closed donabe must drop 1 sukiyaki, got " + untouchedSukiyaki);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void donabeLidClickOpenCloseAndPotEatSeparation(GameTestHelper helper) {
        BlockPos zatakuPos = POS.below();
        helper.setBlock(zatakuPos, ModBlocks.ZATAKU.get().defaultBlockState());

        // 4方位 × sink=8 で蓋クリック vs 鍋本体・料理クリックを検証
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState()
                    .setValue(VesselBlock.FACING, facing)
                    .setValue(VesselBlock.SINK, 8));
            BlockPos abs = helper.absolutePos(POS);

            // 1. 閉蓋時の形状確認（2..14, 0..10.5, 2..14 + sink）
            AABB closedBounds = helper.getBlockState(POS).getShape(helper.getLevel(), abs).bounds();
            check(helper, near(closedBounds.minY, -8.0D / 16.0D)
                            && near(closedBounds.maxY, (10.5D - 8.0D) / 16.0D),
                    facing + " closed shape bounds unexpected: " + closedBounds);

            // 2. 閉蓋時はどこをクリックしても開蓋 (OPEN=true, LID_OFF=false)
            Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), bare,
                    hitOnPot(abs, 8)) == InteractionResult.SUCCESS, facing + " closed->open failed");
            check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                            && !helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                    facing + " did not enter propped open");

            // 3. 立てかけ開蓋の getShape は蓋を含み、getCollisionShape は歩行を邪魔しない低い形状
            AABB openBounds = helper.getBlockState(POS).getShape(helper.getLevel(), abs).bounds();
            AABB colBounds = helper.getBlockState(POS).getCollisionShape(helper.getLevel(), abs).bounds();
            check(helper, openBounds.maxY > (14.0D - 8.0D) / 16.0D,
                    facing + " open shape must include raised lid: " + openBounds);
            check(helper, colBounds.maxY <= (5.5D - 8.0D) / 16.0D + 1.0E-6D,
                    facing + " collision shape must not include raised lid: " + colBounds);

            // 4. 空鍋で蓋クリック（素手 -> 閉蓋）、再び開けて蓋クリック（しゃがみ -> 蓋外し）、蓋外し時しゃがみ -> 閉蓋
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), bare,
                    hitOnLid(abs, facing, 8)) == InteractionResult.SUCCESS, facing + " lid bare->close failed");
            check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN),
                    facing + " bare lid click did not close");

            helper.getBlockState(POS).useWithoutItem(helper.getLevel(), bare, hitOnPot(abs, 8));
            Player sneak = mockPlayer(helper, ItemStack.EMPTY, true);
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), sneak,
                    hitOnLid(abs, facing, 8)) == InteractionResult.SUCCESS, facing + " lid sneak->lid_off failed");
            check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                            && helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                    facing + " sneak lid click did not enter lid_off");
            AABB lidOffBounds = helper.getBlockState(POS).getShape(helper.getLevel(), abs).bounds();
            check(helper, lidOffBounds.maxY <= (5.5D - 8.0D) / 16.0D + 1.0E-6D,
                    facing + " lid_off shape must match pot body: " + lidOffBounds);

            // 蓋外し空鍋：素手でも閉蓋
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), bare,
                    hitOnPot(abs, 8)) == InteractionResult.SUCCESS, facing + " lid_off empty bare->close failed");
            check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                            && !helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                    facing + " lid_off empty bare click did not close");

            // 5. 空鍋で鍋本体クリック（素手 -> 閉蓋、しゃがみ -> 蓋外し）
            helper.getBlockState(POS).useWithoutItem(helper.getLevel(), bare, hitOnPot(abs, 8));
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), bare,
                    hitOnPot(abs, 8)) == InteractionResult.SUCCESS, facing + " empty pot bare->close failed");
            check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN),
                    facing + " bare empty pot click did not close");

            helper.getBlockState(POS).useWithoutItem(helper.getLevel(), bare, hitOnPot(abs, 8));
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), sneak,
                    hitOnPot(abs, 8)) == InteractionResult.SUCCESS, facing + " empty pot sneak->lid_off failed");
            check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                            && helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                    facing + " sneak empty pot click did not remove lid");
            helper.getBlockState(POS).useWithoutItem(helper.getLevel(), sneak, hitOnPot(abs, 8));
        }

        // 6. 未飲食満タン（4/4）の立てかけ開蓋時：蓋しゃがみ -> 蓋外し（回収しない）／鍋しゃがみ -> 回収
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState()
                .setValue(VesselBlock.FACING, Direction.NORTH)
                .setValue(VesselBlock.SINK, 8)
                .setValue(DonabeBlock.OPEN, true));
        BlockPos abs = helper.absolutePos(POS);
        placeOnDonabe(helper, POS, new ItemStack(ModItems.SUKIYAKI.get()), 0);

        Player lidRemover = mockPlayer(helper, ItemStack.EMPTY, true);
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), lidRemover,
                hitOnLid(abs, Direction.NORTH, 8)) == InteractionResult.SUCCESS, "lid sneak on full dish failed");
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF)
                        && countInInventory(lidRemover, ModItems.SUKIYAKI.get()) == 0,
                "sneak clicking lid on full dish must remove lid without taking dish");

        // 蓋外し中（料理あり）のしゃがみ右クリック -> 常に蓋を戻して閉蓋（回収しない）
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), lidRemover,
                hitOnPot(abs, 8)) == InteractionResult.SUCCESS, "sneak on lid_off with full dish failed");
        check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && !helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF)
                        && countInInventory(lidRemover, ModItems.SUKIYAKI.get()) == 0,
                "sneak on lid_off must close lid without taking dish");

        // 開蓋し直し、鍋本体／料理を素手クリック -> 食べずにではなく食べる(4->3)のではなく先に未飲食回収テスト
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), bare, hitOnPot(abs, 8));
        Player taker = mockPlayer(helper, ItemStack.EMPTY, true);
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), taker,
                hitOnPot(abs, 8)) == InteractionResult.SUCCESS, "sneak on untouched pot/dish failed");
        check(helper, countInInventory(taker, ModItems.SUKIYAKI.get()) == 1
                        && ((VesselBlockEntity) helper.getBlockEntity(POS)).contents().isEmpty(),
                "sneak clicking untouched dish on pot must take it back");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void plateSeparatesMultiBiteMainFromSmallMultiDishes(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.PLATE.get().defaultBlockState());
        VesselBlockEntity plate = helper.getBlockEntity(POS);
        BlockPos abs = helper.absolutePos(POS);

        // 大皿主菜（tonkatsu, 4口）は空皿に1個だけ載り、2枚目も小品追加も拒否
        ItemStack tonkatsu1 = new ItemStack(ModItems.TONKATSU.get());
        Player p1 = mockPlayer(helper, tonkatsu1, false);
        check(helper, helper.getBlockState(POS).useItemOn(tonkatsu1, helper.getLevel(), p1,
                InteractionHand.MAIN_HAND, hitAt(abs, new float[]{0.2F, 0.2F})) == ItemInteractionResult.SUCCESS,
                "empty plate refused tonkatsu");

        ItemStack tonkatsu2 = new ItemStack(ModItems.TONKATSU.get());
        Player p2 = mockPlayer(helper, tonkatsu2, false);
        check(helper, helper.getBlockState(POS).useItemOn(tonkatsu2, helper.getLevel(), p2,
                InteractionHand.MAIN_HAND, hitAt(abs, new float[]{0.8F, 0.8F}))
                == ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION,
                "plate with tonkatsu accepted 2nd tonkatsu");
        check(helper, tonkatsu2.getCount() == 1 && plate.contents().count() == 1,
                "2nd tonkatsu mutated plate");

        ItemStack onigiri = new ItemStack(ModItems.SALT_ONIGIRI.get());
        Player p3 = mockPlayer(helper, onigiri, false);
        check(helper, helper.getBlockState(POS).useItemOn(onigiri, helper.getLevel(), p3,
                InteractionHand.MAIN_HAND, hitAt(abs, new float[]{0.8F, 0.8F}))
                == ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION,
                "plate with tonkatsu accepted a small side dish");
        check(helper, onigiri.getCount() == 1 && plate.contents().count() == 1,
                "side dish mutated tonkatsu plate");

        // 小品（salt_onigiri, 1口）は複数載せ可だが、大皿主菜の混載は拒否
        helper.getLevel().destroyBlock(abs, false);
        helper.setBlock(POS, ModBlocks.PLATE.get().defaultBlockState());
        plate = helper.getBlockEntity(POS);
        placeOnVessel(helper, POS, ModItems.SALT_ONIGIRI.get());
        ItemStack onigiri2 = new ItemStack(ModItems.SALT_ONIGIRI.get());
        Player p4 = mockPlayer(helper, onigiri2, false);
        check(helper, helper.getBlockState(POS).useItemOn(onigiri2, helper.getLevel(), p4,
                InteractionHand.MAIN_HAND, hitAt(abs, new float[]{0.8F, 0.8F})) == ItemInteractionResult.SUCCESS,
                "plate with small dish refused 2nd small dish");
        check(helper, plate.contents().count() == 2, "expected 2 small dishes on plate");

        ItemStack lateTonkatsu = new ItemStack(ModItems.TONKATSU.get());
        Player p5 = mockPlayer(helper, lateTonkatsu, false);
        check(helper, helper.getBlockState(POS).useItemOn(lateTonkatsu, helper.getLevel(), p5,
                InteractionHand.MAIN_HAND, hitAt(abs, new float[]{0.5F, 0.5F}))
                == ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION,
                "plate with small dishes accepted multi-bite main dish");
        check(helper, lateTonkatsu.getCount() == 1 && plate.contents().count() == 2,
                "rejected main dish mutated small-dish plate");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselPickBlockReturnsDishWhenServedAndVesselWhenEmptyOrClosed(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(POS);
        Player picker = mockPlayer(helper, ItemStack.EMPTY, false);
        BlockHitResult centerHit = hitAt(abs, new float[]{0.5F, 0.5F});

        // 1. Empty plate -> plate; plated tonkatsu -> tonkatsu (count 1)
        helper.setBlock(POS, ModBlocks.PLATE.get().defaultBlockState());
        ItemStack emptyPlatePick = helper.getBlockState(POS).getCloneItemStack(centerHit, helper.getLevel(), abs, picker);
        check(helper, emptyPlatePick.getItem() == ModItems.PLATE.get() && emptyPlatePick.getCount() == 1,
                "empty plate pick block expected plate, got " + emptyPlatePick);
        placeOnVessel(helper, POS, ModItems.TONKATSU.get());
        ItemStack servedPlatePick = helper.getBlockState(POS).getCloneItemStack(centerHit, helper.getLevel(), abs, picker);
        check(helper, servedPlatePick.getItem() == ModItems.TONKATSU.get() && servedPlatePick.getCount() == 1,
                "plated tonkatsu pick block expected tonkatsu, got " + servedPlatePick);

        // 2. Sushi geta with salmon nigiri -> salmon nigiri
        helper.getLevel().destroyBlock(abs, false);
        helper.setBlock(POS, ModBlocks.SUSHI_GETA.get().defaultBlockState());
        placeOnVessel(helper, POS, ModItems.SALMON_NIGIRI.get());
        ItemStack getaPick = helper.getBlockState(POS).getCloneItemStack(centerHit, helper.getLevel(), abs, picker);
        check(helper, getaPick.getItem() == ModItems.SALMON_NIGIRI.get() && getaPick.getCount() == 1,
                "sushi_geta pick block expected salmon_nigiri, got " + getaPick);

        // 3. Donburi with cooked_rice -> cooked_rice
        helper.getLevel().destroyBlock(abs, false);
        helper.setBlock(POS, ModBlocks.DONBURI.get().defaultBlockState());
        placeOnVessel(helper, POS, ModItems.COOKED_RICE.get());
        ItemStack donburiPick = helper.getBlockState(POS).getCloneItemStack(centerHit, helper.getLevel(), abs, picker);
        check(helper, donburiPick.getItem() == ModItems.COOKED_RICE.get() && donburiPick.getCount() == 1,
                "donburi pick block expected cooked_rice, got " + donburiPick);

        // 4. Open donabe (propped & lid_off) with sukiyaki -> sukiyaki; closed donabe with sukiyaki -> donabe
        helper.getLevel().destroyBlock(abs, false);
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState().setValue(DonabeBlock.OPEN, true));
        placeOnDonabe(helper, POS, new ItemStack(ModItems.SUKIYAKI.get()), 0);
        ItemStack openDonabePick = helper.getBlockState(POS).getCloneItemStack(centerHit, helper.getLevel(), abs, picker);
        check(helper, openDonabePick.getItem() == ModItems.SUKIYAKI.get() && openDonabePick.getCount() == 1,
                "open donabe pick block expected sukiyaki, got " + openDonabePick);

        Player closer = mockPlayer(helper, ItemStack.EMPTY, true);
        // 1st sneak click on lid -> lid_off=true (still open -> returns sukiyaki)
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), closer, hitOnLid(abs, Direction.NORTH, 0));
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                "1st sneak click on lid did not enter lid_off");
        ItemStack lidOffDonabePick = helper.getBlockState(POS).getCloneItemStack(centerHit, helper.getLevel(), abs, picker);
        check(helper, lidOffDonabePick.getItem() == ModItems.SUKIYAKI.get() && lidOffDonabePick.getCount() == 1,
                "lid_off donabe pick block expected sukiyaki, got " + lidOffDonabePick);

        // 2nd sneak click -> closed (returns donabe)
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), closer, hitOnPot(abs, 0));
        check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN), "donabe did not close for pick check");
        ItemStack closedDonabePick = helper.getBlockState(POS).getCloneItemStack(centerHit, helper.getLevel(), abs, picker);
        check(helper, closedDonabePick.getItem() == ModItems.DONABE.get() && closedDonabePick.getCount() == 1,
                "closed donabe pick block expected donabe, got " + closedDonabePick);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wave1RepresentativeRecipesWork(GameTestHelper helper) {
        // 1. sukiyaki (Pot -> 4 servings)
        helper.setBlock(POS.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        helper.setBlock(POS, ModBlocks.POT.get().defaultBlockState());
        DeviceBlockEntity pot = helper.getBlockEntity(POS);
        pot.fillWater(500, false);
        pot.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.SUKIYAKI_PREP.get()), false);
        pot.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.SOY_SAUCE.get()), false);
        pot.insertItem(DeviceBlockEntity.INPUT_C, new ItemStack(Items.SUGAR), false);
        check(helper, pot.currentRecipe() != null, "sukiyaki pot recipe did not match");
        for (int t = 0; t < 600 && pot.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(); t++) {
            pot.serverTick();
        }
        ItemStack sukiyakiOut = pot.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, sukiyakiOut.getItem() == ModItems.SUKIYAKI.get() && sukiyakiOut.getCount() == 4,
                "sukiyaki pot output was " + sukiyakiOut);

        // 2. wagyu_steak_don (BowlAssembly on Donburi)
        helper.getLevel().destroyBlock(helper.absolutePos(POS), false);
        helper.setBlock(POS, ModBlocks.DONBURI.get().defaultBlockState());
        VesselBlockEntity donburi = helper.getBlockEntity(POS);
        placeOnVessel(helper, POS, ModItems.COOKED_RICE.get());
        placeOnVessel(helper, POS, ModItems.WAGYU_GARLIC_STEAK.get());
        placeOnVessel(helper, POS, ModItems.SOY_SAUCE.get());
        check(helper, donburi.contents().count() == 1
                        && donburi.contents().placedItems().get(0).getItem() == ModItems.WAGYU_STEAK_DON.get(),
                "wagyu_steak_don did not assemble on donburi");

        // 3. matcha_strawberry_parfait (BowlAssembly on Chawan, 3 ingredients)
        helper.getLevel().destroyBlock(helper.absolutePos(POS), false);
        helper.setBlock(POS, ModBlocks.CHAWAN.get().defaultBlockState());
        VesselBlockEntity chawan = helper.getBlockEntity(POS);
        placeOnVessel(helper, POS, ModItems.MATCHA_KANTEN.get());
        placeOnVessel(helper, POS, ModCrops.produce("strawberry").asItem());
        placeOnVessel(helper, POS, ModItems.DANGO.get());
        check(helper, chawan.contents().count() == 1
                        && chawan.contents().placedItems().get(0).getItem() == ModItems.MATCHA_STRAWBERRY_PARFAIT.get(),
                "matcha_strawberry_parfait did not assemble on chawan");

        // 4. mentai_mochi_cheese (Pan with handwork)
        helper.getLevel().destroyBlock(helper.absolutePos(POS), false);
        helper.setBlock(POS.below(), ModBlocks.KAMADO.get().defaultBlockState().setValue(KamadoBlock.LIT, true));
        helper.setBlock(POS, ModBlocks.PAN.get().defaultBlockState());
        DeviceBlockEntity pan = helper.getBlockEntity(POS);
        pan.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(ModItems.MOCHI.get()), false);
        pan.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.MENTAIKO.get()), false);
        pan.insertItem(DeviceBlockEntity.INPUT_C, new ItemStack(ModItems.CHEESE.get()), false);
        check(helper, pan.currentRecipe() != null, "mentai_mochi_cheese pan recipe did not match");
        Player cook = mockPlayer(helper, ItemStack.EMPTY, false);
        BlockPos abs = helper.absolutePos(POS);
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), cook,
                        hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                "mentai_mochi_cheese pan did not start handwork");
        WorkRecordManager.complete(cook.getUUID(), Vec3.atCenterOf(abs), helper.getLevel().dimension(),
                abs, List.of(CheckOutcome.GREAT), pan);
        for (int t = 0; t < 260 && pan.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(); t++) {
            pan.serverTick();
        }
        ItemStack mentaiOut = pan.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, mentaiOut.getItem() == ModItems.MENTAI_MOCHI_CHEESE.get() && mentaiOut.getCount() == 1,
                "mentai_mochi_cheese pan output was " + mentaiOut);
        helper.succeed();
    }

    private static void placeOnDonabe(GameTestHelper helper, BlockPos pos, ItemStack stack, int cellIndex) {
        BlockState state = helper.getBlockState(pos);
        Player player = mockPlayer(helper, stack, false);
        check(helper, state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                hitAt(helper.absolutePos(pos), uv(cellIndex, VesselCatalog.DONABE))) == ItemInteractionResult.SUCCESS,
                "donabe refused dish at cell " + cellIndex);
    }

    private static void placeOnVessel(GameTestHelper helper, BlockPos pos, Item item) {
        BlockState state = helper.getBlockState(pos);
        ItemStack stack = new ItemStack(item);
        Player player = mockPlayer(helper, stack, false);
        check(helper, state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                hitAt(helper.absolutePos(pos), new float[]{0.5F, 0.5F})) == ItemInteractionResult.SUCCESS,
                "vessel refused " + item);
    }

    private static IItemHandler itemPort(GameTestHelper helper, BlockPos pos, Direction side) {
        return helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), side);
    }

    private static int countInInventory(Player player, Item item) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static float[] uv(int index, VesselDefinition definition) {
        int column = index % definition.columns();
        int row = index / definition.columns();
        return new float[]{
                (column + 0.5F) / definition.columns(),
                (row + 0.5F) / definition.rows()
        };
    }

    private static BlockHitResult hitOnPot(BlockPos pos, int sink) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + (3.0D - sink) / 16.0D,
                pos.getZ() + 0.5D), Direction.UP, pos, false);
    }

    private static BlockHitResult hitOnLid(BlockPos pos, Direction facing, int sink) {
        double rx;
        double rz;
        double northX = 8.0D;
        double northZ = 11.0D;
        switch (facing) {
            case EAST -> {
                rx = 16.0D - northZ;
                rz = northX;
            }
            case SOUTH -> {
                rx = 16.0D - northX;
                rz = 16.0D - northZ;
            }
            case WEST -> {
                rx = northZ;
                rz = 16.0D - northX;
            }
            default -> {
                rx = northX;
                rz = northZ;
            }
        }
        return new BlockHitResult(new Vec3(pos.getX() + rx / 16.0D,
                pos.getY() + (10.0D - sink) / 16.0D, pos.getZ() + rz / 16.0D),
                Direction.UP, pos, false);
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0E-6D;
    }

    private static BlockHitResult hitAt(BlockPos pos, float[] uv) {
        return new BlockHitResult(new Vec3(pos.getX() + (double) uv[0], pos.getY() + 1.0D,
                pos.getZ() + (double) uv[1]), Direction.UP, pos, false);
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void donabeHungrySneakLidOffAndCloseDoesNotEatOrDesync(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState().setValue(DonabeBlock.OPEN, true));
        VesselBlockEntity vessel = helper.getBlockEntity(POS);
        BlockPos abs = helper.absolutePos(POS);
        placeOnDonabe(helper, POS, new ItemStack(ModItems.ODEN.get()), 0);

        // 1口だけ食べて 3/4 状態にする
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                hitOnPot(abs, 0)) == InteractionResult.SUCCESS, "initial oden bite failed");
        check(helper, vessel.contents().bitesRemaining(0) == 3, "expected oden 3/4 before sneak cycle");

        // 空腹プレイヤーが Pose.CROUCHING 同期前（shiftKeyDown のみ true）で素手しゃがみ右クリック -> 蓋外し
        Player hungrySneaker = helper.makeMockPlayer(GameType.SURVIVAL);
        hungrySneaker.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        hungrySneaker.getFoodData().setFoodLevel(8);
        hungrySneaker.setShiftKeyDown(true);

        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), hungrySneaker,
                hitOnPot(abs, 0)) == InteractionResult.SUCCESS,
                "shift-only sneak click on 3/4 oden donabe did not succeed");
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                "shift-only sneak click did not transition 3/4 oden donabe to lid_off=true");
        check(helper, vessel.contents().bitesRemaining(0) == 3,
                "sneak lid-off consumed oden serving: " + vessel.contents().bitesRemaining(0));
        check(helper, hungrySneaker.getFoodData().getFoodLevel() == 8,
                "sneak lid-off changed hungry player's food level: "
                        + hungrySneaker.getFoodData().getFoodLevel());

        // 蓋外し中に再度しゃがみ右クリック -> 閉蓋（残数 3/4・満腹度 8 維持）
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), hungrySneaker,
                hitOnPot(abs, 0)) == InteractionResult.SUCCESS,
                "shift-only sneak click on lid-off donabe did not close lid");
        check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && !helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                "sneak close did not set open=false, lid_off=false");
        check(helper, vessel.contents().bitesRemaining(0) == 3,
                "sneak close consumed oden serving: " + vessel.contents().bitesRemaining(0));
        check(helper, hungrySneaker.getFoodData().getFoodLevel() == 8,
                "sneak close changed hungry player's food level: "
                        + hungrySneaker.getFoodData().getFoodLevel());
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
