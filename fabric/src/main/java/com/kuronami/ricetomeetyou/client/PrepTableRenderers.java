package com.kuronami.ricetomeetyou.client;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;


public final class PrepTableRenderers {

    private PrepTableRenderers() {
    }
    public static void register() {
        BlockEntityRendererRegistry.register(ModBlockEntities.PREP_TABLE.get(), PrepTableRenderer::new);
    }
}
