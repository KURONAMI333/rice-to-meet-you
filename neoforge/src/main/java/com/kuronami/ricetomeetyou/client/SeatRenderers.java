package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModEntities;

import net.minecraft.client.renderer.entity.NoopRenderer;
//? if <26.4 {
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//?}

/** 座布団の座りエンティティは見えないので、何も描かない renderer を付ける。 */
public final class SeatRenderers {

    private SeatRenderers() {
    }

    //? if >=26.4 {
    /*public static void register() {
        NeoForgeClientRegistrar.entityRenderer(ModEntities.SEAT, NoopRenderer::new);
    }
    *///?} else {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SEAT.get(), NoopRenderer::new);
    }
    //?}
}
