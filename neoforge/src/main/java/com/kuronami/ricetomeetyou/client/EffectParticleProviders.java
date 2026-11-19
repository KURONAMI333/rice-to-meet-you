package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModParticles;

import net.minecraft.client.particle.ParticleEngine.SpriteParticleRegistration;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class EffectParticleProviders {

    private EffectParticleProviders() {
    }

    @SubscribeEvent
    public static void register(RegisterParticleProvidersEvent event) {
        SpriteParticleRegistration<SimpleParticleType> registration = EffectParticleProviders::provider;
        event.registerSpriteSet(ModParticles.TSUNOZUTSUMI.get(), registration);
    }

    private static ParticleProvider<SimpleParticleType> provider(SpriteSet sprites) {
        return (type, level, x, y, z, dx, dy, dz) -> {
            TsunozutsumiParticle particle = new TsunozutsumiParticle(level, x, y, z, dx, dy, dz);
            particle.pickSprite(sprites);
            return particle;
        };
    }
}
