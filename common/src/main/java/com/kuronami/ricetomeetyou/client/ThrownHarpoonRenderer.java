package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.gather.ThrownHarpoonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
*///?} else {
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
//?}

/** 投げた銛を進行方向へ向けて3D描画する（バニラの ThrownTridentRenderer と同じ向き）。 */
//? if >=1.21.11 {
/*public final class ThrownHarpoonRenderer extends EntityRenderer<ThrownHarpoonEntity, ThrownHarpoonRenderer.State> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/thrown_harpoon.png");

    private final ThrownHarpoonModel model;

    public ThrownHarpoonRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ThrownHarpoonModel(context.bakeLayer(ThrownHarpoonModel.LAYER));
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0F);
        poseStack.rotateDegrees(Axis.ZP, state.xRot + 90.0F);
        collector.submitModel(this.model, Unit.INSTANCE, poseStack, TEXTURE,
                state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ThrownHarpoonEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.xRot = entity.getXRot(partialTick);
        state.yRot = entity.getYRot(partialTick);
    }

    public static final class State extends EntityRenderState {
        public float xRot;
        public float yRot;
    }
}
*///?} else {
public final class ThrownHarpoonRenderer extends EntityRenderer<ThrownHarpoonEntity> {

    private static final ResourceLocation TEXTURE =
            RL.of("rice_to_meet_you", "textures/entity/thrown_harpoon.png");

    private final ThrownHarpoonModel model;

    public ThrownHarpoonRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ThrownHarpoonModel(context.bakeLayer(ThrownHarpoonModel.LAYER));
    }

    @Override
    public void render(ThrownHarpoonEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) + 90.0F));
        VertexConsumer vertex = buffer.getBuffer(this.model.renderType(TEXTURE));
        //? if >=1.21 {
        this.model.renderToBuffer(poseStack, vertex, packedLight, OverlayTexture.NO_OVERLAY);
        //?} else {
        /*this.model.renderToBuffer(poseStack, vertex, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        *///?}
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownHarpoonEntity entity) {
        return TEXTURE;
    }
}
//?}
