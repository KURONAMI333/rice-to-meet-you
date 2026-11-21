package com.kuronami.ricetomeetyou.serving;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.VariableDish;

public final class VesselCatalog {

    public static final VesselDefinition SUSHI_GETA = define("sushi_geta", 3, 3, 1,
            new VesselShape(1, 0, 4, 15, 3, 12, 3.0D / 16.0D, 3, 8, 13, 8));
    public static final VesselDefinition PLATE = define("plate", 8, 4, 2,
            new VesselShape(1, 0, 2, 15, 3, 14, 3.0D / 16.0D, 3, 4, 13, 12));
    public static final VesselDefinition DONBURI = define("donburi", 6, 3, 3,
            new VesselShape(2, 0, 2, 14, 7, 14, 5.0D / 16.0D, 4, 4, 12, 12));
    public static final VesselDefinition CHAWAN = define("chawan", 3, 2, 2,
            new VesselShape(4, 0, 4, 12, 6, 12, 3.0D / 16.0D, 6, 6, 10, 10));
    public static final VesselDefinition ISSHOBIN = define("isshobin", 1, 1, 1,
            new VesselShape(6, 0, 3, 10, 16, 7, 0, 8, 12, 8, 12));

    public static final List<VesselDefinition> ALL =
            List.of(SUSHI_GETA, PLATE, DONBURI, CHAWAN, ISSHOBIN);

    private VesselCatalog() {
    }

    private static VesselDefinition define(String id, int capacity, int columns, int rows, VesselShape shape) {
        return new VesselDefinition(id, capacity, columns, rows, List.of(), "", liveMenu(id), shape);
    }

    private static List<String> liveMenu(String vesselId) {
        return new AbstractList<>() {
            @Override
            public String get(int index) {
                return menuFor(vesselId, DishCatalog.FIXED, DishCatalog.VARIABLE).get(index);
            }

            @Override
            public int size() {
                return menuFor(vesselId, DishCatalog.FIXED, DishCatalog.VARIABLE).size();
            }
        };
    }

    public static List<String> menuFor(String vesselId, List<FixedDish> fixed, List<VariableDish> variable) {
        List<String> result = new ArrayList<>();
        for (FixedDish dish : fixed) {
            if (dish.vessel().equals(vesselId)) {
                result.add(dish.id());
            }
        }
        for (VariableDish dish : variable) {
            if (dish.vessel().equals(vesselId)) {
                result.add(dish.id());
            }
        }
        return List.copyOf(result);
    }

    public static List<String> menuFor(VesselDefinition definition) {
        return menuFor(definition.id(), DishCatalog.FIXED, DishCatalog.VARIABLE);
    }

    public static VesselDefinition byId(String id) {
        for (VesselDefinition definition : ALL) {
            if (definition.id().equals(id)) {
                return definition;
            }
        }
        return null;
    }
}
