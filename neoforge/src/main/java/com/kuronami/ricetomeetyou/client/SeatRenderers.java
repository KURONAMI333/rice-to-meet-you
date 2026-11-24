package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModEntities;

import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 座布団の座りエンティティは見えないので、何も描かない renderer を付ける。 */
public final class SeatRenderers {

    private SeatRenderers() {
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SEAT.get(), NoopRenderer::new);
    }
}
