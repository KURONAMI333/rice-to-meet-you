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

public final class FoodContainerBlock extends Block implements EntityBlock {

    private final StorageKind kind;

    public FoodContainerBlock(StorageKind kind) {
        super(Block.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion());
        this.kind = kind;
    }

    public StorageKind kind() {
        return this.kind;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel(this.kind.path());
    }

    // 薄い容器は下へ影を落とさない。水に浸かっている間は水と同じく光を弱める。
    //? if >=1.21.11 {
    /*@Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return state.getFluidState().isEmpty();
    }
    *///?} else {
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getFluidState().isEmpty();
    }
    //?}

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return FoodContainerBlockEntity.create(pos, state);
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
        if (!(level.getBlockEntity(pos) instanceof FoodContainerBlockEntity container)) {
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        ItemStack remainder = container.insert(stack);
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
            return level.getBlockEntity(pos) instanceof FoodContainerBlockEntity clientContainer
                    && !clientContainer.storedStack().isEmpty()
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof FoodContainerBlockEntity container)) {
            return InteractionResult.PASS;
        }
        ItemStack taken = container.extract(1);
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

    //? if >=1.21.11 {
    /*    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        BlockState newState = Blocks.AIR.defaultBlockState();
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof FoodContainerBlockEntity container) {
                ItemStack contents = container.storedStack().copy();
                Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, contents);
            }
            super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        }
    }    *///?} else {
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof FoodContainerBlockEntity container) {
                ItemStack contents = container.storedStack().copy();
                Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, contents);
            }
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }
    //?}

}
