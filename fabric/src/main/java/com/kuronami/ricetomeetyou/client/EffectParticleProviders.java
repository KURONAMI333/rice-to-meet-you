package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModParticles;

import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;

public final class EffectParticleProviders {

    private EffectParticleProviders() {
    }

    public static void register() {
        ParticleFactoryRegistry.getInstance().register(ModParticles.SHITATSUZUMI.get(),
                (FabricSpriteProvider sprites) -> {
                    ParticleProvider<SimpleParticleType> provider = (type, level, x, y, z, dx, dy, dz) -> {
                        ShitatsuzumiParticle particle = new ShitatsuzumiParticle(level, x, y, z, dx, dy, dz);
                        particle.pickSprite(sprites);
                        return particle;
                    };
                    return provider;
                });
    }
}
