package com.kuronami.ricetomeetyou.furniture;

import java.util.List;

import com.kuronami.ricetomeetyou.register.ModBlocks;

import com.kuronami.ricetomeetyou.compat.BlockSounds;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * のだて傘。高さ 3 ブロック・幅 3×3 フルサイズの大傘。
 *
 * <p>根本（y+0）は台座と下柱、y+1 は中柱（{@link NodateGasaPartBlock.PartSlot#POLE}、周囲は空洞で人が余裕で下に入れる）、
 * y+2 の中央（{@code CENTER}）が大傘本体を描画し、周囲 8 マスが見えない当たり判定を受け持つ。
 */
public final class NodateGasaBlock extends Block {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(5, 0, 5, 11, 2, 11),
            Block.box(7, 2, 7, 9, 16, 9)).optimize();

    public NodateGasaBlock() {
        super(Properties.of().strength(0.8F).sound(BlockSounds.WOOD).noOcclusion()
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

    /** 中柱（y+1）と傘中央（y+2）の両方が置換でき、ワールドの上端を越えない時だけ置ける。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos mid = context.getClickedPos().above(1);
        BlockPos top = context.getClickedPos().above(2);
        if (level.isOutsideBuildHeight(mid) || level.isOutsideBuildHeight(top)) {
            return null;
        }
        if (!level.getBlockState(mid).canBeReplaced(context) || !level.getBlockState(top).canBeReplaced(context)) {
            return null;
        }
        return FurnitureColors.withPlacementColor(this.defaultBlockState(), context);
    }

    /** 染料の右クリックで傘の色を替える（傘のパーツからの右クリックも根本のここへ転送される）。 */
    private static boolean tryDyeAndSync(Level level, BlockPos pos, BlockState state, Player player, ItemStack stack) {
        if (!FurnitureColors.tryDye(level, pos, state, player, stack)) {
            return false;
        }
        if (!level.isClientSide()) {
            BlockState updated = level.getBlockState(pos);
            if (updated.getBlock() instanceof NodateGasaBlock) {
                NodateGasaPartBlock.syncOwnPartsColor(level, pos, updated.getValue(FurnitureColors.COLOR));
            }
        }
        return true;
    }

    //? if >=1.21.11 {
    /*@Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (tryDyeAndSync(level, pos, state, player, stack)) {
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    *///?} elif >=1.21 {
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (tryDyeAndSync(level, pos, state, player, stack)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (tryDyeAndSync(level, pos, state, player, player.getItemInHand(hand))) {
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
        DyeColor color = state.getValue(FurnitureColors.COLOR);
        Block partBlock = ModBlocks.NODATE_GASA_PART.get();
        BlockState poleState = partBlock.defaultBlockState()
                .setValue(NodateGasaPartBlock.SLOT, NodateGasaPartBlock.PartSlot.POLE)
                .setValue(FurnitureColors.COLOR, color);
        level.setBlock(pos.above(1), poleState, Block.UPDATE_ALL);

        BlockState centerState = partBlock.defaultBlockState()
                .setValue(NodateGasaPartBlock.SLOT, NodateGasaPartBlock.PartSlot.CENTER)
                .setValue(FurnitureColors.COLOR, color);
        level.setBlock(pos.above(2), centerState, Block.UPDATE_ALL);

        for (NodateGasaPartBlock.PartSlot slot : NodateGasaPartBlock.PartSlot.values()) {
            if (slot == NodateGasaPartBlock.PartSlot.POLE || slot == NodateGasaPartBlock.PartSlot.CENTER) {
                continue;
            }
            BlockPos partPos = pos.offset(slot.dx, slot.dy, slot.dz);
            if (level.isOutsideBuildHeight(partPos)) {
                continue;
            }
            BlockState existing = level.getBlockState(partPos);
            if (existing.isAir() || existing.canBeReplaced()) {
                level.setBlock(partPos, partBlock.defaultBlockState()
                        .setValue(NodateGasaPartBlock.SLOT, slot)
                        .setValue(FurnitureColors.COLOR, color), Block.UPDATE_ALL);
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
