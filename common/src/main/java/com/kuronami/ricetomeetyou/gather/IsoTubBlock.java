package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
//? if <1.21 {
import net.minecraft.world.InteractionHand;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.SimpleMenuProvider;

import javax.annotation.Nullable;

/** 水面に浮かべる9マスの入れ物。 */
public final class IsoTubBlock extends Block implements EntityBlock {

    private static final VoxelShape SHAPE = Block.box(1, 0, 2, 15, 9, 14);

    public IsoTubBlock() {
        super(Block.Properties.of().strength(0.8F).sound(SoundType.WOOD).noOcclusion());
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel("iso_tub");
    }

    public static boolean canPlaceAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.WATER) && level.getBlockState(pos.above()).isAir();
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return canPlaceAt(context.getLevel(), context.getClickedPos()) ? this.defaultBlockState() : null;
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IsoTubBlockEntity(pos, state);
    }

    //? if <1.21 {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        return useWithoutItem(state, level, pos, player, hit);
    }
    *///?}

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof IsoTubBlockEntity tub)) {
            return InteractionResult.PASS;
        }
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, menuPlayer) -> new DispenserMenu(containerId, inventory, tub.contents()),
                Component.translatable("block." + RiceToMeetYou.MODID + ".iso_tub")));
        return InteractionResult.SUCCESS;
    }

    //? if >=1.21.11 {
    /*    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        BlockState newState = Blocks.AIR.defaultBlockState();
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof IsoTubBlockEntity tub) {
                for (int i = 0; i < tub.contents().getContainerSize(); i++) {
                    var stack = tub.contents().getItem(i);
                    if (!stack.isEmpty()) {
                        Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D,
                                pos.getZ() + 0.5D, stack);
                    }
                }
                tub.contents().clearContent();
            }
            super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        }
    }    *///?} else {
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof IsoTubBlockEntity tub) {
                for (int i = 0; i < tub.contents().getContainerSize(); i++) {
                    var stack = tub.contents().getItem(i);
                    if (!stack.isEmpty()) {
                        Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D,
                                pos.getZ() + 0.5D, stack);
                    }
                }
                tub.contents().clearContent();
            }
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }
    //?}

}
