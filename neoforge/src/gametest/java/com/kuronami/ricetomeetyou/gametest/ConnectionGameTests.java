package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.furniture.NorenBlock;
import com.kuronami.ricetomeetyou.furniture.PartitionBlock;
import com.kuronami.ricetomeetyou.furniture.TableFurnitureBlock;
import com.kuronami.ricetomeetyou.furniture.ZatakuBlock;
import com.kuronami.ricetomeetyou.gather.FishTankBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 隣り合わせた家具の連結（left / right）と、破壊した時の解除。 */
@GameTestHolder("rice_to_meet_you")
public class ConnectionGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTableRunConnectsThreeAndReleasesOnBreak(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(0.0F);
        Block block = ModBlocks.PREP_TABLE.get();
        BlockPos a = new BlockPos(0, 1, 0);
        BlockPos b = new BlockPos(1, 1, 0);
        BlockPos c = new BlockPos(2, 1, 0);
        place(helper, block, a, player);
        place(helper, block, b, player);
        place(helper, block, c, player);

        check(helper, helper.getBlockState(a).getValue(PrepTableBlock.LEFT),
                "the west end is not connected to the east");
        check(helper, !helper.getBlockState(a).getValue(PrepTableBlock.RIGHT),
                "the west end connected to the west");
        check(helper, helper.getBlockState(b).getValue(PrepTableBlock.LEFT)
                        && helper.getBlockState(b).getValue(PrepTableBlock.RIGHT),
                "the middle is not connected on both sides");
        check(helper, !helper.getBlockState(c).getValue(PrepTableBlock.LEFT),
                "the east end connected to the east");
        check(helper, helper.getBlockState(c).getValue(PrepTableBlock.RIGHT),
                "the east end is not connected to the west");

        helper.getLevel().destroyBlock(helper.absolutePos(b), false);
        check(helper, !helper.getBlockState(a).getValue(PrepTableBlock.LEFT),
                "the west end stayed connected after the middle was broken");
        check(helper, !helper.getBlockState(c).getValue(PrepTableBlock.RIGHT),
                "the east end stayed connected after the middle was broken");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void yataiRunConnectsThreeAndStretchesTheMiddle(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(0.0F);
        Block block = ModBlocks.YATAI.get();
        BlockPos a = new BlockPos(0, 1, 0);
        BlockPos b = new BlockPos(1, 1, 0);
        BlockPos c = new BlockPos(2, 1, 0);
        place(helper, block, a, player);
        place(helper, block, b, player);
        place(helper, block, c, player);

        check(helper, helper.getBlockState(a).getValue(TableFurnitureBlock.LEFT)
                        && !helper.getBlockState(a).getValue(TableFurnitureBlock.RIGHT),
                "the west end has the wrong yatai connections");
        check(helper, helper.getBlockState(b).getValue(TableFurnitureBlock.LEFT)
                        && helper.getBlockState(b).getValue(TableFurnitureBlock.RIGHT),
                "the middle yatai is not connected on both sides");
        check(helper, !helper.getBlockState(c).getValue(TableFurnitureBlock.LEFT)
                        && helper.getBlockState(c).getValue(TableFurnitureBlock.RIGHT),
                "the east end has the wrong yatai connections");

        VoxelShape middleShape = helper.getBlockState(b).getShape(helper.getLevel(), helper.absolutePos(b));
        check(helper, Shapes.joinIsNotEmpty(middleShape, Block.box(0, 2, 1, 1, 14, 15), BooleanOp.AND),
                "the middle yatai body did not stretch to the west seam");
        check(helper, Shapes.joinIsNotEmpty(middleShape, Block.box(15, 2, 1, 16, 14, 15), BooleanOp.AND),
                "the middle yatai body did not stretch to the east seam");

        helper.getLevel().destroyBlock(helper.absolutePos(b), false);
        check(helper, !helper.getBlockState(a).getValue(TableFurnitureBlock.LEFT),
                "the west yatai stayed connected after the middle was broken");
        check(helper, !helper.getBlockState(c).getValue(TableFurnitureBlock.RIGHT),
                "the east yatai stayed connected after the middle was broken");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void zatakuSquareKeepsOnlyOuterLegs(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(0.0F);
        Block block = ModBlocks.ZATAKU.get();
        BlockPos nw = new BlockPos(0, 1, 0);
        BlockPos ne = new BlockPos(1, 1, 0);
        BlockPos sw = new BlockPos(0, 1, 1);
        BlockPos se = new BlockPos(1, 1, 1);
        place(helper, block, nw, player);
        place(helper, block, ne, player);
        place(helper, block, sw, player);
        place(helper, block, se, player);

        BlockState nwState = helper.getBlockState(nw);
        check(helper, nwState.getValue(ZatakuBlock.SOUTH) && nwState.getValue(ZatakuBlock.EAST)
                        && !nwState.getValue(ZatakuBlock.NORTH) && !nwState.getValue(ZatakuBlock.WEST),
                "the north-west corner has the wrong connections: " + nwState);
        BlockState seState = helper.getBlockState(se);
        check(helper, seState.getValue(ZatakuBlock.NORTH) && seState.getValue(ZatakuBlock.WEST)
                        && !seState.getValue(ZatakuBlock.SOUTH) && !seState.getValue(ZatakuBlock.EAST),
                "the south-east corner has the wrong connections: " + seState);

        VoxelShape nwShape = nwState.getShape(helper.getLevel(), helper.absolutePos(nw));
        check(helper, Shapes.joinIsNotEmpty(nwShape, Block.box(1, 0, 1, 3, 6, 3), BooleanOp.AND),
                "the north-west corner lost its outer leg");
        check(helper, !Shapes.joinIsNotEmpty(nwShape, Block.box(13, 0, 13, 15, 6, 15), BooleanOp.AND),
                "the north-west corner kept its inner south-east leg");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void norenOfDifferentPatternsConnect(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(0.0F);
        BlockPos a = new BlockPos(0, 1, 0);
        BlockPos b = new BlockPos(1, 1, 0);
        helper.setBlock(a.above(), Blocks.STONE);
        helper.setBlock(b.above(), Blocks.STONE);
        place(helper, ModBlocks.NOREN_SUSHI.get(), a, player);
        place(helper, ModBlocks.NOREN_PLAIN.get(), b, player);

        check(helper, helper.getBlockState(a).getValue(NorenBlock.LEFT),
                "the sushi noren did not connect to the plain noren");
        check(helper, helper.getBlockState(b).getValue(NorenBlock.RIGHT),
                "the plain noren did not connect back to the sushi noren");

        VoxelShape base = ModBlocks.NOREN_SUSHI.get().defaultBlockState()
                .getShape(helper.getLevel(), helper.absolutePos(a));
        VoxelShape connected = helper.getBlockState(a).getShape(helper.getLevel(), helper.absolutePos(a));
        VoxelShape eastTip = Block.box(15, 1, 7.5, 15.5, 15, 8.5);
        check(helper, !Shapes.joinIsNotEmpty(base, eastTip, BooleanOp.AND),
                "the unconnected noren already reaches the seam");
        check(helper, Shapes.joinIsNotEmpty(connected, eastTip, BooleanOp.AND),
                "the connected noren does not reach the seam");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void partitionPairConnects(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(0.0F);
        Block block = ModBlocks.PARTITION.get();
        BlockPos a = new BlockPos(0, 1, 0);
        BlockPos b = new BlockPos(1, 1, 0);
        place(helper, block, a, player);
        place(helper, block, b, player);

        check(helper, helper.getBlockState(a).getValue(PartitionBlock.LEFT),
                "the west partition is not connected");
        check(helper, helper.getBlockState(b).getValue(PartitionBlock.RIGHT),
                "the east partition is not connected");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishTankPairConnectsAndReleasesOnBreak(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(0.0F);
        Block block = ModBlocks.FISH_TANK.get();
        BlockPos a = new BlockPos(0, 1, 0);
        BlockPos b = new BlockPos(1, 1, 0);
        place(helper, block, a, player);
        place(helper, block, b, player);

        check(helper, helper.getBlockState(a).getValue(FishTankBlock.EAST),
                "the west tank does not see the east tank");
        check(helper, helper.getBlockState(b).getValue(FishTankBlock.WEST),
                "the east tank does not see the west tank");

        helper.getLevel().destroyBlock(helper.absolutePos(b), false);
        check(helper, !helper.getBlockState(a).getValue(FishTankBlock.EAST),
                "the west tank stayed open after the east tank was broken");
        helper.succeed();
    }

    private static void place(GameTestHelper helper, Block block, BlockPos pos, Player player) {
        BlockPos absolute = helper.absolutePos(pos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
        BlockPlaceContext context = new BlockPlaceContext(player, InteractionHand.MAIN_HAND,
                new ItemStack(block), hit);
        BlockState state = block.getStateForPlacement(context);
        helper.setBlock(pos, state == null ? block.defaultBlockState() : state);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
