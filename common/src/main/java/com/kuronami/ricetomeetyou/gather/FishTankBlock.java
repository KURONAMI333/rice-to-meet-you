package com.kuronami.ricetomeetyou.gather;

import java.util.List;

import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.fish.FishSizes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** 置くだけでつながる生け簀（DESIGN l.838-839、l.825）。 */
public class FishTankBlock extends Block implements EntityBlock {

    public FishTankBlock() {
        super(Properties.of().strength(0.8F));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FishTankBlockEntity(pos, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        FishTankRules.Shape shape = new FishTankRules.Shape(pos, pos);
        for (FishTankBlockEntity tank : FishTankBlockEntity.clusterFromNeighbors(level, pos)) {
            shape = shape.grow(tank.getBlockPos());
        }
        return shape.withinLimit() ? this.defaultBlockState() : null;
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FishTankBlockEntity)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.is(Items.WATER_BUCKET)) {
            return pourWater(level, pos, player, hand, stack)
                    ? ItemInteractionResult.SUCCESS
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (LiveFish.isLiveFishBucket(stack)) {
            return releaseFish(level, pos, player, hand, stack)
                    ? ItemInteractionResult.SUCCESS
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static boolean pourWater(Level level, BlockPos pos, Player player, InteractionHand hand,
                                     ItemStack stack) {
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, pos);
        FishTankBlockEntity target = null;
        for (FishTankBlockEntity tank : cluster) {
            if (!tank.hasWater()) {
                target = tank;
                break;
            }
        }
        if (target == null || !FishTankBlockEntity.shape(cluster).withinLimit()) {
            return false;
        }
        if (level.isClientSide) {
            return true;
        }
        target.setWater(true);
        FishTankBlockEntity.sync(cluster);
        stack.consume(1, player);
        give(player, new ItemStack(Items.BUCKET));
        return true;
    }

    private static boolean releaseFish(Level level, BlockPos pos, Player player, InteractionHand hand,
                                       ItemStack stack) {
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, pos);
        ItemStack fish = LiveFish.fishFromBucket(stack);
        if (fish.isEmpty() || !FishTankBlockEntity.canHold(cluster, fish)) {
            return false;
        }
        if (level.isClientSide) {
            return true;
        }
        FishTankBlockEntity target = cluster.get(0);
        target.addFish(fish);
        FishTankBlockEntity.sync(cluster);
        player.setItemInHand(hand, new ItemStack(Items.BUCKET));
        return true;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, pos);
        ItemStack taken = ItemStack.EMPTY;
        for (FishTankBlockEntity tank : cluster) {
            taken = tank.takeFish();
            if (!taken.isEmpty()) {
                break;
            }
        }
        if (taken.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemStack bucket = LiveFish.bucketFromFish(taken);
            give(player, bucket.isEmpty() ? taken : bucket);
            FishTankBlockEntity.sync(cluster);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState,
                            boolean movedByPiston) {
        if (state.is(newState.getBlock())) {
            return;
        }
        List<FishTankBlockEntity> oldCluster = FishTankBlockEntity.cluster(level, pos);
        List<ItemStack> fish = FishTankBlockEntity.allFish(oldCluster);
        List<FishTankBlockEntity> remaining = FishTankBlockEntity.clusterFromNeighbors(level, pos);
        if (!fish.isEmpty() && !remaining.isEmpty() && canKeepAll(remaining, fish)) {
            FishTankBlockEntity anchor = remaining.get(0);
            for (FishTankBlockEntity tank : oldCluster) {
                tank.clearFish();
            }
            for (ItemStack stack : fish) {
                anchor.addFish(stack);
            }
            FishTankBlockEntity.sync(remaining);
        } else {
            for (ItemStack stack : fish) {
                ItemStack bucket = LiveFish.bucketFromFish(stack);
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                        bucket.isEmpty() ? stack : bucket);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private static boolean canKeepAll(List<FishTankBlockEntity> cluster, List<ItemStack> fish) {
        FishTankRules.Shape shape = FishTankBlockEntity.shape(cluster);
        if (!shape.withinLimit()
                || fish.size() > FishTankRules.capacity(FishTankBlockEntity.waterBlocks(cluster))) {
            return false;
        }
        for (ItemStack stack : fish) {
            if (!FishTankRules.fits(FishSizes.data(stack), shape.width(), shape.height(), shape.depth())) {
                return false;
            }
        }
        return true;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
