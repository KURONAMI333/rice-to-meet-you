package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.ItemInteractionResult;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
//? if >=1.21 {
import net.minecraft.world.item.alchemy.PotionContents;
//?} else {
/*import net.minecraft.world.item.alchemy.PotionUtils;
*///?}
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
//? if <1.21.11 {
import net.minecraft.world.level.LevelAccessor;
//?}
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
//? if <1.21.11 {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 流し。上面が窪んだ1マスの箱で、右クリックで水を汲める。
 *
 * <p>空のバケツは水入りバケツに、ガラス瓶は水入りの瓶になる。バニラの無限水源と同じく条件なしで何度でも汲めるが、
 * 水バケツを置けない超高温の次元（ネザー）では水が出ない。水入りバケツなど他の物では何もしない。
 *
 * <p>{@code facing} は正面（置いた時にプレイヤーの側）。蛇口はその反対の奥側にある。
 */
public final class SinkBlock extends Block {

    public enum SinkPart implements StringRepresentable {
        SINGLE("single"),
        LEFT("left"),
        MIDDLE("middle"),
        RIGHT("right");

        private final String name;

        SinkPart(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    private static final int MAX_RUN_SCAN = 32;

    //? if >=1.21.11 {
    /* public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?} else {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?}
    public static final EnumProperty<SinkPart> PART = EnumProperty.create("part", SinkPart.class);
    public static final BooleanProperty HAS_FAUCET = BooleanProperty.create("has_faucet");

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 12, 16),
            Block.box(0, 12, 0, 16, 16, 2),
            Block.box(0, 12, 14, 16, 16, 16),
            Block.box(0, 12, 2, 2, 16, 14),
            Block.box(14, 12, 2, 16, 16, 14));

    public SinkBlock() {
        super(Properties.of().strength(2.0F).sound(BlockSounds.WOOD).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, SinkPart.SINGLE)
                .setValue(HAS_FAUCET, true));
    }

    /** 水を出してよいか。超高温の次元（ネザー）ではバニラの水バケツと同じく水が出ない。 */
    static boolean canPour(boolean ultraWarm) {
        return !ultraWarm;
    }

    static SinkPart partFor(boolean hasLeft, boolean hasRight) {
        if (hasLeft && hasRight) {
            return SinkPart.MIDDLE;
        }
        if (!hasLeft && hasRight) {
            return SinkPart.LEFT;
        }
        if (hasLeft) {
            return SinkPart.RIGHT;
        }
        return SinkPart.SINGLE;
    }

    static boolean hasFaucetAt(int indexInRun, int runLength) {
        return runLength > 0 && indexInRun >= 0 && indexInRun < runLength && indexInRun == runLength / 2;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, HAS_FAUCET);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        int leftCount = countMatching(level, pos, leftDir(facing), facing);
        int rightCount = countMatching(level, pos, rightDir(facing), facing);
        int runLength = leftCount + 1 + rightCount;
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(PART, partFor(leftCount > 0, rightCount > 0))
                .setValue(HAS_FAUCET, hasFaucetAt(leftCount, runLength));
    }

    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.isClientSide()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        if (oldState.is(this) && oldState.getValue(FACING) == facing) {
            return;
        }
        if (oldState.is(this)) {
            Direction oldFacing = oldState.getValue(FACING);
            syncRunIfMatching(level, pos.relative(leftDir(oldFacing)), oldFacing);
            syncRunIfMatching(level, pos.relative(rightDir(oldFacing)), oldFacing);
        }
        syncRun(level, pos, facing, null);
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
        return handleShapeUpdate(state, level, pos, direction);
    }
    *///?} else {
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return handleShapeUpdate(state, level, pos, direction);
    }
    //?}

    //? if >=1.21.11 {
    /*@SuppressWarnings("deprecation")
    public void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        Direction facing = state.getValue(FACING);
        syncRunIfMatching(level, pos.relative(leftDir(facing)), facing);
        syncRunIfMatching(level, pos.relative(rightDir(facing)), facing);
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }
    *///?} else {
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide()
                && (!state.is(newState.getBlock()) || state.getValue(FACING) != newState.getValue(FACING))) {
            Direction facing = state.getValue(FACING);
            syncRunIfMatching(level, pos.relative(leftDir(facing)), facing);
            syncRunIfMatching(level, pos.relative(rightDir(facing)), facing);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
    //?}

    private BlockState handleShapeUpdate(BlockState state, LevelReader level, BlockPos pos, Direction direction) {
        Direction facing = state.getValue(FACING);
        if (direction != leftDir(facing) && direction != rightDir(facing)) {
            return state;
        }
        int leftCount = countMatching(level, pos, leftDir(facing), facing);
        int rightCount = countMatching(level, pos, rightDir(facing), facing);
        int runLength = leftCount + 1 + rightCount;
        SinkPart expectedPart = partFor(leftCount > 0, rightCount > 0);
        boolean expectedFaucet = hasFaucetAt(leftCount, runLength);
        if (!level.isClientSide() && level instanceof Level realLevel) {
            syncRun(realLevel, pos, facing, pos);
        }
        return state.setValue(PART, expectedPart).setValue(HAS_FAUCET, expectedFaucet);
    }

    private static Direction leftDir(Direction facing) {
        return facing.getClockWise();
    }

    private static Direction rightDir(Direction facing) {
        return facing.getCounterClockWise();
    }

    private static boolean isMatchingSink(LevelReader level, BlockPos pos, Direction facing) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof SinkBlock && state.getValue(FACING) == facing;
    }

    private static int countMatching(LevelReader level, BlockPos origin, Direction step, Direction facing) {
        int count = 0;
        BlockPos cursor = origin.relative(step);
        while (count < MAX_RUN_SCAN && isMatchingSink(level, cursor, facing)) {
            count++;
            cursor = cursor.relative(step);
        }
        return count;
    }

    private static void syncRunIfMatching(Level level, BlockPos pos, Direction facing) {
        if (isMatchingSink(level, pos, facing)) {
            syncRun(level, pos, facing, null);
        }
    }

    private static void syncRun(Level level, BlockPos anchor, Direction facing, BlockPos skipPos) {
        Direction left = leftDir(facing);
        Direction right = rightDir(facing);
        int leftCount = countMatching(level, anchor, left, facing);
        int rightCount = countMatching(level, anchor, right, facing);
        int runLength = leftCount + 1 + rightCount;
        BlockPos start = anchor.relative(left, leftCount);
        for (int i = 0; i < runLength; i++) {
            BlockPos targetPos = start.relative(right, i);
            if (skipPos != null && targetPos.equals(skipPos)) {
                continue;
            }
            BlockState current = level.getBlockState(targetPos);
            if (!(current.getBlock() instanceof SinkBlock) || current.getValue(FACING) != facing) {
                continue;
            }
            boolean hasLeft = (i > 0) || isMatchingSink(level, targetPos.relative(left), facing);
            boolean hasRight = (i < runLength - 1) || isMatchingSink(level, targetPos.relative(right), facing);
            SinkPart part = partFor(hasLeft, hasRight);
            boolean faucet = hasFaucetAt(i, runLength);
            if (current.getValue(PART) != part || current.getValue(HAS_FAUCET) != faucet) {
                level.setBlock(targetPos, current.setValue(PART, part).setValue(HAS_FAUCET, faucet),
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) {
            return state;
        }
        BlockState mirrored = state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
        SinkPart part = mirrored.getValue(PART);
        if (part == SinkPart.LEFT) {
            return mirrored.setValue(PART, SinkPart.RIGHT);
        }
        if (part == SinkPart.RIGHT) {
            return mirrored.setValue(PART, SinkPart.LEFT);
        }
        return mirrored;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel(
                modelFor(state), state.getValue(FACING));
    }

    private static String modelFor(BlockState state) {
        SinkPart part = state.getValue(PART);
        if (part == SinkPart.SINGLE) {
            return "sink";
        }
        String base = switch (part) {
            case LEFT -> "sink_left";
            case MIDDLE -> "sink_middle";
            case RIGHT -> "sink_right";
            case SINGLE -> "sink";
        };
        return state.getValue(HAS_FAUCET) ? base + "_faucet" : base;
    }

    //? if >=1.21.11 {
    /* protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?} else if >=1.21 {
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    //?} else {
    /*public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hit) {
        return useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
    }

    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?}
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        //? if >=1.21.11 {
        /*if (!canPour(level.dimension() == net.minecraft.world.level.Level.NETHER)) {
        *///?} else {
        if (!canPour(level.dimensionType().ultraWarm())) {
        //?}
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        if (stack.is(Items.BUCKET)) {
            if (!level.isClientSide()) {
                ItemStack filled = new ItemStack(Items.WATER_BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filled));
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            //? if >=1.21.11 {
            /* return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            *///?} else {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
            //?}
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (!level.isClientSide()) {
                //? if >=1.21 {
                ItemStack filled = PotionContents.createItemStack(Items.POTION, Potions.WATER);
                //?} else {
                /*ItemStack filled = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
                *///?}
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filled));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            //? if >=1.21.11 {
            /* return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            *///?} else {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
            //?}
        }
        //? if >=1.21.11 {
        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
        *///?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        //?}
    }
}
