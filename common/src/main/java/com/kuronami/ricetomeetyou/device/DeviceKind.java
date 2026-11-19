package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.resources.ResourceLocation;

public enum DeviceKind {

    KAMA("kamado", true, false),
    SHIKOMI_DARU("fermentation", true, false),
    SUSHI_OKE("sushi_mixing", false, true);

    private final String recipePath;
    private final boolean holdsWater;
    private final boolean handWork;

    DeviceKind(String recipePath, boolean holdsWater, boolean handWork) {
        this.recipePath = recipePath;
        this.holdsWater = holdsWater;
        this.handWork = handWork;
    }

    public ResourceLocation recipeTypeId() {
        return ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, this.recipePath);
    }

    public boolean holdsWater() {
        return this.holdsWater;
    }

    public boolean usesHandWork() {
        return this.handWork;
    }
}
