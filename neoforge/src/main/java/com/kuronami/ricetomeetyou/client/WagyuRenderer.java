package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.compat.gecko.WagyuGeoRenderer;
import com.kuronami.ricetomeetyou.register.ModEntities;

//? if <26.4 {
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//?}

public final class WagyuRenderer {

    private WagyuRenderer() {
    }

    //? if >=26.4 {
    /*public static void register() {
        NeoForgeClientRegistrar.entityRenderer(ModEntities.WAGYU, WagyuGeoRenderer::create);
    }
    *///?} else {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WAGYU.get(), WagyuGeoRenderer::create);
    }
    //?}
}
