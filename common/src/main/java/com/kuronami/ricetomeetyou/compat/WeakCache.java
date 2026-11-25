package com.kuronami.ricetomeetyou.compat;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import java.util.function.Function;

/** One shared instance per still-reachable key. Used where a capability lookup may be called
 * repeatedly for the same block entity within one transaction. */
public final class WeakCache<K, V> {

    private final WeakHashMap<K, WeakReference<V>> entries = new WeakHashMap<>();

    public synchronized V get(K key, Function<K, V> factory) {
        WeakReference<V> ref = this.entries.get(key);
        V value = ref == null ? null : ref.get();
        if (value == null) {
            value = factory.apply(key);
            this.entries.put(key, new WeakReference<>(value));
        }
        return value;
    }

    public synchronized int size() {
        return this.entries.size();
    }
}
