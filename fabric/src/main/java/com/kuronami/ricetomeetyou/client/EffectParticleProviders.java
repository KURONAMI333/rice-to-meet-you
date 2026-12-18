package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModParticles;

//? if >=1.21.11 {
/*import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
*///?} else {
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.ParticleProvider;
//?}
import net.minecraft.core.particles.SimpleParticleType;

public final class EffectParticleProviders {

    private EffectParticleProviders() {
    }

    public static void register() {
        //? if >=1.21.11 {
        /*ParticleProviderRegistry.getInstance().register(ModParticles.SHITATSUZUMI.get(),
                sprites -> shitatsuzumiProvider(sprites));
        ParticleProviderRegistry.getInstance().register(ModParticles.WASHOKU_STEAM.get(),
                sprites -> steamProvider(sprites));
        *///?} else {
        ParticleFactoryRegistry.getInstance().register(ModParticles.SHITATSUZUMI.get(),
                (FabricSpriteProvider sprites) -> {
                    ParticleProvider<SimpleParticleType> provider = (type, level, x, y, z, dx, dy, dz) -> {
                        ShitatsuzumiParticle particle = new ShitatsuzumiParticle(level, x, y, z, dx, dy, dz);
                        particle.pickSprite(sprites);
                        return particle;
                    };
                    return provider;
                });
        ParticleFactoryRegistry.getInstance().register(ModParticles.WASHOKU_STEAM.get(),
                (FabricSpriteProvider sprites) -> {
                    ParticleProvider<SimpleParticleType> provider = (type, level, x, y, z, dx, dy, dz) ->
                            new WashokuSteamParticle(level, x, y, z, dx, dy, dz, sprites);
                    return provider;
                });
        //?}
    }

    //? if >=1.21.11 {
    /*private static ParticleProvider<SimpleParticleType> shitatsuzumiProvider(SpriteSet sprites) {
        return (type, level, x, y, z, dx, dy, dz, random) ->
                new ShitatsuzumiParticle(level, x, y, z, dx, dy, dz, sprites);
    }

    private static ParticleProvider<SimpleParticleType> steamProvider(SpriteSet sprites) {
        return (type, level, x, y, z, dx, dy, dz, random) ->
                new WashokuSteamParticle(level, x, y, z, dx, dy, dz, sprites);
    }
    *///?}
}
