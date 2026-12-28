package com.kuronami.ricetomeetyou.client;
//? if <26.4 {
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//?}

import com.kuronami.ricetomeetyou.register.ModEntities;

import net.minecraft.client.renderer.entity.NoopRenderer;

/** 座布団の座りエンティティは見えないので、何も描かない renderer を付ける。 */
public final class SeatRenderers {

    private SeatRenderers() {
    }

    public static void register() {
        //? if >=26.4 {
        /*FabricClientRegistrar.entityRenderer(ModEntities.SEAT, NoopRenderer::new);
        *///?} else {
        EntityRendererRegistry.register(ModEntities.SEAT.get(), NoopRenderer::new);
        //?}
    }
}
