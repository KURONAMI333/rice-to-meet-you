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
    public static final int AIR_RECOVERY_BONUS_PER_TICK = 8;
    public static final double SWIM_SPEED_MULTIPLIER = 1.3D;
    public static final float GOGGLES_FOG_END_MULTIPLIER = 2.2F;
    public static final float GOGGLES_MIN_WATER_FOG_END = 96.0F;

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

    public static int nextAirSupplyAboveWater(int currentAir, boolean both) {
        if (!both) {
            return Math.min(VANILLA_AIR_TICKS, currentAir);
        }
        return Math.min(BOOSTED_AIR_TICKS, currentAir + AIR_RECOVERY_BONUS_PER_TICK);
    }

    /**
     * 磯メガネ＋磯着の同時装備状態が変わった瞬間の現在空気量を算出する。
     * 陸上（水中外）での装備時、または水中でも拡張前の満タン状態から拡張した時は
     * 即時に拡張上限へ追従させ、陸上装備直後に不要な酸素泡が出ないようにする。
     */
    public static int airSupplyOnGearChange(int currentAir, boolean wasBoth, boolean nowBoth, boolean inWater) {
        if (!wasBoth && nowBoth) {
            if (!inWater || currentAir == VANILLA_AIR_TICKS) {
                return BOOSTED_AIR_TICKS;
            }
            return currentAir;
        }
        if (wasBoth && !nowBoth && currentAir > VANILLA_AIR_TICKS) {
            return VANILLA_AIR_TICKS;
        }
        return currentAir;
    }

    public static float gogglesWaterFogEnd(float vanillaEnd, float renderDistance) {
        float boosted = Math.max(vanillaEnd * GOGGLES_FOG_END_MULTIPLIER, GOGGLES_MIN_WATER_FOG_END);
        return Math.max(vanillaEnd, Math.min(renderDistance, boosted));
    }
}
