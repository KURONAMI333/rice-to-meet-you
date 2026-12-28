package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModParticles;

//? if >=1.21.11 {
/*import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
*///?} else {
import net.minecraft.client.particle.ParticleEngine.SpriteParticleRegistration;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
//?}
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
//? if <26.4 {
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
//?}

//? if >=1.21.11 {
/*@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
//?}
public final class EffectParticleProviders {

    private EffectParticleProviders() {
    }

    //? if >=26.4 {
    /*public static void register() {
        NeoForgeClientRegistrar.spriteParticle(ModParticles.SHITATSUZUMI,
                EffectParticleProviders::shitatsuzumiProvider);
        NeoForgeClientRegistrar.spriteParticle(ModParticles.WASHOKU_STEAM,
                EffectParticleProviders::steamProvider);
        NeoForgeClientRegistrar.spriteParticle(ModParticles.WASHOKU_OIL_SPARK,
                sprites -> vfxProvider(sprites, WashokuVfxParticle.Style.OIL_SPARK));
        NeoForgeClientRegistrar.spriteParticle(ModParticles.WASHOKU_EMBER,
                sprites -> vfxProvider(sprites, WashokuVfxParticle.Style.EMBER));
        NeoForgeClientRegistrar.spriteParticle(ModParticles.WASHOKU_FLOUR_DUST,
                sprites -> vfxProvider(sprites, WashokuVfxParticle.Style.FLOUR_DUST));
        NeoForgeClientRegistrar.spriteParticle(ModParticles.WASHOKU_ICE_FLAKE,
                sprites -> vfxProvider(sprites, WashokuVfxParticle.Style.ICE_FLAKE));
        NeoForgeClientRegistrar.spriteParticle(ModParticles.WASHOKU_SIMMER_BUBBLE,
                sprites -> vfxProvider(sprites, WashokuVfxParticle.Style.SIMMER_BUBBLE));
        NeoForgeClientRegistrar.spriteParticle(ModParticles.WASHOKU_SUPERB_GLINT,
                sprites -> vfxProvider(sprites, WashokuVfxParticle.Style.SUPERB_GLINT));
        NeoForgeClientRegistrar.spriteParticle(ModParticles.WASHOKU_LIPSMACK_SPARK,
                sprites -> vfxProvider(sprites, WashokuVfxParticle.Style.LIPSMACK_SPARK));
    }
    *///?} else if >=1.21.11 {
    /*@SubscribeEvent
    public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SHITATSUZUMI.get(),
                (ParticleResources.SpriteParticleRegistration<SimpleParticleType>) EffectParticleProviders::shitatsuzumiProvider);
        event.registerSpriteSet(ModParticles.WASHOKU_STEAM.get(),
                (ParticleResources.SpriteParticleRegistration<SimpleParticleType>) EffectParticleProviders::steamProvider);
        registerVfx2111(event, ModParticles.WASHOKU_OIL_SPARK.get(), WashokuVfxParticle.Style.OIL_SPARK);
        registerVfx2111(event, ModParticles.WASHOKU_EMBER.get(), WashokuVfxParticle.Style.EMBER);
        registerVfx2111(event, ModParticles.WASHOKU_FLOUR_DUST.get(), WashokuVfxParticle.Style.FLOUR_DUST);
        registerVfx2111(event, ModParticles.WASHOKU_ICE_FLAKE.get(), WashokuVfxParticle.Style.ICE_FLAKE);
        registerVfx2111(event, ModParticles.WASHOKU_SIMMER_BUBBLE.get(), WashokuVfxParticle.Style.SIMMER_BUBBLE);
        registerVfx2111(event, ModParticles.WASHOKU_SUPERB_GLINT.get(), WashokuVfxParticle.Style.SUPERB_GLINT);
        registerVfx2111(event, ModParticles.WASHOKU_LIPSMACK_SPARK.get(), WashokuVfxParticle.Style.LIPSMACK_SPARK);
    }

    private static void registerVfx2111(RegisterParticleProvidersEvent event, SimpleParticleType type,
            WashokuVfxParticle.Style style) {
        ParticleResources.SpriteParticleRegistration<SimpleParticleType> reg =
                sprites -> vfxProvider(sprites, style);
        event.registerSpriteSet(type, reg);
    }
    *///?} else {
    @SubscribeEvent
    public static void register(RegisterParticleProvidersEvent event) {
        SpriteParticleRegistration<SimpleParticleType> shitatsuzumi =
                EffectParticleProviders::shitatsuzumiProvider;
        SpriteParticleRegistration<SimpleParticleType> steam =
                EffectParticleProviders::steamProvider;
        event.registerSpriteSet(ModParticles.SHITATSUZUMI.get(), shitatsuzumi);
        event.registerSpriteSet(ModParticles.WASHOKU_STEAM.get(), steam);
        registerVfxLegacy(event, ModParticles.WASHOKU_OIL_SPARK.get(), WashokuVfxParticle.Style.OIL_SPARK);
        registerVfxLegacy(event, ModParticles.WASHOKU_EMBER.get(), WashokuVfxParticle.Style.EMBER);
        registerVfxLegacy(event, ModParticles.WASHOKU_FLOUR_DUST.get(), WashokuVfxParticle.Style.FLOUR_DUST);
        registerVfxLegacy(event, ModParticles.WASHOKU_ICE_FLAKE.get(), WashokuVfxParticle.Style.ICE_FLAKE);
        registerVfxLegacy(event, ModParticles.WASHOKU_SIMMER_BUBBLE.get(), WashokuVfxParticle.Style.SIMMER_BUBBLE);
        registerVfxLegacy(event, ModParticles.WASHOKU_SUPERB_GLINT.get(), WashokuVfxParticle.Style.SUPERB_GLINT);
        registerVfxLegacy(event, ModParticles.WASHOKU_LIPSMACK_SPARK.get(), WashokuVfxParticle.Style.LIPSMACK_SPARK);
    }

    private static void registerVfxLegacy(RegisterParticleProvidersEvent event, SimpleParticleType type,
            WashokuVfxParticle.Style style) {
        SpriteParticleRegistration<SimpleParticleType> reg = sprites -> vfxProvider(sprites, style);
        event.registerSpriteSet(type, reg);
    }
    //?}

    //? if >=1.21.11 {
    /*private static ParticleProvider<SimpleParticleType> shitatsuzumiProvider(
            net.minecraft.client.particle.SpriteSet sprites) {
        return (type, level, x, y, z, dx, dy, dz, random) ->
                new ShitatsuzumiParticle(level, x, y, z, dx, dy, dz, sprites);
    }

    private static ParticleProvider<SimpleParticleType> steamProvider(
            net.minecraft.client.particle.SpriteSet sprites) {
        return (type, level, x, y, z, dx, dy, dz, random) ->
                new WashokuSteamParticle(level, x, y, z, dx, dy, dz, sprites);
    }

    private static ParticleProvider<SimpleParticleType> vfxProvider(
            net.minecraft.client.particle.SpriteSet sprites, WashokuVfxParticle.Style style) {
        return (type, level, x, y, z, dx, dy, dz, random) ->
                new WashokuVfxParticle(level, x, y, z, dx, dy, dz, sprites, style);
    }
    *///?} else {
    private static ParticleProvider<SimpleParticleType> shitatsuzumiProvider(SpriteSet sprites) {
        return (type, level, x, y, z, dx, dy, dz) -> {
            ShitatsuzumiParticle particle = new ShitatsuzumiParticle(level, x, y, z, dx, dy, dz);
            particle.pickSprite(sprites);
            return particle;
        };
    }

    private static ParticleProvider<SimpleParticleType> steamProvider(SpriteSet sprites) {
        return (type, level, x, y, z, dx, dy, dz) ->
                new WashokuSteamParticle(level, x, y, z, dx, dy, dz, sprites);
    }

    private static ParticleProvider<SimpleParticleType> vfxProvider(SpriteSet sprites,
            WashokuVfxParticle.Style style) {
        return (type, level, x, y, z, dx, dy, dz) ->
                new WashokuVfxParticle(level, x, y, z, dx, dy, dz, sprites, style);
    }
    //?}
}
