package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD)
public final class VesselRenderers {

    private VesselRenderers() {
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.VESSEL_TYPE.get(),
                context -> new VesselRenderer());
    }

    @SubscribeEvent
    public static void registerPlacedModels(ModelEvent.RegisterAdditional event) {
        Minecraft client = Minecraft.getInstance();
        if (client != null) {
            PlacedModels.registerAll(client.getResourceManager(), event::register);
        }
    }
}
