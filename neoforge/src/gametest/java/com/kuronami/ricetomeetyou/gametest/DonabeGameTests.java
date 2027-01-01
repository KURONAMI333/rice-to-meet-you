package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.KamadoBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.DonabeBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;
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
    public static void donabeAcceptsFourSameDishesRejectsFifthAndMixedAndLeavesEmptyAfterEating(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState().setValue(DonabeBlock.OPEN, true));
        VesselBlockEntity vessel = helper.getBlockEntity(POS);
        for (int i = 0; i < 4; i++) {
            placeOnDonabe(helper, POS, new ItemStack(ModItems.SUKIYAKI.get()), i);
        }
        check(helper, vessel.contents().count() == 4, "donabe did not hold 4 servings of sukiyaki");

        ItemStack fifth = new ItemStack(ModItems.SUKIYAKI.get());
        Player fifthPlayer = mockPlayer(helper, fifth, false);
        check(helper, helper.getBlockState(POS).useItemOn(fifth, helper.getLevel(), fifthPlayer,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(POS), new float[]{0.5F, 0.5F}))
                == ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION,
                "donabe accepted a 5th serving");
        check(helper, vessel.contents().count() == 4 && fifth.getCount() == 1,
                "5th serving mutated donabe or stack");

        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        for (int i = 0; i < 4; i++) {
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                    hitAt(helper.absolutePos(POS), uv(i, VesselCatalog.DONABE))) == InteractionResult.SUCCESS,
                    "donabe refused to serve bite " + i);
        }
        check(helper, vessel.contents().isEmpty(), "donabe was not empty after 4 bites");
        check(helper, helper.getBlockState(POS).is(ModBlocks.DONABE.get()),
                "empty donabe disappeared after eating");
        check(helper, countInInventory(eater, ModItems.DONABE.get()) == 0,
                "eating from donabe duplicated donabe item");

        placeOnDonabe(helper, POS, new ItemStack(ModItems.SUKIYAKI.get()), 0);
        ItemStack oden = new ItemStack(ModItems.ODEN.get());
        Player mixer = mockPlayer(helper, oden, false);
        check(helper, helper.getBlockState(POS).useItemOn(oden, helper.getLevel(), mixer,
                InteractionHand.MAIN_HAND, hitAt(helper.absolutePos(POS), uv(1, VesselCatalog.DONABE)))
                == ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION,
                "donabe allowed mixing oden into sukiyaki");
        check(helper, vessel.contents().count() == 1 && oden.getCount() == 1,
                "mixed dish mutated donabe or stack");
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
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                "bare-hand eating broke after adding unaccepted item rejection");
        check(helper, vessel.contents().isEmpty(), "bare-hand eating left the dish inside");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void donabePartiallyEatenCloseReopenBreakAndEmptyToggle(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState().setValue(DonabeBlock.OPEN, true));
        VesselBlockEntity vessel = helper.getBlockEntity(POS);
        BlockPos abs = helper.absolutePos(POS);
        for (int i = 0; i < 4; i++) {
            placeOnDonabe(helper, POS, new ItemStack(ModItems.SUKIYAKI.get()), i);
        }
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        for (int i = 0; i < 2; i++) {
            check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                    hitAt(abs, uv(i, VesselCatalog.DONABE))) == InteractionResult.SUCCESS,
                    "failed to eat serving " + i);
        }
        check(helper, vessel.contents().count() == 2, "expected 2 servings left before mid-meal close");

        // KURA-034 + KURA-050: 3-state lid cycle mid-meal:
        // Propped Open -> sneak bare click -> Lid Off (preserving 2 servings)
        Player sneaker = mockPlayer(helper, ItemStack.EMPTY, true);
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), sneaker,
                hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                "sneak center click did not lift lid off open donabe mid-meal");
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                "donabe did not enter lid_off=true state on first sneak click");
        check(helper, vessel.contents().count() == 2 && countInInventory(sneaker, ModItems.SUKIYAKI.get()) == 0,
                "lid-off transition must preserve 2 servings inside without taking");

        // Eat 1 more serving while lid is completely off (1 left), then sneak bare click -> Closed
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                "failed to eat 3rd serving while lid is off");
        check(helper, vessel.contents().count() == 1, "expected 1 serving left before closing");

        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), sneaker,
                hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                "sneak click on lid-off donabe did not close lid");
        check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && !helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                "donabe must be closed (open=false, lid_off=false) before break");
        check(helper, vessel.contents().count() == 1 && countInInventory(sneaker, ModItems.SUKIYAKI.get()) == 0,
                "closing lid-off donabe must preserve 1 serving inside");

        // Reopen closed donabe -> propped open (lid_off=false) -> lid-off -> closed -> break closed
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS,
                "bare right-click did not reopen closed donabe");
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && !helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                "reopening closed donabe must restore propped open (lid_off=false)");
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), sneaker,
                hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS, "failed to set lid_off again");
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), sneaker,
                hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS, "failed to close lid again");
        check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN), "donabe must be closed before break");

        helper.getLevel().destroyBlock(abs, true);
        int droppedDonabe = 0;
        int droppedSukiyaki = 0;
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == ModItems.DONABE.get()) {
                droppedDonabe += drop.getItem().getCount();
            }
            if (drop.getItem().getItem() == ModItems.SUKIYAKI.get()) {
                droppedSukiyaki += drop.getItem().getCount();
            }
        }
        check(helper, droppedDonabe == 1, "breaking closed donabe dropped " + droppedDonabe + " donabes");
        check(helper, droppedSukiyaki == 1,
                "breaking closed donabe with 1 serving left must drop 1 sukiyaki, got " + droppedSukiyaki);

        // KURA-034 + KURA-050: empty donabe normal bare right-click cycles Closed -> Propped Open -> Lid Off -> Closed
        helper.setBlock(POS, ModBlocks.DONABE.get().defaultBlockState());
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS, "empty close->open failed");
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && !helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF), "empty state 1 must be propped open");
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS, "empty open->lid_off failed");
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF), "empty state 2 must be lid_off");
        check(helper, helper.getBlockState(POS).useWithoutItem(helper.getLevel(), eater,
                hitAt(abs, new float[]{0.5F, 0.5F})) == InteractionResult.SUCCESS, "empty lid_off->close failed");
        check(helper, !helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && !helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF), "empty state 3 must be closed");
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
        // 1st sneak click -> lid_off=true (still open -> returns sukiyaki)
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), closer, centerHit);
        check(helper, helper.getBlockState(POS).getValue(DonabeBlock.OPEN)
                        && helper.getBlockState(POS).getValue(DonabeBlock.LID_OFF),
                "1st sneak click did not enter lid_off");
        ItemStack lidOffDonabePick = helper.getBlockState(POS).getCloneItemStack(centerHit, helper.getLevel(), abs, picker);
        check(helper, lidOffDonabePick.getItem() == ModItems.SUKIYAKI.get() && lidOffDonabePick.getCount() == 1,
                "lid_off donabe pick block expected sukiyaki, got " + lidOffDonabePick);

        // 2nd sneak click -> closed (returns donabe)
        helper.getBlockState(POS).useWithoutItem(helper.getLevel(), closer, centerHit);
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

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
