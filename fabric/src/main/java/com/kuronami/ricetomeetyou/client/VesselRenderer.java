package com.kuronami.ricetomeetyou.client;

import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.serving.ServingVesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselBlock;
import com.kuronami.ricetomeetyou.serving.VesselShape;
//? if >=1.21 {
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
//?}
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class VesselRenderer implements BlockEntityRenderer<ServingVesselBlockEntity> {

    @Override
    public void render(ServingVesselBlockEntity vessel, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        light = TopLight.of(vessel, light);
        Map<Integer, ItemStack> cells = vessel.contents().cellsForPersistence();
        // 座卓など低い天板の上では、器のブロックモデル（*_sink<N>）と同じ分だけ中身も下げる。
        double sink = VesselBlock.sinkOffset(vessel.getBlockState());
        pose.pushPose();
        pose.translate(0.0D, sink, 0.0D);
        var grid = vessel.definition().grid();
        VesselShape shape = vessel.definition().shape();
        double dishY = shape.serveY() + 0.225D;
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        for (Map.Entry<Integer, ItemStack> entry : cells.entrySet()) {
            float[] position = vessel.definition().isStacking()
                    ? vessel.definition().stackCell(entry.getKey())
                    : shape.cell(entry.getKey(), grid.columns(), grid.rows());
            double raised = vessel.definition().isStacking() ? position[2] : 0.0D;
            pose.pushPose();
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(entry.getValue().getItem());
            BakedModel whole = PlacedModels.bakedWhole(itemId);
            BakedModel placed = whole == null ? PlacedModels.baked(itemId) : null;
            if (whole != null) {
                // 器ごとのモデルは器のブロック座標で描いてあるので、升目に関係なく原点に1回描く。
                // 器の内側いっぱいに広がるので手の動きは掛けない（回すと角が器の縁を抜ける）。
                PlacedModels.render(whole, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
            } else if (placed != null) {
                pose.translate(position[0] - 0.5D, shape.serveY() + raised, position[1] - 0.5D);
                HandWorkClientRenderer.applyForModel(pose, vessel.getBlockPos());
                PlacedModels.render(placed, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
            } else {
                pose.translate(position[0], dishY + raised, position[1]);
                pose.scale(0.45F, 0.45F, 0.45F);
                HandWorkClientRenderer.applyFor(pose, vessel.getBlockPos());
                itemRenderer.renderStatic(entry.getValue(), ItemDisplayContext.FIXED,
                        light, overlay, pose, buffer, vessel.getLevel(), 0);
            }
            pose.popPose();
        }
        renderShadow(vessel, grid.columns(), grid.rows(), cells, itemRenderer, pose, buffer, light, overlay);
        pose.popPose();
    }

    private static void renderShadow(ServingVesselBlockEntity vessel, int columns, int rows,
                                     Map<Integer, ItemStack> cells, ItemRenderer itemRenderer,
                                     PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        List<String> shadow = vessel.shadowItems();
        if (shadow.isEmpty()) {
            return;
        }
        VesselShape shape = vessel.definition().shape();
        double shadowY = shape.serveY() + 0.19D;
        //? if >=1.21 {
        MultiBufferSource.BufferSource ghostBuffer = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
        //?} else {
        /*MultiBufferSource.BufferSource ghostBuffer =
                MultiBufferSource.immediate(com.mojang.blaze3d.vertex.Tesselator.getInstance().getBuilder());
        *///?}
        MultiBufferSource translucent = renderType -> new GhostVertexConsumer(
                ghostBuffer.getBuffer(RenderType.translucent()));
        for (int index = 0; index < shadow.size(); index++) {
            if (cells.containsKey(index)) {
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(shadow.get(index));
            if (id == null) {
                continue;
            }
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item == Items.AIR) {
                continue;
            }
            float[] position = shape.cell(index, columns, rows);
            pose.pushPose();
            BakedModel placed = PlacedModels.baked(id);
            if (placed != null) {
                pose.translate(position[0] - 0.5D, shape.serveY(), position[1] - 0.5D);
                PlacedModels.render(placed, pose, translucent.getBuffer(RenderType.cutout()), light, overlay);
            } else {
                pose.translate(position[0], shadowY, position[1]);
                pose.scale(0.38F, 0.38F, 0.38F);
                itemRenderer.renderStatic(new ItemStack(item), ItemDisplayContext.FIXED,
                        light, overlay, pose, translucent, vessel.getLevel(), 0);
            }
            pose.popPose();
        }
        ghostBuffer.endBatch();
    }

    //? if >=1.21 {
    private static final class GhostVertexConsumer implements VertexConsumer {

        private final VertexConsumer delegate;

        private GhostVertexConsumer(VertexConsumer delegate) {
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            this.delegate.setColor(red, green, blue, (int) (alpha * 0.35F));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            this.delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.delegate.setNormal(x, y, z);
            return this;
        }
    }
    //?} else {
    /*private static final class GhostVertexConsumer implements VertexConsumer {

        private final VertexConsumer delegate;

        private GhostVertexConsumer(VertexConsumer delegate) {
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            this.delegate.color(red, green, blue, (int) (alpha * 0.35F));
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            this.delegate.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            this.delegate.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            this.delegate.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            this.delegate.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            this.delegate.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
            this.delegate.defaultColor(red, green, blue, alpha);
        }

        @Override
        public void unsetDefaultColor() {
            this.delegate.unsetDefaultColor();
        }
    }
    *///?}
}
