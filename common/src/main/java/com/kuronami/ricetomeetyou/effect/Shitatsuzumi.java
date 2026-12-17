package com.kuronami.ricetomeetyou.effect;

import com.kuronami.ricetomeetyou.register.ModParticles;
import com.kuronami.ricetomeetyou.register.ModSounds;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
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
        level.playSound(null, entity.blockPosition(), ModSounds.SHITATSUZUMI.get(),
                SoundSource.PLAYERS, 1.0F, 1.0F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ModParticles.SHITATSUZUMI.get(), x, y, z,
                    PARTICLE_COUNT, 0.35D, 0.35D, 0.35D, 0.08D);
            playFlourish(serverLevel, entity, x, y, z);
        }
    }

    /** 舌鼓が決まった瞬間の華やかさ。拍子木と経験値の音に、周囲へ舞う花びらと輝きを重ねる。 */
    private static void playFlourish(ServerLevel level, LivingEntity entity, double x, double y, double z) {
        level.playSound(null, entity.blockPosition(), ModSounds.HYOSHIGI_COMPLETE.get(),
                SoundSource.PLAYERS, 0.7F, 1.2F);
        level.playSound(null, entity.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS, 0.5F, 1.35F);
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2.0D * i / 8.0D;
            double px = x + Math.cos(angle) * 0.9D;
            double pz = z + Math.sin(angle) * 0.9D;
            level.sendParticles(ParticleTypes.CHERRY_LEAVES, px, y, pz, 3,
                    0.1D, 0.2D, 0.1D, 0.01D);
            level.sendParticles(ParticleTypes.WAX_ON, px, y, pz, 2,
                    0.1D, 0.2D, 0.1D, 0.01D);
        }
    }
}
