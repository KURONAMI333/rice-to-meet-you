package com.kuronami.ricetomeetyou.gather;

import java.util.function.Predicate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
//? if <1.21 {
import net.minecraft.world.InteractionHand;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;

/** 水中に仕掛けて待つタコ壺と網（DESIGN 2026-11-19「漁の細部」・「網は仕掛けて待つ形にする」）。 */
public final class TrapBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");

    //? if <1.21 {
    /*// 1.20.1 はブロックの MapCodec を持たない。
    *///?} else if <1.21.11 {
    public static final MapCodec<TrapBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TrapKind.CODEC.fieldOf("kind").forGetter(TrapBlock::kind),
            propertiesCodec())
            .apply(instance, TrapBlock::new));
    //?}

    private static final VoxelShape OCTOPUS_POT_SHAPE = Block.box(2, 0, 2, 14, 9, 14);
    private static final VoxelShape FISHING_NET_SHAPE = Block.box(2, 0, 2, 14, 11, 14);

    private final TrapKind kind;

    public enum TrapKind implements StringRepresentable {
        OCTOPUS_POT("octopus_pot"),
        FISHING_NET("fishing_net");

        public static final com.mojang.serialization.Codec<TrapKind> CODEC =
                StringRepresentable.fromEnum(TrapKind::values);

        private final String name;

        TrapKind(String name) {
            this.name = name;
        }

        public String getSerializedName() {
            return this.name;
        }

        public int capacity() {
            return this == OCTOPUS_POT
                    ? GatherRules.OCTOPUS_POT_CAPACITY : GatherRules.FISHING_NET_CAPACITY;
        }
    }

    public TrapBlock(TrapKind kind, BlockBehaviour.Properties properties) {
        super(properties);
        this.kind = kind;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(WATERLOGGED, Boolean.FALSE)
                .setValue(FILLED, Boolean.FALSE));
    }

    public TrapKind kind() {
        return this.kind;
    }

    //? if <1.21 {
    /*// 1.20.1 はブロックの MapCodec を持たない。
    *///?} else if <1.21.11 {
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
    //?}

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, FILLED);
    }

    /** BaseEntityBlock の既定は INVISIBLE で、蛸壺と網の model が描かれなかった。 */
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean water = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        return this.defaultBlockState().setValue(WATERLOGGED, water);
    }

    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED)
                ? Fluids.WATER.getSource(false)
                : super.getFluidState(state);
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos currentPos, Direction facing,
            BlockPos facingPos, BlockState facingState, net.minecraft.util.RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, currentPos, facing, facingPos, facingState, random);
    }
    *///?} else {
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState,
                                     LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }
    //?}

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TrapBlockEntity(pos, state);
    }

    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.TRAP.get()) {
            return null;
        }
        return (l, p, s, be) -> TrapBlockEntity.tick(l, p, s, (TrapBlockEntity) be);
    }

    //? if <1.21 {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        return useWithoutItem(state, level, pos, player, hit);
    }
    *///?}

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide() || !state.getValue(FILLED)
                || !(level.getBlockEntity(pos) instanceof TrapBlockEntity trap)) {
            return InteractionResult.PASS;
        }
        for (ItemStack fish : trap.drain()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY() + 0.5D, pos.getZ(), fish);
        }
        return InteractionResult.SUCCESS;
    }

    //? if >=1.21.11 {
    /*    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos,
                            boolean movedByPiston) {
        BlockState newState = Blocks.AIR.defaultBlockState();
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TrapBlockEntity trap) {
            for (ItemStack fish : trap.takeCatchesForRemoval()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), fish);
            }
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }    *///?} else {
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState,
                            boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TrapBlockEntity trap) {
            for (ItemStack fish : trap.takeCatchesForRemoval()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), fish);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //?}


    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel(this.kind == TrapKind.FISHING_NET ? "fishing_net" : "octopus_pot");
    }

    // 網と蛸壺は下へ影を落とさない。水に浸かっている間は水と同じく光を弱める。
    //? if >=1.21.11 {
    /*@Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return state.getFluidState().isEmpty();
    }
    *///?} else {
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getFluidState().isEmpty();
    }
    //?}

    public static BlockBehaviour.Properties trapProperties() {
        return BlockBehaviour.Properties.of()
                .noOcclusion()
                .destroyTime(0.8F)
                .sound(SoundType.WOOD)
                //? if >=1.21.11 {
                /*.pushReaction(PushReaction.POPPED);
                *///?} else {
                .pushReaction(PushReaction.DESTROY);
                //?}
    }
}
