package com.kuronami.ricetomeetyou.client;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//? if >=1.21.11 {
/*import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
//?}

import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.client.FishModelLayers;
import com.kuronami.ricetomeetyou.register.ModEntities;

import com.mojang.blaze3d.vertex.PoseStack;

//? if >=1.21.11 {
/*import net.minecraft.client.model.animal.fish.CodModel;
*///?} else {
import net.minecraft.client.model.CodModel;
//?}
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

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
        //? if >=1.21.11 {
        /*return new ModelLayerLocation(Identifier.fromNamespaceAndPath("rice_to_meet_you", name), "main");
        *///?} else if >=1.21 {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", name), "main");
        //?} else {
        /*return new ModelLayerLocation(com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", name), "main");
        *///?}
    }

    //? if >=1.21.11 {
    /*private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/fish/" + name + ".png");
    }
    *///?} else {
    private static ResourceLocation texture(String name) {
        return com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "textures/entity/fish/" + name + ".png");
    }
    //?}

    public static void registerLayers() {
        //? if >=1.21.11 {
        /*ModelLayerRegistry.registerModelLayer(TUNA_LAYER, CodModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(SHRIMP_LAYER, FishModelLayers::shrimp);
        ModelLayerRegistry.registerModelLayer(BONITO_LAYER, CodModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(SEA_BREAM_LAYER, FishModelLayers::seaBream);
        ModelLayerRegistry.registerModelLayer(MACKEREL_LAYER, CodModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(YELLOWTAIL_LAYER, CodModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(OCTOPUS_LAYER, FishModelLayers::octopus);
        ModelLayerRegistry.registerModelLayer(EEL_LAYER, FishModelLayers::eel);
        *///?} else {
        EntityModelLayerRegistry.registerModelLayer(TUNA_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SHRIMP_LAYER, FishModelLayers::shrimp);
        EntityModelLayerRegistry.registerModelLayer(BONITO_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SEA_BREAM_LAYER, FishModelLayers::seaBream);
        EntityModelLayerRegistry.registerModelLayer(MACKEREL_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(YELLOWTAIL_LAYER, CodModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(OCTOPUS_LAYER, FishModelLayers::octopus);
        EntityModelLayerRegistry.registerModelLayer(EEL_LAYER, FishModelLayers::eel);
        //?}
    }

    public static void register() {
        EntityRendererRegistry.register(ModEntities.TUNA.get(),
                context -> new FishRenderer(context, FishSpecies.TUNA, TUNA_LAYER, texture("tuna")));
        EntityRendererRegistry.register(ModEntities.SHRIMP.get(),
                context -> new FishRenderer(context, FishSpecies.SHRIMP, SHRIMP_LAYER, texture("shrimp")));
        EntityRendererRegistry.register(ModEntities.BONITO.get(),
                context -> new FishRenderer(context, FishSpecies.BONITO, BONITO_LAYER, texture("bonito")));
        EntityRendererRegistry.register(ModEntities.SEA_BREAM.get(),
                context -> new FishRenderer(context, FishSpecies.SEA_BREAM, SEA_BREAM_LAYER, texture("sea_bream")));
        EntityRendererRegistry.register(ModEntities.MACKEREL.get(),
                context -> new FishRenderer(context, FishSpecies.MACKEREL, MACKEREL_LAYER, texture("mackerel")));
        EntityRendererRegistry.register(ModEntities.YELLOWTAIL.get(),
                context -> new FishRenderer(context, FishSpecies.YELLOWTAIL, YELLOWTAIL_LAYER, texture("yellowtail")));
        EntityRendererRegistry.register(ModEntities.OCTOPUS.get(),
                context -> new FishRenderer(context, FishSpecies.OCTOPUS, OCTOPUS_LAYER, texture("octopus")));
        EntityRendererRegistry.register(ModEntities.EEL.get(),
                context -> new FishRenderer(context, FishSpecies.EEL, EEL_LAYER, texture("eel")));
    }

    //? if >=1.21.11 {
    /*static final class FishRenderState extends LivingEntityRenderState {
        public float renderScale;
    }

    static final class FishRenderer extends MobRenderer<RiceFish, FishRenderState, EntityModel<LivingEntityRenderState>> {

        private final Identifier texture;

        FishRenderer(EntityRendererProvider.Context context, FishSpecies species, ModelLayerLocation layer, Identifier texture) {
            super(context, FishModels.create(species, context.bakeLayer(layer)), 0.35f);
            this.texture = texture;
        }

        @Override
        public FishRenderState createRenderState() {
            return new FishRenderState();
        }

        @Override
        public void extractRenderState(RiceFish fish, FishRenderState state, float partialTick) {
            super.extractRenderState(fish, state, partialTick);
            state.renderScale = fish.renderScale();
        }

        @Override
        public Identifier getTextureLocation(FishRenderState state) {
            return this.texture;
        }

        @Override
        protected void scale(FishRenderState state, PoseStack pose) {
            float renderScale = state.renderScale;
            pose.scale(renderScale, renderScale, renderScale);
        }
    }
    *///?} else {
    static final class FishRenderer extends MobRenderer<RiceFish, EntityModel<RiceFish>> {

        private final ResourceLocation texture;

        FishRenderer(EntityRendererProvider.Context context, FishSpecies species, ModelLayerLocation layer, ResourceLocation texture) {
            super(context, FishModels.create(species, context.bakeLayer(layer)), 0.35f);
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
    //?}
}
