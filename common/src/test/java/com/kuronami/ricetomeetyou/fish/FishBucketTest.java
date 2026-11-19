package com.kuronami.ricetomeetyou.fish;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.mojang.serialization.JsonOps;

class FishBucketTest {

    @Test
    void sizeDataRoundTripsThroughJson() {
        FishSizeData data = new FishSizeData(1.9f, FishTier.LARGE);
        var encoded = FishSizeData.CODEC.encodeStart(JsonOps.INSTANCE, data).result().orElseThrow();
        assertEquals(data, FishSizeData.CODEC.parse(JsonOps.INSTANCE, encoded).result().orElseThrow());
    }

    @Test
    void missingFieldsUseDefaults() {
        FishSizeData data = FishSizeData.CODEC.parse(JsonOps.INSTANCE, new com.google.gson.JsonObject())
                .result().orElseThrow();
        assertEquals(FishSizeData.DEFAULT, data);
        assertEquals(FishTier.NONE, data.tier());
    }

    @Test
    void defaultTierCountsAsMedium() {
        assertEquals(FishTier.MEDIUM, FishSizeRules.effective(FishSizeData.DEFAULT.tier()));
    }
}
