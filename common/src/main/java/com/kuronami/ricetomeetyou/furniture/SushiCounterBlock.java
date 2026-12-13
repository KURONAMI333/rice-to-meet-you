package com.kuronami.ricetomeetyou.furniture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 寿司カウンター。挙動は天板の家具の共通部品 {@link TableFurnitureBlock} に任せる。
 *
 * <p>当たり判定はモデルに合わせる。北向き（客側が北）を基準に、天板・前パネル・足掛け・
 * 後ろ脚2本から組み、{@code FACING} に応じて4方向へ回転させる。
 *
 * <p>ラーメン屋のカウンターも同じ挙動なので、このクラスをそのまま使う（見た目はモデルで分ける）。
 */
public final class SushiCounterBlock extends TableFurnitureBlock {

    private static final VoxelShape SHAPE_NORTH = Shapes.or(
            Block.box(0, 14, 0, 16, 16, 16),
            Block.box(0, 0, 0, 16, 14, 2),
            Block.box(0, 0, 2, 16, 1, 3),
            Block.box(0, 0, 14, 2, 14, 16),
            Block.box(14, 0, 14, 16, 14, 16));

    private static final VoxelShape SHAPE_SOUTH = Shapes.or(
            Block.box(0, 14, 0, 16, 16, 16),
            Block.box(0, 0, 14, 16, 14, 16),
            Block.box(0, 0, 13, 16, 1, 14),
            Block.box(0, 0, 0, 2, 14, 2),
            Block.box(14, 0, 0, 16, 14, 2));

    private static final VoxelShape SHAPE_EAST = Shapes.or(
            Block.box(0, 14, 0, 16, 16, 16),
            Block.box(14, 0, 0, 16, 14, 16),
            Block.box(13, 0, 0, 14, 1, 16),
            Block.box(0, 0, 0, 2, 14, 2),
            Block.box(0, 0, 14, 2, 14, 16));

    private static final VoxelShape SHAPE_WEST = Shapes.or(
            Block.box(0, 14, 0, 16, 16, 16),
            Block.box(0, 0, 0, 2, 14, 16),
            Block.box(2, 0, 0, 3, 1, 16),
            Block.box(14, 0, 14, 16, 14, 16),
            Block.box(14, 0, 0, 16, 14, 2));

    public SushiCounterBlock() {
        super(Properties.of().strength(2.0F).sound(SoundType.WOOD).noOcclusion(), SHAPE_NORTH);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SHAPE_SOUTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_NORTH;
        };
    }
}
