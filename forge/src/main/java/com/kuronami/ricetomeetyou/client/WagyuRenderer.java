package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.compat.gecko.WagyuGeoRenderer;
import com.kuronami.ricetomeetyou.register.ModEntities;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class WagyuRenderer {

    private WagyuRenderer() {
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WAGYU.get(), WagyuGeoRenderer::create);
    }
}
