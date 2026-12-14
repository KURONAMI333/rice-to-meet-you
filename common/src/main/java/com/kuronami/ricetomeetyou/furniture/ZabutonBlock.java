package com.kuronami.ricetomeetyou.furniture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
//? if <1.21 {
import net.minecraft.world.InteractionHand;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 座布団。3/16 の薄い敷物で、右クリックでその上に座る。
 *
 * <p>座るのは見えない {@link SeatEntity} の上で、降り方はバニラの乗り物と同じ（しゃがむ）。
 * 座布団が無くなるか乗り手が居なくなると、座りエンティティは消える。誰かが座っている座布団には座れない。
 */
public final class ZabutonBlock extends Block implements SeatBlock {

    /** 座布団の上面。座る位置をこの高さに合わせる。 */
    public static final double SEAT_HEIGHT = 3.0D / 16.0D;

    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 3, 15);

    public ZabutonBlock() {
        super(Properties.of().strength(0.5F).sound(SoundType.WOOL).noOcclusion());
    }

    public double seatHeight() {
        return SEAT_HEIGHT;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes.forModel("zabuton");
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
