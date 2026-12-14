package com.kuronami.ricetomeetyou.storage;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ToolRackBlock extends Block implements EntityBlock {

    private static final VoxelShape SHAPE = Block.box(0, 0, 7, 16, 16, 16);

    public ToolRackBlock() {
        super(Block.Properties.of().strength(1.0F).sound(SoundType.WOOD).noOcclusion());
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel("tool_rack");
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ToolRackBlockEntity(pos, state);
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
        if (level.isClientSide()) {
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        if (!(level.getBlockEntity(pos) instanceof ToolRackBlockEntity rack)) {
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        ItemStack remainder = rack.hang(stack, hookSlot(pos, hit));
        if (remainder.getCount() == stack.getCount()) {
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        player.setItemInHand(hand, remainder);
        //? if >=1.21.11 {
        /* return InteractionResult.SUCCESS;
        *///?} else {
        return ItemInteractionResult.SUCCESS;
        //?}
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (level.isClientSide()) {
            return level.getBlockEntity(pos) instanceof ToolRackBlockEntity clientRack
                    && clientRack.hangingCount() > 0
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof ToolRackBlockEntity rack)) {
            return InteractionResult.PASS;
        }
        ItemStack taken = rack.take(hookSlot(pos, hit));
        if (taken.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!player.getInventory().add(taken)) {
            //? if >=1.21.11 {
            /*player.drop(taken, false, net.minecraft.util.Prediction.SERVER_ONLY);
            *///?} else {
            player.drop(taken, false);
            //?}
        }
        return InteractionResult.SUCCESS;
    }

    private static int hookSlot(BlockPos pos, BlockHitResult hit) {
        double localX = hit.getLocation().x - pos.getX();
        double localZ = hit.getLocation().z - pos.getZ();
        boolean right = localX > 0.5D;
        boolean back = localZ > 0.5D;
        return (back ? 2 : 0) + (right ? 1 : 0);
    }

    //? if >=1.21.11 {
    /*    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        BlockState newState = Blocks.AIR.defaultBlockState();
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof ToolRackBlockEntity rack) {
                for (int slot = 0; slot < rack.itemPort().getSlots(); slot++) {
                    ItemStack stack = rack.itemPort().getStackInSlot(slot);
                    if (!stack.isEmpty()) {
                        Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D,
                                pos.getZ() + 0.5D, stack.copy());
                    }
                }
            }
            super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        }
    }    *///?} else {
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof ToolRackBlockEntity rack) {
                for (int slot = 0; slot < rack.itemPort().getSlots(); slot++) {
                    ItemStack stack = rack.itemPort().getStackInSlot(slot);
                    if (!stack.isEmpty()) {
                        Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D,
                                pos.getZ() + 0.5D, stack.copy());
                    }
                }
            }
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }
    //?}

}
