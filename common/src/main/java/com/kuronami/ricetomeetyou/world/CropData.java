package com.kuronami.ricetomeetyou.world;

public record CropData(
        String id,
        String seedId,
        String produceId,
        int maxAge,
        float glutinousChance,
        boolean needsWater) {
}
