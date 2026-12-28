package com.kuronami.ricetomeetyou.gather;

import java.util.function.Predicate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 海底・浜に置かれた物として獲る貝とウニ（DESIGN 4.2.2「貝・ウニと素潜り」）。
 * ウニとホタテは海の底、アサリは乾いた砂の浜と水深1ブロックまでの浅瀬に限る。
 * 水に沈めて置ける（waterlogged）ので、水中でも空気の穴が開かない。
 */
public final class ShellfishBlock extends BushBlock implements SimpleWaterloggedBlock {

    public static final IntegerProperty COUNT = IntegerProperty.create("count", 1, 3);
    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");

    //? if <1.21 {
    /*// 1.20.1 はブロックの MapCodec を持たない。
    *///?} else if <1.21.11 {
    public static final MapCodec<ShellfishBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Kind.CODEC.fieldOf("kind").forGetter(ShellfishBlock::kind),
            propertiesCodec())
            .apply(instance, ShellfishBlock::new));
    //?}

    private final Kind kind;

    public enum Kind implements StringRepresentable {
        /** 海底の岩・砂・砂利の上。深さは問わない（素潜りで獲る）。 */
        SEA_URCHIN("sea_urchin", ShellfishBlock::isSeabed, -1, new VoxelShape[] {
                Block.box(3.0D, 0.0D, 3.0D, 13.0D, 6.0D, 13.0D),
                Block.box(1.5D, 0.0D, 1.5D, 14.5D, 4.6D, 14.5D),
                Block.box(1.0D, 0.0D, 1.0D, 15.0D, 4.0D, 15.0D)
        }),
        /** 海底の岩・砂・砂利の上。深さは問わない（素潜りで獲る）。 */
        SCALLOP("scallop", ShellfishBlock::isSeabed, -1, new VoxelShape[] {
                Block.box(4.0D, 0.0D, 4.0D, 12.0D, 2.8D, 12.0D),
                Block.box(2.0D, 0.0D, 2.0D, 14.0D, 2.6D, 14.0D),
                Block.box(1.5D, 0.0D, 1.5D, 14.5D, 2.9D, 14.5D)
        }),
        /** 乾いた砂の浜と、水深1ブロックまでの浅瀬だけ（潮干狩り）。 */
        CLAM("clam", ShellfishBlock::isSand, 1, new VoxelShape[] {
                Block.box(4.5D, 0.0D, 4.5D, 11.5D, 3.0D, 11.5D),
                Block.box(2.0D, 0.0D, 2.0D, 14.0D, 3.0D, 14.0D),
                Block.box(1.5D, 0.0D, 1.5D, 14.5D, 3.2D, 14.5D)
        });

        public static final com.mojang.serialization.Codec<Kind> CODEC =
                StringRepresentable.fromEnum(Kind::values);

        private final String name;
        private final Predicate<BlockState> floor;
        private final int maxWaterDepth;
        private final VoxelShape[] shapes;

        Kind(String name, Predicate<BlockState> floor, int maxWaterDepth, VoxelShape[] shapes) {
            this.name = name;
            this.floor = floor;
            this.maxWaterDepth = maxWaterDepth;
            this.shapes = shapes;
        }

        public String getSerializedName() {
            return this.name;
        }

        public boolean canSitOn(BlockState below) {
            return this.floor.test(below);
        }

        /** この位置から上に数えた水の最大の深さ。-1 は無制限。 */
        public int maxWaterDepth() {
            return this.maxWaterDepth;
        }

        /** 4方向ランダム回転にズレない中心対称の選択枠を返す（バニラのシーピクルスと同様）。 */
        public VoxelShape shapeFor(int count) {
            int index = Math.max(0, Math.min(this.shapes.length - 1, count - 1));
            return this.shapes[index];
        }
    }

    public ShellfishBlock(Kind kind, BlockBehaviour.Properties properties) {
        super(properties);
        this.kind = kind;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(COUNT, 1)
                .setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE)
                .setValue(NATURAL, Boolean.TRUE));
    }

    public Kind kind() {
        return this.kind;
    }

    //? if <1.21 {
    /*// 1.20.1 はブロックの MapCodec を持たない。
    *///?} else if <1.21.11 {
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }
    //?}

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COUNT);
        builder.add(BlockStateProperties.WATERLOGGED);
        builder.add(NATURAL);
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return !context.isSecondaryUseActive()
                && context.getItemInHand().is(this.asItem())
                && state.getValue(COUNT) < 3;
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState clicked = context.getLevel().getBlockState(context.getClickedPos());
        if (clicked.is(this)) {
            // 同じ貝・ウニへの追加配置は個数を1増やす（sea_pickle と同じ）。
            return clicked.setValue(COUNT, clicked.getValue(COUNT) + 1).setValue(NATURAL, Boolean.FALSE);
        }
        boolean water = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        return this.defaultBlockState()
                .setValue(COUNT, 1)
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

    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        if (!this.kind.canSitOn(level.getBlockState(below))) {
            return false;
        }
        boolean water = level.getFluidState(pos).getType() == Fluids.WATER;
        // 置かれた state と実際の水が食い違うと、水中に空気の穴が開く（水深1の浅瀬に乾いたアサリ等）。
        if (water != state.getValue(BlockStateProperties.WATERLOGGED)) {
            return false;
        }
        int max = this.kind.maxWaterDepth();
        if (max < 0) {
            return true;
        }
        int depth = 0;
        BlockPos cursor = pos;
        while (depth <= max && level.getFluidState(cursor).getType() == Fluids.WATER) {
            depth++;
            cursor = cursor.above();
        }
        return depth <= max;
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos currentPos, Direction facing,
            BlockPos facingPos, BlockState facingState, net.minecraft.util.RandomSource random) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            ticks.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, currentPos, facing, facingPos, facingState, random);
    }
    *///?} else {
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState,
                                     LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }
    //?}

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.kind.shapeFor(state.getValue(COUNT));
    }

    // 薄い貝殻は下へ影を落とさない。水に浸かっている間は水と同じく光を弱める。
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

    private static boolean isSeabed(BlockState state) {
        return state.is(BlockTags.SAND) || state.is(BlockTags.DIRT) || state.is(Blocks.GRAVEL)
                || state.is(Blocks.CLAY) || state.is(BlockTags.BASE_STONE_OVERWORLD);
    }

    private static boolean isSand(BlockState state) {
        return state.is(BlockTags.SAND);
    }

    public static BlockBehaviour.Properties shellfishProperties() {
        return BlockBehaviour.Properties.of()
                //? if >=1.21.11 {
                /*.noCollision()
                *///?} else {
                .noCollission()
                //?}
                .noOcclusion()
                .destroyTime(0.3F)
                .sound(BlockSounds.WET_GRASS)
                //? if >=1.21.11 {
                /*.pushReaction(PushReaction.POPPED);
                *///?} else {
                .pushReaction(PushReaction.DESTROY);
                //?}
    }
}
