package com.kuronami.ricetomeetyou.dish;

import java.util.List;

public record NamingRule(List<String> ingredients, String nameKey) {

    public NamingRule {
        ingredients = List.copyOf(ingredients);
    }
}
