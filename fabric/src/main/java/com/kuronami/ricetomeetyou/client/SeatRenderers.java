package com.kuronami.ricetomeetyou.client;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

import com.kuronami.ricetomeetyou.register.ModEntities;

import net.minecraft.client.renderer.entity.NoopRenderer;

/** 座布団の座りエンティティは見えないので、何も描かない renderer を付ける。 */
public final class SeatRenderers {

    private SeatRenderers() {
    }

    public static void register() {
        EntityRendererRegistry.register(ModEntities.SEAT.get(), NoopRenderer::new);
    }
}
