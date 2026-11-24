package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** 素潜りの道具の判定と数値。クライアント描写とゲームプレイの両方から使う。 */
public final class DiveGearRules {

    public static final TagKey<Block> SHELLFISH = TagKey.create(Registries.BLOCK,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "shellfish"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "shellfish"));
            //?}

    public static final int VANILLA_AIR_TICKS = 300;
    public static final int BOOSTED_AIR_TICKS = 900;
    public static final double SWIM_SPEED_MULTIPLIER = 1.3D;

    private DiveGearRules() {
    }

    public static boolean isShellfishTag(TagKey<Block> tag) {
        return SHELLFISH.equals(tag);
    }

    public static boolean bothEquipped(boolean goggles, boolean wetsuit) {
        return goggles && wetsuit;
    }

    public static int airSupplyFor(boolean goggles, boolean wetsuit) {
        return bothEquipped(goggles, wetsuit) ? BOOSTED_AIR_TICKS : VANILLA_AIR_TICKS;
    }

    public static double movementSpeedFor(double base, boolean goggles, boolean wetsuit) {
        return bothEquipped(goggles, wetsuit) ? base * SWIM_SPEED_MULTIPLIER : base;
    }
}
