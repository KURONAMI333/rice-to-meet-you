package com.kuronami.ricetomeetyou.serving;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class VesselBlock extends Block implements EntityBlock {

    private final VesselDefinition definition;

    public VesselBlock(VesselDefinition definition) {
        super(Properties.of().strength(0.8F));
        this.definition = definition;
    }

    public VesselDefinition definition() {
        return this.definition;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VesselBlockEntity(pos, state, this.definition);
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof VesselBlockEntity vessel)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        float[] uv = uv(hit, pos);
        if (vessel.contents().place(uv[0], uv[1], stack)) {
            stack.shrink(1);
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof VesselBlockEntity vessel)) {
            return InteractionResult.PASS;
        }
        VesselContents contents = vessel.contents();
        if (contents.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            float[] uv = uv(hit, pos);
            ItemStack taken = contents.take(this.definition.grid().cellFor(uv[0], uv[1]));
            if (taken.isEmpty()) {
                return InteractionResult.PASS;
            }
            give(player, level, taken);
            return InteractionResult.SUCCESS;
        }
        ItemStack eaten = contents.eatNext();
        if (eaten.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (contents.isEmpty()) {
            ItemStack returned = contents.returnVessel(new ItemStack(this.asItem()));
            level.destroyBlock(pos, false);
            give(player, level, returned);
        }
        return InteractionResult.SUCCESS;
    }

    private static float[] uv(BlockHitResult hit, BlockPos pos) {
        return new float[]{
                (float) (hit.getLocation().x - pos.getX()),
                (float) (hit.getLocation().z - pos.getZ())
        };
    }

    private static void give(Player player, Level level, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof VesselBlockEntity vessel) {
            for (ItemStack stack : vessel.contents().placedItems()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack.copy());
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
