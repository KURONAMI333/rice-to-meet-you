package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.serving.TableSurface;
import com.kuronami.ricetomeetyou.serving.TableSurfaceBlock;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 座卓。天板＋4本脚の低い台で、向きは持たない。操作は天板の共通部品 {@link TableSurface} だけ。
 * 天板の高さは実物の座卓の目安として 1マスの半分（8/16）。
 */
public final class ZatakuBlock extends Block implements TableSurfaceBlock {

    private static final VoxelShape TOP = Block.box(0, 6, 0, 16, 8, 16);
    private static final VoxelShape SHAPE = Shapes.or(TOP,
            Block.box(0, 0, 0, 2, 6, 2),
            Block.box(14, 0, 0, 16, 6, 2),
            Block.box(0, 0, 14, 2, 6, 16),
            Block.box(14, 0, 14, 16, 6, 16));

    public ZatakuBlock() {
        super(Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion());
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel("zataku");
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
        return TableSurface.useWithItem(level, pos, stack, player, hit);
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            // 物を持った時は useItemOn 側（TableSurface.useWithItem）だけが器を扱う。
            return InteractionResult.PASS;
        }
        return TableSurface.useWithBareHand(level, pos, player);
    }

    //? if >=1.21.11 {
    /*    @SuppressWarnings("deprecation")
    public void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        BlockState newState = Blocks.AIR.defaultBlockState();
        if (!state.is(newState.getBlock())) {
            TableSurface.dropVesselAbove(level, pos);
            super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        }
    }    *///?} else {
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            TableSurface.dropVesselAbove(level, pos);
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }
    //?}

}
