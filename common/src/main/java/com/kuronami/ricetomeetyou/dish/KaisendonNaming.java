package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.kuronami.ricetomeetyou.prep.FilletRegistry;
import com.kuronami.ricetomeetyou.prep.SashimiRules;

/** 海鮮丼の名前を載せた具から決める純粋ロジック（DESIGN 4.6.7）。 */
public final class KaisendonNaming {

    private static final String PREFIX = "rice_to_meet_you:dish.kaisendon.";

    /**
     * こちらのマグロの具。魚種タグが結ばれていない単体テストでも鉄火と分かるよう、ID を直接持つ
     * （他MODの魚は {@link SashimiRules#netaFor} でこちらのネタへ寄せた後に判定する）。
     */
    private static final Set<String> TUNA_NETA = Set.of(
            "rice_to_meet_you:tuna_akami",
            "rice_to_meet_you:tuna_toro",
            "rice_to_meet_you:raw_tuna");

    private KaisendonNaming() {
    }

    public static String normalize(String ingredientId) {
        // 効果（PieceEffects）と同じ判定を使う。具の ID が他MODの魚のまま残っていても、
        // こちらの魚種として扱える魚なら代表のネタ ID に寄せてから名前を決める。
        String neta = SashimiRules.netaFor(ingredientId);
        String known = neta == null ? ingredientId : neta;
        if (TUNA_NETA.contains(known)) {
            return "tuna";
        }
        // 名前だけ ID の末尾で鮭と名乗らせない。こちらの知っている魚（バニラの鮭）だけを鮭とする。
        if (known.equals("minecraft:salmon")
                || (known.endsWith(":salmon") && FilletRegistry.isKnownSource(known))) {
            return "salmon";
        }
        if (known.contains("ikura")) {
            return "ikura";
        }
        return known;
    }

    public static String nameKey(List<String> ingredientIds) {
        List<String> kinds = new ArrayList<>();
        for (String id : ingredientIds) {
            String kind = normalize(id);
            if (!kinds.contains(kind)) {
                kinds.add(kind);
            }
        }
        if (kinds.isEmpty()) {
            return PREFIX + "many";
        }
        if (kinds.size() == 1) {
            String kind = kinds.get(0);
            if (kind.equals("tuna")) {
                return PREFIX + "tekka";
            }
            if (kind.equals("salmon") || kind.equals("ikura")) {
                return PREFIX + kind;
            }
        }
        if (kinds.size() == 2 && kinds.contains("salmon") && kinds.contains("ikura")) {
            return PREFIX + "salmon_ikura";
        }
        if (kinds.size() == 2 && kinds.contains("tuna") && kinds.contains("salmon")) {
            return PREFIX + "two.tuna_salmon";
        }
        return PREFIX + "many";
    }

    public static String translationKey(String nameKey) {
        int colon = nameKey.indexOf(':');
        String after = nameKey.substring(colon + 1);
        int dot = after.indexOf('.');
        return dot < 0
                ? after
                : after.substring(0, dot) + "." + nameKey.substring(0, colon) + after.substring(dot);
    }
}
