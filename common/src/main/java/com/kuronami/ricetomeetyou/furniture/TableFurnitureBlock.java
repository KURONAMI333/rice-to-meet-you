package com.kuronami.ricetomeetyou.furniture;

import java.util.List;

import com.kuronami.ricetomeetyou.serving.TableSurface;
import com.kuronami.ricetomeetyou.serving.TableSurfaceBlock;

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
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
//? if >=1.21.11 {
/* import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?} else {
import net.minecraft.world.level.block.state.properties.DirectionProperty;
//?}
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 向きと左右の接続を持つ天板の家具。天板の上に置いた器を、台への右クリックで操作する
 * （{@link TableSurface}）。
 *
 * <p>{@code facing} は客側の向き。置いた時はプレイヤーの方を客側にする。向きに対して左右の隣に
 * 同じ向きの家具が並ぶと、接続の真偽値が立つ。見た目はモデル側で決め、当たり判定は
 * コンストラクタで渡した形を使う。
 */
public abstract class TableFurnitureBlock extends Block implements TableSurfaceBlock {

    //? if >=1.21.11 {
    /* public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?} else {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?}
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    private final VoxelShape shape;
    private final String modelName;
    private final boolean connectedVariants;

    protected TableFurnitureBlock(Properties properties, VoxelShape shape) {
        this(properties, shape, null, false);
    }

    protected TableFurnitureBlock(Properties properties, String modelName) {
        this(properties, null, modelName, false);
    }

    protected TableFurnitureBlock(Properties properties, String modelName, boolean connectedVariants) {
        this(properties, null, modelName, connectedVariants);
    }

    private TableFurnitureBlock(Properties properties, VoxelShape shape, String modelName,
                                boolean connectedVariants) {
        super(properties);
        this.shape = shape;
        this.modelName = modelName;
        this.connectedVariants = connectedVariants;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(LEFT, false)
                .setValue(RIGHT, false));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEFT, RIGHT);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockState state = FurnitureColors.withPlacementColor(
                this.defaultBlockState().setValue(FACING, facing), context);
        return this.connected(state, context.getLevel(), context.getClickedPos());
    }

    private BlockState connected(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return state
                .setValue(LEFT, this.connects(level.getBlockState(pos.relative(facing.getClockWise())), facing))
                .setValue(RIGHT, this.connects(level.getBlockState(pos.relative(facing.getCounterClockWise())),
                        facing));
    }

    private boolean connects(BlockState neighbour, Direction facing) {
        return neighbour.is(this) && neighbour.getValue(FACING) == facing;
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighbourPos, BlockState neighbourState, net.minecraft.util.RandomSource random) {
        Direction facing = state.getValue(FACING);
        if (direction == facing.getClockWise()) {
            return state.setValue(LEFT, this.connects(neighbourState, facing));
        }
        if (direction == facing.getCounterClockWise()) {
            return state.setValue(RIGHT, this.connects(neighbourState, facing));
        }
        return state;
    }
    *///?} else {
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        Direction facing = state.getValue(FACING);
        if (direction == facing.getClockWise()) {
            return state.setValue(LEFT, this.connects(neighbourState, facing));
        }
        if (direction == facing.getCounterClockWise()) {
            return state.setValue(RIGHT, this.connects(neighbourState, facing));
        }
        return state;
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

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (this.modelName != null) {
            return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel(
                    this.variantModel(state), state.getValue(FACING));
        }
        return this.shape;
    }

    /** 接続に応じたモデル名。連結の見た目を持たない家具は素のモデルのまま。 */
    protected String variantModel(BlockState state) {
        if (!this.connectedVariants) {
            return this.modelName;
        }
        boolean left = state.getValue(LEFT);
        boolean right = state.getValue(RIGHT);
        if (left && right) {
            return this.modelName + "_conn_both";
        }
        if (left) {
            return this.modelName + "_conn_left";
        }
        if (right) {
            return this.modelName + "_conn_right";
        }
        return this.modelName;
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
        // 染め色を持つ家具（屋台・ラーメンカウンター）は、染料の右クリックを器の操作より先に判定する。
        if (FurnitureColors.tryDye(level, pos, state, player, stack)) {
            //? if >=1.21.11 {
            /*return InteractionResult.SUCCESS;
            *///?} elif >=1.21 {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
            //?} else {
            /*return InteractionResult.sidedSuccess(level.isClientSide());
            *///?}
        }
        return TableSurface.useWithItem(level, pos, stack, player, hand, hit);
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            // 物を持った時は useItemOn 側（TableSurface.useWithItem）だけが器を扱う。
            // ここへ来ても、天板の上の器を勝手に食べない。
            return InteractionResult.PASS;
        }
        return TableSurface.useWithBareHand(level, pos, player, hit);
    }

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

    //? if >=1.21.11 {
    /*    @SuppressWarnings("deprecation")
    public void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        BlockState newState = Blocks.AIR.defaultBlockState();
        if (!state.is(newState.getBlock())) {
            TableSurface.dropVesselAbove(level, pos);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }    *///?} else {
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            TableSurface.dropVesselAbove(level, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
    //?}

}
