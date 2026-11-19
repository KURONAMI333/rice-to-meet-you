package com.kuronami.ricetomeetyou.effect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public final class TsunozutsumiCooldown {

    public static final int COOLDOWN_TICKS = 100;

    private static final Map<UUID, Long> LAST_TRIGGER = new HashMap<>();

    private TsunozutsumiCooldown() {
    }

    public static boolean canTrigger(LivingEntity entity, Level level) {
        Long last = LAST_TRIGGER.get(entity.getUUID());
        return last == null || level.getGameTime() - last >= COOLDOWN_TICKS;
    }

    public static void mark(LivingEntity entity, Level level) {
        LAST_TRIGGER.put(entity.getUUID(), level.getGameTime());
    }

    public static void clear() {
        LAST_TRIGGER.clear();
    }
}
