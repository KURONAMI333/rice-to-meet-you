package com.kuronami.ricetomeetyou.furniture;

import java.util.List;

import com.kuronami.ricetomeetyou.register.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 野点傘。置く飾りで、光は出さない。
 *
 * <p>傘はモデルで上へ伸ばす（モデルの座標は y 32 まで）。根本のマスには柱の下半分の当たり判定だけを
 * 持ち、傘と柱の上半分は真上と周囲 8 マスの {@link NodateGasaPartBlock} が見えない当たり判定を
 * 受け持つ。根本を置くと、真上のマスに CENTER、周囲の空いたマスに方角ごとのパーツを置く。
 */
public final class NodateGasaBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(7, 0, 7, 9, 16, 9);

    public NodateGasaBlock() {
        super(Properties.of().strength(0.8F).sound(SoundType.WOOD).noOcclusion()
                //? if >=26.1 {
                /*.pushReaction(PushReaction.IMMOVEABLE));
                *///?} else {
                .pushReaction(PushReaction.BLOCK));
                //?}
        this.registerDefaultState(this.stateDefinition.any().setValue(FurnitureColors.COLOR, DyeColor.RED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FurnitureColors.COLOR);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** 真上のマス（傘の中央）が置換でき、ワールドの上端を越えない時だけ置ける。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos above = context.getClickedPos().above();
        if (level.isOutsideBuildHeight(above)) {
            return null;
        }
        if (!level.getBlockState(above).canBeReplaced(context)) {
            return null;
        }
        return FurnitureColors.withPlacementColor(this.defaultBlockState(), context);
    }

    /** 染料の右クリックで傘の色を替える（傘のパーツからの右クリックも根本のここへ転送される）。 */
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
        return super.use(state, level, pos, player, hand, hit);
    }
    *///?}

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

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide()) {
            return;
        }
        Block partBlock = ModBlocks.NODATE_GASA_PART.get();
        BlockPos above = pos.above();
        level.setBlock(above, partBlock.defaultBlockState()
                .setValue(NodateGasaPartBlock.SLOT, NodateGasaPartBlock.PartSlot.CENTER), Block.UPDATE_ALL);
        for (NodateGasaPartBlock.PartSlot slot : NodateGasaPartBlock.PartSlot.values()) {
            if (slot == NodateGasaPartBlock.PartSlot.CENTER) {
                continue;
            }
            BlockPos partPos = pos.offset(slot.dx, 1, slot.dz);
            if (level.isOutsideBuildHeight(partPos)) {
                continue;
            }
            BlockState existing = level.getBlockState(partPos);
            if (existing.isAir() || existing.canBeReplaced()) {
                level.setBlock(partPos, partBlock.defaultBlockState()
                        .setValue(NodateGasaPartBlock.SLOT, slot), Block.UPDATE_ALL);
            }
        }
    }

    //? if >=1.21.11 {
    /*@Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos,
            boolean movedByPiston) {
        NodateGasaPartBlock.clearOwnParts(level, pos);
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }
    *///?} else {
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide() && !state.is(newState.getBlock())) {
            NodateGasaPartBlock.clearOwnParts(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //?}
}
