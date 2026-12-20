package com.kuronami.ricetomeetyou.furniture;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * 無地ののれん。羊毛の色で作り、設置後も染料の右クリックで 16 色に染め直せる（既定は白）。
 * 柄入りの暖簾（ラーメン・寿司・和菓子）は {@link NorenBlock} のままで色を持たない。
 */
public final class PlainNorenBlock extends NorenBlock {

    public PlainNorenBlock() {
        super("noren_plain");
        this.registerDefaultState(this.defaultBlockState().setValue(FurnitureColors.COLOR, DyeColor.WHITE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FurnitureColors.COLOR);
    }
}
