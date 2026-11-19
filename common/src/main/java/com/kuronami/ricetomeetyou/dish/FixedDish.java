package com.kuronami.ricetomeetyou.dish;

import java.util.List;

import com.kuronami.ricetomeetyou.work.HandWorkType;

public record FixedDish(String id, String vessel, HandWorkType workType,
                        List<String> ingredients, List<String> effects) {

    public FixedDish {
        ingredients = List.copyOf(ingredients);
        effects = List.copyOf(effects);
    }
}
