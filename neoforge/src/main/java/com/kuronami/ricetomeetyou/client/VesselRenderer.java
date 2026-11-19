package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.serving.ServingVesselBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;

public class VesselRenderer implements BlockEntityRenderer<ServingVesselBlockEntity> {

    @Override
    public void render(ServingVesselBlockEntity vessel, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        var cells = vessel.contents().cellsForPersistence();
        if (cells.isEmpty()) {
            return;
        }
        var grid = vessel.definition().grid();
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        for (var entry : cells.entrySet()) {
            int column = entry.getKey() % grid.columns();
            int row = entry.getKey() / grid.columns();
            float x = grid.columns() == 1 ? 0.5F : 0.2F + 0.6F * column / (grid.columns() - 1);
            float z = grid.rows() == 1 ? 0.5F : 0.2F + 0.6F * row / (grid.rows() - 1);
            pose.pushPose();
            pose.translate(x, 1.05D, z);
            pose.scale(0.45F, 0.45F, 0.45F);
            itemRenderer.renderStatic(entry.getValue(), ItemDisplayContext.FIXED,
                    light, overlay, pose, buffer, vessel.getLevel(), 0);
            pose.popPose();
        }
    }
}
