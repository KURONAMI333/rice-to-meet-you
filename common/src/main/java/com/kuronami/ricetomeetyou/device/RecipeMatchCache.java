package com.kuronami.ricetomeetyou.device;

import java.util.Objects;
import java.util.function.Function;

/**
 * 直前の照合キーと結果を覚える小さなキャッシュ。器具のレシピ照合が毎 tick 走るので、
 * キー（レシピ一覧の世代）が同じ間は引き直さない。入力が変わった時は呼び出し側が
 * {@link #invalidate()} で捨てる。スレッド安全ではない（BlockEntity はサーバースレッドで動く）。
 */
final class RecipeMatchCache<K, V> {

    private boolean valid;
    private K key;
    private V value;

    V get(K key, Function<K, V> loader) {
        if (this.valid && Objects.equals(this.key, key)) {
            return this.value;
        }
        V loaded = loader.apply(key);
        this.key = key;
        this.value = loaded;
        this.valid = true;
        return loaded;
    }

    void invalidate() {
        this.valid = false;
        this.key = null;
        this.value = null;
    }
}
