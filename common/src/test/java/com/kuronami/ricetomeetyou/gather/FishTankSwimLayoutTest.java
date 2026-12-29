package com.kuronami.ricetomeetyou.gather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import java.util.ArrayList;
import java.util.List;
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
            float scale = FishTankSwimLayout.resolveScale(FishSizeData.DEFAULT, species, 3, 1, 2);
            assertEquals(1.0F, scale, 1.0E-5F, species + " should render at 1.0x wild size in 3x1x2 tank");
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
        List<BlockPos> cells = boxCells(origin, 3, 1, 2);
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

    @Test
    void canonicalAnchorMatchesMinimumCoordinateOnly() {
        BlockPos min = new BlockPos(10, 64, 20);
        BlockPos other = new BlockPos(11, 64, 20);
        assertTrue(min.compareTo(other) < 0);
        assertFalse(FishTankSwimLayout.isCanonicalAnchor(min, List.of()));
    }
}
