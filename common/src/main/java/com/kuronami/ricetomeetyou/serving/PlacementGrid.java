package com.kuronami.ricetomeetyou.serving;

public record PlacementGrid(int columns, int rows, int capacity) {

    public PlacementGrid {
        if (columns <= 0 || rows <= 0) {
            throw new IllegalArgumentException("grid dimensions must be positive");
        }
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity must not be negative");
        }
    }

    public int cellFor(float u, float v) {
        int column = Math.min(this.columns - 1, Math.max(0, (int) Math.floor(u * this.columns)));
        int row = Math.min(this.rows - 1, Math.max(0, (int) Math.floor(v * this.rows)));
        return row * this.columns + column;
    }

    public boolean accepts(int placed) {
        return placed >= 0 && placed < this.capacity;
    }

    public int totalCells() {
        return this.columns * this.rows;
    }
}
