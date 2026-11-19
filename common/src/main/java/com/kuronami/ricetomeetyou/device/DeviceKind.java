package com.kuronami.ricetomeetyou.device;

import java.util.EnumSet;
import java.util.Set;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.resources.ResourceLocation;

public enum DeviceKind {

    KAMA("kamado", true, false),
    SHIKOMI_DARU("fermentation", true, true),
    SUSHI_OKE("sushi_mixing", false, true),
    STONE_MILL("grinding", false, true),
    DRYING_BASKET("drying", false, false),
    STEAMER("steaming", true, false),
    MORTAR("pounding", false, true);

    private static final Set<DeviceKind> HEAT_REQUIRED = EnumSet.of(KAMA, STEAMER);
    private static final Set<DeviceKind> SKY_REQUIRED = EnumSet.of(DRYING_BASKET);
    private static final Set<DeviceKind> SHARED_WORK = EnumSet.of(MORTAR);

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

    public boolean requiresHeatSource() {
        return HEAT_REQUIRED.contains(this);
    }

    public boolean requiresSky() {
        return SKY_REQUIRED.contains(this);
    }

    public boolean usesSharedWork() {
        return SHARED_WORK.contains(this);
    }

    public HandWorkType handWorkType() {
        return switch (this) {
            case STONE_MILL -> HandWorkType.SPIN;
            case MORTAR -> HandWorkType.POUND;
            default -> HandWorkType.MIX;
        };
    }
}
