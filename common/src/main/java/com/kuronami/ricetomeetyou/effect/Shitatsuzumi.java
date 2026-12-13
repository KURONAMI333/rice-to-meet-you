package com.kuronami.ricetomeetyou.effect;

import com.kuronami.ricetomeetyou.register.ModParticles;
import com.kuronami.ricetomeetyou.register.ModSounds;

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
        level.playSound(null, entity.blockPosition(), ModSounds.SHITATSUZUMI.get(),
                SoundSource.PLAYERS, 1.0F, 1.0F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ModParticles.SHITATSUZUMI.get(), x, y, z,
                    PARTICLE_COUNT, 0.35D, 0.35D, 0.35D, 0.08D);
        }
    }
}
