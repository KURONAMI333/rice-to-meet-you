package com.kuronami.ricetomeetyou.serving;

import java.util.List;

public record VesselDefinition(String id, int capacity, int columns, int rows,
                               List<String> shadow, String dishId, List<String> menu) {

    public VesselDefinition(String id, int capacity, int columns, int rows,
                            List<String> shadow, String dishId) {
        this(id, capacity, columns, rows, shadow, dishId, List.of());
    }

    public VesselDefinition {
        shadow = List.copyOf(shadow);
        menu = java.util.Objects.requireNonNull(menu);
    }

    public PlacementGrid grid() {
        return new PlacementGrid(this.columns, this.rows, this.capacity);
    }
}
