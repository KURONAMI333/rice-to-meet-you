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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

//? if >=1.21.11 {
/*@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
//?}
public final class EffectParticleProviders {

    private EffectParticleProviders() {
    }

    @SubscribeEvent
    public static void register(RegisterParticleProvidersEvent event) {
        //? if >=1.21.11 {
        /*ParticleResources.SpriteParticleRegistration<SimpleParticleType> shitatsuzumi =
                sprites -> shitatsuzumiProvider(sprites);
        ParticleResources.SpriteParticleRegistration<SimpleParticleType> steam =
                sprites -> steamProvider(sprites);
        *///?} else {
        SpriteParticleRegistration<SimpleParticleType> shitatsuzumi =
                EffectParticleProviders::shitatsuzumiProvider;
        SpriteParticleRegistration<SimpleParticleType> steam =
                EffectParticleProviders::steamProvider;
        //?}
        event.registerSpriteSet(ModParticles.SHITATSUZUMI.get(), shitatsuzumi);
        event.registerSpriteSet(ModParticles.WASHOKU_STEAM.get(), steam);
    }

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
    //?}
}
