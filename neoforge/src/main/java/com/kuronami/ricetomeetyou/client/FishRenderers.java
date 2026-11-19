package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.register.ModEntities;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.CodModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class FishRenderers {

    public static final ModelLayerLocation TUNA_LAYER = layer("tuna");
    public static final ModelLayerLocation SHRIMP_LAYER = layer("shrimp");
    public static final ModelLayerLocation BONITO_LAYER = layer("bonito");

    private FishRenderers() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", name), "main");
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/fish/" + name + ".png");
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TUNA_LAYER, CodModel::createBodyLayer);
        event.registerLayerDefinition(SHRIMP_LAYER, CodModel::createBodyLayer);
        event.registerLayerDefinition(BONITO_LAYER, CodModel::createBodyLayer);
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TUNA.get(),
                context -> new FishRenderer(context, TUNA_LAYER, texture("tuna")));
        event.registerEntityRenderer(ModEntities.SHRIMP.get(),
                context -> new FishRenderer(context, SHRIMP_LAYER, texture("shrimp")));
        event.registerEntityRenderer(ModEntities.BONITO.get(),
                context -> new FishRenderer(context, BONITO_LAYER, texture("bonito")));
    }

    static final class FishRenderer extends MobRenderer<RiceFish, CodModel<RiceFish>> {

        private final ResourceLocation texture;

        FishRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, ResourceLocation texture) {
            super(context, new CodModel<>(context.bakeLayer(layer)), 0.35f);
            this.texture = texture;
        }

        @Override
        public ResourceLocation getTextureLocation(RiceFish fish) {
            return this.texture;
        }

        @Override
        protected void scale(RiceFish fish, PoseStack pose, float partialTick) {
            float renderScale = fish.renderScale();
            pose.scale(renderScale, renderScale, renderScale);
        }
    }
}
