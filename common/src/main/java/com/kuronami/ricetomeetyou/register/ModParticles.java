package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

public final class ModParticles {

    public static final RegistrationProvider<net.minecraft.core.particles.ParticleType<?>> PARTICLES =
            RegistrationProvider.get(Registries.PARTICLE_TYPE, RiceToMeetYou.MODID);

    public static final RegistryHolder<SimpleParticleType> SHITATSUZUMI =
            PARTICLES.register("shitatsuzumi", () -> new ModParticleType(true));

    private ModParticles() {
    }

    public static void init() {
    }
}
