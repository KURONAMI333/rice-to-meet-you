package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.compat.BlockSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
//? if <1.21.11 {
import net.minecraft.world.level.LevelAccessor;
//?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * 焼き台。下に有効な熱源がある時だけ {@link #LIT} が真になり、赤熱した炭火と弱い灯り（lightLevel=5）を出す。
 * 草地直置きや消火したかまど上では冷めた黒炭モデル（lightLevel=0）になる。
 */
public class GrillBlock extends DeviceBlock {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public GrillBlock() {
        super(DeviceKind.GRILL, Properties.of().strength(2.5F).sound(BlockSounds.STONE)
                .noOcclusion()
                .lightLevel(state -> state.getValue(LIT) ? 5 : 0));
        this.registerDefaultState(this.defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean lit = DeviceBlockEntity.hasHeat(context.getLevel(), context.getClickedPos());
        return super.getStateForPlacement(context).setValue(LIT, lit);
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
        if (direction == Direction.DOWN) {
            boolean lit = DeviceBlockEntity.isActiveHeatState(neighborState);
            if (state.getValue(LIT) != lit) {
                return state.setValue(LIT, lit);
            }
        }
        return state;
    }
    *///?} else {
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN) {
            boolean lit = DeviceBlockEntity.isActiveHeatState(neighborState);
            if (state.getValue(LIT) != lit) {
                return state.setValue(LIT, lit);
            }
        }
        return state;
    }
    //?}

    public static void syncLit(Level level, BlockPos pos, BlockState state, boolean lit) {
        if (level != null && !level.isClientSide() && state.hasProperty(LIT) && state.getValue(LIT) != lit) {
            level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_ALL);
        }
    }
}
