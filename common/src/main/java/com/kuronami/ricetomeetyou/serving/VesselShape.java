package com.kuronami.ricetomeetyou.serving;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 器の外形（当たり判定）と、料理を載せる面。どれも 1/16 単位。
 * serveY は載せる面の高さ（ブロック単位）。料理の升目は serveMin〜serveMax の範囲に等間隔で並べる
 * （器の大きさに関係なく 0.2〜0.8 に並べると、小さい茶碗では料理が器の外の地面に出た）。
 */
public record VesselShape(double minX, double minY, double minZ,
                          double maxX, double maxY, double maxZ,
                          double serveY,
                          double serveMinX, double serveMinZ, double serveMaxX, double serveMaxZ) {

    public static VesselShape full() {
        return new VesselShape(0, 0, 0, 16, 16, 16, 1.0D, 3.2D, 3.2D, 12.8D, 12.8D);
    }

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

    /** 載せる面の中央（ブロック内の x, z）。 */
    public float[] center() {
        return new float[]{
                (float) ((serveMinX + serveMaxX) / 32.0D),
                (float) ((serveMinZ + serveMaxZ) / 32.0D)
        };
    }

    private static double lerp(double min, double max, int count, int index) {
        return count == 1 ? (min + max) / 2.0D : min + (max - min) * index / (count - 1);
    }
}
