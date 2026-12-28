package com.kuronami.ricetomeetyou.world;

import com.kuronami.ricetomeetyou.gather.ShellfishBlock;

import com.mojang.serialization.MapCodec;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;

public final class AmanoriBlock extends BushBlock {
    public static final BooleanProperty NATURAL = ShellfishBlock.NATURAL;

    //? if <1.21.11 {

    //? if >=1.21 {

    public static final MapCodec<AmanoriBlock> CODEC = simpleCodec(AmanoriBlock::new);

    //?} else {

    /*// 1.20.1 はブロックの MapCodec を持たない。

    *///?}

    //?}

    public AmanoriBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE)
                .setValue(NATURAL, Boolean.TRUE));
    }

    //? if <1.21 {
    /*// 1.20.1 はブロックの MapCodec を持たない。
    *///?} else if <1.21.11 {
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }
    //?}

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.WATERLOGGED);
        builder.add(NATURAL);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean water = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        return this.defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, water)
                .setValue(NATURAL, Boolean.FALSE);
    }

    public FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED)
                //? if >=26.4 {
                /* ? Fluids.WATER.getSource()
                *///?} else {
                ? Fluids.WATER.getSource(false)
                //?}
                : super.getFluidState(state);
    }

    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        // Amanori clings to rock at the tide line, never sand or gravel.
        return state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.ANDESITE)
                || state.is(Blocks.DIORITE) || state.is(Blocks.GRANITE);
    }

    public static BlockBehaviour.Properties amanoriProperties() {
        return BlockBehaviour.Properties.of()
                //? if >=1.21.11 {
                /*.noCollision()
                *///?} else {
                .noCollission()
                //?}
                .randomTicks()
                .instabreak()
                .sound(BlockSounds.WET_GRASS)
                //? if >=1.21.11 {
                /*.pushReaction(PushReaction.POPPED);
                *///?} else {
                .pushReaction(PushReaction.DESTROY);
                //?}
    }
}
