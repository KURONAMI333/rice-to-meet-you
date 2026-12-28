package com.kuronami.ricetomeetyou.compat.gecko;

import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.entity.Wagyu;

//? if >=1.21.11 {
/*import com.geckolib.model.GeoModel;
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
 * 黒毛和牛の GeckoLib {@code GeoEntityRenderer}。
 * 子牛（{@code isBaby()}）時は 0.55 倍で描画する。
 */
//? if >=1.21.11 {
/*public final class WagyuGeoRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<Wagyu, R> {

    private static final float BABY_SCALE = 0.55F;

    public WagyuGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new WagyuGeoModel());
        this.shadowRadius = 0.7F;
    }

    public static <R extends LivingEntityRenderState & GeoRenderState> EntityRenderer<Wagyu, ?> create(
            EntityRendererProvider.Context context) {
        return new WagyuGeoRenderer<>(context);
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<R> renderPassInfo, float widthScale, float heightScale) {
        float scale = renderPassInfo.renderState() instanceof LivingEntityRenderState living && living.isBaby
                ? BABY_SCALE : 1.0F;
        super.scaleModelForRender(renderPassInfo, widthScale * scale, heightScale * scale);
    }

    private static final class WagyuGeoModel extends GeoModel<Wagyu> {
        @Override
        public Identifier getModelResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "entity/wagyu");
        }

        @Override
        public Identifier getTextureResource(GeoRenderState state) {
            return RL.of("rice_to_meet_you", "textures/entity/wagyu.png");
        }

        @Override
        public Identifier getAnimationResource(Wagyu animatable) {
            return RL.of("rice_to_meet_you", "entity/wagyu");
        }
    }
}
*///?} else {
public final class WagyuGeoRenderer extends GeoEntityRenderer<Wagyu> {

    private static final float BABY_SCALE = 0.55F;

    public WagyuGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new WagyuGeoModel());
        this.shadowRadius = 0.7F;
    }

    public static WagyuGeoRenderer create(EntityRendererProvider.Context context) {
        return new WagyuGeoRenderer(context);
    }

    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack,
                                    Wagyu animatable, BakedGeoModel model, boolean isReRender,
                                    float partialTick, int packedLight, int packedOverlay) {
        float scale = animatable.isBaby() ? BABY_SCALE : 1.0F;
        super.scaleModelForRender(widthScale * scale, heightScale * scale, poseStack, animatable, model,
                isReRender, partialTick, packedLight, packedOverlay);
    }

    private static final class WagyuGeoModel extends GeoModel<Wagyu> {
        @Override
        public ResourceLocation getModelResource(Wagyu animatable) {
            return RL.of("rice_to_meet_you", "geo/entity/wagyu.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(Wagyu animatable) {
            return RL.of("rice_to_meet_you", "textures/entity/wagyu.png");
        }

        @Override
        public ResourceLocation getAnimationResource(Wagyu animatable) {
            return RL.of("rice_to_meet_you", "animations/entity/wagyu.animation.json");
        }
    }
}
//?}
