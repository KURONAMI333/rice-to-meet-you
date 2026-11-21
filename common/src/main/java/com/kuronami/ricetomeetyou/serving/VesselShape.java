package com.kuronami.ricetomeetyou.serving;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public record VesselShape(double minX, double minY, double minZ,
                          double maxX, double maxY, double maxZ,
                          double serveY, double serveOffsetX, double serveOffsetZ) {

    public static VesselShape full() {
        return new VesselShape(0, 0, 0, 16, 16, 16, 1.0D, 0, 0);
    }

    public VoxelShape box() {
        return Block.box(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
