package com.kuronami.ricetomeetyou.quality;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

public enum Quality implements StringRepresentable {
    POOR("poor", 0),
    REGULAR("regular", 1),
    FINE("fine", 2),
    SUPERB("superb", 3);

    public static final Codec<Quality> CODEC = StringRepresentable.fromValues(Quality::values);

    public static final java.util.function.IntFunction<Quality> BY_ID =
            net.minecraft.util.ByIdMap.continuous(q -> q.id, values(), net.minecraft.util.ByIdMap.OutOfBoundsStrategy.ZERO);

    private final String name;
    private final int id;

    Quality(String name, int id) {
        this.name = name;
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public int getId() {
        return this.id;
    }

    public boolean isAtLeast(Quality other) {
        return this.id >= other.id;
    }
}
