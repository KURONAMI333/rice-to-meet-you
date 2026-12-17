package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.serving.TableSurface;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
//? if <1.21 {
import net.minecraft.world.InteractionHand;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 縁台。座れる長椅子で、天板としても使える。挙動は天板の共通部品 {@link TableFurnitureBlock}。
 *
 * <p>右クリックの順は、上に器があれば器へ渡す（{@link TableSurface}）→無ければ素手で座る
 * （{@link SeatBlock}）。座面は腰掛けの高さ 8/16。誰かが座っている時は座れない。
 */
public final class EndaiBlock extends TableFurnitureBlock implements SeatBlock {

    /** 座面の高さ。座布団（3/16）より高い腰掛け。 */
    public static final double SEAT_HEIGHT = 8.0D / 16.0D;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 6, 1, 15, 8, 15),
            Block.box(0, 0, 0, 2, 6, 2),
            Block.box(14, 0, 0, 16, 6, 2),
            Block.box(0, 0, 14, 2, 6, 16),
            Block.box(14, 0, 14, 16, 6, 16));

    public EndaiBlock() {
        super(Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion(), "endai", true);
    }

    public double seatHeight() {
        return SEAT_HEIGHT;
    }

    //? if <1.21 {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        return super.use(state, level, pos, player, hand, hit);
    }
    *///?}

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            // 物を持った時は座りもしない。素手の時だけ、器への給仕と座りの順に進む。
            return InteractionResult.PASS;
        }
        InteractionResult served = TableSurface.useWithBareHand(level, pos, player);
        if (served != InteractionResult.PASS) {
            return served;
        }
        return SeatBlock.sit(level, pos, player, SEAT_HEIGHT);
    }

    //? if >=1.21.11 {
    /*    @SuppressWarnings("deprecation")
    public void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        BlockState newState = Blocks.AIR.defaultBlockState();
        if (!state.is(newState.getBlock())) {
            SeatBlock.discardSeat(level, pos);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }    *///?} else {
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            SeatBlock.discardSeat(level, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
    //?}

}
