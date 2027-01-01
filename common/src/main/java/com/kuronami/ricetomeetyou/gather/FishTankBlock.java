package com.kuronami.ricetomeetyou.gather;

import java.util.List;

import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.fish.FishSizes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** 置くだけでつながる生け簀（DESIGN l.838-839、l.825）。 */
public class FishTankBlock extends Block implements EntityBlock {

    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;

    public FishTankBlock() {
        super(Properties.of().strength(0.8F).noOcclusion()
                //? if >=26.1 {
                /*.isViewBlocking((state, level, pos, aabb) -> false)
                *///?} else {
                .isViewBlocking((state, level, pos) -> false)
                //?}
                .isSuffocating((state, level, pos) -> false));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(SOUTH, false)
                .setValue(EAST, false)
                .setValue(WEST, false)
                .setValue(UP, false)
                .setValue(DOWN, false));
    }

    @Override
    public float getShadeBrightness(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getVisualShape(
            BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    //? if >=1.21.11 {
    /*@Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }
    *///?} else {
    @Override
    public boolean propagatesSkylightDown(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return true;
    }
    //?}

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, SOUTH, EAST, WEST, UP, DOWN);
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FishTankBlockEntity(pos, state);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        FishTankRules.Shape shape = new FishTankRules.Shape(pos, pos);
        // 置くと隣の塊がすべてこのブロックでつながる。
        for (List<FishTankBlockEntity> piece : FishTankBlockEntity.piecesAfterRemoving(level, pos)) {
            for (FishTankBlockEntity tank : piece) {
                shape = shape.grow(tank.getBlockPos());
            }
        }
        if (!shape.withinLimit()) {
            return null;
        }
        BlockState state = this.defaultBlockState();
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).is(this)) {
                state = state.setValue(propertyFor(direction), true);
            }
        }
        return state;
    }

    //? if >=1.21.11 {
    /*@Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
        return state.setValue(propertyFor(direction), neighborState.is(this));
    }
    *///?} else {
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(propertyFor(direction), neighborState.is(this));
    }
    //?}

    private static BooleanProperty propertyFor(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            case UP -> UP;
            case DOWN -> DOWN;
        };
    }

    /**
     * 隣が同じ生け簀なら、その面は描かない。ガラスの壁が2枚重なってちらつくのを防ぐ。
     */
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction side) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, side);
    }

    public BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_180 -> state
                    .setValue(NORTH, state.getValue(SOUTH))
                    .setValue(EAST, state.getValue(WEST))
                    .setValue(SOUTH, state.getValue(NORTH))
                    .setValue(WEST, state.getValue(EAST));
            case COUNTERCLOCKWISE_90 -> state
                    .setValue(NORTH, state.getValue(EAST))
                    .setValue(EAST, state.getValue(SOUTH))
                    .setValue(SOUTH, state.getValue(WEST))
                    .setValue(WEST, state.getValue(NORTH));
            case CLOCKWISE_90 -> state
                    .setValue(NORTH, state.getValue(WEST))
                    .setValue(EAST, state.getValue(NORTH))
                    .setValue(SOUTH, state.getValue(EAST))
                    .setValue(WEST, state.getValue(SOUTH));
            default -> state;
        };
    }

    public BlockState mirror(BlockState state, net.minecraft.world.level.block.Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> state.setValue(NORTH, state.getValue(SOUTH)).setValue(SOUTH, state.getValue(NORTH));
            case FRONT_BACK -> state.setValue(EAST, state.getValue(WEST)).setValue(WEST, state.getValue(EAST));
            default -> super.mirror(state, mirror);
        };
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
        if (!(level.getBlockEntity(pos) instanceof FishTankBlockEntity)) {
            //? if >=1.21.11 {
            /* return InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        if (stack.is(Items.WATER_BUCKET)) {
            return pourWater(level, pos, player, hand, stack)
                    //? if >=1.21.11 {
                    /* ? InteractionResult.SUCCESS
                    *///?} else {
                    ? ItemInteractionResult.SUCCESS
                    //?}
                    //? if >=1.21.11 {
                    /* : InteractionResult.CONSUME;
                    *///?} else {
                    : ItemInteractionResult.CONSUME;
                    //?}
        }
        if (stack.is(Items.BUCKET)) {
            if (scoopWater(level, pos, player, hand, stack)) {
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
            if (!level.isClientSide()) {
                List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, pos);
                if (FishTankBlockEntity.fishCount(cluster) > 0 && FishTankBlockEntity.totalWaterMb(cluster) > 0) {
                    Component blockedMsg = Component.translatable("actionbar.rice_to_meet_you.fish_tank_drain_blocked")
                            .withStyle(ChatFormatting.GOLD);
                    //? if >=26.1 {
                    /*player.sendOverlayMessage(blockedMsg);
                    *///?} else {
                    player.displayClientMessage(blockedMsg, true);
                    //?}
                }
            }
            //? if >=1.21.11 {
            /* return InteractionResult.CONSUME;
            *///?} else {
            return ItemInteractionResult.CONSUME;
            //?}
        }
        if (LiveFish.isLiveFishBucket(stack)) {
            if (releaseFish(level, pos, player, hand, stack)) {
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
            notifyTankFull(level, pos, player);
            //? if >=1.21.11 {
            /* return InteractionResult.CONSUME;
            *///?} else {
            return ItemInteractionResult.CONSUME;
            //?}
        }
        if (LiveFish.isLiveFish(stack)) {
            if (releaseCaughtFish(level, pos, player, stack)) {
                //? if >=1.21.11 {
                /* return InteractionResult.SUCCESS;
                *///?} else {
                return ItemInteractionResult.SUCCESS;
                //?}
            }
            notifyTankFull(level, pos, player);
            //? if >=1.21.11 {
            /* return InteractionResult.CONSUME;
            *///?} else {
            return ItemInteractionResult.CONSUME;
            //?}
        }
        //? if >=1.21.11 {
        /* return InteractionResult.TRY_WITH_EMPTY_HAND;
        *///?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        //?}
    }

    public static String fishRejectionMessageKey(List<FishTankBlockEntity> cluster) {
        int waterMb = FishTankBlockEntity.totalWaterMb(cluster);
        if (waterMb <= 0) {
            return "actionbar.rice_to_meet_you.fish_tank_no_water";
        }
        return waterMb < FishTankBlockEntity.capacityMb(cluster)
                ? "actionbar.rice_to_meet_you.fish_tank_full"
                : "actionbar.rice_to_meet_you.fish_tank_full_expand";
    }

    private static void notifyTankFull(Level level, BlockPos pos, Player player) {
        if (level.isClientSide()) {
            return;
        }
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, pos);
        Component fullMsg = Component.translatable(fishRejectionMessageKey(cluster)).withStyle(ChatFormatting.GOLD);
        //? if >=26.1 {
        /*player.sendOverlayMessage(fullMsg);
        *///?} else {
        player.displayClientMessage(fullMsg, true);
        //?}
    }

    private static boolean pourWater(Level level, BlockPos pos, Player player, InteractionHand hand,
                                     ItemStack stack) {
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, pos);
        if (cluster.isEmpty() || !FishTankBlockEntity.shape(cluster).withinLimit()) {
            return false;
        }
        if (FishTankBlockEntity.addWaterMb(cluster, FishTankWaterLayout.MB_PER_BLOCK, true) <= 0) {
            return false;
        }
        if (level.isClientSide()) {
            return true;
        }
        FishTankBlockEntity.addWaterMb(cluster, FishTankWaterLayout.MB_PER_BLOCK, false);
        FishTankBlockEntity.sync(cluster);
        level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.9F, 1.0F);
        com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack, 1, player);
        give(player, new ItemStack(Items.BUCKET));
        return true;
    }

    private static boolean scoopWater(Level level, BlockPos pos, Player player, InteractionHand hand,
                                      ItemStack stack) {
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, pos);
        if (cluster.isEmpty()) {
            return false;
        }
        if (FishTankBlockEntity.drainWaterMb(cluster, FishTankWaterLayout.MB_PER_BLOCK, true)
                < FishTankWaterLayout.MB_PER_BLOCK) {
            return false;
        }
        if (level.isClientSide()) {
            return true;
        }
        FishTankBlockEntity.drainWaterMb(cluster, FishTankWaterLayout.MB_PER_BLOCK, false);
        FishTankBlockEntity.sync(cluster);
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.9F, 1.0F);
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
        return true;
    }

    private static boolean releaseFish(Level level, BlockPos pos, Player player, InteractionHand hand,
                                       ItemStack stack) {
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, pos);
        ItemStack fish = LiveFish.fishFromBucket(stack);
        if (fish.isEmpty() || !FishTankBlockEntity.canHold(cluster, fish)) {
            return false;
        }
        if (level.isClientSide()) {
            return true;
        }
        FishTankBlockEntity target = cluster.get(0);
        target.addFish(fish);
        FishTankBlockEntity.sync(cluster);
        playFishInsertFeedback(level, pos);
        player.setItemInHand(hand, new ItemStack(Items.BUCKET));
        return true;
    }

    /** 網・タコ壺から出した生きた魚を、バケツへ移さずそのまま放す。 */
    private static boolean releaseCaughtFish(Level level, BlockPos pos, Player player, ItemStack stack) {
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, pos);
        if (!FishTankBlockEntity.canHold(cluster, stack)) {
            return false;
        }
        if (level.isClientSide()) {
            return true;
        }
        FishTankBlockEntity target = cluster.get(0);
        target.addFish(stack);
        FishTankBlockEntity.sync(cluster);
        playFishInsertFeedback(level, pos);
        com.kuronami.ricetomeetyou.compat.ItemStacks.consume(stack,1, player);
        return true;
    }

    private static void playFishInsertFeedback(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_FISH, SoundSource.BLOCKS, 0.95F, 0.95F);
        if (level instanceof ServerLevel serverLevel) {
            double x = pos.getX() + 0.5D;
            double y = pos.getY() + 0.75D;
            double z = pos.getZ() + 0.5D;
            serverLevel.sendParticles(ParticleTypes.SPLASH, x, y, z, 5, 0.22D, 0.08D, 0.22D, 0.04D);
            serverLevel.sendParticles(ParticleTypes.BUBBLE, x, y, z, 3, 0.18D, 0.06D, 0.18D, 0.02D);
        }
    }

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
        if (!level.isClientSide()) {
            // 素手で取り出すと生きた魚そのものが手に入る（DESIGN l.838）。バケツを渡すと、放した時に返した空のバケツと合わせて増えてしまう。
            give(player, taken);
            FishTankBlockEntity.sync(cluster);
            level.playSound(null, pos, SoundEvents.BUCKET_FILL_FISH, SoundSource.BLOCKS, 0.95F, 1.12F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SPLASH,
                        pos.getX() + 0.5D, pos.getY() + 0.75D, pos.getZ() + 0.5D,
                        4, 0.20D, 0.08D, 0.20D, 0.04D);
            }
        }
        return InteractionResult.SUCCESS;
    }

    //? if <1.21.11 {
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState,
                            boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            FishTankBlockEntity.dropOnRemoval(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //?}


    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            //? if >=1.21.11 {
            /*player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
            *///?} else {
            player.drop(stack, false);
            //?}
        }
    }
}
