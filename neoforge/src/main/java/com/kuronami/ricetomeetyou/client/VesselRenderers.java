package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

//? if >=1.21.11 {
/*@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD)
//?}
public final class VesselRenderers {

    private VesselRenderers() {
    }

    //? if >=26.4 {
    /*public static void register() {
        NeoForgeClientRegistrar.blockEntityRenderer(ModBlockEntities.VESSEL_TYPE, VesselRenderer::new);
    }
    *///?} else {
    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        //? if >=1.21.11 {
        /*event.registerBlockEntityRenderer(ModBlockEntities.VESSEL_TYPE.get(), VesselRenderer::new);
        *///?} else {
        event.registerBlockEntityRenderer(ModBlockEntities.VESSEL_TYPE.get(),
                context -> new VesselRenderer());
        //?}
    }
    //?}

    //? if >=1.21.11 {
    /*@SubscribeEvent
    public static void registerPlacedModels(ModelEvent.RegisterStandalone event) {
        Minecraft client = Minecraft.getInstance();
        if (client != null) {
            PlacedModels.registerAll(client.getResourceManager(), event);
        }
    }
    *///?} else {
    @SubscribeEvent
    public static void registerPlacedModels(ModelEvent.RegisterAdditional event) {
        Minecraft client = Minecraft.getInstance();
        if (client != null) {
            PlacedModels.registerAll(client.getResourceManager(), event::register);
        }
    }
    //?}
}
