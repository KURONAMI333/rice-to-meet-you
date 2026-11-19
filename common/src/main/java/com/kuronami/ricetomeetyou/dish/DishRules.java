package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.serving.ServingRules;

public final class DishRules {

    private DishRules() {
    }

    public static String nameFor(VariableDish dish, List<String> ingredientIds) {
        return dish.namingRules().stream()
                .filter(rule -> ServingRules.shadowMatches(rule.ingredients(), ingredientIds))
                .max(Comparator.comparingInt(rule -> rule.ingredients().size()))
                .map(NamingRule::nameKey)
                .orElse(dish.id());
    }

    public static List<EffectApplication> effectsFor(List<String> ingredientIds,
                                                     Map<String, String> effectByIngredient, int baseTicks) {
        int count = Math.max(1, ingredientIds.size());
        int perTicks = Math.max(1, baseTicks / count);
        List<EffectApplication> result = new ArrayList<>();
        for (String id : ingredientIds) {
            String effectId = effectByIngredient.get(id);
            if (effectId != null) {
                result.add(new EffectApplication(effectId, perTicks));
            }
        }
        return result;
    }

    public static Map<String, Integer> tally(List<String> ids) {
        Map<String, Integer> result = new HashMap<>();
        for (String id : ids) {
            result.merge(id, 1, Integer::sum);
        }
        return result;
    }
}
