package com.kuronami.ricetomeetyou.client;

//? if >=1.21.11 {
/*import net.minecraft.util.LightCoordsUtil;
*///?} else {
import net.minecraft.client.renderer.LevelRenderer;
//?}
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Light for items drawn on top of a block. The light handed to a block entity renderer is
 * sampled at the block's own position, which is 0 inside an opaque block, so items resting
 * on its top face would render black.
 */
final class TopLight {

    private TopLight() {
    }

    static int of(BlockEntity blockEntity, int fallback) {
        if (blockEntity.getLevel() == null) {
            return fallback;
        }
        //? if >=1.21.11 {
        /*return LightCoordsUtil.getLightCoords(blockEntity.getLevel(), blockEntity.getBlockPos().above());
        *///?} else {
        return LevelRenderer.getLightColor(blockEntity.getLevel(), blockEntity.getBlockPos().above());
        //?}
    }
}
