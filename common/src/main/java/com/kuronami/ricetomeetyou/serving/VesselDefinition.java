package com.kuronami.ricetomeetyou.serving;

import java.util.List;

public record VesselDefinition(String id, int capacity, int columns, int rows,
                               List<String> shadow, String dishId) {

    public VesselDefinition {
        shadow = List.copyOf(shadow);
    }

    public PlacementGrid grid() {
        return new PlacementGrid(this.columns, this.rows, this.capacity);
    }
}
