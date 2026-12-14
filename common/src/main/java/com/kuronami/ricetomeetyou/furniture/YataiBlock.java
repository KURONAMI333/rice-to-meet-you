package com.kuronami.ricetomeetyou.furniture;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 屋台。1マスの天板の家具で、挙動は {@link TableFurnitureBlock} に任せる。
 *
 * <p>屋根と柱はモデルの見た目だけで、当たり判定は天板と屋台胴体（y 0〜16）。屋根はモデルの
 * 上限（y 32）に収めるため、上のマスの天井（y 31.25〜32）に置く。器のマスで一番高い料理
 * （ラーメンの丼、モデルの y 15）は屋根の底面（y 31）に接するため、1画素の 1/4 だけ上げて
 * 面が重ならないようにする。これで器の中身と屋根が食い違わず、屋根の下から料理が見える。
 */
public final class YataiBlock extends TableFurnitureBlock {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 14, 0, 16, 16, 16),
            Block.box(1, 0, 1, 15, 14, 15));

    public YataiBlock() {
        super(Properties.of().strength(2.0F).sound(SoundType.WOOD).noOcclusion(), "yatai");
    }
}
