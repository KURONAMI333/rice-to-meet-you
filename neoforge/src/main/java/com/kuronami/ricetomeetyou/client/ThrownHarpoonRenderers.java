package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModEntities;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 投げた銛のモデルレイヤーとレンダラーの登録（NeoForge）。 */
public final class ThrownHarpoonRenderers {

    private ThrownHarpoonRenderers() {
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ThrownHarpoonModel.LAYER, ThrownHarpoonModel::createLayer);
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.THROWN_HARPOON.get(), ThrownHarpoonRenderer::new);
    }
}
