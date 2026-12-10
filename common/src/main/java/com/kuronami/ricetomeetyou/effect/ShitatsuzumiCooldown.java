package com.kuronami.ricetomeetyou.effect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * 舌鼓の再発動の待ち時間。サーバー側だけで数える（クライアントで数えると、
 * 1人用の統合サーバーでクライアント側の記録がサーバー側の発動を止める）。
 * 待ち時間は数秒なので、再起動で消えても困らない。ログアウトでも記録を消す
 * （{@link #clear(java.util.UUID)}）ので、再ログイン直後から発動できる。
 * 別のワールドへ移ってゲーム内時刻が記録より前になった時は、待ち時間が
 * 終わったものとして扱う。
 */
public final class ShitatsuzumiCooldown {

    public static final int COOLDOWN_TICKS = 100;

    private static final Map<UUID, Long> LAST_TRIGGER = new HashMap<>();

    private ShitatsuzumiCooldown() {
    }

    public static boolean canTrigger(LivingEntity entity, Level level) {
        Long last = LAST_TRIGGER.get(entity.getUUID());
        if (last == null) {
            return true;
        }
        long now = level.getGameTime();
        return now < last || now - last >= COOLDOWN_TICKS;
    }

    public static void mark(LivingEntity entity, Level level) {
        LAST_TRIGGER.put(entity.getUUID(), level.getGameTime());
    }

    /** ログアウトしたプレイヤーの記録だけを消す（再ログイン時は待ち時間が残らない）。 */
    public static void clear(UUID playerId) {
        LAST_TRIGGER.remove(playerId);
    }

    public static void clear() {
        LAST_TRIGGER.clear();
    }
}
