package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;
import com.kuronami.ricetomeetyou.storage.ToolRackBlockEntity;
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
import net.neoforged.neoforge.items.IItemHandler;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class StorageRenderers {

    private StorageRenderers() {
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.FOOD_STORAGE.get(), FoodRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TOOL_RACK.get(), RackRenderer::new);
    }

    public static final class FoodRenderer implements BlockEntityRenderer<FoodContainerBlockEntity> {

        public FoodRenderer(BlockEntityRendererProvider.Context context) {
        }

        @Override
        public void render(FoodContainerBlockEntity container, float partialTick, PoseStack poseStack,
                MultiBufferSource buffer, int packedLight, int packedOverlay) {
            ItemStack stack = container.storedStack();
            if (stack.isEmpty()) {
                return;
            }
            int stage = Math.max(1, container.visualStage());
            int seed = (int) container.getBlockPos().asLong();
            for (int i = 0; i < stage; i++) {
                poseStack.pushPose();
                float offset = (i - (stage - 1) / 2.0F) * 0.18F;
                poseStack.translate(0.5D + offset, 1.04D, 0.5D);
                poseStack.scale(0.45F, 0.45F, 0.45F);
                Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                        packedLight, packedOverlay, poseStack, buffer, container.getLevel(), seed + i);
                poseStack.popPose();
            }
        }
    }

    public static final class RackRenderer implements BlockEntityRenderer<ToolRackBlockEntity> {

        public RackRenderer(BlockEntityRendererProvider.Context context) {
        }

        @Override
        public void render(ToolRackBlockEntity rack, float partialTick, PoseStack poseStack,
                MultiBufferSource buffer, int packedLight, int packedOverlay) {
            IItemHandler handler = rack.itemHandler();
            int seed = (int) rack.getBlockPos().asLong();
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                poseStack.pushPose();
                poseStack.translate(0.2D + slot * 0.2D, 0.78D, 0.5D);
                poseStack.scale(0.5F, 0.5F, 0.5F);
                Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                        packedLight, packedOverlay, poseStack, buffer, rack.getLevel(), seed + slot);
                poseStack.popPose();
            }
        }
    }
}
