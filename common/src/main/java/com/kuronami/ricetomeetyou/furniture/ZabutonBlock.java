package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.register.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 座布団。3/16 の薄い敷物で、右クリックでその上に座る。
 *
 * <p>座るのは見えない {@link SeatEntity} の上で、降り方はバニラの乗り物と同じ（しゃがむ）。
 * 座布団が無くなるか乗り手が居なくなると、座りエンティティは消える。誰かが座っている座布団には座れない。
 */
public final class ZabutonBlock extends Block {

    /** 座布団の上面。座る位置をこの高さに合わせる。 */
    public static final double SEAT_HEIGHT = 3.0D / 16.0D;

    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 3, 15);

    public ZabutonBlock() {
        super(Properties.of().strength(0.5F).sound(SoundType.WOOL).noOcclusion());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isPassenger()) {
            return InteractionResult.PASS;
        }
        SeatEntity seat = this.seatAt(level, pos);
        if (seat == null) {
            seat = ModEntities.SEAT.get().create(level);
            if (seat == null) {
                return InteractionResult.PASS;
            }
            seat.moveTo(pos.getX() + 0.5D, pos.getY() + SEAT_HEIGHT, pos.getZ() + 0.5D,
                    player.getYRot(), 0.0F);
            level.addFreshEntity(seat);
        } else if (!seat.getPassengers().isEmpty()) {
            return InteractionResult.PASS;
        }
        player.startRiding(seat, true);
        return InteractionResult.SUCCESS;
    }

    private SeatEntity seatAt(Level level, BlockPos pos) {
        for (SeatEntity seat : level.getEntitiesOfClass(SeatEntity.class, new AABB(pos))) {
            if (seat.blockPosition().equals(pos)) {
                return seat;
            }
        }
        return null;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            SeatEntity seat = this.seatAt(level, pos);
            if (seat != null) {
                seat.discard();
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
