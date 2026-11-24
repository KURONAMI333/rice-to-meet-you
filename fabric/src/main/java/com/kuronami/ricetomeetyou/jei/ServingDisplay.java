package com.kuronami.ricetomeetyou.jei;

import java.util.List;

public record ServingDisplay(String id, String vesselId, List<String> ingredientIds,
                             String resultId, String workId) {

    public ServingDisplay {
        ingredientIds = List.copyOf(ingredientIds);
    }
}
