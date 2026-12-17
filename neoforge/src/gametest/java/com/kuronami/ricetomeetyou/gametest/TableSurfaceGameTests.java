package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.furniture.SushiCounterBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 寿司カウンターと座卓の、天板越しの給仕・食事・回収、向きと接続、高さ、破壊時の後始末。 */
@GameTestHolder("rice_to_meet_you")
public class TableSurfaceGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void counterAndZatakuHaveBlockItemsAndLoot(GameTestHelper helper) {
        assertBlockItem(helper, ModBlocks.SUSHI_COUNTER.get(), ModItems.SUSHI_COUNTER.get());
        assertBlockItem(helper, ModBlocks.ZATAKU.get(), ModItems.ZATAKU.get());
        check(helper, ModBlocks.SUSHI_COUNTER.get().getLootTable() != null,
                "sushi counter has no loot table");
        check(helper, ModBlocks.ZATAKU.get().getLootTable() != null, "zataku has no loot table");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void counterForwardsDishesToTheVesselAbove(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        BlockPos vesselPos = tablePos.above();
        helper.setBlock(tablePos, ModBlocks.SUSHI_COUNTER.get());
        helper.setBlock(vesselPos, ModBlocks.SUSHI_GETA.get());
        BlockState state = helper.getBlockState(tablePos);
        BlockHitResult hit = hitAt(helper.absolutePos(tablePos));

        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
        check(helper, state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                        serving, InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "the counter did not forward the dish to the vessel above");
        VesselBlockEntity vessel = helper.getBlockEntity(vesselPos);
        check(helper, vessel.contents().count() == 1, "the vessel above the counter has no dish");

        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), eater, hit) == InteractionResult.SUCCESS,
                "the counter did not forward eating to the vessel above");
        check(helper, helper.getBlockState(vesselPos).is(ModBlocks.SUSHI_GETA.get()), "the empty vessel was removed");
        check(helper, !hasItem(eater, ModItems.SUSHI_GETA.get()), "the vessel was duplicated into the hand");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void zatakuIsHalfHeightAndServes(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        BlockPos vesselPos = tablePos.above();
        helper.setBlock(tablePos, ModBlocks.ZATAKU.get());
        BlockState state = helper.getBlockState(tablePos);
        AABB bounds = state.getShape(helper.getLevel(), helper.absolutePos(tablePos)).bounds();
        check(helper, near(bounds.maxY, 8.0D / 16.0D), "zataku is not half a block high: " + bounds);
        check(helper, near(bounds.minY, 0.0D), "zataku does not reach the floor: " + bounds);

        helper.setBlock(vesselPos, ModBlocks.PLATE.get());
        BlockHitResult hit = hitAt(helper.absolutePos(tablePos));
        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
        check(helper, state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                        serving, InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "the zataku did not forward the dish to the vessel above");
        VesselBlockEntity plate = helper.getBlockEntity(vesselPos);
        check(helper, plate != null && plate.contents().count() == 1,
                "the vessel above the zataku has no dish");
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), eater, hit) == InteractionResult.SUCCESS,
                "the zataku did not forward eating to the vessel above");
        check(helper, helper.getBlockState(vesselPos).is(ModBlocks.PLATE.get()),
                "the plate was removed from the zataku");
        check(helper, !hasItem(eater, ModItems.PLATE.get()), "the plate was duplicated into the hand");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void holdingSomethingDoesNotEatFromTheVesselAbove(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        BlockPos vesselPos = tablePos.above();
        BlockHitResult hit = hitAt(helper.absolutePos(tablePos));
        Block[] tables = {
                ModBlocks.SUSHI_COUNTER.get(), ModBlocks.ZATAKU.get(), ModBlocks.ENDAI.get()
        };
        for (Block table : tables) {
            helper.setBlock(tablePos, table);
            helper.setBlock(vesselPos, ModBlocks.SUSHI_GETA.get());
            BlockState state = helper.getBlockState(tablePos);
            Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
            check(helper, state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND),
                            helper.getLevel(), serving, InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                    "the table refused the dish that should be on it: " + table);

            Player holding = mockPlayer(helper, new ItemStack(Items.STONE), false);
            holding.getFoodData().setFoodLevel(6);
            check(helper, state.useWithoutItem(helper.getLevel(), holding, hit) == InteractionResult.PASS,
                    "a table with a dish above answered an item-held click: " + table);
            VesselBlockEntity vessel = helper.getBlockEntity(vesselPos);
            check(helper, vessel != null && vessel.contents().count() == 1,
                    "holding something ate the dish from the vessel above: " + table);
            check(helper, holding.getFoodData().getFoodLevel() == 6,
                    "holding something changed the player's hunger: " + table);
            check(helper, holding.getMainHandItem().is(Items.STONE),
                    "the held item was used up on the table: " + table);

            Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
            eater.getFoodData().setFoodLevel(6);
            check(helper, state.useWithoutItem(helper.getLevel(), eater, hit) == InteractionResult.SUCCESS,
                    "a bare hand could not eat from the vessel above: " + table);
            check(helper, eater.getFoodData().getFoodLevel() > 6,
                    "eating from the vessel above did not feed the player: " + table);
            check(helper, helper.getBlockState(vesselPos).is(ModBlocks.SUSHI_GETA.get()),
                    "the eaten-out vessel left its spot: " + table);
            check(helper, !hasItem(eater, ModItems.SUSHI_GETA.get()),
                    "the eaten-out vessel was duplicated into the hand: " + table);
        }
        helper.succeed();
    }

    /** 調理台の上に器がある時も、物を持ったままでは食べない（素手の時だけ食べる）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void thePrepTableDoesNotEatWhileHoldingSomething(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        BlockPos vesselPos = tablePos.above();
        helper.setBlock(tablePos, ModBlocks.PREP_TABLE.get());
        helper.setBlock(vesselPos, ModBlocks.SUSHI_GETA.get());
        BlockState state = helper.getBlockState(tablePos);
        BlockHitResult hit = hitAt(helper.absolutePos(tablePos));

        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
        check(helper, state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND),
                        helper.getLevel(), serving, InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "the prep table refused the dish that should be on the vessel above");

        Player holding = mockPlayer(helper, new ItemStack(Items.STONE), false);
        holding.getFoodData().setFoodLevel(6);
        check(helper, state.useWithoutItem(helper.getLevel(), holding, hit) == InteractionResult.PASS,
                "the prep table ate the dish above while the hand was full");
        VesselBlockEntity vessel = helper.getBlockEntity(vesselPos);
        check(helper, vessel != null && vessel.contents().count() == 1,
                "holding something ate the dish from the vessel above the prep table");
        check(helper, holding.getFoodData().getFoodLevel() == 6,
                "holding something changed the player's hunger at the prep table");

        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        eater.getFoodData().setFoodLevel(6);
        check(helper, state.useWithoutItem(helper.getLevel(), eater, hit) == InteractionResult.SUCCESS,
                "a bare hand could not eat from the vessel above the prep table");
        check(helper, helper.getBlockState(vesselPos).is(ModBlocks.SUSHI_GETA.get()),
                "the eaten-out vessel left the prep table");
        check(helper, !hasItem(eater, ModItems.SUSHI_GETA.get()),
                "the eaten-out vessel was duplicated into the hand at the prep table");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void emptyTableWithoutAVesselDoesNothing(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        helper.setBlock(tablePos, ModBlocks.SUSHI_COUNTER.get());
        BlockState state = helper.getBlockState(tablePos);
        BlockHitResult hit = hitAt(helper.absolutePos(tablePos));

        Player holding = mockPlayer(helper, new ItemStack(ModItems.SUSHI_GETA.get()), false);
        check(helper, state.useItemOn(holding.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                        holding, InteractionHand.MAIN_HAND, hit)
                        == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION,
                "the counter swallowed a vessel placement meant for the block above");
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), bare, hit) == InteractionResult.PASS,
                "the counter did something with an empty hand and no vessel above");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void counterFacesTheCustomerSideOnPlacement(GameTestHelper helper) {
        Block block = ModBlocks.SUSHI_COUNTER.get();
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(block);

        player.setYRot(0.0F);
        BlockState lookingSouth = place(helper, player, stack, absolute);
        check(helper, lookingSouth.getValue(SushiCounterBlock.FACING) == Direction.NORTH,
                "looking south placed the customer side away from the player: " + lookingSouth);

        player.setYRot(180.0F);
        BlockState lookingNorth = place(helper, player, stack, absolute);
        check(helper, lookingNorth.getValue(SushiCounterBlock.FACING) == Direction.SOUTH,
                "looking north placed the customer side away from the player: " + lookingNorth);

        BlockState turned = lookingNorth.rotate(Rotation.CLOCKWISE_90);
        check(helper, turned.getValue(SushiCounterBlock.FACING) == Direction.WEST,
                "a quarter turn did not move the counter facing");
        check(helper, lookingNorth.getBlock() == block, "the counter state belongs to another block");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void counterConnectsToItsSidesAndUpdatesOnBreak(GameTestHelper helper) {
        BlockPos middle = new BlockPos(1, 1, 1);
        BlockPos east = middle.east();
        BlockPos west = middle.west();
        Block block = ModBlocks.SUSHI_COUNTER.get();
        BlockState facingNorth = block.defaultBlockState().setValue(SushiCounterBlock.FACING, Direction.NORTH);

        helper.getLevel().setBlockAndUpdate(helper.absolutePos(middle), facingNorth);
        helper.getLevel().setBlockAndUpdate(helper.absolutePos(east), facingNorth);
        helper.getLevel().setBlockAndUpdate(helper.absolutePos(west), facingNorth);

        BlockState state = helper.getBlockState(middle);
        check(helper, state.getValue(SushiCounterBlock.LEFT), "an east neighbour did not set the left connection");
        check(helper, state.getValue(SushiCounterBlock.RIGHT), "a west neighbour did not set the right connection");

        BlockState westState = helper.getBlockState(west);
        check(helper, westState.getValue(SushiCounterBlock.LEFT),
                "the west counter did not connect to the middle");
        check(helper, !westState.getValue(SushiCounterBlock.RIGHT),
                "the west counter connected to an empty side");

        helper.getLevel().destroyBlock(helper.absolutePos(west), false);
        BlockState afterBreak = helper.getBlockState(middle);
        check(helper, !afterBreak.getValue(SushiCounterBlock.RIGHT),
                "the right connection stayed after the neighbour was removed");
        check(helper, afterBreak.getValue(SushiCounterBlock.LEFT),
                "the left connection was lost when the other neighbour was removed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sneakingTakesTheVesselAndLeavesTheTable(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        BlockPos vesselPos = tablePos.above();
        helper.setBlock(tablePos, ModBlocks.SUSHI_COUNTER.get());
        helper.setBlock(vesselPos, ModBlocks.SUSHI_GETA.get());
        BlockState state = helper.getBlockState(tablePos);
        BlockHitResult hit = hitAt(helper.absolutePos(tablePos));
        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
        state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), serving,
                InteractionHand.MAIN_HAND, hit);

        Player taker = mockPlayer(helper, ItemStack.EMPTY, true);
        check(helper, state.useWithoutItem(helper.getLevel(), taker, hit) == InteractionResult.SUCCESS,
                "sneaking on the counter did not take the vessel");
        check(helper, helper.getBlockState(vesselPos).isAir(), "the taken vessel stayed above the counter");
        check(helper, helper.getBlockState(tablePos).is(ModBlocks.SUSHI_COUNTER.get()),
                "taking the vessel removed the counter");
        check(helper, hasItem(taker, ModItems.SUSHI_GETA.get()), "the taken vessel did not reach the hand");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingATabletopDropsTheVesselAbove(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        BlockPos vesselPos = tablePos.above();
        helper.setBlock(tablePos, ModBlocks.ZATAKU.get());
        helper.setBlock(vesselPos, ModBlocks.SUSHI_GETA.get());
        BlockState vesselState = helper.getBlockState(vesselPos);
        for (int i = 0; i < 2; i++) {
            Player player = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
            check(helper, vesselState.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND),
                            helper.getLevel(), player, InteractionHand.MAIN_HAND,
                            hitAt(helper.absolutePos(vesselPos), (i + 0.5D) / 3.0D))
                            == ItemInteractionResult.SUCCESS,
                    "the sushi geta refused dish " + i);
        }

        helper.getLevel().destroyBlock(helper.absolutePos(tablePos), true);
        check(helper, helper.getBlockState(vesselPos).isAir(),
                "the vessel above the broken zataku was left to vanilla unsupported handling");
        int vessels = 0;
        int dishes = 0;
        int tables = 0;
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == ModItems.SUSHI_GETA.get()) {
                vessels += drop.getItem().getCount();
            }
            if (drop.getItem().getItem() == ModItems.SALMON_NIGIRI.get()) {
                dishes += drop.getItem().getCount();
            }
            if (drop.getItem().getItem() == ModItems.ZATAKU.get()) {
                tables += drop.getItem().getCount();
            }
        }
        check(helper, vessels == 1, "the vessel above the zataku was duplicated or lost");
        check(helper, dishes == 2, "the dishes in the vessel above the zataku were duplicated or lost");
        check(helper, tables == 1, "the broken zataku did not drop itself exactly once");
        helper.succeed();
    }

    private static BlockState place(GameTestHelper helper, Player player, ItemStack stack, BlockPos absolute) {
        BlockState state = ModBlocks.SUSHI_COUNTER.get().getStateForPlacement(new BlockPlaceContext(player,
                InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false)));
        check(helper, state != null, "the counter has no state for placement");
        return state;
    }

    private static BlockHitResult hitAt(BlockPos pos) {
        return hitAt(pos, 0.5D);
    }

    private static BlockHitResult hitAt(BlockPos pos, double xFraction) {
        return new BlockHitResult(new Vec3(pos.getX() + xFraction, pos.getY() + 1.0D, pos.getZ() + 0.625D),
                Direction.UP, pos, false);
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static boolean hasItem(Player player, net.minecraft.world.item.Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0E-6D;
    }

    private static void assertBlockItem(GameTestHelper helper, Block block,
                                        net.minecraft.world.item.Item item) {
        check(helper, item instanceof BlockItem, "furniture item is not a BlockItem");
        check(helper, ((BlockItem) item).getBlock() == block, "furniture item points to the wrong block");
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
