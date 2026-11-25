package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.Minecraft;

public final class VesselRenderers {

    private VesselRenderers() {
    }

    public static void register() {
        //? if >=1.21.11 {
        /*BlockEntityRendererRegistry.register(ModBlockEntities.VESSEL_TYPE.get(), VesselRenderer::new);
        *///?} else {
        BlockEntityRendererRegistry.register(ModBlockEntities.VESSEL_TYPE.get(),
                context -> (net.minecraft.client.renderer.blockentity.BlockEntityRenderer<
                        com.kuronami.ricetomeetyou.serving.VesselBlockEntity>) (Object) new VesselRenderer());
        //?}
    }

    public static void registerPlacedModels() {
        //? if >=1.21.11 {
        /*ModelLoadingPlugin.register(PlacedModels::registerAll);
        *///?} else {
        ModelLoadingPlugin.register(context -> {
            Minecraft client = Minecraft.getInstance();
            if (client != null) {
                //? if >=1.21 {
                PlacedModels.registerAll(client.getResourceManager(), model -> context.addModels(model.id()));
                //?} else {
                /*PlacedModels.registerAll(client.getResourceManager(), model -> context.addModels(model));
                *///?}
            }
        });
        //?}
    }
}
