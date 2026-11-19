package com.kuronami.ricetomeetyou.serving;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ServingRules {

    private ServingRules() {
    }

    public static boolean shadowMatches(List<String> shadow, List<String> placed) {
        if (shadow.size() != placed.size()) {
            return false;
        }
        return tally(shadow).equals(tally(placed));
    }

    private static Map<String, Integer> tally(List<String> keys) {
        Map<String, Integer> result = new HashMap<>();
        for (String key : keys) {
            result.merge(key, 1, Integer::sum);
        }
        return result;
    }
}
