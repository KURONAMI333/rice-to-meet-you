package com.kuronami.ricetomeetyou.gather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import java.util.List;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class FishTankSwimLayoutTest {

    @Test
    void connectedTankRendersAllSpeciesAtFullWildScale() {
        for (FishSpecies species : FishSpecies.values()) {
            float scale = FishTankSwimLayout.resolveScale(FishSizeData.DEFAULT, species, 3, 1, 2);
            assertEquals(1.0F, scale, 1.0E-5F, species + " should render at 1.0x wild size in 3x1x2 tank");
        }
    }

    @Test
    void singleBlockTankClampsScaleSafelyAboveMinimum() {
        float bream = FishTankSwimLayout.resolveScale(FishSizeData.DEFAULT, FishSpecies.SEA_BREAM, 1, 1, 1);
        float tuna = FishTankSwimLayout.resolveScale(FishSizeData.DEFAULT, FishSpecies.TUNA, 1, 1, 1);
        assertTrue(bream > 0.65F && bream <= 1.0F, "sea bream in 1x1 should be visibly large yet fit: " + bream);
        assertTrue(tuna >= 0.45F && tuna < 0.70F, "tuna in 1x1 should safely clamp inside glass: " + tuna);
    }

    @Test
    void fishSwimsAcrossFullClusterAndFacesForward() {
        BlockPos origin = new BlockPos(10, 64, 20);
        List<BlockPos> cells = List.of(
                origin, origin.east(), origin.east(2),
                origin.south(), origin.south().east(), origin.south().east(2));
        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;
        for (int t = 0; t < 400; t += 4) {
            FishTankSwimLayout.SwimPose pose = FishTankSwimLayout.computePose(
                    0, 4, t, FishSpecies.SEA_BREAM, FishSizeData.DEFAULT, origin, cells);
            assertEquals(1.0F, pose.scale(), 1.0E-5F);
            assertTrue(pose.y() >= 0.39D && pose.y() <= 0.53D, "y inside water band: " + pose.y());
            assertTrue(pose.x() > 0.25D && pose.x() < 2.75D, "x inside 3-wide tank: " + pose.x());
            assertTrue(pose.z() > 0.25D && pose.z() < 1.75D, "z inside 2-deep tank: " + pose.z());
            minX = Math.min(minX, pose.x());
            maxX = Math.max(maxX, pose.x());
            minZ = Math.min(minZ, pose.z());
            maxZ = Math.max(maxZ, pose.z());
        }
        assertTrue((maxX - minX) > 1.2D, "fish should traverse multiple blocks across X: " + (maxX - minX));
        assertTrue((maxZ - minZ) > 0.5D, "fish should traverse across Z: " + (maxZ - minZ));
    }

    @Test
    void canonicalAnchorMatchesMinimumCoordinateOnly() {
        BlockPos min = new BlockPos(10, 64, 20);
        BlockPos other = new BlockPos(11, 64, 20);
        assertTrue(min.compareTo(other) < 0);
        assertTrue(FishTankSwimLayout.isCanonicalAnchor(min, List.of()) == false);
    }
}
