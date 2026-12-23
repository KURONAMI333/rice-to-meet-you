package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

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
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class W5aAcceptanceGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cuttingTunaGivesAkamiAndToro(GameTestHelper helper) {
        for (int x = 0; x <= 2; x++) {
            helper.setBlock(new BlockPos(x, 1, 1), ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        ItemStack knife = new ItemStack(ModItems.KNIFE.get());
        Player installer = mockPlayer(helper, knife, true);
        verify(helper, state.useItemOn(knife, helper.getLevel(), installer, InteractionHand.MAIN_HAND,
                hit(abs, 0.125D, 1.0D)) == ItemInteractionResult.SUCCESS, "the knife was not placed");
        ItemStack tuna = new ItemStack(ModItems.RAW_TUNA.get());
        Player cook = mockPlayer(helper, tuna, true);
        verify(helper, state.useItemOn(tuna, helper.getLevel(), cook, InteractionHand.MAIN_HAND,
                hit(abs, 0.625D, 1.0D)) == ItemInteractionResult.SUCCESS, "the tuna was not placed");
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, state.useWithoutItem(helper.getLevel(), bare,
                hit(abs, 0.625D, 1.0D)) == InteractionResult.SUCCESS, "cutting did not start");
        var outcome = WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GOOD, CheckOutcome.GOOD), helper.getBlockEntity(TABLE));
        verify(helper, outcome.result() == WorkResult.COMPLETED, "the cut was discarded");
        int akami = count(helper, ModItems.TUNA_AKAMI_FILLET.get());
        int toro = count(helper, ModItems.TUNA_TORO_FILLET.get());
        verify(helper, akami == 3 && toro == 1, "a good cut did not give 3 akami and 1 toro: " + akami + "/" + toro);

        clearDrops(helper);
        ItemStack secondTuna = new ItemStack(ModItems.RAW_TUNA.get());
        Player secondCook = mockPlayer(helper, secondTuna, true);
        verify(helper, state.useItemOn(secondTuna, helper.getLevel(), secondCook, InteractionHand.MAIN_HAND,
                hit(abs, 0.625D, 1.0D)) == ItemInteractionResult.SUCCESS, "the second tuna was not placed");
        Player secondBare = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, state.useWithoutItem(helper.getLevel(), secondBare,
                hit(abs, 0.625D, 1.0D)) == InteractionResult.SUCCESS, "the second cut did not start");
        var superb = WorkRecordManager.complete(secondBare.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), helper.getBlockEntity(TABLE));
        verify(helper, superb.result() == WorkResult.COMPLETED, "the second cut was discarded");
        int superbAkami = count(helper, ModItems.TUNA_AKAMI_FILLET.get());
        int superbToro = count(helper, ModItems.TUNA_TORO_FILLET.get());
        verify(helper, superbAkami == 3 && superbToro == 2,
                "a superb cut did not give 3 akami and 2 toro: " + superbAkami + "/" + superbToro);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeMakesRegularAkamiNigiriFine(GameTestHelper helper) {
        helper.setBlock(TABLE, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        ItemStack rice = new ItemStack(ModItems.SUSHI_RICE.get());
        Player first = mockPlayer(helper, rice, false);
        state.useItemOn(rice, helper.getLevel(), first, InteractionHand.MAIN_HAND, hit(abs, 0.625D, 1.0D));
        ItemStack fillet = new ItemStack(ModItems.TUNA_AKAMI_FILLET.get());
        LiveFish.markFillet(fillet);
        Player second = mockPlayer(helper, fillet, false);
        state.useItemOn(fillet, helper.getLevel(), second, InteractionHand.MAIN_HAND, hit(abs, 0.875D, 1.0D));
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, state.useWithoutItem(helper.getLevel(), bare,
                hit(abs, 0.875D, 1.0D)) == InteractionResult.SUCCESS, "grip did not start");
        var outcome = WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.MISS), helper.getBlockEntity(TABLE));
        verify(helper, outcome.quality() == Quality.REGULAR, "the work was not regular");
        ItemStack nigiri = drop(helper, ModItems.TUNA_AKAMI_NIGIRI.get());
        verify(helper, !nigiri.isEmpty(), "no akami nigiri was made");
        verify(helper, ModDataComponents.getQuality(nigiri) == Quality.FINE,
                "ikejime did not raise the akami nigiri to fine");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nigiriAndOnigiriReturnTheirVesselsWhenEaten(GameTestHelper helper) {
        serveAndEat(helper, ModBlocks.SUSHI_GETA.get().defaultBlockState(), ModItems.SALMON_NIGIRI.get());
        serveAndEat(helper, ModBlocks.PLATE.get().defaultBlockState(), ModItems.SALT_ONIGIRI.get());
        helper.succeed();
    }

    private static void serveAndEat(GameTestHelper helper, BlockState vesselState, Item dish) {
        helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
        helper.setBlock(VESSEL, vesselState);
        BlockPos abs = helper.absolutePos(VESSEL);
        ItemStack stack = new ItemStack(dish);
        Player server = mockPlayer(helper, stack, false);
        BlockHitResult hit = new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + 0.5D),
                Direction.UP, abs, false);
        verify(helper, helper.getBlockState(VESSEL).useItemOn(stack, helper.getLevel(), server,
                InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS, "the dish was not placed");
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        verify(helper, vessel.contents().count() == 1, "the vessel did not hold the dish");
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, com.kuronami.ricetomeetyou.serving.VesselBlock.eatFrom(
                helper.getLevel(), abs, vessel, eater), "the dish was not eaten");
        verify(helper, helper.getBlockState(VESSEL).is(vesselState.getBlock()),
                "the vessel was removed after eating");
    }

    private static int count(GameTestHelper helper, Item item) {
        int total = 0;
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == item) {
                total += entity.getItem().getCount();
            }
        }
        return total;
    }

    private static void clearDrops(GameTestHelper helper) {
        for (var entity : new java.util.ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            entity.discard();
        }
    }

    private static ItemStack drop(GameTestHelper helper, Item expected) {
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == expected) {
                return entity.getItem();
            }
        }
        return ItemStack.EMPTY;
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static BlockHitResult hit(BlockPos pos, double z, double y) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + y, pos.getZ() + z),
                Direction.UP, pos, false);
    }

    private static void verify(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
