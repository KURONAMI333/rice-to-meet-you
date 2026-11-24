package com.kuronami.ricetomeetyou.platform.fabric;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.entity.item.ItemEntity;

/** バニラがドロップとして追加した ItemEntity を、NeoForge の captureDrops と同じように一時的に集める。 */
public final class FabricDropCapture {

    private static final ThreadLocal<List<ItemEntity>> CAPTURED = new ThreadLocal<>();
    private static final ThreadLocal<Object> BREAKER = new ThreadLocal<>();

    private FabricDropCapture() {
    }

    public static void begin(Object breaker) {
        CAPTURED.set(new ArrayList<>());
        BREAKER.set(breaker);
    }

    public static Object breaker() {
        return BREAKER.get();
    }

    public static void add(ItemEntity item) {
        List<ItemEntity> list = CAPTURED.get();
        if (list != null) {
            list.add(item);
        }
    }

    public static List<ItemEntity> end() {
        List<ItemEntity> list = CAPTURED.get();
        CAPTURED.remove();
        BREAKER.remove();
        return list != null ? list : List.of();
    }
}
