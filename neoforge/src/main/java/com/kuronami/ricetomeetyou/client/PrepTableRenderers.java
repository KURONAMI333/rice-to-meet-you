package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

//? if >=1.21.11 {
/*@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
//?}
public final class PrepTableRenderers {

    private PrepTableRenderers() {
    }

    @SubscribeEvent
    static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.PREP_TABLE.get(), PrepTableRenderer::new);
    }
}
