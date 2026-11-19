package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.work.HandWorkType;

class DishCatalogTest {

    @Test
    void knownEffectsValidate() {
        FixedDish dish = new FixedDish("grill", "plate", HandWorkType.TURN, List.of("salmon"), List.of("speed"));
        assertTrue(DishCatalog.validate(List.of(dish), Set.of("speed")).isEmpty());
    }

    @Test
    void unknownEffectIsReported() {
        FixedDish dish = new FixedDish("grill", "plate", HandWorkType.TURN, List.of("salmon"), List.of("missing"));
        List<String> problems = DishCatalog.validate(List.of(dish), Set.of("speed"));
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).contains("missing"));
    }

    @Test
    void missingWorkTypeIsReported() {
        FixedDish dish = new FixedDish("grill", "plate", null, List.of(), List.of());
        List<String> problems = DishCatalog.validate(List.of(dish), Set.of());
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).contains("work type"));
    }

    @Test
    void catalogIsValid() {
        assertTrue(DishCatalog.FIXED.contains(DishCatalog.SALMON_NIGIRI));
        assertTrue(DishCatalog.FIXED.contains(DishCatalog.PUFFERFISH_NIGIRI));
        assertEquals("rice_to_meet_you:upstream", DishCatalog.SALMON_NIGIRI.effects().get(0));
        assertEquals("rice_to_meet_you:poison_binder", DishCatalog.PUFFERFISH_NIGIRI.effects().get(0));
        assertTrue(DishCatalog.VARIABLE.isEmpty());
        assertTrue(DishCatalog.validate(List.of(), Set.of()).isEmpty());
    }
}
