package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DeviceRenderer implements BlockEntityRenderer<DeviceBlockEntity> {

    @Override
    public void render(DeviceBlockEntity device, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        for (int slot = 0; slot < DeviceBlockEntity.SLOTS; slot++) {
            ItemStack stack = device.stackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            float x = slot == DeviceBlockEntity.INPUT_A ? 0.34F
                    : slot == DeviceBlockEntity.INPUT_B ? 0.66F : 0.5F;
            float z = slot == DeviceBlockEntity.OUTPUT ? 0.68F : 0.36F;
            pose.pushPose();
            pose.translate(x, 1.05D, z);
            pose.scale(0.4F, 0.4F, 0.4F);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED,
                    light, overlay, pose, buffer, device.getLevel(), 0);
            pose.popPose();
        }
    }
}
