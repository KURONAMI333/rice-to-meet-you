package com.kuronami.ricetomeetyou.client;

//? if >=1.21.11 {
/*import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/// 器の空き升目に出す「まだ置いていない料理」の影。26.x のアイテム描画は
/// 不透明な itemRenderType で積まれるので、そのまま submit すると半透明にならない。
/// ここでは submitItem だけを半透明の板へ差し替え、それ以外はそのまま次の collector へ渡す。
class GhostOrderedSubmit implements OrderedSubmitNodeCollector {

    final OrderedSubmitNodeCollector delegate;
    final float alpha;

    GhostOrderedSubmit(OrderedSubmitNodeCollector delegate, float alpha) {
        this.delegate = delegate;
        this.alpha = alpha;
    }

    @Override
    public void submitItem(PoseStack poseStack, ItemDisplayContext displayContext, int lightCoords, int overlayCoords,
            int outlineColor, int[] tintLayers, ItemQuads quads, ItemStackRenderState.FoilType foilType) {
        if (outlineColor != 0 || quads.isEmpty()) {
            // 選択枠の輪郭と空の板は影では出さない。
            return;
        }
        // エンチャントの光りは不透明前提の絵なので、影では光らせず素の板だけを出す。
        for (BakedQuad quad : quads.all()) {
            BakedQuad.MaterialInfo material = quad.materialInfo();
            RenderType type = material.sprite().atlasLocation().equals(TextureAtlas.LOCATION_BLOCKS)
                    ? Sheets.translucentBlockItemSheet()
                    : Sheets.translucentItemSheet();
            int color = tint(material, tintLayers);
            this.delegate.submitCustomGeometry(poseStack, type, (pose, buffer) -> {
                QuadInstance instance = new QuadInstance();
                instance.setLightCoords(lightCoords);
                instance.setOverlayCoords(overlayCoords);
                instance.setColor(color);
                buffer.putBakedQuad(pose, quad, instance);
            });
        }
    }

    private int tint(BakedQuad.MaterialInfo material, int[] tintLayers) {
        int index = material.tintIndex();
        int base = material.isTinted() && index >= 0 && index < tintLayers.length ? tintLayers[index] : -1;
        int alpha = (int) (((base >>> 24) & 0xFF) * this.alpha);
        return (base & 0x00FFFFFF) | (alpha << 24);
    }

    @Override
    public void submitShadow(PoseStack poseStack, float radius, List<EntityRenderState.ShadowPiece> pieces) {
        this.delegate.submitShadow(poseStack, radius, pieces);
    }

    @Override
    public void submitNameTag(PoseStack poseStack, @Nullable Vec3 nameTagAttachment, int offset, Component name,
            boolean seeThrough, int lightCoords, CameraRenderState camera) {
        this.delegate.submitNameTag(poseStack, nameTagAttachment, offset, name, seeThrough, lightCoords, camera);
    }

    @Override
    public void submitText(PoseStack poseStack, float x, float y, FormattedCharSequence string, boolean dropShadow,
            Font.DisplayMode displayMode, int lightCoords, int color, int backgroundColor, int outlineColor) {
        this.delegate.submitText(poseStack, x, y, string, dropShadow, displayMode, lightCoords, color, backgroundColor,
                outlineColor);
    }

    @Override
    public void submitTextBackground(PoseStack poseStack, float x0, float y0, float x1, float y1, int color,
            Font.DisplayMode displayMode, int lightCoords) {
        this.delegate.submitTextBackground(poseStack, x0, y0, x1, y1, color, displayMode, lightCoords);
    }

    @Override
    public void submitFlame(PoseStack poseStack, EntityRenderState renderState, Quaternionf rotation) {
        this.delegate.submitFlame(poseStack, renderState, rotation);
    }

    @Override
    public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState leashState) {
        this.delegate.submitLeash(poseStack, leashState);
    }

    @Override
    public <S> void submitModel(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType,
            int lightCoords, int overlayCoords, int tintedColor, @Nullable UvMapping uvMapping, int outlineColor) {
        this.delegate.submitModel(model, state, poseStack, renderType, lightCoords, overlayCoords, tintedColor,
                uvMapping, outlineColor);
    }

    @Override
    public <S> void submitCrumblingOverlay(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType,
            int lightCoords, int overlayCoords, int tintedColor,
            ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        this.delegate.submitCrumblingOverlay(model, state, poseStack, renderType, lightCoords, overlayCoords,
                tintedColor, crumblingOverlay);
    }

    @Override
    public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState,
            int outlineColor) {
        this.delegate.submitMovingBlock(poseStack, movingBlockRenderState, outlineColor);
    }

    @Override
    public void submitBlockModel(PoseStack poseStack, RenderType renderType, List<BlockStateModelPart> parts,
            int[] tintLayers, int lightCoords, int overlayCoords, int outlineColor) {
        this.delegate.submitBlockModel(poseStack, renderType, parts, tintLayers, lightCoords, overlayCoords,
                outlineColor);
    }

    @Override
    public void submitBreakingBlockModel(PoseStack poseStack, List<BlockStateModelPart> parts, int progress,
            boolean isBlockTranslucent) {
        this.delegate.submitBreakingBlockModel(poseStack, parts, progress, isBlockTranslucent);
    }

    @Override
    public void submitShapeOutline(PoseStack poseStack, VoxelShape shape, RenderType renderType, int color,
            float width, boolean afterTerrain) {
        this.delegate.submitShapeOutline(poseStack, shape, renderType, color, width, afterTerrain);
    }

    @Override
    public void submitCustomGeometry(PoseStack poseStack, RenderType renderType,
            SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
        this.delegate.submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
    }

    @Override
    public void submitQuadParticleGroup(QuadParticleRenderState particles) {
        this.delegate.submitQuadParticleGroup(particles);
    }

    @Override
    public void submitGizmoPrimitives(DrawableGizmoPrimitives.Group group, CameraRenderState camera,
            boolean onTop) {
        this.delegate.submitGizmoPrimitives(group, camera, onTop);
    }
}

/// {@link GhostOrderedSubmit} を通常の collector として使うための入口。
public final class GhostItemSubmit extends GhostOrderedSubmit implements SubmitNodeCollector {

    private final SubmitNodeCollector root;

    public GhostItemSubmit(SubmitNodeCollector delegate, float alpha) {
        super(delegate, alpha);
        this.root = delegate;
    }

    @Override
    public OrderedSubmitNodeCollector order(int order) {
        return new GhostOrderedSubmit(this.root.order(order), this.alpha);
    }
}
*///?}
