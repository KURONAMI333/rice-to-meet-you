package com.kuronami.ricetomeetyou.prep;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * 調理台・調理器具から完成品や副産物を手前へ静かにポップさせる共通ヘルパー。
 *
 * <p>バニラの {@code Block.popResource} はブロック中央から360度ランダム初速で弾き出すため、
 * 壁際やカウンターに置いた調理台でアイテムが奥側へ飛んで取れなくなる。
 * ここでは上面から近くのプレイヤー側（不在時はブロック正面 {@code FACING} 側）へ軽く寄せて
 * 小さく上＋手前へホップさせ、目で見てすぐ拾える手触りを保つ。
 */
public final class TableItemDrop {

    private static final double PLAYER_SEARCH_RADIUS = 5.0D;
    private static final double FRONT_OFFSET = 0.34D;
    private static final double TOP_Y_OFFSET = 1.04D;
    private static final double FRONT_VELOCITY = 0.07D;
    private static final double UP_VELOCITY = 0.14D;

    private TableItemDrop() {
    }

    public static void popTowardFront(Level level, BlockPos pos, BlockState state, ItemStack stack) {
        if (level == null || level.isClientSide() || stack == null || stack.isEmpty()) {
            return;
        }
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + TOP_Y_OFFSET;
        double cz = pos.getZ() + 0.5D;

        double dirX = 0.0D;
        double dirZ = 0.0D;
        Player nearest = level.getNearestPlayer(cx, cy, cz, PLAYER_SEARCH_RADIUS, false);
        if (nearest != null) {
            double dx = nearest.getX() - cx;
            double dz = nearest.getZ() - cz;
            double len = Math.hypot(dx, dz);
            if (len > 0.05D) {
                dirX = dx / len;
                dirZ = dz / len;
            }
        } else if (state != null && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            dirX = facing.getStepX();
            dirZ = facing.getStepZ();
        }

        double spawnX = cx + dirX * FRONT_OFFSET;
        double spawnZ = cz + dirZ * FRONT_OFFSET;
        ItemEntity entity = new ItemEntity(level, spawnX, cy, spawnZ, stack.copy());
        entity.setDeltaMovement(dirX * FRONT_VELOCITY, UP_VELOCITY, dirZ * FRONT_VELOCITY);
        entity.setPickUpDelay(6);
        level.addFreshEntity(entity);
    }
}
