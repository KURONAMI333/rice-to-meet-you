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

    public static final RegistryHolder<SimpleParticleType> WASHOKU_STEAM =
            PARTICLES.register("washoku_steam", () -> new ModParticleType(false));

    public static final RegistryHolder<SimpleParticleType> WASHOKU_OIL_SPARK =
            PARTICLES.register("washoku_oil_spark", () -> new ModParticleType(false));

    public static final RegistryHolder<SimpleParticleType> WASHOKU_EMBER =
            PARTICLES.register("washoku_ember", () -> new ModParticleType(false));

    public static final RegistryHolder<SimpleParticleType> WASHOKU_FLOUR_DUST =
            PARTICLES.register("washoku_flour_dust", () -> new ModParticleType(false));

    public static final RegistryHolder<SimpleParticleType> WASHOKU_ICE_FLAKE =
            PARTICLES.register("washoku_ice_flake", () -> new ModParticleType(false));

    public static final RegistryHolder<SimpleParticleType> WASHOKU_SIMMER_BUBBLE =
            PARTICLES.register("washoku_simmer_bubble", () -> new ModParticleType(false));

    public static final RegistryHolder<SimpleParticleType> WASHOKU_SUPERB_GLINT =
            PARTICLES.register("washoku_superb_glint", () -> new ModParticleType(false));

    public static final RegistryHolder<SimpleParticleType> WASHOKU_LIPSMACK_SPARK =
            PARTICLES.register("washoku_lipsmack_spark", () -> new ModParticleType(false));

    private ModParticles() {
    }

    public static void init() {
    }
}
