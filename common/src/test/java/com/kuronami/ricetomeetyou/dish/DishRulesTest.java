package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class DishRulesTest {

    private static final VariableDish KAISENDON = new VariableDish("kaisendon", "bowl", List.of(
            new NamingRule(List.of("tuna"), "tekkadon"),
            new NamingRule(List.of("salmon"), "shakedon")));

    @Test
    void singleTunaNamesTekkadon() {
        assertEquals("tekkadon", DishRules.nameFor(KAISENDON, List.of("tuna")));
    }

    @Test
    void unmatchedIngredientsFallBackToDishId() {
        assertEquals("kaisendon", DishRules.nameFor(KAISENDON, List.of("tuna", "salmon")));
    }

    @Test
    void mostSpecificRuleWins() {
        VariableDish dish = new VariableDish("don", "bowl", List.of(
                new NamingRule(List.of("tuna"), "tekka"),
                new NamingRule(List.of("tuna", "tuna"), "double_tekka")));
        assertEquals("double_tekka", DishRules.nameFor(dish, List.of("tuna", "tuna")));
    }

    @Test
    void twoIngredientsShareTheBaseDuration() {
        List<EffectApplication> effects = DishRules.effectsFor(
                List.of("tuna", "salmon"), Map.of("tuna", "speed", "salmon", "luck"), 600);
        assertEquals(2, effects.size());
        assertEquals(new EffectApplication("speed", 300), effects.get(0));
        assertEquals(new EffectApplication("luck", 300), effects.get(1));
    }

    @Test
    void unknownIngredientHasNoEffectButStillShortensDuration() {
        List<EffectApplication> effects = DishRules.effectsFor(
                List.of("tuna", "other_mod_fish"), Map.of("tuna", "speed"), 600);
        assertEquals(1, effects.size());
        assertEquals(new EffectApplication("speed", 300), effects.get(0));
    }

    @Test
    void emptyIngredientsProduceNoEffects() {
        assertTrue(DishRules.effectsFor(List.of(), Map.of("tuna", "speed"), 600).isEmpty());
    }

    @Test
    void durationNeverDropsBelowOneTick() {
        List<EffectApplication> effects = DishRules.effectsFor(
                List.of("tuna", "salmon", "cod"), Map.of("tuna", "speed"), 2);
        assertEquals(1, effects.get(0).durationTicks());
    }
}
