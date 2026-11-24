package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.furniture.SinkBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 流しの水汲み（バケツ・瓶・何もしない物）、向き、上面の凹み、落ちる物。 */
@GameTestHolder("rice_to_meet_you")
public class SinkGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sinkFillsABucketAsOftenAsAsked(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SINK.get());
        BlockState state = helper.getBlockState(pos);

        for (int i = 0; i < 3; i++) {
            Player player = mockPlayer(helper, new ItemStack(Items.BUCKET));
            check(helper, click(helper, state, pos, player).consumesAction(),
                    "the sink did not answer an empty bucket on fill " + i);
            check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.WATER_BUCKET),
                    "the sink did not hand back a water bucket on fill " + i);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sinkFillsAGlassBottleWithWater(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SINK.get());
        BlockState state = helper.getBlockState(pos);

        Player player = mockPlayer(helper, new ItemStack(Items.GLASS_BOTTLE));
        check(helper, click(helper, state, pos, player).consumesAction(),
                "the sink did not answer a glass bottle");
        ItemStack bottle = player.getItemInHand(InteractionHand.MAIN_HAND);
        check(helper, bottle.is(Items.POTION), "the sink did not hand back a bottle of water");
        check(helper, ItemStack.isSameItemSameComponents(bottle,
                        PotionContents.createItemStack(Items.POTION, Potions.WATER)),
                "the bottle the sink filled is not vanilla water");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sinkIgnoresAWaterBucketAndOtherItems(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SINK.get());
        BlockState state = helper.getBlockState(pos);

        Player withWater = mockPlayer(helper, new ItemStack(Items.WATER_BUCKET));
        check(helper, click(helper, state, pos, withWater)
                        == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION,
                "the sink answered a full water bucket");
        check(helper, withWater.getItemInHand(InteractionHand.MAIN_HAND).is(Items.WATER_BUCKET),
                "the sink changed a full water bucket");

        Player withStone = mockPlayer(helper, new ItemStack(Items.STONE));
        check(helper, click(helper, state, pos, withStone)
                        == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION,
                "the sink answered a piece of stone");
        check(helper, withStone.getItemInHand(InteractionHand.MAIN_HAND).is(Items.STONE),
                "the sink changed a piece of stone");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sinkIsABoxWithADepressionAndFacesThePlayer(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SINK.get());
        BlockState state = helper.getBlockState(pos);
        check(helper, near(state.getShape(helper.getLevel(), helper.absolutePos(pos)).bounds().maxY, 1.0D),
                "the sink is not a full block tall");
        check(helper, state.getShape(helper.getLevel(), helper.absolutePos(pos)).toAabbs().size() >= 2,
                "the top of the sink has no depression");
        check(helper, !state.getCollisionShape(helper.getLevel(), helper.absolutePos(pos)).isEmpty(),
                "the sink has no collision");

        BlockPos absolute = helper.absolutePos(pos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(ModBlocks.SINK.get());
        player.setYRot(0.0F);
        BlockState lookingSouth = place(helper, player, stack, absolute);
        check(helper, lookingSouth.getValue(SinkBlock.FACING) == Direction.NORTH,
                "looking south placed the sink front away from the player: " + lookingSouth);
        player.setYRot(180.0F);
        BlockState lookingNorth = place(helper, player, stack, absolute);
        check(helper, lookingNorth.getValue(SinkBlock.FACING) == Direction.SOUTH,
                "looking north placed the sink front away from the player: " + lookingNorth);
        check(helper, lookingNorth.rotate(Rotation.CLOCKWISE_90).getValue(SinkBlock.FACING) == Direction.WEST,
                "a quarter turn did not turn the sink");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sinkDropsItselfWhenBroken(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SINK.get());
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.assertItemEntityPresent(ModBlocks.SINK.get().asItem(), pos, 2.0);
        helper.succeed();
    }

    private static ItemInteractionResult click(GameTestHelper helper, BlockState state, BlockPos pos, Player player) {
        BlockPos absolute = helper.absolutePos(pos);
        return state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), player,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));
    }

    private static BlockState place(GameTestHelper helper, Player player, ItemStack stack, BlockPos absolute) {
        BlockState state = ModBlocks.SINK.get().getStateForPlacement(new BlockPlaceContext(player,
                InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false)));
        check(helper, state != null, "the sink has no state for placement");
        return state;
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0E-6D;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
