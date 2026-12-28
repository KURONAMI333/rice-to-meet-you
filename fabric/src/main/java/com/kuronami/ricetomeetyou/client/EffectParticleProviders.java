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
        registerVfxModern(ModParticles.WASHOKU_OIL_SPARK.get(), WashokuVfxParticle.Style.OIL_SPARK);
        registerVfxModern(ModParticles.WASHOKU_EMBER.get(), WashokuVfxParticle.Style.EMBER);
        registerVfxModern(ModParticles.WASHOKU_FLOUR_DUST.get(), WashokuVfxParticle.Style.FLOUR_DUST);
        registerVfxModern(ModParticles.WASHOKU_ICE_FLAKE.get(), WashokuVfxParticle.Style.ICE_FLAKE);
        registerVfxModern(ModParticles.WASHOKU_SIMMER_BUBBLE.get(), WashokuVfxParticle.Style.SIMMER_BUBBLE);
        registerVfxModern(ModParticles.WASHOKU_SUPERB_GLINT.get(), WashokuVfxParticle.Style.SUPERB_GLINT);
        registerVfxModern(ModParticles.WASHOKU_LIPSMACK_SPARK.get(), WashokuVfxParticle.Style.LIPSMACK_SPARK);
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
        registerVfxLegacy(ModParticles.WASHOKU_OIL_SPARK.get(), WashokuVfxParticle.Style.OIL_SPARK);
        registerVfxLegacy(ModParticles.WASHOKU_EMBER.get(), WashokuVfxParticle.Style.EMBER);
        registerVfxLegacy(ModParticles.WASHOKU_FLOUR_DUST.get(), WashokuVfxParticle.Style.FLOUR_DUST);
        registerVfxLegacy(ModParticles.WASHOKU_ICE_FLAKE.get(), WashokuVfxParticle.Style.ICE_FLAKE);
        registerVfxLegacy(ModParticles.WASHOKU_SIMMER_BUBBLE.get(), WashokuVfxParticle.Style.SIMMER_BUBBLE);
        registerVfxLegacy(ModParticles.WASHOKU_SUPERB_GLINT.get(), WashokuVfxParticle.Style.SUPERB_GLINT);
        registerVfxLegacy(ModParticles.WASHOKU_LIPSMACK_SPARK.get(), WashokuVfxParticle.Style.LIPSMACK_SPARK);
        //?}
    }

    //? if >=1.21.11 {
    /*private static void registerVfxModern(SimpleParticleType particle, WashokuVfxParticle.Style style) {
        ParticleProviderRegistry.getInstance().register(particle, sprites -> vfxProvider(sprites, style));
    }

    private static ParticleProvider<SimpleParticleType> shitatsuzumiProvider(SpriteSet sprites) {
        return (type, level, x, y, z, dx, dy, dz, random) ->
                new ShitatsuzumiParticle(level, x, y, z, dx, dy, dz, sprites);
    }

    private static ParticleProvider<SimpleParticleType> steamProvider(SpriteSet sprites) {
        return (type, level, x, y, z, dx, dy, dz, random) ->
                new WashokuSteamParticle(level, x, y, z, dx, dy, dz, sprites);
    }

    private static ParticleProvider<SimpleParticleType> vfxProvider(SpriteSet sprites,
            WashokuVfxParticle.Style style) {
        return (type, level, x, y, z, dx, dy, dz, random) ->
                new WashokuVfxParticle(level, x, y, z, dx, dy, dz, sprites, style);
    }
    *///?} else {
    private static void registerVfxLegacy(SimpleParticleType particle, WashokuVfxParticle.Style style) {
        ParticleFactoryRegistry.getInstance().register(particle,
                (FabricSpriteProvider sprites) -> {
                    ParticleProvider<SimpleParticleType> provider = (type, level, x, y, z, dx, dy, dz) ->
                            new WashokuVfxParticle(level, x, y, z, dx, dy, dz, sprites, style);
                    return provider;
                });
    }
    //?}
}
