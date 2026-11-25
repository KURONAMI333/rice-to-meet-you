package com.kuronami.ricetomeetyou.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class WeakCacheTest {

    @Test
    void sameKeyReturnsSameInstance() {
        WeakCache<Object, Object> cache = new WeakCache<>();
        Object key = new Object();
        Object value = cache.get(key, ignored -> new Object());
        assertSame(value, cache.get(key, ignored -> new Object()));
        assertEquals(1, cache.size());
    }

    @Test
    void differentKeysGetDifferentInstances() {
        WeakCache<Object, Object> cache = new WeakCache<>();
        Object first = cache.get(new Object(), ignored -> new Object());
        Object second = cache.get(new Object(), ignored -> new Object());
        assertNotSame(first, second);
        assertEquals(2, cache.size());
    }
}
