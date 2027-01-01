package com.kuronami.ricetomeetyou.serving;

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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 見た目バリエーション（{@link VesselStyle}）を持つ器。
 * 染料右クリックで指定色へ変更、ハサミ右クリックで 4 色を循環でき、盛り付けられた料理を保ったまま着せ替えられる。
 */
public class StyledVesselBlock extends VesselBlock {

    public StyledVesselBlock(VesselDefinition definition) {
        super(definition);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(VesselStyle.STYLE, VesselStyle.DEFAULT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(VesselStyle.STYLE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState base = super.getStateForPlacement(context);
        return base == null ? null : base.setValue(VesselStyle.STYLE, VesselStyle.readFrom(context.getItemInHand()));
    }

    //? if >=1.21.11 {
    /*@Override
    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                       Player player, InteractionHand hand, BlockHitResult hit) {
        if (tryApplyStyle(level, pos, state, player, stack)) {
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    *///?} elif >=1.21 {
    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        if (tryApplyStyle(level, pos, state, player, stack)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //?} else {
    /*@Override
    InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                Player player, InteractionHand hand, BlockHitResult hit) {
        if (tryApplyStyle(level, pos, state, player, stack)) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    *///?}

    private static boolean tryApplyStyle(Level level, BlockPos pos, BlockState state, Player player, ItemStack stack) {
        if (player == null || !player.getAbilities().mayBuild || stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.SHEARS)) {
            VesselStyle next = state.getValue(VesselStyle.STYLE).next();
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(VesselStyle.STYLE, next), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            return true;
        }
        VesselStyle target = VesselStyle.fromDye(stack);
        if (target == null || state.getValue(VesselStyle.STYLE) == target) {
            return false;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(VesselStyle.STYLE, target), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return true;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        VesselStyle style = state.getValue(VesselStyle.STYLE);
        if (style == VesselStyle.DEFAULT) {
            return drops;
        }
        Item self = this.asItem();
        for (ItemStack drop : drops) {
            if (drop.is(self)) {
                VesselStyle.writeTo(drop, style);
            }
        }
        return drops;
    }

    @Override
    //? if >=1.21.11 {
    /*public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return cloneWithStyle(level, pos, state, super.getCloneItemStack(level, pos, state, includeData));
    }
    *///?} elif >=1.21 {
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
        return cloneWithStyle(level, pos, state, super.getCloneItemStack(level, pos, state));
    }
    //?} else {
    /*public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return cloneWithStyle(level, pos, state, super.getCloneItemStack(level, pos, state));
    }
    *///?}

    private ItemStack cloneWithStyle(BlockGetter level, BlockPos pos, BlockState state, ItemStack superClone) {
        if (!isClosed(state) && level.getBlockEntity(pos) instanceof VesselBlockEntity vessel
                && !vessel.contents().isEmpty()) {
            return superClone;
        }
        if (!superClone.isEmpty() && superClone.is(this.asItem())) {
            VesselStyle.writeTo(superClone, state.getValue(VesselStyle.STYLE));
        }
        return superClone;
    }
}
