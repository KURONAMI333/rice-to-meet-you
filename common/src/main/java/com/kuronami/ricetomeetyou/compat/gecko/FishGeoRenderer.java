package com.kuronami.ricetomeetyou.compat.gecko;

import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.RiceFish;

//? if >=1.21.11 {
/*import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
*///?} else {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
//?}

/**
 * 魚 8 種の GeckoLib {@code GeoEntityRenderer}。
 * {@link RiceFish#renderScale()} の個体サイズ倍率を描画時に適用する。
 */
//? if >=1.21.11 {
/*public final class FishGeoRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<RiceFish, R> {

    private static final DataTicket<Float> FISH_SCALE =
            DataTickets.create("rice_to_meet_you:fish_scale", Float.class);

    public FishGeoRenderer(EntityRendererProvider.Context context, FishSpecies species) {
        super(context, new FishGeoModel(species));
        this.shadowRadius = 0.35F;
    }

    public static <R extends LivingEntityRenderState & GeoRenderState> EntityRenderer<RiceFish, ?> create(
            EntityRendererProvider.Context context, FishSpecies species) {
        return new FishGeoRenderer<>(context, species);
    }

    @Override
    public void addRenderData(RiceFish animatable, Void relatedObject, R renderState, float partialTick) {
        super.addRenderData(animatable, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(FISH_SCALE, animatable.renderScale());
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<R> renderPassInfo, float widthScale, float heightScale) {
        float scale = renderPassInfo.getOrDefaultGeckolibData(FISH_SCALE, 1.0F);
        super.scaleModelForRender(renderPassInfo, widthScale * scale, heightScale * scale);
    }

    private static final class FishGeoModel extends GeoModel<RiceFish> {
        private final FishSpecies species;

        FishGeoModel(FishSpecies species) {
            this.species = species;
        }

        @Override
        public Identifier getModelResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "entity/" + this.species.id());
        }

        @Override
        public Identifier getTextureResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "textures/entity/fish/" + this.species.id() + ".png");
        }

        @Override
        public Identifier getAnimationResource(RiceFish animatable) {
            return RL.of("rice_to_meet_you", "entity/" + this.species.id());
        }
    }
}
*///?} else {
public final class FishGeoRenderer extends GeoEntityRenderer<RiceFish> {

    public FishGeoRenderer(EntityRendererProvider.Context context, FishSpecies species) {
        super(context, new FishGeoModel(species));
        this.shadowRadius = 0.35F;
    }

    public static FishGeoRenderer create(EntityRendererProvider.Context context, FishSpecies species) {
        return new FishGeoRenderer(context, species);
    }

    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack,
                                    RiceFish animatable, BakedGeoModel model, boolean isReRender,
                                    float partialTick, int packedLight, int packedOverlay) {
        float scale = animatable.renderScale();
        super.scaleModelForRender(widthScale * scale, heightScale * scale, poseStack, animatable, model,
                isReRender, partialTick, packedLight, packedOverlay);
    }

    private static final class FishGeoModel extends GeoModel<RiceFish> {
        private final FishSpecies species;

        FishGeoModel(FishSpecies species) {
            this.species = species;
        }

        @Override
        public ResourceLocation getModelResource(RiceFish animatable) {
            return RL.of("rice_to_meet_you", "geo/entity/" + this.species.id() + ".geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(RiceFish animatable) {
            return RL.of("rice_to_meet_you", "textures/entity/fish/" + this.species.id() + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(RiceFish animatable) {
            return RL.of("rice_to_meet_you", "animations/entity/" + this.species.id() + ".animation.json");
        }
    }
}
//?}
