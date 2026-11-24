package com.kuronami.ricetomeetyou.client;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;

import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.register.ModEntities;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.CodModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class FishRenderers {

    public static final ModelLayerLocation TUNA_LAYER = layer("tuna");
    public static final ModelLayerLocation SHRIMP_LAYER = layer("shrimp");
    public static final ModelLayerLocation BONITO_LAYER = layer("bonito");
    public static final ModelLayerLocation SEA_BREAM_LAYER = layer("sea_bream");
    public static final ModelLayerLocation MACKEREL_LAYER = layer("mackerel");
    public static final ModelLayerLocation YELLOWTAIL_LAYER = layer("yellowtail");
    public static final ModelLayerLocation OCTOPUS_LAYER = layer("octopus");
    public static final ModelLayerLocation EEL_LAYER = layer("eel");

    private FishRenderers() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", name), "main");
    }

    private static ResourceLocation texture(String name) {
        return com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "textures/entity/fish/" + name + ".png");
    }

    public static void registerLayers() {
        EntityModelLayerRegistry.registerModelLayer(TUNA_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SHRIMP_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(BONITO_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SEA_BREAM_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MACKEREL_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(YELLOWTAIL_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(OCTOPUS_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(EEL_LAYER, CodModel::createBodyLayer);
    }

    public static void register() {
        EntityRendererRegistry.register(ModEntities.TUNA.get(),
                context -> new FishRenderer(context, TUNA_LAYER, texture("tuna")));
        EntityRendererRegistry.register(ModEntities.SHRIMP.get(),
                context -> new FishRenderer(context, SHRIMP_LAYER, texture("shrimp")));
        EntityRendererRegistry.register(ModEntities.BONITO.get(),
                context -> new FishRenderer(context, BONITO_LAYER, texture("bonito")));
        EntityRendererRegistry.register(ModEntities.SEA_BREAM.get(),
                context -> new FishRenderer(context, SEA_BREAM_LAYER, texture("sea_bream")));
        EntityRendererRegistry.register(ModEntities.MACKEREL.get(),
                context -> new FishRenderer(context, MACKEREL_LAYER, texture("mackerel")));
        EntityRendererRegistry.register(ModEntities.YELLOWTAIL.get(),
                context -> new FishRenderer(context, YELLOWTAIL_LAYER, texture("yellowtail")));
        EntityRendererRegistry.register(ModEntities.OCTOPUS.get(),
                context -> new FishRenderer(context, OCTOPUS_LAYER, texture("octopus")));
        EntityRendererRegistry.register(ModEntities.EEL.get(),
                context -> new FishRenderer(context, EEL_LAYER, texture("eel")));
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
