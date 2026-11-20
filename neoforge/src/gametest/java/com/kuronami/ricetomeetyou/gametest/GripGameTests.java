package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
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
public class GripGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void gripSalmonWithQuality(GameTestHelper helper) {
        ItemStack nigiri = grip(helper, new ItemStack(ModItems.SALMON_FILLET.get()),
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), ModItems.SALMON_NIGIRI.get(), Quality.SUPERB);
        check(helper, !nigiri.isEmpty(), "grip produced no salmon nigiri");
        check(helper, ModDataComponents.getQuality(nigiri) == Quality.SUPERB, "grip lost its quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorGripMakesCrumbledNigiri(GameTestHelper helper) {
        ItemStack nigiri = grip(helper, new ItemStack(ModItems.SALMON_FILLET.get()),
                List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS),
                ModItems.SALMON_NIGIRI.get(), Quality.POOR);
        check(helper, !nigiri.isEmpty(), "poor grip produced nothing");
        check(helper, ModDataComponents.getQuality(nigiri) == Quality.POOR, "poor grip has the wrong quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorGripUsesTheRegularItemIdAndGivesNoEffect(GameTestHelper helper) {
        ItemStack nigiri = grip(helper, new ItemStack(ModItems.SALMON_FILLET.get()),
                List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS),
                ModItems.SALMON_NIGIRI.get(), Quality.POOR);
        check(helper, nigiri.getItem() == new ItemStack(ModItems.SALMON_NIGIRI.get()).getItem(),
                "a poor grip used a different item id");
        check(helper, BuiltInRegistries.ITEM.getKey(nigiri.getItem()).toString()
                .equals("rice_to_meet_you:salmon_nigiri"), "a poor grip did not make salmon nigiri");
        check(helper, ModDataComponents.getQuality(nigiri) == Quality.POOR, "poor grip lost its quality");
        check(helper, DishEffects.effectsFor(nigiri).isEmpty(), "a poor dish has effects");
        Player eater = helper.makeMockPlayer(GameType.SURVIVAL);
        DishEffects.apply(nigiri, eater);
        check(helper, eater.getActiveEffects().isEmpty(), "a poor grip gave an effect");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void pufferfishNigiriComesFromTheMainMod(GameTestHelper helper) {
        ItemStack nigiri = grip(helper, new ItemStack(ModItems.PUFFERFISH_FILLET.get()),
                List.of(CheckOutcome.GOOD, CheckOutcome.GOOD), ModItems.PUFFERFISH_NIGIRI.get(), Quality.FINE);
        check(helper, !nigiri.isEmpty(), "pufferfish nigiri was not produced");
        check(helper, nigiri.getItem() == ModItems.PUFFERFISH_NIGIRI.get(), "wrong pufferfish nigiri item");
        ItemStack broken = grip(helper, new ItemStack(ModItems.PUFFERFISH_FILLET.get()),
                List.of(CheckOutcome.MISS, CheckOutcome.MISS), ModItems.PUFFERFISH_NIGIRI.get(), Quality.POOR);
        check(helper, broken.getItem() == ModItems.PUFFERFISH_NIGIRI.get(), "wrong crumbled pufferfish nigiri");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cancelGripKeepsBothMaterials(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local);
        PrepTableBlockEntity table = helper.getBlockEntity(local);
        Player player = mockPlayer(helper, new ItemStack(ModItems.SUSHI_RICE.get()), false);
        BlockState state = helper.getBlockState(local);
        BlockPos absolute = helper.absolutePos(local);
        check(helper, state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hitAt(absolute, false)) == ItemInteractionResult.SUCCESS,
                "sushi rice was not placed");
        Player other = mockPlayer(helper, new ItemStack(ModItems.SALMON_FILLET.get()), false);
        check(helper, state.useItemOn(other.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), other,
                InteractionHand.MAIN_HAND, hitAt(absolute, true)) == ItemInteractionResult.SUCCESS,
                "fillet was not placed on the second row");
        check(helper, table.hasRiceAndFillet(), "the two materials were not both on the table");
        int before = WorkRecordManager.recordCount();
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), bare, hitAt(absolute, true)) == InteractionResult.SUCCESS,
                "bare hand did not start the grip work");
        check(helper, WorkRecordManager.recordCount() == before + 1, "no work record was created");
        WorkRecordManager.cancel(bare.getUUID(), absolute);
        check(helper, table.hasRiceAndFillet(), "cancelling consumed the materials");
        check(helper, helper.getEntities(EntityType.ITEM).isEmpty(), "cancelling produced an item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void emptyResultPacketDiscardsGrip(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local);
        PrepTableBlockEntity table = helper.getBlockEntity(local);
        BlockState state = helper.getBlockState(local);
        BlockPos absolute = helper.absolutePos(local);
        Player rice = mockPlayer(helper, new ItemStack(ModItems.SUSHI_RICE.get()), false);
        state.useItemOn(rice.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), rice,
                InteractionHand.MAIN_HAND, hitAt(absolute, false));
        Player fillet = mockPlayer(helper, new ItemStack(ModItems.SALMON_FILLET.get()), false);
        state.useItemOn(fillet.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), fillet,
                InteractionHand.MAIN_HAND, hitAt(absolute, true));
        WorkRecordManager.start(rice.getUUID(), absolute, PrepTableBlock.GRIP_RECIPE,
                table.currentMaterials(), HandWorkType.GRIP);
        var outcome = WorkRecordManager.complete(rice.getUUID(), Vec3.atCenterOf(absolute), absolute,
                List.of(), table);
        check(helper, outcome.result() == WorkResult.DISCARDED, "empty results were accepted");
        check(helper, table.hasRiceAndFillet(), "discarding consumed the materials");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sushiRiceAndFilletsAreTagged(GameTestHelper helper) {
        check(helper, PrepTags.isSushiRice(new ItemStack(ModItems.SUSHI_RICE.get())), "sushi rice is untagged");
        check(helper, PrepTags.isFillet(new ItemStack(ModItems.SALMON_FILLET.get())), "salmon fillet is untagged");
        check(helper, PrepTags.isFillet(new ItemStack(ModItems.PUFFERFISH_FILLET.get())), "puffer fillet is untagged");
        check(helper, PrepTags.isDish(new ItemStack(ModItems.SALMON_NIGIRI.get())), "nigiri is not a dish");
        helper.succeed();
    }

    private static ItemStack grip(GameTestHelper helper, ItemStack fillet, List<CheckOutcome> outcomes,
                                  Item expected, Quality quality) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local);
        BlockPos absolute = helper.absolutePos(local);
        BlockState state = helper.getBlockState(local);
        Player rice = mockPlayer(helper, new ItemStack(ModItems.SUSHI_RICE.get()), false);
        state.useItemOn(rice.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), rice,
                InteractionHand.MAIN_HAND, hitAt(absolute, false));
        Player cook = mockPlayer(helper, fillet, false);
        state.useItemOn(cook.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), cook,
                InteractionHand.MAIN_HAND, hitAt(absolute, true));
        int before = WorkRecordManager.recordCount();
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), bare, hitAt(absolute, true)) == InteractionResult.SUCCESS,
                "grip work did not start");
        check(helper, WorkRecordManager.recordCount() == before + 1, "no grip record was created");
        var outcome = WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(absolute), absolute, outcomes,
                helper.<com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity>getBlockEntity(local));
        check(helper, outcome.result() == WorkResult.COMPLETED, "grip work was not completed");
        check(helper, outcome.quality() == quality, "grip quality is wrong");
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == expected) {
                return drop.getItem();
            }
        }
        return ItemStack.EMPTY;
    }

    private static void face(GameTestHelper helper, BlockPos local) {
        helper.setBlock(local, com.kuronami.ricetomeetyou.register.ModBlocks.PREP_TABLE.get()
                .defaultBlockState().setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static BlockHitResult hitAt(BlockPos pos, boolean secondRow) {
        double z = secondRow ? 0.875D : 0.625D;
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + z),
                Direction.UP, pos, false);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
