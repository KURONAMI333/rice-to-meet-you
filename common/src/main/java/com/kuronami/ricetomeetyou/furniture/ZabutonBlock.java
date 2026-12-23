package com.kuronami.ricetomeetyou.furniture;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 座布団。1枚 3/16 の薄い敷物で、同じ色の座布団を重ねて 1〜4 枚まで積める。
 *
 * <p>素手右クリックで上に座り（座面は枚数に応じて上がる）、しゃがみ素手右クリックで上から 1 枚ずつ回収できる。
 */
public final class ZabutonBlock extends Block implements SeatBlock {

    /** 座布団 1 枚ぶんの高さ。座る位置は枚数 × この高さに合わせる。 */
    public static final double SEAT_HEIGHT = 3.0D / 16.0D;
    public static final int MAX_LAYERS = 4;
    public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 1, MAX_LAYERS);

    private static final VoxelShape[] LAYER_SHAPES = {
            Block.box(1, 0, 1, 15, 3, 15),
            Block.box(1, 0, 1, 15, 6, 15),
            Block.box(1, 0, 1, 15, 9, 15),
            Block.box(1, 0, 1, 15, 12, 15)
    };

    public ZabutonBlock() {
        super(Properties.of().strength(0.5F).sound(SoundType.WOOL).noOcclusion());
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FurnitureColors.COLOR, DyeColor.RED)
                .setValue(LAYERS, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FurnitureColors.COLOR, LAYERS);
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        if (!context.isSecondaryUseActive()
                && context.getItemInHand().is(this.asItem())
                && state.getValue(LAYERS) < MAX_LAYERS
                && FurnitureColors.getColor(context.getItemInHand(), DyeColor.RED)
                        == state.getValue(FurnitureColors.COLOR)) {
            return true;
        }
        return super.canBeReplaced(state, context);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
        if (existing.is(this)) {
            int next = Math.min(MAX_LAYERS, existing.getValue(LAYERS) + 1);
            return existing.setValue(LAYERS, next);
        }
        return FurnitureColors.withPlacementColor(this.defaultBlockState(), context);
    }

    public double seatHeight() {
        return SEAT_HEIGHT;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int layers = state.getValue(LAYERS);
        if (layers == 1) {
            return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel("zabuton");
        }
        return LAYER_SHAPES[layers - 1];
    }

    /** 座る処理より先に染料の右クリックを判定する（染料を持っていなければ座る）。 */
    //? if >=1.21.11 {
    /*@Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (FurnitureColors.tryDye(level, pos, state, player, stack)) {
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
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (FurnitureColors.tryDye(level, pos, state, player, player.getItemInHand(hand))) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        return useWithoutItem(state, level, pos, player, hit);
    }
    *///?}

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        int layers = state.getValue(LAYERS);
        if (player.isShiftKeyDown() && layers > 1) {
            if (!player.getAbilities().mayBuild) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(LAYERS, layers - 1), Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    ItemStack one = FurnitureColors.stackFromState(state);
                    if (!player.getInventory().add(one)) {
                        Block.popResource(level, pos, one);
                    }
                }
                level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 1.1F);
            }
            //? if >=1.21.11 {
            /*return InteractionResult.SUCCESS;
            *///?} else {
            return InteractionResult.sidedSuccess(level.isClientSide());
            //?}
        }
        return SeatBlock.sit(level, pos, player, layers * SEAT_HEIGHT);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = FurnitureColors.colorDrops(state, super.getDrops(state, params));
        int layers = state.getValue(LAYERS);
        if (layers > 1) {
            for (ItemStack stack : drops) {
                if (stack.is(this.asItem())) {
                    stack.setCount(stack.getCount() * layers);
                }
            }
        }
        return drops;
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
            SeatBlock.discardSeat(level, pos);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }    *///?} else {
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            SeatBlock.discardSeat(level, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
    //?}

}
