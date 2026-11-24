package com.kuronami.ricetomeetyou.device;

import java.util.EnumSet;
import java.util.Set;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.shape.PlacementShape;
import com.kuronami.ricetomeetyou.work.HandWorkType;

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

public enum DeviceKind {

    //? if >=1.21.11 {
    /*KAMA("kamado", true, true, null, Identifier.fromNamespaceAndPath("minecraft", "water"),
    *///?} else {
    KAMA("kamado", true, true, null, com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "water"),
    //?}
            new PlacementShape(1, 0, 1, 15, 11, 15, 11.0D / 16.0D, 3, 3, 13, 13)),
    SHIKOMI_DARU("fermentation", true, false, HandWorkType.MIX,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("minecraft", "water"),
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "water"),
            //?}
            new PlacementShape(1, 0, 1, 15, 16, 15, 1.0D, 3, 3, 13, 13)),
    SUSHI_OKE("sushi_mixing", false, false, HandWorkType.MIX, null,
            new PlacementShape(1, 0, 1, 15, 5, 15, 1.0D / 16.0D, 3, 3, 13, 13)),
    //? if >=1.21.11 {
    /*POT("pot", true, true, HandWorkType.LIFT, Identifier.fromNamespaceAndPath("minecraft", "water"),
    *///?} else {
    POT("pot", true, true, HandWorkType.LIFT, com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "water"),
    //?}
            new PlacementShape(1, 0, 3, 15, 7, 13, 7.0D / 16.0D, 3, 5, 13, 11)),
    PAN("pan", false, true, HandWorkType.TURN, null,
            new PlacementShape(3, 0, 3, 16, 3, 13, 2.0D / 16.0D, 5, 5, 14, 11)),
    TAKOYAKI_PLATE("takoyaki", false, true, HandWorkType.TURN, null,
            new PlacementShape(3, 0, 3, 16, 3, 13, 2.0D / 16.0D, 5, 5, 14, 11)),
    FRYER("fryer", true, true, HandWorkType.LIFT, null,
            new PlacementShape(2, 0, 2, 14, 8, 14, 8.0D / 16.0D, 4, 4, 12, 12)),
    GRILL("grill", false, true, HandWorkType.TURN, null,
            new PlacementShape(1, 0, 4, 15, 6, 12, 6.0D / 16.0D, 3, 6, 13, 10)),
    STONE_MILL("grinding", false, false, HandWorkType.SPIN, null,
            new PlacementShape(2, 0, 2, 15, 13, 14, 10.0D / 16.0D, 4, 4, 13, 12)),
    DRYING_BASKET("drying", false, false, null, null,
            new PlacementShape(1, 0, 1, 15, 5, 15, 4.0D / 16.0D, 3, 3, 13, 13)),
    //? if >=1.21.11 {
    /*STEAMER("steaming", true, true, null, Identifier.fromNamespaceAndPath("minecraft", "water"),
    *///?} else {
    STEAMER("steaming", true, true, null, com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "water"),
    //?}
            new PlacementShape(2, 0, 2, 14, 12, 14, 12.0D / 16.0D, 4, 4, 12, 12)),
    MORTAR("pounding", false, false, HandWorkType.POUND, null,
            new PlacementShape(2, 0, 2, 14, 10, 14, 7.0D / 16.0D, 4, 4, 12, 12));

    private static final Set<DeviceKind> SKY_REQUIRED = EnumSet.of(DRYING_BASKET);
    private static final Set<DeviceKind> SHARED_WORK = EnumSet.of(MORTAR);

    private final String recipePath;
    private final boolean holdsFluid;
    private final boolean needsHeat;
    private final HandWorkType handWorkType;
    //? if >=1.21.11 {
    /*private final Identifier defaultFluid;
    *///?} else {
    private final ResourceLocation defaultFluid;
    //?}
    private final PlacementShape placement;

    DeviceKind(String recipePath, boolean holdsFluid, boolean needsHeat,
               //? if >=1.21.11 {
               /*HandWorkType handWorkType, Identifier defaultFluid, PlacementShape placement) {
               *///?} else {
               HandWorkType handWorkType, ResourceLocation defaultFluid, PlacementShape placement) {
               //?}
        this.recipePath = recipePath;
        this.holdsFluid = holdsFluid;
        this.needsHeat = needsHeat;
        this.handWorkType = handWorkType;
        this.defaultFluid = defaultFluid;
        this.placement = placement;
    }

    //? if >=1.21.11 {
    /*public Identifier recipeTypeId() {
    *///?} else {
    public ResourceLocation recipeTypeId() {
    //?}
        //? if >=1.21.11 {
        /*return Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, this.recipePath);
        *///?} else {
        return com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, this.recipePath);
        //?}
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

    //? if >=1.21.11 {
    /*public Identifier defaultFluid() {
    *///?} else {
    public ResourceLocation defaultFluid() {
    //?}
        return this.defaultFluid;
    }

    public PlacementShape placement() {
        return this.placement;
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
