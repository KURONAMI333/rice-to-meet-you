package com.kuronami.ricetomeetyou.client;
//? if <26.4 {
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//?}

import com.kuronami.ricetomeetyou.compat.gecko.WagyuGeoRenderer;
import com.kuronami.ricetomeetyou.register.ModEntities;

public final class WagyuRenderer {

    private WagyuRenderer() {
    }

    public static void register() {
        //? if >=26.4 {
        /*FabricClientRegistrar.entityRenderer(ModEntities.WAGYU, WagyuGeoRenderer::create);
        *///?} else {
        EntityRendererRegistry.register(ModEntities.WAGYU.get(), WagyuGeoRenderer::create);
        //?}
    }
}
