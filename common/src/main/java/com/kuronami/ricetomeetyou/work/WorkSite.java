package com.kuronami.ricetomeetyou.work;

import java.util.List;

import com.kuronami.ricetomeetyou.quality.Quality;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public interface WorkSite {

    List<ItemStack> currentMaterials();

    /** バニラのブロック操作の届く距離の既定値（player.block_interaction_range）。 */
    double BLOCK_REACH = 4.5D;

    /** サーバーがブロック操作を受け付ける時に足す許容幅（ServerGamePacketListenerImpl と同じ 1.0）。 */
    double REACH_BUFFER = 1.0D;

    /**
     * 作業者がまだ作業場所に届いているか。右クリックで始められた距離で完了が捨てられないよう、
     * バニラと同じく目の位置からブロックの箱までの距離で測る。
     *
     * @param workerPosition 作業者の目の位置
     */
    boolean isWithinReach(Vec3 workerPosition, BlockPos pos);

    /** 目の位置からブロックの箱までがバニラの届く距離（許容幅込み）以内か。 */
    static boolean withinBlockReach(Vec3 eyePosition, BlockPos pos) {
        double reach = BLOCK_REACH + REACH_BUFFER;
        return new AABB(pos).distanceToSqr(eyePosition) < reach * reach;
    }

    void finish(Quality quality);
}
