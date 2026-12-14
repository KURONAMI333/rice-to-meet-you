package com.kuronami.ricetomeetyou.furniture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 野点傘。置く飾りで、当たり判定は柄の細い箱だけ。光は出さない。
 *
 * <p>傘はモデルで上へ伸ばす。モデルの座標は -16〜32 までなので、柄の上端（y 16）から
 * 天板の上限（y 32）までに収める。
 */
public final class NodateGasaBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(7, 0, 7, 9, 16, 9);

    public NodateGasaBlock() {
        super(Properties.of().strength(0.8F).sound(SoundType.WOOD).noOcclusion());
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel("nodate_gasa");
    }
}
