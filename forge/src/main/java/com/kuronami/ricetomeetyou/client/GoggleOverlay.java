package com.kuronami.ricetomeetyou.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.gather.DiveGearRules;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 磯メガネ着用時の水中で、貝・ウニから発光する泡を出す。 */
@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
public final class GoggleOverlay {

    private static final int SCAN_RADIUS_XZ = 16;
    private static final int SCAN_MIN_DY = -10;
    private static final int SCAN_MAX_DY = 8;
    private static final int MAX_CACHED = 64;
    private static final int SCAN_INTERVAL_TICKS = 20;
    private static final int EMIT_INTERVAL_TICKS = 4;

    private static final List<BlockPos> CACHED = new ArrayList<>();
    private static final Random RANDOM = new Random();
    private static Level lastLevel;
    private static BlockPos lastScanCenter;
    private static long lastScanTick;
    private static long tickCounter;

    private GoggleOverlay() {
    }

    public static void register() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            tick();
        }
    }

    private static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        Level level = minecraft.level;
        if (level == null || player == null || minecraft.isPaused()
                || !player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ISO_GOGGLES.get())
                || !player.isEyeInFluid(FluidTags.WATER)) {
            CACHED.clear();
            lastScanCenter = null;
            lastLevel = null;
            return;
        }

        tickCounter++;
        if (lastLevel != level) {
            CACHED.clear();
            lastLevel = level;
            lastScanCenter = null;
        }

        BlockPos center = player.blockPosition();
        long sinceScan = tickCounter - lastScanTick;
        boolean moved = lastScanCenter == null
                || (sinceScan >= 5 && lastScanCenter.distSqr(center) >= 16.0D);
        if (moved || sinceScan >= SCAN_INTERVAL_TICKS) {
            scan(level, center);
            lastScanCenter = center;
            lastScanTick = tickCounter;
        }

        if (tickCounter % EMIT_INTERVAL_TICKS != 0) {
            return;
        }
        Iterator<BlockPos> iterator = CACHED.iterator();
        while (iterator.hasNext()) {
            BlockPos pos = iterator.next();
            BlockState state = level.getBlockState(pos);
            if (!isShellfish(state)) {
                iterator.remove();
                continue;
            }
            if (RANDOM.nextFloat() < 0.4F) {
                double spread = (RANDOM.nextDouble() - 0.5D) * 0.5D;
                double lift = RANDOM.nextDouble() * 0.18D;
                level.addParticle(ParticleTypes.GLOW,
                        pos.getX() + 0.5D + spread, pos.getY() + 0.22D + lift, pos.getZ() + 0.5D + spread,
                        0.0D, 0.015D, 0.0D);
                if (RANDOM.nextFloat() < 0.4F) {
                    level.addParticle(ParticleTypes.BUBBLE,
                            pos.getX() + 0.5D + spread, pos.getY() + 0.22D + lift, pos.getZ() + 0.5D + spread,
                            0.0D, 0.04D, 0.0D);
                }
            }
        }
    }

    private static void scan(Level level, BlockPos center) {
        CACHED.clear();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -SCAN_RADIUS_XZ; dx <= SCAN_RADIUS_XZ && CACHED.size() < MAX_CACHED; dx++) {
            for (int dz = -SCAN_RADIUS_XZ; dz <= SCAN_RADIUS_XZ && CACHED.size() < MAX_CACHED; dz++) {
                for (int dy = SCAN_MIN_DY; dy <= SCAN_MAX_DY && CACHED.size() < MAX_CACHED; dy++) {
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (isShellfish(level.getBlockState(pos))) {
                        CACHED.add(pos.immutable());
                    }
                }
            }
        }
    }

    private static boolean isShellfish(BlockState state) {
        return state.is(DiveGearRules.SHELLFISH);
    }
}
