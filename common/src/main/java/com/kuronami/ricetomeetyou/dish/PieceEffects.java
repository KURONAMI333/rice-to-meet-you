package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * 刺身・海鮮丼のように載せた具で効果が決まる料理の効果。
 *
 * <p>載せた具それぞれの効果が全部付き、具が多いほど1つずつは短い（EFFECTS_2026-11-19「載せた具で決まる料理」）。
 * 効果ごとの時間は、料理の出来の時間を「その効果になる具の数 / 載せた具の総数」で分ける。
 * 同じ具だけなら（マグロだけの鉄火丼など）出来の時間がそのまま付く。効果の無い具も総数には数える。
 */
public final class PieceEffects {

    /** 具（刺身の元の魚）→ 効果。握りと同じネタは同じ効果。 */
    public static final Map<String, String> BY_SOURCE = Map.of(
            "rice_to_meet_you:tuna_akami", "rice_to_meet_you:migration",
            "rice_to_meet_you:tuna_toro", "rice_to_meet_you:marbled",
            "minecraft:salmon", "rice_to_meet_you:upstream");

    private PieceEffects() {
    }

    public static List<EffectApplication> split(List<String> sources, int durationTicks) {
        List<EffectApplication> result = new ArrayList<>();
        if (sources.isEmpty()) {
            return result;
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String source : sources) {
            String effect = BY_SOURCE.get(source);
            if (effect != null) {
                counts.merge(effect, 1, Integer::sum);
            }
        }
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            int ticks = (int) ((long) durationTicks * entry.getValue() / sources.size());
            result.add(new EffectApplication(entry.getKey(), Math.max(20, ticks)));
        }
        return result;
    }
}
