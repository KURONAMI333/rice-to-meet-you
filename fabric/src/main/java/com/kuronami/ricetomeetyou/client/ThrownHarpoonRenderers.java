package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModEntities;

//? if <26.4 {
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//?}
//? if >=1.21.11 {
/*import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
//?}

/** 投げた銛のモデルレイヤーとレンダラーの登録（Fabric）。 */
public final class ThrownHarpoonRenderers {

    private ThrownHarpoonRenderers() {
    }

    public static void registerLayers() {
        //? if >=1.21.11 {
        /*ModelLayerRegistry.registerModelLayer(ThrownHarpoonModel.LAYER, ThrownHarpoonModel::createLayer);
        *///?} else {
        EntityModelLayerRegistry.registerModelLayer(ThrownHarpoonModel.LAYER, ThrownHarpoonModel::createLayer);
        //?}
    }

    public static void register() {
        //? if >=26.4 {
        /*FabricClientRegistrar.entityRenderer(ModEntities.THROWN_HARPOON, ThrownHarpoonRenderer::new);
        *///?} else {
        EntityRendererRegistry.register(ModEntities.THROWN_HARPOON.get(), ThrownHarpoonRenderer::new);
        //?}
    }
}
