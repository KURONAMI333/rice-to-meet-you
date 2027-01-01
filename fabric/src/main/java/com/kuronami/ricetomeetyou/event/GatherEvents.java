package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.gather.DiveGearAirState;
import com.kuronami.ricetomeetyou.gather.DiveGearRules;
import com.kuronami.ricetomeetyou.gather.SeaweedColumnCapture;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.kuronami.ricetomeetyou.platform.fabric.AttrMods;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.BlockDropsEvent;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.PlayerTickEvent;

import java.util.Iterator;

/** 素潜りの道具のゲームプレイ効果（サーバー側）。 */
public final class GatherEvents {

    //? if >=1.21.11 {
    /*private static final Identifier SWIM_SPEED_MODIFIER =
    *///?} else {
    private static final ResourceLocation SWIM_SPEED_MODIFIER =
    //?}
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("rice_to_meet_you", "dive_gear_swim_speed");
            *///?} else if >=1.21 {
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "dive_gear_swim_speed");
            //?} else {
            /*com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "dive_gear_swim_speed");
            *///?}

    private GatherEvents() {
    }

    private static boolean eyeInWater(Player player) {
        return player.level().getFluidState(BlockPos.containing(player.getEyePosition())).is(FluidTags.WATER);
    }

    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        SeaweedColumnCapture.recordBreak(player, event.getPos(), event.getState());
        if (!SeaweedColumnCapture.isWearingWetsuitInWater(player)) {
            return;
        }
        Iterator<ItemEntity> iterator = event.getDrops().iterator();
        while (iterator.hasNext()) {
            ItemStack stack = iterator.next().getItem();
            if (!player.getInventory().add(stack)) {
                //? if >=26.1 {
                /*player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
                *///?} else {
                player.drop(stack, false);
                //?}
            }
            iterator.remove();
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }
        boolean goggles = player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ISO_GOGGLES.get());
        boolean wetsuit = player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ISO_WETSUIT.get());
        boolean both = DiveGearRules.bothEquipped(goggles, wetsuit);
        if (player instanceof DiveGearAirState state) {
            boolean wasBoth = state.riceToMeetYou$wasDiveGearBoosted();
            if (!wasBoth && both && player.getAirSupply() == DiveGearRules.VANILLA_AIR_TICKS) {
                player.setAirSupply(DiveGearRules.BOOSTED_AIR_TICKS);
            }
            state.riceToMeetYou$setDiveGearBoosted(both);
        }
        //? if >=1.21 {
        AttributeInstance speed = player.getAttribute(EventAdapters.SWIM_SPEED);
        //?} else {
        /*AttributeInstance speed = player.getAttribute(EventAdapters.SWIM_ATTRIBUTE);
        *///?}
        if (both) {
            //? if >=1.21 {
            if (speed != null && !speed.hasModifier(SWIM_SPEED_MODIFIER)) {
            //?} else {
            /*if (speed != null && !AttrMods.has(speed, SWIM_SPEED_MODIFIER)) {
            *///?}
                //? if >=1.21 {
                speed.addOrUpdateTransientModifier(new AttributeModifier(SWIM_SPEED_MODIFIER,
                        DiveGearRules.SWIM_SPEED_MULTIPLIER - 1.0D,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                //?} else {
                /*AttrMods.addTransient(speed, SWIM_SPEED_MODIFIER,
                        DiveGearRules.SWIM_SPEED_MULTIPLIER - 1.0D, AttrMods.ADD_MULTIPLIED_BASE);
                *///?}
            }
            if (player.isAlive() && !eyeInWater(player)
                    && player.getAirSupply() < DiveGearRules.BOOSTED_AIR_TICKS) {
                player.setAirSupply(
                        DiveGearRules.nextAirSupplyAboveWater(player.getAirSupply(), true));
            }
        } else {
            if (speed != null) {
                //? if >=1.21 {
                speed.removeModifier(SWIM_SPEED_MODIFIER);
                //?} else {
                /*AttrMods.remove(speed, SWIM_SPEED_MODIFIER);
                *///?}
            }
            if (!eyeInWater(player)
                    && player.getAirSupply() > DiveGearRules.VANILLA_AIR_TICKS) {
                player.setAirSupply(DiveGearRules.VANILLA_AIR_TICKS);
            }
        }
        SeaweedColumnCapture.sweepCapturedDrops(player);
    }
}
