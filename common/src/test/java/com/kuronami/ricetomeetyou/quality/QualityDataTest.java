package com.kuronami.ricetomeetyou.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.mojang.serialization.JsonOps;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;

class QualityDataTest {

    @Test
    void codecRoundTripsThroughJson() {
        QualityData data = new QualityData(Quality.SUPERB);
        var encoded = QualityData.CODEC.encodeStart(JsonOps.INSTANCE, data).result().orElseThrow();
        assertEquals("superb", encoded.getAsJsonObject().get("quality").getAsString());
        assertEquals(data, QualityData.CODEC.parse(JsonOps.INSTANCE, encoded).result().orElseThrow());
    }

    @Test
    void missingQualityFieldDefaultsToRegular() {
        QualityData data = QualityData.CODEC.parse(JsonOps.INSTANCE, new com.google.gson.JsonObject())
                .result().orElseThrow();
        assertEquals(Quality.REGULAR, data.quality());
    }

    @Test
    void codecRoundTripsThroughNbt() {
        QualityData data = new QualityData(Quality.FINE);
        var encoded = QualityData.CODEC.encodeStart(NbtOps.INSTANCE, data).result().orElseThrow();
        assertTrue(encoded instanceof CompoundTag);
        assertEquals(data, QualityData.CODEC.parse(NbtOps.INSTANCE, encoded).result().orElseThrow());
    }

    @Test
    void serializedNamesAreStable() {
        assertEquals("poor", Quality.POOR.getSerializedName());
        assertEquals("regular", Quality.REGULAR.getSerializedName());
        assertEquals("fine", Quality.FINE.getSerializedName());
        assertEquals("superb", Quality.SUPERB.getSerializedName());
    }
}
