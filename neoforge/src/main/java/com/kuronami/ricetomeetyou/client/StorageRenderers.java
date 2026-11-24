package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.shape.PlacementShape;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;
import com.kuronami.ricetomeetyou.storage.StorageKind;
import com.kuronami.ricetomeetyou.storage.ToolRackBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderType;
*///?} else {
import net.minecraft.client.renderer.RenderType;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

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
            packedLight = TopLight.of(container, packedLight);
            int stage = Math.max(1, container.visualStage());
            int seed = (int) container.getBlockPos().asLong();
            StorageKind kind = container.kind();
            PlacementShape shape = kind.placement();
            //? if >=1.21.11 {
            /* Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
            *///?} else {
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
            //?}

            BakedModel filled = PlacedModels.bakedAt(StorageRenderMath.storageModelId(kind, itemId));
            if (filled != null) {
                // 中身を満たすモデルはブロック座標で満杯の高さに描いてあるので、段の分だけ下げて原点に1回描く
                poseStack.pushPose();
                poseStack.translate(0.0D, StorageRenderMath.fillOffsetY(kind, stage), 0.0D);
                PlacedModels.render(filled, poseStack, buffer.getBuffer(RenderType.cutout()),
                        packedLight, packedOverlay);
                poseStack.popPose();
                return;
            }

            // 吊るしは縄の下に1つ吊るすだけなので、升目に並べる描き方はしない。
            // 甕は蓋付きで中身（酒・醤油・油などの液体）は蓋の上に置くので、液体の立体（溜まり）は使わず平たい絵にする
            BakedModel placed = kind == StorageKind.HANGING || kind == StorageKind.JAR ? null : PlacedModels.baked(itemId);
            if (placed != null) {
                int count = StorageRenderMath.visibleCount(kind, stage);
                for (int i = 0; i < count; i++) {
                    StorageRenderMath.CellPlacement at = StorageRenderMath.cellPlacement(kind, i, stage);
                    poseStack.pushPose();
                    if (at == null) {
                        float[] cell = shape.cell(i, stage, 1);
                        poseStack.translate(cell[0] - 0.5D, shape.surfaceY(), cell[1] - 0.5D);
                    } else {
                        // 升目の中心へ寄せてから回し、モデルの中心（0.5, 0.5）を升目に合わせる
                        poseStack.translate(at.x(), at.y(), at.z());
                        poseStack.mulPose(Axis.YP.rotationDegrees(at.yawDeg()));
                        poseStack.translate(-0.5D, 0.0D, -0.5D);
                    }
                    PlacedModels.render(placed, poseStack, buffer.getBuffer(RenderType.cutout()),
                            packedLight, packedOverlay);
                    poseStack.popPose();
                }
                return;
            }

            // 吊るしは面に載せるのではなく、縄の下の中心（surfaceY）に絵の中心を置く。
            double y = kind == StorageKind.HANGING ? shape.surfaceY() : shape.surfaceY() + 0.225D;
            int spriteCount = StorageRenderMath.visibleCount(kind, stage);
            for (int i = 0; i < spriteCount; i++) {
                StorageRenderMath.CellPlacement sprite = StorageRenderMath.spritePlacement(kind, i, stage);
                float[] at = sprite == null ? shape.cell(i, stage, 1)
                        : new float[]{(float) sprite.x(), (float) sprite.z()};
                poseStack.pushPose();
                poseStack.translate(at[0], y + (sprite == null ? 0.0D : sprite.y()), at[1]);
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
            var port = rack.itemPort();
            int seed = (int) rack.getBlockPos().asLong();
            for (int slot = 0; slot < port.getSlots(); slot++) {
                ItemStack stack = port.getStackInSlot(slot);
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
