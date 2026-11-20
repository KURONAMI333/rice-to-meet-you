package com.kuronami.ricetomeetyou.effect;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.kuronami.ricetomeetyou.quality.Quality;

/** 先付け: 次に食べる料理の出来を1段上げる。不在の時は何もしない。 */
public final class SakizukeState {

    private static final Map<UUID, Boolean> PENDING = new ConcurrentHashMap<>();

    private SakizukeState() {
    }

    public static void mark(UUID playerId) {
        PENDING.put(playerId, Boolean.TRUE);
    }

    public static boolean pending(UUID playerId) {
        return PENDING.containsKey(playerId);
    }

    /** 次の1回だけ消費する。不出来は不出来のまま（満腹度だけ）。 */
    public static Quality applyOnce(UUID playerId, Quality quality) {
        if (PENDING.remove(playerId) == null) {
            return quality;
        }
        return switch (quality) {
            case REGULAR -> Quality.FINE;
            case FINE -> Quality.SUPERB;
            default -> quality;
        };
    }

    public static void clear(UUID playerId) {
        PENDING.remove(playerId);
    }
}
