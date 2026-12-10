package com.kuronami.ricetomeetyou.device;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class RecipeMatchCacheTest {

    @Test
    void sameKeyIsNotMatchedAgain() {
        RecipeMatchCache<String, String> cache = new RecipeMatchCache<>();
        AtomicInteger loads = new AtomicInteger();
        assertEquals("dish", cache.get("recipes-1", key -> {
            loads.incrementAndGet();
            return "dish";
        }));
        assertEquals("dish", cache.get("recipes-1", key -> {
            loads.incrementAndGet();
            return "changed";
        }));
        assertEquals(1, loads.get());
    }

    @Test
    void changedKeyIsMatchedAgain() {
        RecipeMatchCache<String, String> cache = new RecipeMatchCache<>();
        AtomicInteger loads = new AtomicInteger();
        cache.get("recipes-1", key -> "dish-" + loads.incrementAndGet());
        assertEquals("dish-2", cache.get("recipes-2", key -> "dish-" + loads.incrementAndGet()));
        assertEquals(2, loads.get());
    }

    @Test
    void invalidateForcesTheNextMatch() {
        RecipeMatchCache<String, String> cache = new RecipeMatchCache<>();
        AtomicInteger loads = new AtomicInteger();
        cache.get("recipes-1", key -> "dish-" + loads.incrementAndGet());
        cache.invalidate();
        assertEquals("dish-2", cache.get("recipes-1", key -> "dish-" + loads.incrementAndGet()));
        assertEquals(2, loads.get());
    }

    @Test
    void aMissIsCachedToo() {
        RecipeMatchCache<String, String> cache = new RecipeMatchCache<>();
        AtomicInteger loads = new AtomicInteger();
        assertNull(cache.get("recipes-1", key -> {
            loads.incrementAndGet();
            return null;
        }));
        assertNull(cache.get("recipes-1", key -> {
            loads.incrementAndGet();
            return "dish";
        }));
        assertEquals(1, loads.get());
    }
}
