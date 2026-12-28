package com.kuronami.ricetomeetyou.world;

import com.kuronami.ricetomeetyou.register.ModItems;
import com.mojang.serialization.MapCodec;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class UdonDoughBlock extends Block {

    //? if <1.21.11 {

    //? if >=1.21 {

    public static final MapCodec<UdonDoughBlock> CODEC = simpleCodec(UdonDoughBlock::new);

    //?} else {

    /*// 1.20.1 はブロックの MapCodec を持たない。

    *///?}

    //?}

    /** こね終わるまでに要る足踏みの回数（試作値）。 */
    public static final int REQUIRED_STEPS = 3;

    public UdonDoughBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.AGE_3, 0));
    }

    public UdonDoughBlock() {
        this(BlockBehaviour.Properties.of()
                .instabreak()
                .sound(BlockSounds.WOOL));
    }

    //? if <1.21 {
    /*// 1.20.1 はブロックの MapCodec を持たない。
    *///?} else if <1.21.11 {
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
    //?}

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.AGE_3);
    }

    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        trample(level, pos, state);
    }

    //? if >=1.21.11 {
    /*@Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        super.fallOn(level, state, pos, entity, fallDistance);
        trample(level, pos, state);
    }
    *///?} else {
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        super.fallOn(level, state, pos, entity, fallDistance);
        trample(level, pos, state);
    }
    //?}

    private void trample(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) {
            return;
        }
        int steps = state.getValue(BlockStateProperties.AGE_3);
        if (steps + 1 >= REQUIRED_STEPS) {
            level.destroyBlock(pos, false);
            net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D,
                    pos.getZ() + 0.5D, new net.minecraft.world.item.ItemStack(ModItems.KNEADED_UDON_DOUGH.get()));
        } else {
            level.setBlock(pos, state.setValue(BlockStateProperties.AGE_3, steps + 1), 3);
        }
    }
}
