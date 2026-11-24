package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;

//? if >=1.21.11 {
/*@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
//?}
public final class VesselRenderers {

    private VesselRenderers() {
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        //? if >=1.21.11 {
        /*event.registerBlockEntityRenderer(ModBlockEntities.VESSEL_TYPE.get(), VesselRenderer::new);
        *///?} else {
        event.registerBlockEntityRenderer(ModBlockEntities.VESSEL_TYPE.get(),
                context -> new VesselRenderer());
        //?}
    }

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
