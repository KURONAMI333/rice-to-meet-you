package com.kuronami.ricetomeetyou.furniture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 畳。薄型のカーペット型（{@code fullBlock=false}）とフルブロック型（{@code fullBlock=true}）の両方を扱う。
 * 畳の縁（heri）は向かい合う2辺にだけ走るので、置いた向きで縁の向きが変わる。
 * ハサミまたはしゃがみ素手右クリックで縁あり／縁なし（琉球畳）を切り替えられる。
 */
public final class TatamiBlock extends Block {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty BORDERLESS = BooleanProperty.create("borderless");

    private final boolean fullBlock;

    public TatamiBlock() {
        this(false);
    }

    public TatamiBlock(boolean fullBlock) {
        super(fullBlock
                ? Properties.of().strength(0.6F).sound(SoundType.GRASS)
                : Properties.of().strength(0.4F).sound(SoundType.GRASS).noOcclusion());
        this.fullBlock = fullBlock;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(AXIS, Direction.Axis.X)
                .setValue(BORDERLESS, false));
    }

    public boolean isFullBlockTatami() {
        return this.fullBlock;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, BORDERLESS);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.fullBlock
                ? Shapes.block()
                : com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel("tatami");
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis());
    }

    //? if >=1.21.11 {
    /*@Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.SHEARS)) {
            return toggleBorderless(level, pos, state, player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    *///?} elif >=1.21 {
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.SHEARS)) {
            return toggleBorderless(level, pos, state, player)
                    ? ItemInteractionResult.sidedSuccess(level.isClientSide())
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.SHEARS)) {
            return toggleBorderless(level, pos, state, player)
                    ? InteractionResult.sidedSuccess(level.isClientSide())
                    : InteractionResult.PASS;
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        return useWithoutItem(state, level, pos, player, hit);
    }
    *///?}

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown() && player.getMainHandItem().isEmpty()) {
            if (toggleBorderless(level, pos, state, player)) {
                //? if >=1.21.11 {
                /*return InteractionResult.SUCCESS;
                *///?} else {
                return InteractionResult.sidedSuccess(level.isClientSide());
                //?}
            }
        }
        return InteractionResult.PASS;
    }

    private static boolean toggleBorderless(Level level, BlockPos pos, BlockState state, Player player) {
        if (player == null || !player.getAbilities().mayBuild) {
            return false;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(BORDERLESS, !state.getValue(BORDERLESS)), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.7F, 1.1F);
        }
        return true;
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90, COUNTERCLOCKWISE_90 ->
                    state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X
                            ? Direction.Axis.Z : Direction.Axis.X);
            default -> state;
        };
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        // 縁は向かい合う2辺だけなので、鏡映では縁の向きが変わらない。
        return state;
    }
}
