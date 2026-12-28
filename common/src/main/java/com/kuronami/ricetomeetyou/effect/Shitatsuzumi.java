package com.kuronami.ricetomeetyou.effect;

import java.util.List;

import com.kuronami.ricetomeetyou.register.ModParticles;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.sound.SoundKit;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public final class Shitatsuzumi {

    public static final float HEAL_AMOUNT = 8.0F;
    public static final int ABSORPTION_TICKS = 400;
    public static final int ABSORPTION_AMPLIFIER = 1;
    public static final int PARTICLE_COUNT = 16;

    private Shitatsuzumi() {
    }

    public static void apply(LivingEntity entity) {
        entity.heal(HEAL_AMOUNT);
        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, ABSORPTION_TICKS, ABSORPTION_AMPLIFIER));

        Level level = entity.level();
        double x = entity.getX();
        double y = entity.getY() + 1.0D;
        double z = entity.getZ();
        SoundKit.playLayered(level, entity.blockPosition(), SoundSource.PLAYERS, 0.85F, 1.0F,
                SoundKit.SPREAD_UI, List.of(
                        new SoundKit.Layer(ModSounds.SHITATSUZUMI.get(), 0),
                        new SoundKit.Layer(ModSounds.SHITATSUZUMI_CHIME_LAYER.get(), 1),
                        new SoundKit.Layer(ModSounds.HYOSHIGI_COMPLETE.get(), 3)));
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ModParticles.SHITATSUZUMI.get(), x, y, z,
                    PARTICLE_COUNT, 0.35D, 0.35D, 0.35D, 0.08D);
            playFlourish(serverLevel, x, y, z);
        }
    }

    /** 舌鼓が決まった瞬間の華やかさ。周囲へ舞う花びらと輝きを重ねる（画面中央は塞がない）。 */
    private static void playFlourish(ServerLevel level, double x, double y, double z) {
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2.0D * i / 8.0D;
            double px = x + Math.cos(angle) * 0.9D;
            double pz = z + Math.sin(angle) * 0.9D;
            level.sendParticles(ParticleTypes.CHERRY_LEAVES, px, y, pz, 2,
                    0.1D, 0.2D, 0.1D, 0.01D);
            level.sendParticles(ModParticles.WASHOKU_LIPSMACK_SPARK.get(), px, y, pz, 1,
                    0.08D, 0.15D, 0.08D, 0.01D);
        }
    }
}
