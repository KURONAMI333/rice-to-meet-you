package com.kuronami.ricetomeetyou.serving;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 土鍋の蓋（{@code donabe_lid.geo.json} + {@code donabe_lid.animation.json}）の
 * 閉蓋・立てかけ開蓋ヒットボックスを扱う純粋ヘルパー。
 *
 * <p>モデル空間では {@code lid} ボーンのピボット {@code [0, 5.5, 5.5]}（ブロック座標で
 * {@code (8, 5.5, 13.5)} px）を軸に、アニメーション {@code [-48, 0, 0]} が
 * GeckoLib の X 軸符号反転により {@code +48°} 回転して背面へ立てかけられる。
 * {@link com.kuronami.ricetomeetyou.shape.BlockModelVoxelShapes} と同じ
 * 4 方位回転（N=0°, E=90°時計回り, S=180°, W=270°）で形状とクリック判定を一致させる。
 */
public final class DonabeLidHitbox {

    /** 閉蓋時の蓋込み全体形状（2..14, 0..10.5, 2..14）。 */
    public static final VoxelShape CLOSED_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 10.5D, 14.0D);

    /** 土鍋本体の上端高さ（px）。これ以下のヒットは鍋本体・料理とみなす。 */
    public static final double POT_RIM_TOP_PX = 5.5D;

    private static final double PIVOT_Y_PX = 5.5D;
    private static final double PIVOT_Z_PX = 13.5D;
    private static final double OPEN_ANGLE_RAD = Math.toRadians(48.0D);
    private static final double SLICE_STEP_PX = 0.5D;
    private static final double HIT_EPSILON_PX = 1.0E-3D;

    /** donabe_lid.geo.json の 4 キューブ（NORTH 基準の 0..16 px 座標: x0, x1, y0, y1, z0, z1）。 */
    private static final double[][] GEO_CUBES_PX = {
            {2.5D, 13.5D, 5.5D, 7.5D, 2.5D, 13.5D},
            {4.0D, 12.0D, 7.5D, 8.5D, 4.0D, 12.0D},
            {5.0D, 11.0D, 8.5D, 9.5D, 5.0D, 11.0D},
            {6.5D, 9.5D, 9.5D, 11.5D, 6.5D, 9.5D}
    };

    private static final List<double[]> NORTH_OPEN_BOXES_PX = buildNorthOpenBoxes();
    private static final EnumMap<Direction, VoxelShape> OPEN_LID_SHAPES = buildOpenLidShapes();

    private DonabeLidHitbox() {
    }

    public static VoxelShape closedShape() {
        return CLOSED_SHAPE;
    }

    public static VoxelShape openLidShape(Direction facing) {
        Direction dir = normalizeFacing(facing);
        return OPEN_LID_SHAPES.get(dir);
    }

    public static boolean isLidHit(BlockState state, BlockPos pos, BlockHitResult hit) {
        if (state == null || pos == null || hit == null) {
            return false;
        }
        Direction facing = state.hasProperty(VesselBlock.FACING)
                ? state.getValue(VesselBlock.FACING) : Direction.NORTH;
        int sink = state.hasProperty(VesselBlock.SINK) ? state.getValue(VesselBlock.SINK) : 0;
        return isLidHit(facing, sink, pos, hit.getLocation());
    }

    public static boolean isLidHit(Direction facing, int sink, BlockPos pos, Vec3 hitLocation) {
        if (pos == null || hitLocation == null) {
            return false;
        }
        double localX = hitLocation.x - pos.getX();
        double localY = hitLocation.y - pos.getY() + sink / 16.0D;
        double localZ = hitLocation.z - pos.getZ();
        return isLidHitLocal(facing, localX, localY, localZ);
    }

    /** sink 補正済みのブロック内ローカル座標（0..1）で、開蓋中の蓋に当たったかを判定する。 */
    public static boolean isLidHitLocal(Direction facing, double localX, double localY, double localZ) {
        double px = localX * 16.0D;
        double py = localY * 16.0D;
        double pz = localZ * 16.0D;
        if (py <= POT_RIM_TOP_PX + 1.0E-4D) {
            return false;
        }
        Direction dir = normalizeFacing(facing);
        double nx;
        double nz;
        switch (dir) {
            case EAST -> {
                nx = pz;
                nz = 16.0D - px;
            }
            case SOUTH -> {
                nx = 16.0D - px;
                nz = 16.0D - pz;
            }
            case WEST -> {
                nx = 16.0D - pz;
                nz = px;
            }
            default -> {
                nx = px;
                nz = pz;
            }
        }
        for (double[] box : NORTH_OPEN_BOXES_PX) {
            if (nx >= box[0] - HIT_EPSILON_PX && nx <= box[3] + HIT_EPSILON_PX
                    && py >= box[1] - HIT_EPSILON_PX && py <= box[4] + HIT_EPSILON_PX
                    && nz >= box[2] - HIT_EPSILON_PX && nz <= box[5] + HIT_EPSILON_PX) {
                return true;
            }
        }
        return false;
    }

    private static Direction normalizeFacing(Direction facing) {
        if (facing == null || facing.getAxis().isVertical()) {
            return Direction.NORTH;
        }
        return facing;
    }

    private static EnumMap<Direction, VoxelShape> buildOpenLidShapes() {
        EnumMap<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            VoxelShape shape = Shapes.empty();
            for (double[] box : NORTH_OPEN_BOXES_PX) {
                double[] r = rotateBox(box, dir);
                shape = Shapes.or(shape, Block.box(r[0], r[1], r[2], r[3], r[4], r[5]));
            }
            shapes.put(dir, shape.optimize());
        }
        return shapes;
    }

    private static double[] rotateBox(double[] box, Direction facing) {
        double x1 = box[0];
        double z1 = box[2];
        double x2 = box[3];
        double z2 = box[5];
        double rx1;
        double rz1;
        double rx2;
        double rz2;
        switch (facing) {
            case EAST -> {
                rx1 = 16.0D - z1;
                rz1 = x1;
                rx2 = 16.0D - z2;
                rz2 = x2;
            }
            case SOUTH -> {
                rx1 = 16.0D - x1;
                rz1 = 16.0D - z1;
                rx2 = 16.0D - x2;
                rz2 = 16.0D - z2;
            }
            case WEST -> {
                rx1 = z1;
                rz1 = 16.0D - x1;
                rx2 = z2;
                rz2 = 16.0D - x2;
            }
            default -> {
                rx1 = x1;
                rz1 = z1;
                rx2 = x2;
                rz2 = z2;
            }
        }
        return new double[]{
                Math.min(rx1, rx2), box[1], Math.min(rz1, rz2),
                Math.max(rx1, rx2), box[4], Math.max(rz1, rz2)
        };
    }

    private static List<double[]> buildNorthOpenBoxes() {
        double cos = Math.cos(OPEN_ANGLE_RAD);
        double sin = Math.sin(OPEN_ANGLE_RAD);
        List<double[]> boxes = new ArrayList<>();
        for (double yLo = POT_RIM_TOP_PX; yLo < 15.1D; yLo += SLICE_STEP_PX) {
            double yHi = Math.min(15.1D, yLo + SLICE_STEP_PX);
            for (double[] cube : GEO_CUBES_PX) {
                double[] zRange = clipRotatedRectToYBand(
                        cube[2], cube[3], cube[4], cube[5], yLo, yHi, cos, sin);
                if (zRange != null && zRange[1] - zRange[0] > 1.0E-4D) {
                    boxes.add(new double[]{cube[0], yLo, zRange[0], cube[1], yHi, zRange[1]});
                }
            }
        }
        return List.copyOf(boxes);
    }

    private static double[] clipRotatedRectToYBand(double cy0, double cy1, double cz0, double cz1,
                                                   double yLo, double yHi, double cos, double sin) {
        List<double[]> poly = new ArrayList<>(6);
        poly.add(rotateYZ(cy0, cz0, cos, sin));
        poly.add(rotateYZ(cy1, cz0, cos, sin));
        poly.add(rotateYZ(cy1, cz1, cos, sin));
        poly.add(rotateYZ(cy0, cz1, cos, sin));
        poly = clipHalfPlane(poly, yLo, true);
        poly = clipHalfPlane(poly, yHi, false);
        if (poly.isEmpty()) {
            return null;
        }
        double minZ = Double.POSITIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;
        for (double[] pt : poly) {
            minZ = Math.min(minZ, pt[1]);
            maxZ = Math.max(maxZ, pt[1]);
        }
        double clampedMin = Math.max(0.0D, minZ);
        double clampedMax = Math.min(16.0D, maxZ);
        return clampedMax > clampedMin ? new double[]{clampedMin, clampedMax} : null;
    }

    private static double[] rotateYZ(double y, double z, double cos, double sin) {
        double dy = y - PIVOT_Y_PX;
        double dz = z - PIVOT_Z_PX;
        return new double[]{
                PIVOT_Y_PX + dy * cos - dz * sin,
                PIVOT_Z_PX + dy * sin + dz * cos
        };
    }

    private static List<double[]> clipHalfPlane(List<double[]> poly, double boundY, boolean keepAbove) {
        if (poly.isEmpty()) {
            return poly;
        }
        List<double[]> out = new ArrayList<>(poly.size() + 2);
        int size = poly.size();
        for (int i = 0; i < size; i++) {
            double[] a = poly.get(i);
            double[] b = poly.get((i + 1) % size);
            boolean keepA = keepAbove ? a[0] >= boundY : a[0] <= boundY;
            boolean keepB = keepAbove ? b[0] >= boundY : b[0] <= boundY;
            if (keepA && keepB) {
                out.add(b);
            } else if (keepA) {
                out.add(intersectY(a, b, boundY));
            } else if (keepB) {
                out.add(intersectY(a, b, boundY));
                out.add(b);
            }
        }
        return out;
    }

    private static double[] intersectY(double[] a, double[] b, double boundY) {
        double dy = b[0] - a[0];
        if (Math.abs(dy) < 1.0E-12D) {
            return new double[]{boundY, a[1]};
        }
        double t = (boundY - a[0]) / dy;
        return new double[]{boundY, a[1] + (b[1] - a[1]) * t};
    }
}
