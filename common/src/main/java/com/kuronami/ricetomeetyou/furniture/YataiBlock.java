package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * 屋台。1マスの天板の家具で、挙動は {@link TableFurnitureBlock} に任せる。
 *
 * <p>屋根と柱はモデルの見た目だけで、当たり判定は天板と屋台胴体（y 0〜16）。屋根はモデルの
 * 上限（y 32）に収めるため、上のマスの天井（y 31.25〜32）に置く。器のマスで一番高い料理
 * （ラーメンの丼、モデルの y 15）は屋根の底面（y 31）に接するため、1画素の 1/4 だけ上げて
 * 面が重ならないようにする。これで器の中身と屋根が食い違わず、屋根の下から料理が見える。
 *
 * <p>正面の布は羊毛の色で作れて、染料の右クリックで 16 色に染め直せる（既定は赤）。
 */
public final class YataiBlock extends TableFurnitureBlock {

    public YataiBlock() {
        super(Properties.of().strength(2.0F).sound(BlockSounds.WOOD).noOcclusion(), "yatai", true);
        this.registerDefaultState(this.defaultBlockState().setValue(FurnitureColors.COLOR, DyeColor.RED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FurnitureColors.COLOR);
    }
}
