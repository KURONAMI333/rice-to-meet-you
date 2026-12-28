package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * ラーメンカウンター。挙動は天板の家具の共通部品 {@link TableFurnitureBlock} に任せ、
 * 赤い布の部分だけ羊毛の色で作れて、染料の右クリックで 16 色に染め直せる（既定は赤）。
 * 寿司カウンター（{@link SushiCounterBlock}）は色を持たない。
 */
public final class RamenCounterBlock extends TableFurnitureBlock {

    public RamenCounterBlock() {
        super(Properties.of().strength(2.0F).sound(BlockSounds.WOOD).noOcclusion(), "ramen_counter", true);
        this.registerDefaultState(this.defaultBlockState().setValue(FurnitureColors.COLOR, DyeColor.RED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FurnitureColors.COLOR);
    }
}
