package com.kuronami.ricetomeetyou.furniture;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
//? if >=1.21.11 {
/* import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?} else {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 通り抜けられる布。上のブロックの下面から吊るす形にした（壁付けは壁の直前しか覆えず、
 * 店の入口を通り抜ける用途に合わない）。柄はテクスチャだけで、ブロックは柄ごとに別。
 *
 * <p>同じ向きの暖簾が左右に並ぶと {@code left} / {@code right} が立ち、布が繋がって見える。
 *
 * <p>染め色を持つ暖簾（{@link PlainNorenBlock}）だけ、染料の右クリックで色が替わり、
 * 壊しても中クリックしても色を保つ。柄入りの暖簾は {@code color} を持たず何も変わらない。
 */
public class NorenBlock extends Block {

    //? if >=1.21.11 {
    /* public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?} else {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?}
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    private final String modelName;

    public NorenBlock() {
        this("noren_plain");
    }

    public NorenBlock(String modelName) {
        //? if >=1.21.11 {
        /*super(Properties.of().strength(0.4F).sound(SoundType.WOOL).noCollision().noOcclusion());
        *///?} else {
        super(Properties.of().strength(0.4F).sound(SoundType.WOOL).noCollission().noOcclusion());
        //?}
        this.modelName = modelName;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(LEFT, false)
                .setValue(RIGHT, false)
                .setValue(UP, false)
                .setValue(DOWN, false)
                .setValue(OPEN, false));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEFT, RIGHT, UP, DOWN, OPEN);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel(
                variantModel(state), state.getValue(FACING));
    }

    /** 接続に応じたモデル名。 */
    private String variantModel(BlockState state) {
        boolean left = state.getValue(LEFT);
        boolean right = state.getValue(RIGHT);
        boolean up = state.getValue(UP);
        boolean down = state.getValue(DOWN);
        boolean open = state.getValue(OPEN);
        String name = this.modelName;
        if (up && down) {
            name += "_mid";
        } else if (up) {
            name += "_bottom";
        } else if (down) {
            name += "_top";
        }
        if (open) {
            name += "_open";
        }
        if (left && right) {
            return name + "_conn_both";
        }
        if (left) {
            return name + "_conn_left";
        }
        if (right) {
            return name + "_conn_right";
        }
        return name;
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState above = level.getBlockState(pos.above());
        Direction facing = above.getBlock() instanceof NorenBlock
                ? above.getValue(FACING)
                : context.getHorizontalDirection().getOpposite();
        BlockState state = FurnitureColors.withPlacementColor(this.defaultBlockState()
                .setValue(FACING, facing), context);
        return this.connected(state, level, pos);
    }

    /** 染め色を持つ暖簾は、染料の右クリックで色を替える。 */
    //? if >=1.21.11 {
    /*@Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (FurnitureColors.tryDye(level, pos, state, player, stack)) {
            return InteractionResult.SUCCESS;
        }
        if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof NorenBlock) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (toggle(level, pos, player)) {
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    *///?} elif >=1.21 {
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (FurnitureColors.tryDye(level, pos, state, player, stack)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof NorenBlock) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (toggle(level, pos, player)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (FurnitureColors.tryDye(level, pos, state, player, player.getItemInHand(hand))) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (player.getItemInHand(hand).getItem() instanceof BlockItem item
                && item.getBlock() instanceof NorenBlock) {
            return super.use(state, level, pos, player, hand, hit);
        }
        if (toggle(level, pos, player)) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.use(state, level, pos, player, hand, hit);
    }
    *///?}

    //? if >=1.21 {
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (toggle(level, pos, player)) {
            //? if >=1.21.11 {
            /*return InteractionResult.SUCCESS;
            *///?} else {
            return InteractionResult.sidedSuccess(level.isClientSide());
            //?}
        }
        return InteractionResult.PASS;
    }
    //?}

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return FurnitureColors.colorDrops(state, super.getDrops(state, params));
    }

    @Override
    //? if >=1.21.11 {
    /*public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return FurnitureColors.stackFromState(state);
    }
    *///?} elif >=1.21 {
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return FurnitureColors.stackFromState(state);
    }
    //?} else {
    /*public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return FurnitureColors.stackFromState(state);
    }
    *///?}

    private BlockState connected(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockState above = level.getBlockState(pos.above());
        boolean up = this.connects(above, facing);
        return state
                .setValue(UP, up)
                .setValue(DOWN, this.connects(level.getBlockState(pos.below()), facing))
                .setValue(OPEN, up ? above.getValue(OPEN) : state.getValue(OPEN))
                .setValue(LEFT, this.connects(level.getBlockState(pos.relative(facing.getClockWise())), facing))
                .setValue(RIGHT, this.connects(level.getBlockState(pos.relative(facing.getCounterClockWise())),
                        facing));
    }

    private boolean toggle(Level level, BlockPos pos, Player player) {
        if (player == null || !player.getAbilities().mayBuild) {
            return false;
        }
        BlockState origin = level.getBlockState(pos);
        if (!(origin.getBlock() instanceof NorenBlock)) {
            return false;
        }
        Direction facing = origin.getValue(FACING);
        boolean open = !origin.getValue(OPEN);
        if (!level.isClientSide()) {
            java.util.List<BlockPos> targets = new java.util.ArrayList<>();
            BlockPos cursor = pos.above();
            while (targets.size() < 15) {
                BlockState state = level.getBlockState(cursor);
                if (!this.connects(state, facing)) {
                    break;
                }
                targets.add(0, cursor);
                cursor = cursor.above();
            }
            targets.add(pos);
            cursor = pos.below();
            while (targets.size() < 16) {
                BlockState state = level.getBlockState(cursor);
                if (!this.connects(state, facing)) {
                    break;
                }
                targets.add(cursor);
                cursor = cursor.below();
            }
            for (BlockPos target : targets) {
                BlockState state = level.getBlockState(target);
                if (state.getBlock() instanceof NorenBlock && state.getValue(FACING) == facing) {
                    level.setBlock(target, state.setValue(OPEN, open), Block.UPDATE_ALL);
                }
            }
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, open ? 1.25F : 0.9F);
        }
        return true;
    }

    private boolean connects(BlockState neighbour, Direction facing) {
        return neighbour.getBlock() instanceof NorenBlock && neighbour.getValue(FACING) == facing;
    }

    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        return aboveState.isFaceSturdy(level, above, Direction.DOWN)
                || this.connects(aboveState, state.getValue(FACING));
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
        if (direction == Direction.UP) {
            if (!state.canSurvive(level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
            Direction facing = state.getValue(FACING);
            if (this.connects(neighborState, facing)) {
                return state.setValue(UP, true).setValue(OPEN, neighborState.getValue(OPEN));
            }
            return state.setValue(UP, false);
        }
        Direction facing = state.getValue(FACING);
        if (direction == Direction.DOWN) {
            return state.setValue(DOWN, this.connects(neighborState, facing));
        }
        if (direction == facing.getClockWise()) {
            return state.setValue(LEFT, this.connects(neighborState, facing));
        }
        if (direction == facing.getCounterClockWise()) {
            return state.setValue(RIGHT, this.connects(neighborState, facing));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }
    *///?} else {
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.UP) {
            if (!state.canSurvive(level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
            Direction facing = state.getValue(FACING);
            if (this.connects(neighborState, facing)) {
                return state.setValue(UP, true).setValue(OPEN, neighborState.getValue(OPEN));
            }
            return state.setValue(UP, false);
        }
        Direction facing = state.getValue(FACING);
        if (direction == Direction.DOWN) {
            return state.setValue(DOWN, this.connects(neighborState, facing));
        }
        if (direction == facing.getClockWise()) {
            return state.setValue(LEFT, this.connects(neighborState, facing));
        }
        if (direction == facing.getCounterClockWise()) {
            return state.setValue(RIGHT, this.connects(neighborState, facing));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
    //?}

    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)))
                .setValue(LEFT, state.getValue(RIGHT))
                .setValue(RIGHT, state.getValue(LEFT));
    }
}
