package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

class DishCatalogTest {

    private static final Map<String, String> EFFECTS_FILE = Map.ofEntries(
            Map.entry("rice_to_meet_you:salmon_nigiri", "遡上"),
            Map.entry("rice_to_meet_you:tuna_akami_nigiri", "回遊"),
            Map.entry("rice_to_meet_you:tuna_toro_nigiri", "脂がのる"),
            Map.entry("rice_to_meet_you:sashimi", "載せた具の効果"),
            Map.entry("rice_to_meet_you:kaisendon", "載せた具の効果"),
            Map.entry("rice_to_meet_you:salt_onigiri", "清め塩"),
            Map.entry("rice_to_meet_you:salmon_onigiri", "遡上"),
            Map.entry("rice_to_meet_you:sanshoku_dango", "花見"),
            Map.entry("rice_to_meet_you:daifuku", "大福"),
            Map.entry("rice_to_meet_you:sake", "ほろ酔い"),
            Map.entry("rice_to_meet_you:matcha", "茶室"));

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
        assertEquals(16, DishCatalog.FIXED.size());
        assertTrue(DishCatalog.FIXED.contains(DishCatalog.SALMON_NIGIRI));
        assertTrue(DishCatalog.FIXED.contains(DishCatalog.MATCHA));
        assertTrue(DishCatalog.FIXED.contains(DishCatalog.SAKE));
        assertEquals("rice_to_meet_you:upstream", DishCatalog.SALMON_NIGIRI.effects().get(0));
        for (FixedDish dish : List.of(DishCatalog.TONKOTSU_RAMEN, DishCatalog.MISO_RAMEN,
                DishCatalog.SHRIMP_TEMPURA, DishCatalog.TEMPURA_DON, DishCatalog.YAKITORI_MOMO,
                DishCatalog.YAKITORI_MOMO_TARE, DishCatalog.SALT_GRILLED_SALMON)) {
            assertTrue(DishCatalog.FIXED.contains(dish));
            assertTrue(dish.effects().isEmpty(), dish.id() + " must not bind an effect yet");
        }
        assertEquals(2, DishCatalog.VARIABLE.size());
        assertTrue(DishCatalog.VARIABLE.contains(DishCatalog.SASHIMI));
        assertTrue(DishCatalog.VARIABLE.contains(DishCatalog.KAISENDON));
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

    @Test
    void effectsFileDishesAreAllInTheCatalog() {
        Set<String> ids = new HashSet<>();
        for (FixedDish dish : DishCatalog.FIXED) {
            ids.add(dish.id());
        }
        for (VariableDish dish : DishCatalog.VARIABLE) {
            ids.add(dish.id());
        }
        for (String id : EFFECTS_FILE.keySet()) {
            assertTrue(ids.contains(id), "EFFECTS_2026-11-19 の料理が定義表に無い: " + id);
        }
    }

    @Test
    void newDishesHaveEmptyEffectLists() {
        for (FixedDish dish : DishCatalog.FIXED) {
            if (dish != DishCatalog.SALMON_NIGIRI) {
                assertTrue(dish.effects().isEmpty(), dish.id() + " の効果は親が結び付ける");
            }
        }
    }

    @Test
    void tekkaDonNaming() {
        assertEquals("rice_to_meet_you:dish.kaisendon.tekka",
                KaisendonNaming.nameKey(List.of("rice_to_meet_you:tuna_akami", "rice_to_meet_you:tuna_toro")));
        assertEquals("rice_to_meet_you:dish.kaisendon.tekka",
                KaisendonNaming.nameKey(List.of("rice_to_meet_you:raw_tuna")));
        assertEquals("rice_to_meet_you:dish.kaisendon.salmon",
                KaisendonNaming.nameKey(List.of("minecraft:salmon")));
        assertEquals("rice_to_meet_you:dish.kaisendon.many",
                KaisendonNaming.nameKey(List.of("a", "b", "c")));
        assertEquals("dish.rice_to_meet_you.kaisendon.tekka",
                KaisendonNaming.translationKey("rice_to_meet_you:dish.kaisendon.tekka"));
    }
}
