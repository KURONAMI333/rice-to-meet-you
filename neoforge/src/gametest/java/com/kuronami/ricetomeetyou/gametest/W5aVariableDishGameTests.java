package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.dish.KaisendonNaming;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class W5aVariableDishGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cuttingAFilletMakesSashimiAndKeepsIkejime(GameTestHelper helper) {
        faceTable(helper);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, new ItemStack(ModItems.KNIFE.get()), 0.125D, 1.0D);
        ItemStack fillet = new ItemStack(ModItems.TUNA_AKAMI_FILLET.get());
        LiveFish.markFillet(fillet);
        place(helper, state, abs, fillet, 0.625D, 0.5D);
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        verify(helper, state.useWithoutItem(helper.getLevel(), bare,
                hit(abs, 0.625D)) == InteractionResult.SUCCESS, "cut work did not start");
        PrepTableBlockEntity table = helper.getBlockEntity(TABLE);
        var outcome = WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), table);
        verify(helper, outcome.result() == WorkResult.COMPLETED, "cut work was discarded");
        ItemStack piece = drop(helper, ModItems.SASHIMI_PIECE.get());
        verify(helper, !piece.isEmpty(), "no sashimi piece dropped");
        verify(helper, LiveFish.hasIkejime(piece), "ikejime was not carried to the sashimi");
        verify(helper, ModDataComponents.getQuality(piece) == Quality.SUPERB, "sashimi lost the cut quality");
        verify(helper, SashimiRules.sourceFor(piece).contains("tuna"), "wrong sashimi source");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void plateAssemblesSashimiFromPieces(GameTestHelper helper) {
        freshVessel(helper, ModBlocks.PLATE.get().defaultBlockState());
        placeOnVessel(helper, piece("minecraft:salmon", Quality.FINE), 0.2F, 0.2F);
        placeOnVessel(helper, piece("minecraft:salmon", Quality.REGULAR), 0.8F, 0.8F);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        verify(helper, vessel.contents().count() == 1,
                "plate did not assemble one dish (count=" + vessel.contents().count()
                        + ", items=" + vessel.contents().placedItems().stream()
                                .map(s -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString())
                                .toList() + ")");
        ItemStack dish = vessel.contents().placedItems().get(0);
        verify(helper, dish.getItem() == ModItems.SASHIMI.get(), "plate did not make sashimi");
        verify(helper, ModDataComponents.getIngredients(dish).size() == 2, "sashimi lost its ingredient list");
        verify(helper, ModDataComponents.getQuality(dish) == Quality.REGULAR, "sashimi used the wrong quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tunaOnlyDonburiIsTekkaAndUsesLowestQuality(GameTestHelper helper) {
        freshVessel(helper, ModBlocks.DONBURI.get().defaultBlockState());
        placeOnVessel(helper, new ItemStack(ModItems.COOKED_RICE.get()), 0.2F, 0.2F);
        placeOnVessel(helper, piece("rice_to_meet_you:raw_tuna", Quality.FINE), 0.5F, 0.5F);
        placeOnVessel(helper, piece("rice_to_meet_you:tuna_toro", Quality.REGULAR), 0.8F, 0.8F);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        verify(helper, vessel.contents().count() == 1, "donburi did not assemble one dish");
        ItemStack dish = vessel.contents().placedItems().get(0);
        verify(helper, dish.getItem() == ModItems.KAISENDON.get(), "donburi did not make kaisendon");
        verify(helper, ModDataComponents.getQuality(dish) == Quality.REGULAR, "donburi did not use the lowest quality");
        List<String> ids = ModDataComponents.getIngredients(dish).stream().map(Ingredient::id).toList();
        verify(helper, KaisendonNaming.nameKey(ids).endsWith(".tekka"),
                "tuna only donburi was not named tekka: ids=" + ids
                        + " key=" + KaisendonNaming.nameKey(ids));
        verify(helper, dish.getDisplayName().getString().contains("Tekka"), "tekka name was not applied");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unknownFishFromTagCanBeAnIngredient(GameTestHelper helper) {
        freshVessel(helper, ModBlocks.DONBURI.get().defaultBlockState());
        placeOnVessel(helper, new ItemStack(ModItems.COOKED_RICE.get()), 0.2F, 0.2F);
        placeOnVessel(helper, piece("rice_to_meet_you_gametest:unknown_fish", Quality.FINE), 0.5F, 0.5F);
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        verify(helper, vessel.contents().count() == 1, "unknown fish did not assemble a dish");
        ItemStack dish = vessel.contents().placedItems().get(0);
        verify(helper, dish.getItem() == ModItems.KAISENDON.get(), "unknown fish did not make kaisendon");
        verify(helper, ModDataComponents.getIngredients(dish).get(0).id()
                .equals("rice_to_meet_you_gametest:unknown_fish"), "unknown fish was lost");
        helper.succeed();
    }

    private static ItemStack piece(String source, Quality quality) {
        ItemStack piece = new ItemStack(ModItems.SASHIMI_PIECE.get());
        piece.set(ModDataComponents.INGREDIENTS,
                new IngredientListData(List.of(new Ingredient(source))));
        piece.set(ModDataComponents.QUALITY, new QualityData(quality));
        return piece;
    }

    private static void freshVessel(GameTestHelper helper, BlockState state) {
        helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
        helper.setBlock(VESSEL, state);
    }

    private static void placeOnVessel(GameTestHelper helper, ItemStack stack, float u, float v) {
        BlockState state = helper.getBlockState(VESSEL);
        BlockPos abs = helper.absolutePos(VESSEL);
        Player player = mockPlayer(helper, stack, false);
        var be = helper.getLevel().getBlockEntity(abs);
        String before = be instanceof VesselBlockEntity v0 ? v0.contents().cellsForPersistence().toString() : String.valueOf(be);
        ItemInteractionResult result = state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                hit(abs, u, v));
        verify(helper, result == ItemInteractionResult.SUCCESS, "an ingredient was not placed on the vessel: result="
                + result + " item=" + stack + " uv=" + u + "," + v + " state=" + state + " before=" + before
                + " gametime=" + helper.getLevel().getGameTime());
    }

    private static void faceTable(GameTestHelper helper) {
        helper.setBlock(TABLE, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
    }

    private static void place(GameTestHelper helper, BlockState state, BlockPos abs, ItemStack stack,
                              double z, double y) {
        Player player = mockPlayer(helper, stack, true);
        verify(helper, state.useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + y, abs.getZ() + z),
                        Direction.UP, abs, false)) == ItemInteractionResult.SUCCESS, "material was not placed");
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

    private static BlockHitResult hit(BlockPos pos, double z) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + z),
                Direction.UP, pos, false);
    }

    private static BlockHitResult hit(BlockPos pos, float u, float v) {
        return new BlockHitResult(new Vec3(pos.getX() + (double) u, pos.getY() + 1.0D, pos.getZ() + (double) v),
                Direction.UP, pos, false);
    }

    private static void verify(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
