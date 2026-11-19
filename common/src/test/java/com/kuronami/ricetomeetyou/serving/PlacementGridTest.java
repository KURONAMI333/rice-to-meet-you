package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlacementGridTest {

    @Test
    void hitPositionRoundsToCell() {
        PlacementGrid grid = new PlacementGrid(3, 2, 4);
        assertEquals(0, grid.cellFor(0.0f, 0.0f));
        assertEquals(2, grid.cellFor(0.99f, 0.0f));
        assertEquals(3, grid.cellFor(0.0f, 0.51f));
        assertEquals(5, grid.cellFor(0.9f, 0.9f));
    }

    @Test
    void outOfRangeHitClampsToEdgeCell() {
        PlacementGrid grid = new PlacementGrid(3, 2, 4);
        assertEquals(0, grid.cellFor(-1.0f, -1.0f));
        assertEquals(5, grid.cellFor(2.0f, 2.0f));
    }

    @Test
    void capacityLimitsPlacedItems() {
        PlacementGrid grid = new PlacementGrid(3, 3, 2);
        assertTrue(grid.accepts(0));
        assertTrue(grid.accepts(1));
        assertFalse(grid.accepts(2));
        assertFalse(grid.accepts(3));
    }

    @Test
    void totalCellsIsColumnsTimesRows() {
        assertEquals(9, new PlacementGrid(3, 3, 9).totalCells());
    }

    @Test
    void invalidDimensionsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new PlacementGrid(0, 2, 4));
        assertThrows(IllegalArgumentException.class, () -> new PlacementGrid(2, 0, 4));
        assertThrows(IllegalArgumentException.class, () -> new PlacementGrid(2, 2, -1));
    }
}
