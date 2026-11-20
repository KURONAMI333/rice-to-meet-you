package com.kuronami.ricetomeetyou.device;

import java.util.EnumSet;
import java.util.Set;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.resources.ResourceLocation;

public enum DeviceKind {

    KAMA("kamado", true, true, null, ResourceLocation.fromNamespaceAndPath("minecraft", "water")),
    SHIKOMI_DARU("fermentation", true, false, HandWorkType.MIX,
            ResourceLocation.fromNamespaceAndPath("minecraft", "water")),
    SUSHI_OKE("sushi_mixing", false, false, HandWorkType.MIX, null),
    POT("pot", true, true, HandWorkType.LIFT, ResourceLocation.fromNamespaceAndPath("minecraft", "water")),
    PAN("pan", false, true, HandWorkType.TURN, null),
    FRYER("fryer", true, true, HandWorkType.LIFT, null),
    GRILL("grill", false, true, HandWorkType.TURN, null),
    STONE_MILL("grinding", false, false, HandWorkType.SPIN, null),
    DRYING_BASKET("drying", false, false, null, null),
    STEAMER("steaming", true, true, null, ResourceLocation.fromNamespaceAndPath("minecraft", "water")),
    MORTAR("pounding", false, false, HandWorkType.POUND, null);

    private static final Set<DeviceKind> SKY_REQUIRED = EnumSet.of(DRYING_BASKET);
    private static final Set<DeviceKind> SHARED_WORK = EnumSet.of(MORTAR);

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

    public boolean requiresHeatSource() {
        return this.needsHeat;
    }

    public boolean requiresSky() {
        return SKY_REQUIRED.contains(this);
    }

    public boolean usesSharedWork() {
        return SHARED_WORK.contains(this);
    }
}
