package com.kuronami.ricetomeetyou.fish;

import java.util.Arrays;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

public enum FishTier {
    SMALL("small"),
    MEDIUM("medium"),
    LARGE("large"),
    NONE("none");

    public static final Codec<FishTier> CODEC = Codec.STRING.comapFlatMap(
            id -> Arrays.stream(values())
                    .filter(tier -> tier.id.equals(id))
                    .findFirst()
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Unknown fish tier: " + id)),
            tier -> tier.id);

    private final String id;

    FishTier(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public static FishTier fromId(String id) {
        for (FishTier tier : values()) {
            if (tier.id.equals(id)) {
                return tier;
            }
        }
        return NONE;
    }
}
