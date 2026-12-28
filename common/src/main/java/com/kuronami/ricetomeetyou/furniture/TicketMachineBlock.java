package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
//? if >=1.21.11 {
/* import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?} else {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 券売機。飾りで、向きだけを持つ。右クリックでは何も起きず、画面も開かない。
 *
 * <p>{@code facing} は画面（ボタンと投入口）の向き。置いた時はプレイヤーの方を向く。
 * 当たり判定はモデルの実寸（高さ28/16＝1.75マス）で、北向きを基準に4方向へ回転させる。
 */
public final class TicketMachineBlock extends Block {

    //? if >=1.21.11 {
    /* public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?} else {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?}

    private static final VoxelShape SHAPE_NORTH = Shapes.or(
            Block.box(1, 0, 3, 15, 28, 15),
            Block.box(2, 12, 2, 14, 27, 3),
            Block.box(1, 0, 2, 15, 3, 3));

    private static final VoxelShape SHAPE_SOUTH = Shapes.or(
            Block.box(1, 0, 1, 15, 28, 13),
            Block.box(2, 12, 13, 14, 27, 14),
            Block.box(1, 0, 13, 15, 3, 14));

    private static final VoxelShape SHAPE_EAST = Shapes.or(
            Block.box(1, 0, 1, 13, 28, 15),
            Block.box(13, 12, 2, 14, 27, 14),
            Block.box(13, 0, 1, 14, 3, 15));

    private static final VoxelShape SHAPE_WEST = Shapes.or(
            Block.box(3, 0, 1, 15, 28, 15),
            Block.box(2, 12, 2, 3, 27, 14),
            Block.box(2, 0, 1, 3, 3, 15));

    public TicketMachineBlock() {
        super(Properties.of().strength(2.5F).sound(BlockSounds.METAL).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    private static VoxelShape shapeFor(BlockState state) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SHAPE_SOUTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }
}
