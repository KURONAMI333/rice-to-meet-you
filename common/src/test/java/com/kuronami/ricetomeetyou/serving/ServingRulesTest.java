package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ServingRulesTest {

    @Test
    void identicalShadowMatches() {
        assertTrue(ServingRules.shadowMatches(
                List.of("tuna", "tuna", "salmon"), List.of("tuna", "tuna", "salmon")));
    }

    @Test
    void orderDoesNotMatter() {
        assertTrue(ServingRules.shadowMatches(
                List.of("tuna", "salmon"), List.of("salmon", "tuna")));
    }

    @Test
    void countMismatchFails() {
        assertFalse(ServingRules.shadowMatches(
                List.of("tuna", "tuna"), List.of("tuna")));
    }

    @Test
    void wrongIngredientFails() {
        assertFalse(ServingRules.shadowMatches(
                List.of("tuna", "salmon"), List.of("tuna", "unknown_fish")));
    }

    @Test
    void extraIngredientFails() {
        assertFalse(ServingRules.shadowMatches(
                List.of("tuna"), List.of("tuna", "salmon")));
    }

    @Test
    void emptyShadowMatchesEmptyPlacement() {
        assertTrue(ServingRules.shadowMatches(List.of(), List.of()));
    }
}
