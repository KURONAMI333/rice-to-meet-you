package com.kuronami.ricetomeetyou.serving;

import java.util.List;
import java.util.Objects;

public record VesselDefinition(String id, int capacity, int columns, int rows,
                               List<String> shadow, String dishId, List<String> menu,
                               VesselShape shape) {

    public VesselDefinition(String id, int capacity, int columns, int rows,
                            List<String> shadow, String dishId, VesselShape shape) {
        this(id, capacity, columns, rows, shadow, dishId, List.of(), shape);
    }

    public VesselDefinition(String id, int capacity, int columns, int rows,
                            List<String> shadow, String dishId) {
        this(id, capacity, columns, rows, shadow, dishId, List.of(), VesselShape.full());
    }

    public VesselDefinition {
        shadow = List.copyOf(shadow);
        menu = Objects.requireNonNull(menu);
        shape = Objects.requireNonNull(shape);
    }

    public PlacementGrid grid() {
        return new PlacementGrid(this.columns, this.rows, this.capacity);
    }
}
