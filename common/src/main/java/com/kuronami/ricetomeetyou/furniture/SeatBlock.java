package com.kuronami.ricetomeetyou.furniture;

import com.kuronami.ricetomeetyou.platform.Services;
import com.kuronami.ricetomeetyou.register.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 見えない {@link SeatEntity} にプレイヤーを座らせるブロックの目印。座布団と縁台が実装する。
 *
 * <p>座る高さはブロックごとに {@link #seatHeight()} で返す。座っているブロックが無くなるか
 * 乗り手が居なくなると、{@link SeatEntity} が自分を片付ける。
 */
public interface SeatBlock {

    /** ワールド上のブロックの底面から、プレイヤーを座らせる高さ（ブロック単位）。 */
    double seatHeight();

    /** 右クリック1回で座る。誰かが座っている時は {@link InteractionResult#PASS}。 */
    static InteractionResult sit(Level level, BlockPos pos, Player player, double seatHeight) {
        // デプロイヤー等の偽プレイヤーは座らない（器の VesselBlock.eatFrom と同じ扱い）。
        if (Services.PLATFORM.isFakePlayer(player)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player.isPassenger()) {
            return InteractionResult.PASS;
        }
        SeatEntity seat = seatAt(level, pos);
        if (seat == null) {
            //? if >=1.21.11 {
            /*seat = ModEntities.SEAT.get().create(level, EntitySpawnReason.EVENT);
            *///?} else {
            seat = ModEntities.SEAT.get().create(level);
            //?}
            if (seat == null) {
                return InteractionResult.PASS;
            }
            //? if >=1.21.11 {
            /*seat.setPos(pos.getX() + 0.5D, pos.getY() + seatHeight, pos.getZ() + 0.5D);
            seat.setYRot(player.getYRot());
            seat.setXRot(0.0F);
            *///?} else {
            seat.moveTo(pos.getX() + 0.5D, pos.getY() + seatHeight, pos.getZ() + 0.5D,
                    player.getYRot(), 0.0F);
            //?}
            level.addFreshEntity(seat);
        } else if (!seat.getPassengers().isEmpty()) {
            return InteractionResult.PASS;
        }
        //? if >=1.21.11 {
        /*player.startRiding(seat, true, true);
        *///?} else {
        player.startRiding(seat, true);
        //?}
        return InteractionResult.SUCCESS;
    }

    /** そのマスに置かれている座りエンティティ。無ければ null。 */
    static SeatEntity seatAt(Level level, BlockPos pos) {
        for (SeatEntity seat : level.getEntitiesOfClass(SeatEntity.class, new AABB(pos))) {
            if (seat.blockPosition().equals(pos)) {
                return seat;
            }
        }
        return null;
    }

    /** 座りエンティティを片付ける（乗り手は降ろされる）。 */
    static void discardSeat(Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        SeatEntity seat = seatAt(level, pos);
        if (seat != null) {
            seat.discard();
        }
    }
}
