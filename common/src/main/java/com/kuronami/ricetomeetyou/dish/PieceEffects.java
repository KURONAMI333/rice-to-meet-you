package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.prep.SashimiRules;


/**
 * 刺身・海鮮丼のように載せた具で効果が決まる料理の効果。
 *
 * <p>載せた具それぞれの効果が全部付き、具が多いほど1つずつは短い（EFFECTS_2026-11-19「載せた具で決まる料理」）。
 * 効果ごとの時間は、料理の出来の時間を「その効果になる具の数 / 載せた具の総数」で分ける。
 * 同じ具だけなら（マグロだけの鉄火丼など）出来の時間がそのまま付く。効果の無い具も総数には数える。
 */
public final class PieceEffects {

    /** 具（刺身の元の魚）→ 効果。握りと同じネタは同じ効果（EFFECTS_2026-11-19「魚介」表）。 */
    public static final Map<String, String> BY_SOURCE = Map.ofEntries(
            Map.entry("rice_to_meet_you:tuna_akami", EffectIds.MIGRATION),
            Map.entry("rice_to_meet_you:tuna_toro", EffectIds.MARBLED),
            Map.entry("minecraft:salmon", EffectIds.UPSTREAM),
            Map.entry("rice_to_meet_you:zuke", EffectIds.ZUKE),
            Map.entry("rice_to_meet_you:yellowtail", EffectIds.SHUSSE),
            Map.entry("rice_to_meet_you:sea_bream", EffectIds.MEDETAI),
            Map.entry("rice_to_meet_you:shime_saba", EffectIds.SUJIME),
            Map.entry("rice_to_meet_you:katsuo_tataki", EffectIds.HATSUMONO),
            Map.entry("rice_to_meet_you:seared_salmon", EffectIds.ABURI),
            Map.entry("rice_to_meet_you:raw_shrimp", EffectIds.BOUNTIFUL),
            Map.entry("rice_to_meet_you:raw_squid", EffectIds.INK),
            Map.entry("rice_to_meet_you:raw_octopus", EffectIds.KYUBAN),
            Map.entry("rice_to_meet_you:scallop", EffectIds.HOTATE));

    private PieceEffects() {
    }

    public static List<EffectApplication> split(List<String> sources, int durationTicks) {
        List<EffectApplication> result = new ArrayList<>();
        if (sources.isEmpty()) {
            return result;
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String source : sources) {
            // 他MODの魚のまま残った具でも、名前（KaisendonNaming）と同じ判定で効果を引く。
            String neta = SashimiRules.netaFor(source);
            String effect = BY_SOURCE.get(neta == null ? source : neta);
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
