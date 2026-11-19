package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.resources.ResourceLocation;

public enum DeviceKind {

    KAMA("kamado", true, true, null, ResourceLocation.fromNamespaceAndPath("minecraft", "water")),
    SHIKOMI_DARU("fermentation", true, false, HandWorkType.MIX,
            ResourceLocation.fromNamespaceAndPath("minecraft", "water")),
    SUSHI_OKE("sushi_mixing", true, false, HandWorkType.MIX,
            ResourceLocation.fromNamespaceAndPath("minecraft", "water")),
    POT("pot", true, true, HandWorkType.LIFT, ResourceLocation.fromNamespaceAndPath("minecraft", "water")),
    FRYER("fryer", true, true, HandWorkType.LIFT, null),
    GRILL("grill", false, true, HandWorkType.TURN, null);

    private final String recipePath;
    private final boolean holdsFluid;
    private final boolean needsHeat;
    private final HandWorkType handWorkType;
    private final ResourceLocation defaultFluid;

    DeviceKind(String recipePath, boolean holdsFluid, boolean needsHeat,
               HandWorkType handWorkType, ResourceLocation defaultFluid) {
        this.recipePath = recipePath;
        this.holdsFluid = holdsFluid;
        this.needsHeat = needsHeat;
        this.handWorkType = handWorkType;
        this.defaultFluid = defaultFluid;
    }

    public ResourceLocation recipeTypeId() {
        return ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, this.recipePath);
    }

    public boolean holdsFluid() {
        return this.holdsFluid;
    }

    public boolean holdsWater() {
        return this.holdsFluid;
    }

    public boolean needsHeat() {
        return this.needsHeat;
    }

    public HandWorkType handWorkType() {
        return this.handWorkType;
    }

    public boolean usesHandWork() {
        return this.handWorkType != null;
    }

    public ResourceLocation defaultFluid() {
        return this.defaultFluid;
    }
}
