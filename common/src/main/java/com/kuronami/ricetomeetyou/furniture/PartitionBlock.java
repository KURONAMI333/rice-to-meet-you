package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
//? if >=1.21.11 {
/* import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?} else {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 仕切り席。通り抜けない薄い板（厚さ 2/16、高さ1マス）。
 *
 * <p>{@code facing} は板の面の向き。置いた時はプレイヤーの方を向く。板はその向きに直交する
 * 2/16 の箱で、カウンターの上に並べる使い方を想定するが置き場は制限しない。同じ向きの
 * 仕切りが左右に並ぶと {@code left} / {@code right} が立ち、板が繋がって見える。
 */
public final class PartitionBlock extends Block {

    //? if >=1.21.11 {
    /* public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?} else {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?}
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    public static final BooleanProperty FRONT = BooleanProperty.create("front");
    public static final BooleanProperty BACK = BooleanProperty.create("back");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");

    /** 面が北／南を向く板（z 方向に 2/16）。 */
    private static final VoxelShape Z_THIN_BOARD = Block.box(0, 0, 7, 16, 16, 9);
    /** 面が東／西を向く板（x 方向に 2/16）。 */
    private static final VoxelShape X_THIN_BOARD = Block.box(7, 0, 0, 9, 16, 16);

    public PartitionBlock() {
        super(Properties.of().strength(1.5F).sound(BlockSounds.WOOD).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(LEFT, false)
                .setValue(RIGHT, false)
                .setValue(FRONT, false)
                .setValue(BACK, false)
                .setValue(UP, false)
                .setValue(DOWN, false));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEFT, RIGHT, FRONT, BACK, UP, DOWN);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
        return this.connected(context.getLevel(), context.getClickedPos(), state);
    }

    private BlockState connected(BlockGetter level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        return state
                .setValue(LEFT, this.connects(level.getBlockState(pos.relative(facing.getClockWise())), facing))
                .setValue(RIGHT, this.connects(level.getBlockState(pos.relative(facing.getCounterClockWise())),
                        facing))
                .setValue(FRONT, this.connects(level.getBlockState(pos.relative(facing)), facing))
                .setValue(BACK, this.connects(level.getBlockState(pos.relative(facing.getOpposite())), facing))
                .setValue(UP, this.connects(level.getBlockState(pos.above()), facing))
                .setValue(DOWN, this.connects(level.getBlockState(pos.below()), facing));
    }

    private boolean connects(BlockState neighbour, Direction facing) {
        return neighbour.getBlock() instanceof PartitionBlock;
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
        return this.connected(level, pos, state);
    }
    *///?} else {
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return this.connected(level, pos, state);
    }
    //?}

    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)))
                .setValue(LEFT, state.getValue(RIGHT))
                .setValue(RIGHT, state.getValue(LEFT));
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel(
                variantModel(state), state.getValue(FACING));
    }

    private String variantModel(BlockState state) {
        boolean left = state.getValue(LEFT);
        boolean right = state.getValue(RIGHT);
        boolean front = state.getValue(FRONT);
        boolean back = state.getValue(BACK);
        boolean up = state.getValue(UP);
        if (!up && !front && !back) {
            if (left && right) {
                return "partition_conn_both";
            }
            if (left) {
                return "partition_conn_left";
            }
            if (right) {
                return "partition_conn_right";
            }
            return "partition";
        }
        String name = "partition";
        if (up) {
            name += "_up";
        }
        if (left) {
            name += "_left";
        }
        if (right) {
            name += "_right";
        }
        if (front) {
            name += "_front";
        }
        if (back) {
            name += "_back";
        }
        return name;
    }
}
