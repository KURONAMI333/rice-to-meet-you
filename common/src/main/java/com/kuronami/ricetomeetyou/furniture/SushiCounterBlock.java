package com.kuronami.ricetomeetyou.furniture;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * 寿司カウンター。挙動は天板の家具の共通部品 {@link TableFurnitureBlock} に任せ、当たり判定だけ
 * 1マスの箱にする。
 *
 * <p>ラーメン屋のカウンターも同じ挙動なので、このクラスをそのまま使う（見た目はモデルで分ける）。
 */
public final class SushiCounterBlock extends TableFurnitureBlock {

    public SushiCounterBlock() {
        super(Properties.of().strength(2.0F).sound(SoundType.WOOD).noOcclusion(), Shapes.block());
    }
}
