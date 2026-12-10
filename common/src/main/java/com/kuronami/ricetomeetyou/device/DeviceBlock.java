package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.platform.Services;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;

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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DeviceBlock extends Block implements EntityBlock {

    private final DeviceKind kind;

    public DeviceBlock(DeviceKind kind) {
        super(Properties.of().strength(2.5F).sound(net.minecraft.world.level.block.SoundType.STONE)
                .noOcclusion());
        this.kind = kind;
    }

    public DeviceKind kind() {
        return this.kind;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.kind.placement().box();
    }

    // 開いた器具は下へ影を落とさない。水に浸かっている間は水と同じく光を弱める。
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

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeviceBlockEntity(pos, state);
    }

    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                   BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        if (type != ModBlockEntities.DEVICE_TYPE.get()) {
            return null;
        }
        return (level1, pos1, state1, entity) -> ((DeviceBlockEntity) entity).serverTick();
    }

    //? if >=1.21.11 {
    /* public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
    *///?} else if >=1.21 {
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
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
        if (!(level.getBlockEntity(pos) instanceof DeviceBlockEntity device)) {
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        if (this.kind == DeviceKind.POT && DeviceTags.isNoodleStrainer(stack) && !level.isClientSide()) {
            boolean started = Services.PLATFORM.isFakePlayer(player)
                    ? device.autoWork() : device.startHandWork(player.getUUID());
            if (started) {
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
        }
        if (this.kind.holdsWater() && stack.is(Items.WATER_BUCKET) && device.fillFromBucket()) {
            player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            //? if >=1.21.11 {
            /* return InteractionResult.SUCCESS;
            *///?} else {
            return ItemInteractionResult.SUCCESS;
            //?}
        }
        if (!stack.isEmpty() && !stack.is(Items.BUCKET)) {
            int slot = DeviceBlockEntity.INPUT_A;
            while (slot < DeviceBlockEntity.OUTPUT && !device.stackInSlot(slot).isEmpty()) {
                slot++;
            }
            if (slot >= DeviceBlockEntity.OUTPUT) {
                slot = DeviceBlockEntity.INPUT_A;
            }
            ItemStack remainder = device.insertItem(slot, stack, false);
            if (remainder.getCount() != stack.getCount()) {
                player.setItemInHand(hand, remainder);
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
        }
        //? if >=1.21.11 {
        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
        *///?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        //?}
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!this.kind.usesHandWork() || level.isClientSide()) {
            return InteractionResult.PASS;
        }
        if (this.kind == DeviceKind.POT) {
            return InteractionResult.PASS;
        }
        if (level.getBlockEntity(pos) instanceof DeviceBlockEntity device) {
            boolean started = Services.PLATFORM.isFakePlayer(player)
                    ? device.autoWork() : device.startHandWork(player.getUUID());
            if (started) {
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    //? if >=1.21.11 {
    /*    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        BlockState newState = Blocks.AIR.defaultBlockState();
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DeviceBlockEntity device) {
            for (int slot = 0; slot < device.slotCount(); slot++) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), device.stackInSlot(slot));
            }
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }    *///?} else {
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DeviceBlockEntity device) {
            for (int slot = 0; slot < device.slotCount(); slot++) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), device.stackInSlot(slot));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //?}

}
