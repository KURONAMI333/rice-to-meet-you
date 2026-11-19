package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.effect.EffectIds;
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
        assertTrue(DishCatalog.FIXED.size() >= 9);
        assertTrue(DishCatalog.FIXED.contains(DishCatalog.SALMON_NIGIRI));
        assertTrue(DishCatalog.FIXED.contains(DishCatalog.MATCHA));
        assertEquals("rice_to_meet_you:upstream", DishCatalog.SALMON_NIGIRI.effects().get(0));
        for (FixedDish dish : List.of(DishCatalog.TONKOTSU_RAMEN, DishCatalog.MISO_RAMEN,
                DishCatalog.SHRIMP_TEMPURA, DishCatalog.TEMPURA_DON, DishCatalog.YAKITORI_MOMO,
                DishCatalog.YAKITORI_MOMO_TARE, DishCatalog.SALT_GRILLED_SALMON)) {
            assertTrue(DishCatalog.FIXED.contains(dish));
            assertTrue(dish.effects().isEmpty(), dish.id() + " must not bind an effect yet");
        }
        assertTrue(DishCatalog.VARIABLE.isEmpty());
        assertTrue(DishCatalog.validate(List.of(), Set.of()).isEmpty());
    }

    @Test
    void handWorkTypesMatchTheDeviceKinds() {
        assertEquals(com.kuronami.ricetomeetyou.work.HandWorkType.LIFT,
                DishCatalog.TONKOTSU_RAMEN.workType());
        assertEquals(com.kuronami.ricetomeetyou.work.HandWorkType.LIFT,
                DishCatalog.MISO_RAMEN.workType());
        assertEquals(com.kuronami.ricetomeetyou.work.HandWorkType.LIFT,
                DishCatalog.SHRIMP_TEMPURA.workType());
        assertEquals(com.kuronami.ricetomeetyou.work.HandWorkType.TURN,
                DishCatalog.YAKITORI_MOMO.workType());
        assertEquals(com.kuronami.ricetomeetyou.work.HandWorkType.TURN,
                DishCatalog.SALT_GRILLED_SALMON.workType());
    }

    @Test
    void shippingCatalogHasOnlyShippingEffectIds() {
        Set<String> effectIds = new HashSet<>();
        for (FixedDish dish : DishCatalog.FIXED) {
            effectIds.addAll(dish.effects());
        }
        assertEquals(Set.of(EffectIds.UPSTREAM), effectIds);
    }
}
