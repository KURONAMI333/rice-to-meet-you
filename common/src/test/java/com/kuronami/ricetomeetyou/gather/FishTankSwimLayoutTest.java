package com.kuronami.ricetomeetyou.gather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class FishTankSwimLayoutTest {

    private static List<BlockPos> boxCells(BlockPos origin, int spanX, int spanY, int spanZ) {
        List<BlockPos> cells = new ArrayList<>(spanX * spanY * spanZ);
        for (int dy = 0; dy < spanY; dy++) {
            for (int dz = 0; dz < spanZ; dz++) {
                for (int dx = 0; dx < spanX; dx++) {
                    cells.add(origin.offset(dx, dy, dz));
                }
            }
        }
        return cells;
    }

    @Test
    void connectedTankRendersAllSpeciesAtFullWildScale() {
        for (FishSpecies species : FishSpecies.values()) {
            float scale = FishTankSwimLayout.resolveScale(FishSizeData.DEFAULT, species, 4, 2, 3);
            assertEquals(1.0F, scale, 1.0E-5F, species + " should render at 1.0x wild size in 4x2x3 tank");
        }
    }

    @Test
    void twoByOneByTwoFullTankKeepsFishSeparatedAndAppropriatelyScaled() {
        BlockPos origin = new BlockPos(10, 64, 20);
        List<BlockPos> cells = boxCells(origin, 2, 1, 2);
        FishTankWaterLayout.WaterVolume volume = FishTankWaterLayout.compute(cells, 4000);
        FishTankSwimLayout.Bounds bounds = FishTankSwimLayout.swimBoundsOfPositions(volume.swimmableCells());
        double surface = volume.surfaceWorldY();

        FishSpecies[] pair = {FishSpecies.TUNA, FishSpecies.SEA_BREAM};
        for (int t = 0; t <= 600; t += 2) {
            FishTankSwimLayout.SwimPose tuna = FishTankSwimLayout.computePose(
                    0, 2, t, pair[0], FishSizeData.DEFAULT, origin, bounds, surface);
            FishTankSwimLayout.SwimPose bream = FishTankSwimLayout.computePose(
                    1, 2, t, pair[1], FishSizeData.DEFAULT, origin, bounds, surface);

            assertTrue(tuna.scale() <= 0.75F, "tuna scale too large in 2x1x2: " + tuna.scale());
            assertTrue(bream.scale() <= 0.75F, "sea_bream scale too large in 2x1x2: " + bream.scale());

            FishTankSwimLayout.SwimPose[] poses = {tuna, bream};
            for (int i = 0; i < 2; i++) {
                FishSpecies sp = pair[i];
                FishTankSwimLayout.SwimPose pose = poses[i];
                double halfLen = FishTankSwimLayout.halfLength(sp) * pose.scale();
                double halfWid = FishTankSwimLayout.halfWidth(sp) * pose.scale();
                double sinY = Math.abs(Math.sin(pose.yaw()));
                double cosY = Math.abs(Math.cos(pose.yaw()));
                double extX = (halfLen * sinY) + (halfWid * cosY);
                double extZ = (halfLen * cosY) + (halfWid * sinY);
                assertTrue(pose.x() - extX >= FishTankSwimLayout.WALL_MARGIN - 1.0E-4D);
                assertTrue(pose.x() + extX <= 2.0D - FishTankSwimLayout.WALL_MARGIN + 1.0E-4D);
                assertTrue(pose.z() - extZ >= FishTankSwimLayout.WALL_MARGIN - 1.0E-4D);
                assertTrue(pose.z() + extZ <= 2.0D - FishTankSwimLayout.WALL_MARGIN + 1.0E-4D);
                double bottomY = pose.y() - FishTankSwimLayout.bottomExtent(sp) * pose.scale();
                double topY = origin.getY() + pose.y() + FishTankSwimLayout.topExtent(sp) * pose.scale();
                assertTrue(bottomY >= FishTankWaterLayout.SAND_TOP_Y - 1.0E-4D);
                assertTrue(topY <= surface + 1.0E-4D);
            }

            double dist = Math.hypot(tuna.x() - bream.x(), tuna.z() - bream.z());
            assertTrue(dist >= 0.55D,
                    "tuna and sea_bream collided in 2x1x2 at t=" + t + ": dist=" + dist);
        }
    }

    @Test
    void allSpeciesStayStrictlyInsideTankWallsAndWaterBandAcrossAllShapesAndTicks() {
        BlockPos origin = new BlockPos(10, 64, 20);
        int[][] shapes = {{1, 1, 1}, {3, 1, 1}, {3, 1, 2}, {4, 2, 3}};
        for (int[] dim : shapes) {
            int sx = dim[0], sy = dim[1], sz = dim[2];
            List<BlockPos> cells = boxCells(origin, sx, sy, sz);
            FishSpecies[] all = FishSpecies.values();
            for (int i = 0; i < all.length; i++) {
                FishSpecies species = all[i];
                for (int t = 0; t <= 600; t += 3) {
                    FishTankSwimLayout.SwimPose pose = FishTankSwimLayout.computePose(
                            i, all.length, t, species, FishSizeData.DEFAULT, origin, cells);
                    double halfLen = FishTankSwimLayout.halfLength(species) * pose.scale();
                    double halfWid = FishTankSwimLayout.halfWidth(species) * pose.scale();
                    double sinY = Math.abs(Math.sin(pose.yaw()));
                    double cosY = Math.abs(Math.cos(pose.yaw()));
                    double extX = (halfLen * sinY) + (halfWid * cosY);
                    double extZ = (halfLen * cosY) + (halfWid * sinY);

                    // ガラス内壁（WALL_MARGIN = 0.11）より 1px も外へ突き抜けない
                    assertTrue(pose.x() - extX >= FishTankSwimLayout.WALL_MARGIN - 1.0E-4D,
                            species + " clipped -X wall in " + sx + "x" + sy + "x" + sz + " at t=" + t
                                    + ": x=" + pose.x() + " extX=" + extX);
                    assertTrue(pose.x() + extX <= sx - FishTankSwimLayout.WALL_MARGIN + 1.0E-4D,
                            species + " clipped +X wall in " + sx + "x" + sy + "x" + sz + " at t=" + t
                                    + ": x=" + pose.x() + " extX=" + extX);
                    assertTrue(pose.z() - extZ >= FishTankSwimLayout.WALL_MARGIN - 1.0E-4D,
                            species + " clipped -Z wall in " + sx + "x" + sy + "x" + sz + " at t=" + t
                                    + ": z=" + pose.z() + " extZ=" + extZ);
                    assertTrue(pose.z() + extZ <= sz - FishTankSwimLayout.WALL_MARGIN + 1.0E-4D,
                            species + " clipped +Z wall in " + sx + "x" + sy + "x" + sz + " at t=" + t
                                    + ": z=" + pose.z() + " extZ=" + extZ);

                    // 底砂・3D川石（0.16）へのめり込みゼロ、かつ水面（sy - 1 + 0.89）を突き破らない
                    double bottomY = pose.y() - FishTankSwimLayout.bottomExtent(species) * pose.scale();
                    double topY = pose.y() + FishTankSwimLayout.topExtent(species) * pose.scale();
                    assertTrue(bottomY >= 0.20D,
                            species + " clipped seabed sand/pebbles in " + sx + "x" + sy + "x" + sz
                                    + " at t=" + t + ": bottomY=" + bottomY);
                    assertTrue(topY <= (sy - 1) + 0.895D,
                            species + " poked above water surface in " + sx + "x" + sy + "x" + sz
                                    + " at t=" + t + ": topY=" + topY);
                }
            }
        }
    }

    @Test
    void fishSwimsAcrossFullClusterLengthInMultiBlockTank() {
        BlockPos origin = new BlockPos(10, 64, 20);
        List<BlockPos> cells = boxCells(origin, 4, 2, 3);
        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        for (int t = 0; t < 400; t += 4) {
            FishTankSwimLayout.SwimPose pose = FishTankSwimLayout.computePose(
                    0, 4, t, FishSpecies.SEA_BREAM, FishSizeData.DEFAULT, origin, cells);
            assertEquals(1.0F, pose.scale(), 1.0E-5F);
            minX = Math.min(minX, pose.x());
            maxX = Math.max(maxX, pose.x());
        }
        assertTrue((maxX - minX) > 1.0D, "fish should traverse across connected X width: " + (maxX - minX));
    }

    private static List<BlockPos> cells(BlockPos origin, int[][] offsets) {
        List<BlockPos> cells = new ArrayList<>(offsets.length);
        for (int[] offset : offsets) {
            cells.add(origin.offset(offset[0], offset[1], offset[2]));
        }
        return cells;
    }

    private static long cellKey(int x, int y, int z) {
        return ((long) (x & 0xFFFF) << 32) | ((long) (y & 0xFFFF) << 16) | (z & 0xFFFF);
    }

    private static void assertCenterlineInsideWaterCells(String label, BlockPos origin, List<BlockPos> waterCells) {
        Set<Long> keys = new HashSet<>();
        for (BlockPos p : waterCells) {
            keys.add(cellKey(p.getX() - origin.getX(), p.getY() - origin.getY(), p.getZ() - origin.getZ()));
        }
        FishSpecies[] all = FishSpecies.values();
        for (int i = 0; i < all.length; i++) {
            FishSpecies species = all[i];
            for (int t = 0; t <= 6000; t += 5) {
                FishTankSwimLayout.SwimPose pose = FishTankSwimLayout.computePose(
                        i, all.length, t, species, FishSizeData.DEFAULT, origin, waterCells);
                double halfLen = FishTankSwimLayout.halfLength(species) * pose.scale();
                double dirX = -Math.sin(pose.yaw());
                double dirZ = -Math.cos(pose.yaw());
                double[][] points = {
                        {pose.x(), pose.y(), pose.z()},
                        {pose.x() + dirX * halfLen, pose.y(), pose.z() + dirZ * halfLen},
                        {pose.x() - dirX * halfLen, pose.y(), pose.z() - dirZ * halfLen}
                };
                String[] names = {"center", "head", "tail"};
                for (int p = 0; p < points.length; p++) {
                    double lx = points[p][0];
                    double ly = points[p][1];
                    double lz = points[p][2];
                    int cx = (int) Math.floor(lx);
                    int cy = (int) Math.floor(ly);
                    int cz = (int) Math.floor(lz);
                    assertTrue(keys.contains(cellKey(cx, cy, cz)),
                            label + " " + species + " t=" + t + " " + names[p]
                                    + " outside water cells at (" + lx + ", " + ly + ", " + lz + ") cell=("
                                    + cx + ", " + cy + ", " + cz + ")");
                }
            }
        }
    }

    @Test
    void nonRectangularTanksKeepEntireFishCenterlineInsideWaterCells() {
        BlockPos origin = new BlockPos(10, 64, 20);
        assertCenterlineInsideWaterCells("L3", origin, cells(origin, new int[][]{
                {0, 0, 0}, {1, 0, 0}, {0, 0, 1}}));
        assertCenterlineInsideWaterCells("L5", origin, cells(origin, new int[][]{
                {0, 0, 0}, {1, 0, 0}, {2, 0, 0}, {0, 0, 1}, {0, 0, 2}}));
        assertCenterlineInsideWaterCells("step", origin, cells(origin, new int[][]{
                {0, 0, 0}, {1, 0, 0}, {2, 0, 0}, {2, 1, 0}}));
        assertCenterlineInsideWaterCells("hollow3x3", origin, cells(origin, new int[][]{
                {0, 0, 0}, {1, 0, 0}, {2, 0, 0},
                {0, 0, 1}, {2, 0, 1},
                {0, 0, 2}, {1, 0, 2}, {2, 0, 2}}));
        assertCenterlineInsideWaterCells("partial2x1x2", origin, cells(origin, new int[][]{
                {0, 0, 0}, {1, 0, 0}, {1, 0, 1}}));
    }

    @Test
    void swimBoundsOfPrefersLargestInscribedBoxWithDeterministicTieBreak() {
        BlockPos origin = new BlockPos(10, 64, 20);
        List<int[]> l3 = new ArrayList<>();
        for (BlockPos p : cells(origin, new int[][]{{0, 0, 0}, {1, 0, 0}, {0, 0, 1}})) {
            l3.add(new int[]{p.getX(), p.getY(), p.getZ()});
        }
        assertEquals(new FishTankSwimLayout.Bounds(10, 11, 64, 64, 20, 20),
                FishTankSwimLayout.swimBoundsOf(l3));
        List<int[]> box = new ArrayList<>();
        for (BlockPos p : boxCells(origin, 3, 1, 2)) {
            box.add(new int[]{p.getX(), p.getY(), p.getZ()});
        }
        assertEquals(new FishTankSwimLayout.Bounds(10, 12, 64, 64, 20, 21),
                FishTankSwimLayout.swimBoundsOf(box));
    }

    @Test
    void canonicalAnchorMatchesMinimumCoordinateOnly() {
        BlockPos min = new BlockPos(10, 64, 20);
        BlockPos other = new BlockPos(11, 64, 20);
        assertTrue(min.compareTo(other) < 0);
        assertFalse(FishTankSwimLayout.isCanonicalAnchor(min, List.of()));
    }

    @Test
    void shallowWaterKeepsFishBelowCurrentSurface() {
        BlockPos origin = new BlockPos(10, 64, 20);
        for (int[] dim : new int[][]{{1, 1, 1}, {3, 1, 2}, {4, 2, 3}}) {
            List<BlockPos> cells = boxCells(origin, dim[0], dim[1], dim[2]);
            FishSpecies[] all = FishSpecies.values();
            for (int mb : new int[]{250, 500, 750, 1000}) {
                FishTankWaterLayout.WaterVolume volume = FishTankWaterLayout.compute(cells, mb);
                double surface = volume.surfaceWorldY();
                List<BlockPos> swimmable = volume.swimmableCells();
                for (int i = 0; i < all.length; i++) {
                    FishSpecies species = all[i];
                    FishTankSwimLayout.Bounds bounds = FishTankSwimLayout.swimBoundsOfPositions(swimmable);
                    for (int t = 0; t <= 300; t += 30) {
                        FishTankSwimLayout.SwimPose pose = FishTankSwimLayout.computePose(
                                i, all.length, t, species, FishSizeData.DEFAULT, origin, bounds, surface);
                        assertTrue(Double.isFinite(pose.x()) && Double.isFinite(pose.y()) && Double.isFinite(pose.z()));
                        double topY = origin.getY() + pose.y() + FishTankSwimLayout.topExtent(species) * pose.scale();
                        assertTrue(topY <= surface + 1.0E-4D,
                                species + " poked above surface " + surface + " in " + dim[0] + "x" + dim[1] + "x"
                                        + dim[2] + " mb=" + mb + " t=" + t + ": topY=" + topY);
                        double cellMax = bounds.maxY() + 1 - origin.getY();
                        assertTrue(pose.y() <= cellMax + 1.0E-4D);
                    }
                }
            }
        }
    }

    @Test
    void twoTierTankLetsFishCruiseThroughVerticalSpace() {
        BlockPos origin = new BlockPos(10, 64, 20);
        List<BlockPos> cells = boxCells(origin, 4, 2, 3);
        FishTankWaterLayout.WaterVolume volume = FishTankWaterLayout.compute(cells, 24000);
        assertEquals(24000, volume.waterMb());
        List<BlockPos> swimmable = volume.swimmableCells();
        assertEquals(24, swimmable.size());
        FishTankSwimLayout.Bounds bounds = FishTankSwimLayout.swimBoundsOfPositions(swimmable);
        assertEquals(bounds, FishTankSwimLayout.swimBoundsOfPositions(cells));
        FishSpecies species = FishSpecies.TUNA;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (int index = 0; index < 8; index++) {
            for (int t = 0; t <= 300; t += 30) {
                FishTankSwimLayout.SwimPose pose = FishTankSwimLayout.computePose(
                        index, 8, t, species, FishSizeData.DEFAULT, origin, bounds, volume.surfaceWorldY());
                double bottomY = origin.getY() + pose.y()
                        - FishTankSwimLayout.bottomExtent(species) * pose.scale();
                double topY = origin.getY() + pose.y()
                        + FishTankSwimLayout.topExtent(species) * pose.scale();
                assertTrue(bottomY >= 0.125D, "fish dipped below sand: " + bottomY);
                assertTrue(topY <= volume.surfaceWorldY() + 1.0E-4D, "fish rose above water: " + topY);
                minY = Math.min(minY, pose.y());
                maxY = Math.max(maxY, pose.y());
            }
        }
        assertTrue(maxY - minY > 0.5D, "two-tier fish should spread vertically, span=" + (maxY - minY));
    }

    @Test
    void wideShallowTanksKeepWaterVisibleAndFishAboveSand() {
        BlockPos origin = new BlockPos(10, 64, 20);
        int[][] wideDims = {{4, 1, 3}, {4, 1, 4}, {5, 1, 5}, {6, 1, 5}, {8, 1, 8}};
        FishSpecies[] all = FishSpecies.values();
        for (int[] dim : wideDims) {
            List<BlockPos> cells = boxCells(origin, dim[0], dim[1], dim[2]);
            FishTankWaterLayout.WaterVolume volume = FishTankWaterLayout.compute(cells, 1000);
            List<BlockPos> swimmable = volume.swimmableCells();
            assertEquals(cells.size(), swimmable.size(),
                    dim[0] + "x" + dim[2] + " with 1000mB must remain visible water");
            FishTankSwimLayout.Bounds bounds = FishTankSwimLayout.swimBoundsOfPositions(swimmable);
            double surface = volume.surfaceWorldY();
            for (int i = 0; i < all.length; i++) {
                FishSpecies species = all[i];
                for (int t = 0; t <= 120; t += 40) {
                    FishTankSwimLayout.SwimPose pose = FishTankSwimLayout.computePose(
                            i, all.length, t, species, FishSizeData.DEFAULT, origin, bounds, surface);
                    double bottomY = pose.y() - FishTankSwimLayout.bottomExtent(species) * pose.scale();
                    double topY = origin.getY() + pose.y()
                            + FishTankSwimLayout.topExtent(species) * pose.scale();
                    assertTrue(bottomY >= FishTankWaterLayout.SAND_TOP_Y - 1.0E-4D,
                            species + " clipped sand in " + dim[0] + "x" + dim[2] + ": bottomY=" + bottomY);
                    assertTrue(topY <= surface + 1.0E-4D,
                            species + " poked surface in " + dim[0] + "x" + dim[2] + ": topY=" + topY
                                    + " surface=" + surface);
                }
            }
        }
    }

    @Test
    void waterMbCapacityMatches250MbPerFish() {
        assertEquals(0, FishTankRules.capacityForWaterMb(0));
        assertEquals(0, FishTankRules.capacityForWaterMb(249));
        assertEquals(1, FishTankRules.capacityForWaterMb(250));
        assertEquals(2, FishTankRules.capacityForWaterMb(500));
        assertEquals(4, FishTankRules.capacityForWaterMb(1000));
        assertEquals(5, FishTankRules.capacityForWaterMb(1250));
    }
}
