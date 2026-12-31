package com.kuronami.ricetomeetyou.furniture;

import java.util.function.UnaryOperator;

import com.kuronami.ricetomeetyou.serving.TableSurface;
import com.kuronami.ricetomeetyou.serving.TableSurfaceBlock;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 座卓。天板＋4本脚の低い台で、向きは持たない。操作は天板の共通部品 {@link TableSurface} だけ。
 * 天板の高さは実物の座卓の目安として 1マスの半分（8/16）。
 *
 * <p>隣り合う座卓とは辺で繋がり、繋がった辺の内側の脚は消える。外側のコーナーにだけ脚が残る。
 */
public final class ZatakuBlock extends Block implements TableSurfaceBlock {

    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;

    private static final VoxelShape TOP = Block.box(0, 6, 0, 16, 8, 16);

    /** NORTH=8, SOUTH=4, EAST=2, WEST=1 の16通り。 */
    private static final VoxelShape[] SHAPES = new VoxelShape[16];

    static {
        for (int i = 0; i < SHAPES.length; i++) {
            boolean north = (i & 8) != 0;
            boolean south = (i & 4) != 0;
            boolean east = (i & 2) != 0;
            boolean west = (i & 1) != 0;
            VoxelShape shape = TOP;
            if (!north && !west) {
                shape = Shapes.or(shape, Block.box(1, 0, 1, 3, 6, 3));
            }
            if (!north && !east) {
                shape = Shapes.or(shape, Block.box(13, 0, 1, 15, 6, 3));
            }
            if (!south && !west) {
                shape = Shapes.or(shape, Block.box(1, 0, 13, 3, 6, 15));
            }
            if (!south && !east) {
                shape = Shapes.or(shape, Block.box(13, 0, 13, 15, 6, 15));
            }
            SHAPES[i] = shape.optimize();
        }
    }

    public ZatakuBlock() {
        super(Properties.of().strength(1.5F).sound(BlockSounds.WOOD).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(SOUTH, false)
                .setValue(EAST, false)
                .setValue(WEST, false));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, SOUTH, EAST, WEST);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return this.defaultBlockState()
                .setValue(NORTH, level.getBlockState(pos.north()).is(this))
                .setValue(SOUTH, level.getBlockState(pos.south()).is(this))
                .setValue(EAST, level.getBlockState(pos.east()).is(this))
                .setValue(WEST, level.getBlockState(pos.west()).is(this));
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
        BooleanProperty property = propertyFor(direction);
        return property == null ? state : state.setValue(property, neighborState.is(this));
    }
    *///?} else {
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BooleanProperty property = propertyFor(direction);
        return property == null ? state : state.setValue(property, neighborState.is(this));
    }
    //?}

    private static BooleanProperty propertyFor(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> null;
        };
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return remap(state, rotation::rotate);
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return remap(state, mirror::mirror);
    }

    private static BlockState remap(BlockState state, UnaryOperator<Direction> mapping) {
        BlockState out = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            out = out.setValue(propertyFor(mapping.apply(direction)), state.getValue(propertyFor(direction)));
        }
        return out;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int index = 0;
        if (state.getValue(NORTH)) {
            index |= 8;
        }
        if (state.getValue(SOUTH)) {
            index |= 4;
        }
        if (state.getValue(EAST)) {
            index |= 2;
        }
        if (state.getValue(WEST)) {
            index |= 1;
        }
        return SHAPES[index];
    }

    //? if >=1.21.11 {
    /* protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?} else if >=1.21 {
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    //?} else {
    /*public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player,
                hand, hit);
        if (result != InteractionResult.PASS || hand != InteractionHand.MAIN_HAND) {
            return result;
        }
        return useWithoutItem(state, level, pos, player, hit);
    }

    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?}
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        return TableSurface.useWithItem(level, pos, stack, player, hand, hit);
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            // 物を持った時は useItemOn 側（TableSurface.useWithItem）だけが器を扱う。
            return InteractionResult.PASS;
        }
        return TableSurface.useWithBareHand(level, pos, player, hit);
    }

    //? if >=1.21.11 {
    /*    @SuppressWarnings("deprecation")
    public void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        BlockState newState = Blocks.AIR.defaultBlockState();
        if (!state.is(newState.getBlock())) {
            TableSurface.dropVesselAbove(level, pos);
            super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        }
    }    *///?} else {
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            TableSurface.dropVesselAbove(level, pos);
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }
    //?}

}
