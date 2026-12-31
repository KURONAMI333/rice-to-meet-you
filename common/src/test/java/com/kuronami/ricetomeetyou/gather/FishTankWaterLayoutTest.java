package com.kuronami.ricetomeetyou.gather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class FishTankWaterLayoutTest {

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

    private static FishTankWaterLayout.CellWater cellAt(FishTankWaterLayout.WaterVolume volume, BlockPos pos) {
        for (FishTankWaterLayout.CellWater cell : volume.cells()) {
            if (cell.pos().equals(pos)) {
                return cell;
            }
        }
        throw new AssertionError("missing cell " + pos);
    }

    @Test
    void singleBlockWaterSurfaceFollowsMillibuckets() {
        BlockPos origin = new BlockPos(0, 64, 0);
        List<BlockPos> cells = List.of(origin);

        FishTankWaterLayout.WaterVolume empty = FishTankWaterLayout.compute(cells, 0);
        assertFalse(empty.hasWater());
        assertEquals(0.0D, empty.surfaceWorldY(), 1.0E-6D);

        FishTankWaterLayout.WaterVolume half = FishTankWaterLayout.compute(cells, 500);
        assertTrue(half.hasWater());
        assertEquals(FishTankWaterLayout.SAND_TOP_Y, cellAt(half, origin).yMin(), 1.0E-5F);
        assertEquals(0.5075F, cellAt(half, origin).yMax(), 1.0E-5F);
        assertEquals(64.0D + cellAt(half, origin).yMax(), half.surfaceWorldY(), 1.0E-5D);

        FishTankWaterLayout.WaterVolume full = FishTankWaterLayout.compute(cells, 1000);
        assertEquals(FishTankWaterLayout.TOP_WATER_CAP_Y, cellAt(full, origin).yMax(), 1.0E-5F);
        assertEquals(64.0D + FishTankWaterLayout.TOP_WATER_CAP_Y, full.surfaceWorldY(), 1.0E-5D);
    }

    @Test
    void horizontalCellsShareWaterEvenly() {
        BlockPos origin = new BlockPos(0, 64, 0);
        List<BlockPos> cells = boxCells(origin, 2, 1, 2);

        FishTankWaterLayout.WaterVolume twoBuckets = FishTankWaterLayout.compute(cells, 2000);
        for (FishTankWaterLayout.CellWater cell : twoBuckets.cells()) {
            assertEquals(FishTankWaterLayout.SAND_TOP_Y + 0.5F
                    * (FishTankWaterLayout.TOP_WATER_CAP_Y - FishTankWaterLayout.SAND_TOP_Y),
                    cell.yMax(), 1.0E-5F);
            assertTrue(cell.hasWater());
        }
        float expectedTop = FishTankWaterLayout.SAND_TOP_Y + 0.5F
                * (FishTankWaterLayout.TOP_WATER_CAP_Y - FishTankWaterLayout.SAND_TOP_Y);
        assertEquals(64.0D + expectedTop, twoBuckets.surfaceWorldY(), 1.0E-5D);
        assertEquals(4, twoBuckets.swimmableCells().size());

        FishTankWaterLayout.WaterVolume fourBuckets = FishTankWaterLayout.compute(cells, 4000);
        for (FishTankWaterLayout.CellWater cell : fourBuckets.cells()) {
            assertEquals(FishTankWaterLayout.TOP_WATER_CAP_Y, cell.yMax(), 1.0E-5F);
        }
        assertEquals(64.0D + FishTankWaterLayout.TOP_WATER_CAP_Y, fourBuckets.surfaceWorldY(), 1.0E-5D);
    }

    @Test
    void verticalStackFillsBottomTierFirst() {
        BlockPos lower = new BlockPos(1, 64, 1);
        BlockPos upper = lower.above();
        List<BlockPos> cells = List.of(upper, lower);

        FishTankWaterLayout.WaterVolume oneBucket = FishTankWaterLayout.compute(cells, 1000);
        FishTankWaterLayout.CellWater lowerCell = cellAt(oneBucket, lower);
        FishTankWaterLayout.CellWater upperCell = cellAt(oneBucket, upper);
        assertEquals(FishTankWaterLayout.SAND_TOP_Y, lowerCell.yMin(), 1.0E-5F);
        assertEquals(1.0F, lowerCell.yMax(), 1.0E-5F);
        assertEquals(0.0F, upperCell.yMin(), 1.0E-5F);
        assertEquals(0.0F, upperCell.yMax(), 1.0E-5F);
        assertFalse(upperCell.hasWater());
        assertEquals(65.0D, oneBucket.surfaceWorldY(), 1.0E-5D);
        assertEquals(1, oneBucket.swimmableCells().size());

        FishTankWaterLayout.WaterVolume oneAndHalf = FishTankWaterLayout.compute(cells, 1500);
        FishTankWaterLayout.CellWater upperHalf = cellAt(oneAndHalf, upper);
        assertEquals(0.0F, upperHalf.yMin(), 1.0E-5F);
        assertEquals(0.445F, upperHalf.yMax(), 1.0E-5F);
        assertEquals(65.445D, oneAndHalf.surfaceWorldY(), 1.0E-4D);

        FishTankWaterLayout.WaterVolume twoBuckets = FishTankWaterLayout.compute(cells, 2000);
        assertEquals(FishTankWaterLayout.TOP_WATER_CAP_Y, cellAt(twoBuckets, upper).yMax(), 1.0E-5F);
        assertEquals(65.0D + FishTankWaterLayout.TOP_WATER_CAP_Y, twoBuckets.surfaceWorldY(), 1.0E-5D);
        assertEquals(2, twoBuckets.swimmableCells().size());
    }

    @Test
    void waterIsClampedToClusterCapacity() {
        BlockPos origin = new BlockPos(0, 64, 0);
        List<BlockPos> cells = boxCells(origin, 2, 1, 1);
        FishTankWaterLayout.WaterVolume over = FishTankWaterLayout.compute(cells, 9999);
        assertEquals(2000, over.waterMb());
        assertEquals(2000, over.capacityMb());
        assertEquals(FishTankWaterLayout.TOP_WATER_CAP_Y, cellAt(over, origin).yMax(), 1.0E-5F);
        FishTankWaterLayout.WaterVolume negative = FishTankWaterLayout.compute(cells, -50);
        assertEquals(0, negative.waterMb());
        assertFalse(negative.hasWater());
    }

    @Test
    void displayWaterApproachesTargetMonotonically() {
        float displayed = 0.0F;
        for (int i = 0; i < 200; i++) {
            float next = FishTankWaterLayout.stepDisplayWater(displayed, 1000.0F, 0.05F);
            assertTrue(next >= displayed);
            assertTrue(next <= 1000.0F);
            displayed = next;
        }
        assertEquals(1000.0F, displayed, 0.5F);
        assertEquals(1000.0F, FishTankWaterLayout.stepDisplayWater(Float.NaN, 1000.0F, 0.05F), 1.0E-6F);
        assertEquals(500.4F, FishTankWaterLayout.stepDisplayWater(500.0F, 500.4F, 0.05F), 1.0E-6F);
        float negativeStep = FishTankWaterLayout.stepDisplayWater(0.0F, 1000.0F, -1.0F);
        assertEquals(0.0F, negativeStep, 1.0E-6F);
        assertTrue(FishTankWaterLayout.stepDisplayWater(0.0F, 1000.0F, 0.05F) > 0.0F);

        // 満水 1000mB からの排水補間は 0.5 秒（10 × 0.05s）以内に 0 へ収束する。
        float draining = 1000.0F;
        for (int i = 0; i < 10; i++) {
            draining = FishTankWaterLayout.stepDisplayWater(draining, 0.0F, 0.05F);
        }
        assertEquals(0.0F, draining, 1.0E-6F);
    }

    @Test
    void removingSurfaceCellsDropsSwimmableCellsToRemainingWater() {
        BlockPos a = new BlockPos(0, 64, 0);
        BlockPos b = new BlockPos(1, 64, 0);
        List<BlockPos> cells = List.of(a, b);
        assertEquals(2, FishTankWaterLayout.swimmableWaterCells(cells, 2000).size());
        assertEquals(2, FishTankWaterLayout.swimmableWaterCells(cells, 1000).size());
        assertTrue(FishTankWaterLayout.swimmableWaterCells(cells, 0).isEmpty());
    }

    @Test
    void maxWaterYInBoundsRespectsRequestedRegion() {
        BlockPos lower = new BlockPos(0, 64, 0);
        BlockPos otherColumn = new BlockPos(3, 64, 0);
        List<BlockPos> cells = List.of(lower, otherColumn);
        FishTankSwimLayout.Bounds lowerOnly = new FishTankSwimLayout.Bounds(0, 0, 64, 64, 0, 0);
        assertEquals(64.5075D, FishTankWaterLayout.maxWaterYInBounds(cells, 1000, lowerOnly), 1.0E-4D);
        FishTankSwimLayout.Bounds otherOnly = new FishTankSwimLayout.Bounds(3, 3, 64, 64, 0, 0);
        assertEquals(64.89D, FishTankWaterLayout.maxWaterYInBounds(cells, 2000, otherOnly), 1.0E-4D);
        FishTankSwimLayout.Bounds empty = new FishTankSwimLayout.Bounds(9, 9, 64, 64, 0, 0);
        assertEquals(64.89D, FishTankWaterLayout.maxWaterYInBounds(cells, 2000, empty), 1.0E-4D);
        assertEquals(0.0D, FishTankWaterLayout.maxWaterYInBounds(cells, 0, empty), 1.0E-9D);
    }
}
