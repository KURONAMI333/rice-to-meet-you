package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.shape.PlacementShape;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class DeviceRenderers {

    private DeviceRenderers() {
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.DEVICE_TYPE.get(), DeviceItemRenderer::new);
    }

    public static final class DeviceItemRenderer implements BlockEntityRenderer<DeviceBlockEntity> {

        public DeviceItemRenderer(BlockEntityRendererProvider.Context context) {
        }

        @Override
        public void render(DeviceBlockEntity device, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffer, int packedLight, int packedOverlay) {
            packedLight = TopLight.of(device, packedLight);
            int seed = (int) device.getBlockPos().asLong();
            DeviceKind kind = device.deviceKind();
            PlacementShape shape = kind == null ? null : kind.placement();
            for (int slot = 0; slot < device.slotCount(); slot++) {
                ItemStack stack = device.stackInSlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                float[] at = shape == null
                        ? new float[]{0.5F + (slot - 1) * 0.28F, 0.5F} : shape.cell(slot, device.slotCount(), 1);
                double y = shape == null ? 1.05D : shape.surfaceY() + 0.225D;
                poseStack.pushPose();
                poseStack.translate(at[0], y, at[1]);
                poseStack.scale(0.45F, 0.45F, 0.45F);
                HandWorkClientRenderer.applyFor(poseStack, device.getBlockPos());
                Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                        packedLight, packedOverlay, poseStack, buffer, device.getLevel(), seed + slot);
                poseStack.popPose();
            }
        }
    }
}
