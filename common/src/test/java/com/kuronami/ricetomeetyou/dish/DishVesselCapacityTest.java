package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

/** 固定料理の部品の数が、盛る器の容量を超えないこと（超えると実ゲームでは器に全部載らず作れない）。 */
class DishVesselCapacityTest {

    @Test
    void everyFixedDishFitsItsVessel() {
        List<FixedDish> dishes = new ArrayList<>(DishCatalog.FIXED);
        dishes.addAll(P3cDishes.ALL);
        dishes.addAll(P4bDishes.ALL);
        dishes.addAll(P4dDishes.ALL);
        dishes.addAll(P4eDishes.ALL);
        dishes.addAll(P5bDishes.ALL);
        dishes.addAll(P5cDishes.ALL);
        dishes.addAll(P5dDishes.ALL);
        dishes.addAll(P5eDishes.ALL);
        dishes.addAll(W020Dishes.ALL);
        dishes.addAll(W100Dishes.ALL);
        List<String> over = new ArrayList<>();
        for (FixedDish dish : dishes) {
            VesselDefinition vessel = VesselCatalog.ALL.stream()
                    .filter(v -> v.id().equals(dish.vessel()))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("unknown vessel " + dish.vessel() + " for " + dish.id()));
            if (dish.ingredients().size() > vessel.capacity()) {
                over.add(dish.id() + " " + dish.ingredients().size() + ">" + vessel.capacity());
            }
        }
        assertTrue(over.isEmpty(), "器の容量を超える料理: " + over);
    }
}
