package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.shape.PlacementShape;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;
import com.kuronami.ricetomeetyou.storage.StorageKind;
import com.kuronami.ricetomeetyou.storage.ToolRackBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

//? if >=1.21.11 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
*///?} else {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

//? if >=1.21.11 {
/*@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
//?}
public final class StorageRenderers {

    private StorageRenderers() {
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.FOOD_STORAGE.get(), FoodRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TOOL_RACK.get(), RackRenderer::new);
    }

    //? if >=1.21.11 {
    /*public static final class FoodRenderer
            implements BlockEntityRenderer<FoodContainerBlockEntity, FoodRenderer.State> {

        public static class State extends BlockEntityRenderState {
            public boolean visible;
            public int light;
            public int stage;
            public int seed;
            public StorageKind kind;
            public BlockStateModel filled;
            public BlockStateModel placed;
            public final ItemStackRenderState item = new ItemStackRenderState();
        }

        private final ItemModelResolver itemModelResolver;

        public FoodRenderer(BlockEntityRendererProvider.Context context) {
            this.itemModelResolver = context.itemModelResolver();
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(FoodContainerBlockEntity container, State state, float partialTick,
                Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
            BlockEntityRenderer.super.extractRenderState(container, state, partialTick, cameraPosition, breakProgress);
            ItemStack stack = container.storedStack();
            state.visible = !stack.isEmpty();
            if (!state.visible) {
                return;
            }
            state.light = TopLight.of(container, state.lightCoords);
            state.stage = Math.max(1, container.visualStage());
            state.seed = (int) container.getBlockPos().asLong();
            state.kind = container.kind();
            Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
            state.filled = PlacedModels.bakedAt(StorageRenderMath.storageModelId(state.kind, itemId));
            if (state.filled == null
                    && state.kind != StorageKind.HANGING && state.kind != StorageKind.JAR) {
                state.placed = PlacedModels.baked(itemId);
            }
            itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED,
                    container.getLevel(), null, state.seed);
        }

        @Override
        public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
            if (!state.visible) {
                return;
            }
            if (state.filled != null) {
                // 中身を満たすモデルはブロック座標で満杯の高さに描いてあるので、段の分だけ下げて原点に1回描く
                poseStack.pushPose();
                poseStack.translate(0.0D, StorageRenderMath.fillOffsetY(state.kind, state.stage), 0.0D);
                PlacedModels.submit(state.filled, poseStack, collector, state.light, OverlayTexture.NO_OVERLAY);
                poseStack.popPose();
                return;
            }

            // 吊るしは縄の下に1つ吊るすだけなので、升目に並べる描き方はしない。
            // 甕は蓋付きで中身（酒・醤油・油などの液体）は蓋の上に置くので、液体の立体（溜まり）は使わず平たい絵にする
            if (state.placed != null) {
                PlacementShape shape = state.kind.placement();
                int count = StorageRenderMath.visibleCount(state.kind, state.stage);
                for (int i = 0; i < count; i++) {
                    StorageRenderMath.CellPlacement at = StorageRenderMath.cellPlacement(state.kind, i, state.stage);
                    poseStack.pushPose();
                    if (at == null) {
                        float[] cell = shape.cell(i, state.stage, 1);
                        poseStack.translate(cell[0] - 0.5D, shape.surfaceY(), cell[1] - 0.5D);
                    } else {
                        // 升目の中心へ寄せてから回し、モデルの中心（0.5, 0.5）を升目に合わせる
                        poseStack.translate(at.x(), at.y(), at.z());
                        poseStack.rotate(Axis.YP.rotationDegrees(at.yawDeg()));
                        poseStack.translate(-0.5D, 0.0D, -0.5D);
                    }
                    PlacedModels.submit(state.placed, poseStack, collector, state.light, OverlayTexture.NO_OVERLAY);
                    poseStack.popPose();
                }
                return;
            }

            // 吊るしは面に載せるのではなく、縄の下の中心（surfaceY）に絵の中心を置く。
            PlacementShape shape = state.kind.placement();
            double y = state.kind == StorageKind.HANGING ? shape.surfaceY() : shape.surfaceY() + 0.225D;
            int spriteCount = StorageRenderMath.visibleCount(state.kind, state.stage);
            for (int i = 0; i < spriteCount; i++) {
                StorageRenderMath.CellPlacement sprite = StorageRenderMath.spritePlacement(state.kind, i, state.stage);
                float[] at = sprite == null ? shape.cell(i, state.stage, 1)
                        : new float[]{(float) sprite.x(), (float) sprite.z()};
                poseStack.pushPose();
                poseStack.translate(at[0], y + (sprite == null ? 0.0D : sprite.y()), at[1]);
                poseStack.scale(0.45F, 0.45F, 0.45F);
                state.item.submit(poseStack, collector, state.light, OverlayTexture.NO_OVERLAY, 0);
                poseStack.popPose();
            }
        }
    }

    public static final class RackRenderer
            implements BlockEntityRenderer<ToolRackBlockEntity, RackRenderer.State> {

        public static class State extends BlockEntityRenderState {
            public int light;
            public int seed;
            public ItemStackRenderState[] items = new ItemStackRenderState[0];
        }

        private final ItemModelResolver itemModelResolver;

        public RackRenderer(BlockEntityRendererProvider.Context context) {
            this.itemModelResolver = context.itemModelResolver();
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(ToolRackBlockEntity rack, State state, float partialTick,
                Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
            BlockEntityRenderer.super.extractRenderState(rack, state, partialTick, cameraPosition, breakProgress);
            state.light = TopLight.of(rack, state.lightCoords);
            state.seed = (int) rack.getBlockPos().asLong();
            var port = rack.itemPort();
            state.items = new ItemStackRenderState[port.getSlots()];
            for (int slot = 0; slot < port.getSlots(); slot++) {
                state.items[slot] = new ItemStackRenderState();
                ItemStack stack = port.getStackInSlot(slot);
                if (!stack.isEmpty()) {
                    itemModelResolver.updateForTopItem(state.items[slot], stack, ItemDisplayContext.FIXED,
                            rack.getLevel(), null, state.seed + slot);
                }
            }
        }

        @Override
        public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
            for (int slot = 0; slot < state.items.length; slot++) {
                if (state.items[slot].isEmpty()) {
                    continue;
                }
                poseStack.pushPose();
                poseStack.translate(0.2D + slot * 0.2D, 0.78D, 0.5D);
                poseStack.scale(0.5F, 0.5F, 0.5F);
                state.items[slot].submit(poseStack, collector, state.light, OverlayTexture.NO_OVERLAY, 0);
                poseStack.popPose();
            }
        }
    }
}
*///?} else {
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
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());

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
//?}
