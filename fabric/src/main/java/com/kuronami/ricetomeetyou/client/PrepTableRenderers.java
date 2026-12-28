package com.kuronami.ricetomeetyou.client;
//? if <26.4 {
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
//?}

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;


public final class PrepTableRenderers {

    private PrepTableRenderers() {
    }
    public static void register() {
        //? if >=26.4 {
        /*FabricClientRegistrar.blockEntityRenderer(ModBlockEntities.PREP_TABLE, PrepTableRenderer::new);
        *///?} else {
        BlockEntityRendererRegistry.register(ModBlockEntities.PREP_TABLE.get(), PrepTableRenderer::new);
        //?}
    }
}
