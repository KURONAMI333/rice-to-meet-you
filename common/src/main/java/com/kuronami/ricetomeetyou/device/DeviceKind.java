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
    /*KAMA("kamado", "kama", true, true, null, Identifier.fromNamespaceAndPath("minecraft", "water"),
    *///?} else {
    KAMA("kamado", "kama", true, true, null, com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "water"),
    //?}
            new PlacementShape(1, 0, 1, 15, 9.2, 15, 9.2D / 16.0D, 3, 3, 13, 13)),
    SHIKOMI_DARU("fermentation", "shikomi_daru", true, false, HandWorkType.MIX,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("minecraft", "water"),
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "water"),
            //?}
            new PlacementShape(1, 0, 1, 15, 14, 15, 14.0D / 16.0D, 3, 3, 13, 13)),
    SUSHI_OKE("sushi_mixing", "sushi_oke", false, false, HandWorkType.MIX, null,
            new PlacementShape(1, 0, 1, 15, 5, 15, 1.0D / 16.0D, 3, 3, 13, 13)),
    //? if >=1.21.11 {
    /*POT("pot", "pot", true, true, HandWorkType.LIFT, Identifier.fromNamespaceAndPath("minecraft", "water"),
    *///?} else {
    POT("pot", "pot", true, true, HandWorkType.LIFT, com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "water"),
    //?}
            new PlacementShape(1, 0, 2, 15, 7, 14, 1.5D / 16.0D, 4, 4, 12, 12)),
    PAN("pan", "pan", false, true, HandWorkType.TURN, null,
            new PlacementShape(3, 0, 3, 13, 3, 16, 1.0D / 16.0D, 4, 4, 12, 12)),
    TAKOYAKI_PLATE("takoyaki", "takoyaki_plate", false, true, HandWorkType.TURN, null,
            new PlacementShape(3, 0, 3, 13, 3, 16, 2.0D / 16.0D, 4, 4, 12, 12)),
    //? if >=1.21.11 {
    /*FRYER("fryer", "fryer", true, true, HandWorkType.LIFT,
            Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "soybean_oil"),
    *///?} else {
    FRYER("fryer", "fryer", true, true, HandWorkType.LIFT,
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "soybean_oil"),
    //?}
            new PlacementShape(2, 0, 2, 14, 8, 14, 1.5D / 16.0D, 4, 4, 12, 12)),
    GRILL("grill", "grill", false, true, HandWorkType.TURN, null,
            new PlacementShape(1, 0, 4, 15, 6, 12, 6.0D / 16.0D, 3, 6, 13, 10)),
    STONE_MILL("grinding", "stone_mill_shape", false, false, HandWorkType.SPIN, null,
            new PlacementShape(2, 0, 2, 14, 10, 14, 10.0D / 16.0D, 4, 4, 12, 12)),
    DRYING_BASKET("drying", "drying_basket", false, false, null, null,
            new PlacementShape(1, 0, 1, 15, 5, 15, 4.0D / 16.0D, 3, 3, 13, 13)),
    //? if >=1.21.11 {
    /*STEAMER("steaming", "steamer", true, true, null, Identifier.fromNamespaceAndPath("minecraft", "water"),
    *///?} else {
    STEAMER("steaming", "steamer", true, true, null, com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "water"),
    //?}
            new PlacementShape(2, 0, 2, 14, 12, 14, 12.0D / 16.0D, 4, 4, 12, 12)),
    MORTAR("pounding", "mortar", false, false, HandWorkType.POUND, null,
            new PlacementShape(2, 0, 2, 14, 10, 14, 7.0D / 16.0D, 4, 4, 12, 12)),
    KAKIGORI_SHAVER("shaving", "kakigori_shaver", false, false, HandWorkType.SPIN, null,
            new PlacementShape(2, 0, 2, 14, 15.6, 14, 7.5D / 16.0D, 4, 4, 12, 12)),
    TAIYAKI_MOLD("taiyaki", "taiyaki_mold", false, true, HandWorkType.TURN, null,
            new PlacementShape(3, 0, 3, 13, 3, 16, 2.0D / 16.0D, 4, 4, 12, 12));

    private static final Set<DeviceKind> SKY_REQUIRED = EnumSet.of(DRYING_BASKET);
    private static final Set<DeviceKind> SHARED_WORK = EnumSet.of(MORTAR);

    private final String recipePath;
    private final String modelName;
    private final boolean holdsFluid;
    private final boolean needsHeat;
    private final HandWorkType handWorkType;
    //? if >=1.21.11 {
    /*private final Identifier defaultFluid;
    *///?} else {
    private final ResourceLocation defaultFluid;
    //?}
    private final PlacementShape placement;

    DeviceKind(String recipePath, String modelName, boolean holdsFluid, boolean needsHeat,
               //? if >=1.21.11 {
               /*HandWorkType handWorkType, Identifier defaultFluid, PlacementShape placement) {
               *///?} else {
               HandWorkType handWorkType, ResourceLocation defaultFluid, PlacementShape placement) {
               //?}
        this.recipePath = recipePath;
        this.modelName = modelName;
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

    /** 水を注げる器具か（揚げ鍋など油専用や乾式器具は false）。 */
    public boolean acceptsWater() {
        return this.holdsFluid && DeviceBlockEntity.WATER_ID.equals(this.defaultFluid);
    }

    public boolean needsHeat() {
        return this.needsHeat;
    }

    public HandWorkType handWorkType() {
        return this.handWorkType;
    }

    /**
     * 手作業が終わった後も時間を置いて仕上がる器具か。仕込み樽だけは漬け込みの時間を待ち、
     * それ以外の手作業器具はコツ（スキルチェック）や手回しが終わった時点でそのまま出来上がる。
     */
    public boolean waitsAfterHandWork() {
        return this == SHIKOMI_DARU;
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

    public String modelName() {
        return this.modelName;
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
