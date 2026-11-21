package com.kuronami.ricetomeetyou.shape;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 外形（当たり判定）と、物を載せる面・升目の範囲。外形と升目は 1/16 単位、surfaceY はブロック単位。
 * 升目は器の大きさに関係なく 0.2〜0.8 に並べると小さい器具では外形の外へ出るため、外形ごとに範囲を持つ。
 */
public record PlacementShape(double minX, double minY, double minZ,
                             double maxX, double maxY, double maxZ,
                             double surfaceY,
                             double serveMinX, double serveMinZ, double serveMaxX, double serveMaxZ) {

    public VoxelShape box() {
        return Block.box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /** 升目 cell の中心（ブロック内の x, z）。 */
    public float[] cell(int cell, int columns, int rows) {
        int column = cell % columns;
        int row = cell / columns;
        return new float[]{
                (float) (lerp(serveMinX, serveMaxX, columns, column) / 16.0D),
                (float) (lerp(serveMinZ, serveMaxZ, rows, row) / 16.0D)
        };
    }

    private static double lerp(double min, double max, int count, int index) {
        return count == 1 ? (min + max) / 2.0D : min + (max - min) * index / (count - 1);
    }
}
