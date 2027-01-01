package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.gather.DiveGearAirState;
import com.kuronami.ricetomeetyou.gather.DiveGearRules;
import com.kuronami.ricetomeetyou.gather.SeaweedColumnCapture;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.BlockEvent;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 素潜りの道具のゲームプレイ効果（サーバー側）。 */
public final class GatherEvents {

    private static final UUID SWIM_SPEED_MODIFIER =
            UUID.nameUUIDFromBytes("rice_to_meet_you:dive_gear_swim_speed".getBytes(StandardCharsets.UTF_8));

    /** 水中の破壊で出たドロップを拾うために、壊した位置を同じ tick の間だけ覚えておく。 */
    private static final Map<BlockPos, PendingPickup> PENDING_PICKUPS = new HashMap<>();

    /** 拾い直しの player.drop が新しい ItemEntity を作り、また拾おうとするのを止める。 */
    private static boolean collecting;

    private GatherEvents() {
    }

    private record PendingPickup(UUID playerId, long gameTime) {
    }

    private static boolean eyeInWater(Player player) {
        return player.level().getFluidState(BlockPos.containing(player.getEyePosition())).is(FluidTags.WATER);
    }

    private static boolean wearingWetsuit(Player player) {
        return player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ISO_WETSUIT.get());
    }

    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player.level().isClientSide()) {
            return;
        }
        SeaweedColumnCapture.recordBreak(player, event.getPos(), event.getState());
        if (!SeaweedColumnCapture.isWearingWetsuitInWater(player)) {
            return;
        }
        long now = player.level().getGameTime();
        PENDING_PICKUPS.entrySet().removeIf(entry -> now > entry.getValue().gameTime());
        PENDING_PICKUPS.put(event.getPos().immutable(), new PendingPickup(player.getUUID(), now));
    }

    public static void onItemJoinLevel(EntityJoinLevelEvent event) {
        if (collecting || event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof ItemEntity itemEntity)) {
            return;
        }
        BlockPos pos = itemEntity.blockPosition();
        PendingPickup pending = PENDING_PICKUPS.get(pos);
        if (pending == null) {
            return;
        }
        if (event.getLevel().getGameTime() != pending.gameTime()) {
            PENDING_PICKUPS.remove(pos);
            return;
        }
        Player player = event.getLevel().getPlayerByUUID(pending.playerId());
        ItemStack stack = itemEntity.getItem();
        if (player == null || stack.isEmpty()) {
            return;
        }
        collecting = true;
        try {
            event.setCanceled(true);
            if (!player.getInventory().add(stack.copy())) {
                player.drop(stack.copy(), false);
            }
        } finally {
            collecting = false;
        }
    }

    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide()) {
            return;
        }
        boolean goggles = player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ISO_GOGGLES.get());
        boolean wetsuit = wearingWetsuit(player);
        boolean both = DiveGearRules.bothEquipped(goggles, wetsuit);
        if (player instanceof DiveGearAirState state) {
            boolean wasBoth = state.riceToMeetYou$wasDiveGearBoosted();
            if (!wasBoth && both && player.getAirSupply() == DiveGearRules.VANILLA_AIR_TICKS) {
                player.setAirSupply(DiveGearRules.BOOSTED_AIR_TICKS);
            }
            state.riceToMeetYou$setDiveGearBoosted(both);
        }
        AttributeInstance speed = player.getAttribute(ForgeMod.SWIM_SPEED.get());
        if (both) {
            if (speed != null && speed.getModifier(SWIM_SPEED_MODIFIER) == null) {
                speed.addTransientModifier(new AttributeModifier(SWIM_SPEED_MODIFIER,
                        "rice_to_meet_you:dive_gear_swim_speed",
                        DiveGearRules.SWIM_SPEED_MULTIPLIER - 1.0D,
                        AttributeModifier.Operation.MULTIPLY_BASE));
            }
            if (player.isAlive() && !eyeInWater(player)
                    && player.getAirSupply() < DiveGearRules.BOOSTED_AIR_TICKS) {
                player.setAirSupply(
                        DiveGearRules.nextAirSupplyAboveWater(player.getAirSupply(), true));
            }
        } else {
            if (speed != null) {
                speed.removeModifier(SWIM_SPEED_MODIFIER);
            }
            if (!eyeInWater(player)
                    && player.getAirSupply() > DiveGearRules.VANILLA_AIR_TICKS) {
                player.setAirSupply(DiveGearRules.VANILLA_AIR_TICKS);
            }
        }
        SeaweedColumnCapture.sweepCapturedDrops(player);
    }
}
