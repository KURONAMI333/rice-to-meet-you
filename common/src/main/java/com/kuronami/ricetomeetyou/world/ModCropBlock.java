package com.kuronami.ricetomeetyou.world;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
//? if >=1.21.11 {
/* import net.minecraft.world.level.block.FarmlandBlock;
*///?} else {
import net.minecraft.world.level.block.FarmBlock;
//?}
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.PushReaction;

public final class ModCropBlock extends CropBlock {

    //? if <1.21 {
    /*// 1.20.1 はブロックの MapCodec を持たない。
    *///?} else if <1.21.11 {

    //? if >=1.21 {

    public static final MapCodec<ModCropBlock> CODEC = simpleCodec(ModCropBlock::new);

    //?} else {

    /*// 1.20.1 はブロックの MapCodec を持たない。

    *///?}

    //?}

    private CropData data;
    private Supplier<ItemLike> seed;

    public ModCropBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public void configure(CropData data, Supplier<ItemLike> seed) {
        this.data = data;
        this.seed = seed;
    }

    public CropData data() {
        return this.data;
    }

    //? if <1.21 {
    /*// 1.20.1 はブロックの MapCodec を持たない。
    *///?} else if <1.21.11 {
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }
    //?}

    protected IntegerProperty getAgeProperty() {
        return BlockStateProperties.AGE_3;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(this.getAgeProperty());
    }

    public int getMaxAge() {
        return this.data == null ? 3 : this.data.maxAge();
    }

    protected ItemLike getBaseSeedId() {
        return this.seed.get();
    }

    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        //? if >=1.21.11 {
        /* return state.getBlock() instanceof FarmlandBlock || isNaturalSoil(state);
        *///?} else {
        return state.getBlock() instanceof FarmBlock || isNaturalSoil(state);
        //?}
    }

    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!super.canSurvive(state, level, pos)) {
            return false;
        }
        return this.data == null || !this.data.needsWater() || hasWaterAround(level, pos);
    }

    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (this.data != null && this.data.needsWater() && !hasWaterAround(level, pos)) {
            return;
        }
        super.randomTick(state, level, pos, random);
    }

    public void growCrops(Level level, BlockPos pos, BlockState state) {
        if (this.data != null && this.data.needsWater() && !hasWaterAround(level, pos)) {
            return;
        }
        super.growCrops(level, pos, state);
    }

    private static boolean hasWaterAround(LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        if (level.getFluidState(below).is(FluidTags.WATER)) {
            return true;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getFluidState(pos.relative(direction)).is(FluidTags.WATER)
                    || level.getFluidState(below.relative(direction)).is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isNaturalSoil(BlockState state) {
        return state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.MUD) || state.is(Blocks.SAND);
    }

    public static BlockBehaviour.Properties cropProperties() {
        return BlockBehaviour.Properties.of()
                //? if >=1.21.11 {
                /*.noCollision()
                *///?} else {
                .noCollission()
                //?}
                .randomTicks()
                .instabreak()
                .sound(BlockSounds.CROP)
                //? if >=1.21.11 {
                /*.pushReaction(PushReaction.POPPED);
                *///?} else {
                .pushReaction(PushReaction.DESTROY);
                //?}
    }
}
