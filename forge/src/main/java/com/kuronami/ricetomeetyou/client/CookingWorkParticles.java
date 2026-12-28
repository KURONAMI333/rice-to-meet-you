package com.kuronami.ricetomeetyou.client;

import java.util.Random;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.register.ModParticles;
import com.kuronami.ricetomeetyou.serving.ServingVesselBlockEntity;
import com.kuronami.ricetomeetyou.work.HandWorkMotion;
import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.11 {
/*import net.minecraft.world.item.ItemStackTemplate;
*///?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 調理所作に合わせて控えめなクライアントパーティクルを出す。手の動きと同じ周期関数を使うので、
 * 包丁の着地や杵の振り下ろしに粒が合う。スキルチェックの判定や入力には関与しない。
 */
@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
public final class CookingWorkParticles {

    private static final Random RANDOM = new Random();

    private static long ticks;
    private static BlockPos lastPos;
    private static HandWorkType lastType;
    private static boolean cutArmed;
    private static boolean gripArmed;
    private static boolean turnArmed;
    private static boolean potArmed;
    private static boolean poundArmed;

    private CookingWorkParticles() {
    }

    @SubscribeEvent
    static void onClientTickEvent(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        onClientTick();
    }

    public static void onClientTick() {
        ticks++;
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null || !SkillCheckClient.isWorking()) {
            reset();
            return;
        }
        BlockPos pos = SkillCheckClient.workingPos();
        HandWorkType type = SkillCheckClient.workingType();
        if (pos == null || type == null) {
            reset();
            return;
        }
        if (!pos.equals(lastPos) || type != lastType) {
            clearBeats();
            lastPos = pos.immutable();
            lastType = type;
        }
        float progress = SkillCheckClient.workProgress();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof PrepTableBlockEntity table) {
            emitPrepTable(level, pos, type, progress, table);
        } else if (blockEntity instanceof DeviceBlockEntity device) {
            emitDevice(level, pos, type, progress, device);
        } else if (blockEntity instanceof ServingVesselBlockEntity vessel) {
            emitVessel(level, pos, type, progress, vessel);
        }
    }

    private static void emitPrepTable(Level level, BlockPos pos, HandWorkType type, float progress,
                                      PrepTableBlockEntity table) {
        double topY = pos.getY() + 1.02D;
        switch (type) {
            case CUT -> {
                double f = HandWorkMotion.cycleFraction(HandWorkMotion.CUT_CYCLES, progress);
                if (f < 0.78D) {
                    cutArmed = true;
                } else if (cutArmed) {
                    cutArmed = false;
                    ItemStack material = table.material();
                    if (material.isEmpty()) {
                        material = table.second();
                    }
                    if (!material.isEmpty()) {
                        ParticleOptions option = itemParticle(material);
                        int count = 2 + RANDOM.nextInt(2);
                        for (int i = 0; i < count; i++) {
                            level.addParticle(option,
                                    pos.getX() + 0.5D + spread(0.17D),
                                    topY,
                                    pos.getZ() + 0.5D + spread(0.17D),
                                    spread(0.05D),
                                    0.05D + RANDOM.nextDouble() * 0.04D,
                                    spread(0.05D));
                        }
                    }
                }
            }
            case GRIP -> emitGrip(level, pos, progress, topY, 0.12D);
            case SPIN -> {
                if ((ticks & 1L) == 0L) {
                    int count = 1 + RANDOM.nextInt(2);
                    for (int i = 0; i < count; i++) {
                        level.addParticle(ModParticles.WASHOKU_ICE_FLAKE.get(),
                                pos.getX() + 0.5D + spread(0.14D),
                                topY + 0.02D,
                                pos.getZ() + 0.5D + spread(0.14D),
                                spread(0.02D), -0.01D, spread(0.02D));
                    }
                }
            }
            case MIX -> emitMix(level, pos, topY, 0.12D);
            default -> {
            }
        }
    }

    private static void emitDevice(Level level, BlockPos pos, HandWorkType type, float progress,
                                   DeviceBlockEntity device) {
        DeviceKind kind = device.deviceKind();
        double topY = pos.getY() + deviceTopY(device, kind);
        switch (type) {
            case TURN -> emitTurn(level, pos, kind, progress, topY, 0.14D);
            case LIFT -> emitLift(level, pos, device, kind, progress);
            case SPIN -> {
                if (kind == DeviceKind.KAKIGORI_SHAVER) {
                    if ((ticks & 1L) == 0L) {
                        double bladeY = pos.getY() + 7.5D / 16.0D - 0.02D;
                        int count = 1 + RANDOM.nextInt(2);
                        for (int i = 0; i < count; i++) {
                            level.addParticle(ModParticles.WASHOKU_ICE_FLAKE.get(),
                                    pos.getX() + 0.5D + spread(0.08D),
                                    bladeY,
                                    pos.getZ() + 0.5D + spread(0.08D),
                                    spread(0.015D), -0.02D, spread(0.015D));
                        }
                    }
                } else if (kind == DeviceKind.STONE_MILL) {
                    if (ticks % 4L == 0L) {
                        level.addParticle(ModParticles.WASHOKU_FLOUR_DUST.get(),
                                pos.getX() + 0.5D + spread(0.10D),
                                topY + 0.02D,
                                pos.getZ() + 0.5D + spread(0.10D),
                                spread(0.008D), 0.010D, spread(0.008D));
                    }
                }
            }
            case POUND -> emitPound(level, pos, progress);
            case MIX -> emitMix(level, pos, topY, 0.14D);
            case GRIP -> emitGrip(level, pos, progress, topY, 0.14D);
            default -> {
            }
        }
    }

    private static void emitVessel(Level level, BlockPos pos, HandWorkType type, float progress,
                                   ServingVesselBlockEntity vessel) {
        double topY = pos.getY() + vessel.definition().shape().serveY() + 0.04D;
        switch (type) {
            case MIX -> emitMix(level, pos, topY, 0.14D);
            case GRIP -> emitGrip(level, pos, progress, topY, 0.14D);
            default -> {
            }
        }
    }

    private static void emitGrip(Level level, BlockPos pos, float progress, double topY, double spreadXZ) {
        double f = HandWorkMotion.cycleFraction(HandWorkMotion.GRIP_CYCLES, progress);
        if (f < 0.5D) {
            gripArmed = true;
        } else if (gripArmed) {
            gripArmed = false;
            level.addParticle(ParticleTypes.CLOUD,
                    pos.getX() + 0.5D + spread(spreadXZ),
                    topY + 0.02D,
                    pos.getZ() + 0.5D + spread(spreadXZ),
                    0.0D, 0.008D, 0.0D);
        }
    }

    private static void emitTurn(Level level, BlockPos pos, DeviceKind kind, float progress,
                                 double topY, double spreadXZ) {
        double f = HandWorkMotion.cycleFraction(HandWorkMotion.TURN_CYCLES, progress);
        if (f < 0.5D) {
            turnArmed = true;
        } else if (turnArmed) {
            turnArmed = false;
            int count = 1 + RANDOM.nextInt(2);
            if (kind == DeviceKind.GRILL) {
                for (int i = 0; i < count; i++) {
                    level.addParticle(ModParticles.WASHOKU_EMBER.get(),
                            pos.getX() + 0.5D + spread(spreadXZ),
                            topY + 0.02D,
                            pos.getZ() + 0.5D + spread(spreadXZ),
                            spread(0.008D),
                            0.018D + RANDOM.nextDouble() * 0.012D,
                            spread(0.008D));
                }
                if (RANDOM.nextInt(3) == 0) {
                    level.addParticle(ParticleTypes.FLAME,
                            pos.getX() + 0.5D + spread(0.14D),
                            topY,
                            pos.getZ() + 0.5D + spread(0.14D),
                            0.0D, 0.012D, 0.0D);
                }
            } else {
                for (int i = 0; i < count; i++) {
                    level.addParticle(ModParticles.WASHOKU_STEAM.get(),
                            pos.getX() + 0.5D + spread(spreadXZ),
                            topY + 0.02D,
                            pos.getZ() + 0.5D + spread(spreadXZ),
                            spread(0.006D),
                            0.015D + RANDOM.nextDouble() * 0.010D,
                            spread(0.006D));
                }
            }
        }
    }

    private static void emitLift(Level level, BlockPos pos, DeviceBlockEntity device, DeviceKind kind,
                                 float progress) {
        if (kind == DeviceKind.POT) {
            double f = HandWorkMotion.cycleFraction(HandWorkMotion.LIFT_CYCLES, progress);
            double wave = HandWorkMotion.yukiriWave(f);
            if (wave < 0.64D) {
                potArmed = true;
            } else if (potArmed && wave > 0.70D) {
                potArmed = false;
                double surfaceY = pos.getY() + DeviceRenderMath.surfaceY(
                        DeviceRenderMath.POT, device.fluidAmount(), device.waterCapacity()) + 0.02D;
                int splash = 2 + RANDOM.nextInt(2);
                for (int i = 0; i < splash; i++) {
                    level.addParticle(ParticleTypes.SPLASH,
                            pos.getX() + 0.5D + spread(0.20D),
                            surfaceY,
                            pos.getZ() + 0.5D + spread(0.20D),
                            spread(0.05D),
                            0.06D + RANDOM.nextDouble() * 0.05D,
                            spread(0.05D));
                }
                level.addParticle(ModParticles.WASHOKU_SIMMER_BUBBLE.get(),
                        pos.getX() + 0.5D + spread(0.12D),
                        surfaceY + 0.05D,
                        pos.getZ() + 0.5D + spread(0.12D),
                        0.0D, 0.015D, 0.0D);
            }
        } else if (kind == DeviceKind.FRYER && ticks % 4L == 0L) {
            double surfaceY = pos.getY() + DeviceRenderMath.surfaceY(
                    DeviceRenderMath.FRYER, device.fluidAmount(), device.waterCapacity()) + 0.01D;
            level.addParticle(ModParticles.WASHOKU_OIL_SPARK.get(),
                    pos.getX() + 0.5D + spread(0.24D),
                    surfaceY,
                    pos.getZ() + 0.5D + spread(0.24D),
                    spread(0.018D), 0.03D + RANDOM.nextDouble() * 0.02D, spread(0.018D));
            if (RANDOM.nextInt(4) == 0) {
                level.addParticle(ModParticles.WASHOKU_STEAM.get(),
                        pos.getX() + 0.5D + spread(0.16D),
                        surfaceY + 0.10D,
                        pos.getZ() + 0.5D + spread(0.16D),
                        0.0D, 0.012D, 0.0D);
            }
        }
    }

    private static void emitPound(Level level, BlockPos pos, float progress) {
        double f = HandWorkMotion.cycleFraction(HandWorkMotion.POUND_CYCLES, progress);
        double raise = HandWorkMotion.poundRaise(f);
        if (f < 0.70D) {
            poundArmed = true;
        } else if (poundArmed && f >= 0.84D && raise < 0.08D) {
            poundArmed = false;
            int count = 2 + RANDOM.nextInt(2);
            double baseY = pos.getY() + 0.56D;
            for (int i = 0; i < count; i++) {
                double angle = RANDOM.nextDouble() * Math.PI * 2.0D;
                double radius = 0.26D + RANDOM.nextDouble() * 0.08D;
                level.addParticle(ParticleTypes.CLOUD,
                        pos.getX() + 0.5D + Math.cos(angle) * radius,
                        baseY,
                        pos.getZ() + 0.5D + Math.sin(angle) * radius,
                        Math.cos(angle) * 0.015D,
                        0.015D + RANDOM.nextDouble() * 0.012D,
                        Math.sin(angle) * 0.015D);
            }
        }
    }

    private static void emitMix(Level level, BlockPos pos, double topY, double spreadXZ) {
        if (ticks % 4L != 0L) {
            return;
        }
        level.addParticle(ParticleTypes.CLOUD,
                pos.getX() + 0.5D + spread(spreadXZ),
                topY + 0.02D,
                pos.getZ() + 0.5D + spread(spreadXZ),
                0.0D, 0.012D, 0.0D);
    }

    private static double deviceTopY(DeviceBlockEntity device, DeviceKind kind) {
        if (kind == DeviceKind.POT) {
            return DeviceRenderMath.surfaceY(DeviceRenderMath.POT, device.fluidAmount(), device.waterCapacity());
        }
        if (kind == DeviceKind.FRYER) {
            return DeviceRenderMath.surfaceY(DeviceRenderMath.FRYER, device.fluidAmount(), device.waterCapacity());
        }
        if (kind == DeviceKind.PAN || kind == DeviceKind.TAKOYAKI_PLATE || kind == DeviceKind.TAIYAKI_MOLD) {
            return 4.0D / 16.0D;
        }
        if (kind == DeviceKind.GRILL) {
            return 7.0D / 16.0D;
        }
        if (kind == DeviceKind.STONE_MILL) {
            return 13.0D / 16.0D;
        }
        if (kind == DeviceKind.MORTAR) {
            return 10.0D / 16.0D;
        }
        if (kind == DeviceKind.KAKIGORI_SHAVER) {
            return 7.5D / 16.0D;
        }
        if (kind == DeviceKind.SUSHI_OKE) {
            return 5.0D / 16.0D;
        }
        return 1.0D;
    }

    private static ParticleOptions itemParticle(ItemStack stack) {
        //? if >=1.21.11 {
        /*return new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(stack));
        *///?} else {
        return new ItemParticleOption(ParticleTypes.ITEM, stack);
        //?}
    }

    private static double spread(double range) {
        return (RANDOM.nextDouble() - 0.5D) * 2.0D * range;
    }

    private static void reset() {
        lastPos = null;
        lastType = null;
        clearBeats();
    }

    private static void clearBeats() {
        cutArmed = false;
        gripArmed = false;
        turnArmed = false;
        potArmed = false;
        poundArmed = false;
    }
}
