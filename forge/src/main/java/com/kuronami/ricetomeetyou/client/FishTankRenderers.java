package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.compat.gecko.FishTankGeoProxy;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.gather.FishTankBlock;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.FishTankSwimLayout;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** 生け簀の水面と、連結クラスター全域を原寸大で泳ぐ魚（描画専用）。 */
public final class FishTankRenderers {

    private static final float WATER_Y = 0.89F;
    private static final float EDGE_INSET = 0.06F;

    private static final ResourceLocation WATER_TEXTURE =
            new ResourceLocation("minecraft", "textures/block/water_still.png");

    private FishTankRenderers() {
    }

    private static boolean hasWaterAbove(Level level, BlockPos pos) {
        return level.getBlockEntity(pos.above()) instanceof FishTankBlockEntity above && above.hasWater();
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.FISH_TANK_TYPE.get(), FishTankRenderer::new);
    }

    public static final class FishTankRenderer implements BlockEntityRenderer<FishTankBlockEntity> {

        public FishTankRenderer(BlockEntityRendererProvider.Context context) {
        }

        @Override
        public boolean shouldRenderOffScreen(FishTankBlockEntity tank) {
            return true;
        }

        @Override
        public void render(FishTankBlockEntity tank, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffer, int packedLight, int packedOverlay) {
            Level level = tank.getLevel();
            if (level == null) {
                return;
            }
            BlockState blockState = tank.getBlockState();
            if (tank.hasWater() && (!blockState.getValue(FishTankBlock.UP)
                    || !hasWaterAbove(level, tank.getBlockPos()))) {
                renderSurface(poseStack, buffer, packedLight, packedOverlay, blockState, level.getGameTime());
            }
            if (blockState.getValue(FishTankBlock.DOWN)
                    || blockState.getValue(FishTankBlock.NORTH)
                    || blockState.getValue(FishTankBlock.WEST)) {
                return;
            }
            List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, tank.getBlockPos());
            if (!FishTankSwimLayout.isCanonicalAnchor(tank.getBlockPos(), cluster)) {
                return;
            }
            List<BlockPos> waterCells = cluster.stream().filter(FishTankBlockEntity::hasWater)
                    .map(FishTankBlockEntity::getBlockPos).toList();
            if (waterCells.isEmpty()) {
                return;
            }
            double timeTicks = level.getGameTime() + (double) partialTick;
            List<ItemStack> fish = FishTankBlockEntity.allFish(cluster);
            for (int i = 0; i < fish.size(); i++) {
                ItemStack stack = fish.get(i);
                FishSpecies species = FishSpecies.forFishItem(stack.getItem()).orElse(null);
                if (species == null) {
                    continue;
                }
                FishSizeData data = FishSizes.data(stack);
                FishTankSwimLayout.SwimPose swim = FishTankSwimLayout.computePose(
                        i, fish.size(), timeTicks, species, data, tank.getBlockPos(), waterCells);
                poseStack.pushPose();
                poseStack.translate(swim.x(), swim.y(), swim.z());
                poseStack.mulPose(com.mojang.math.Axis.YP.rotation(swim.yaw()));
                poseStack.scale(swim.scale(), swim.scale(), swim.scale());
                FishTankGeoProxy.render(poseStack, buffer, packedLight, partialTick, species, tank.getBlockPos(), i);
                poseStack.popPose();
            }
        }

        private static void renderSurface(PoseStack poseStack, MultiBufferSource buffer,
                                          int packedLight, int packedOverlay,
                                          BlockState blockState, long gameTime) {
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(WATER_TEXTURE));
            PoseStack.Pose pose = poseStack.last();
            int frameIdx = (int) ((gameTime / 2L) % 32L);
            float v0 = frameIdx / 32.0F;
            float v1 = (frameIdx + 1) / 32.0F;
            float x0 = blockState.getValue(FishTankBlock.WEST) ? 0.0F : EDGE_INSET;
            float x1 = blockState.getValue(FishTankBlock.EAST) ? 1.0F : (1.0F - EDGE_INSET);
            float z0 = blockState.getValue(FishTankBlock.NORTH) ? 0.0F : EDGE_INSET;
            float z1 = blockState.getValue(FishTankBlock.SOUTH) ? 1.0F : (1.0F - EDGE_INSET);
            float[][] corners = {{x0, z0, x0, v0}, {x0, z1, x0, v1},
                    {x1, z1, x1, v1}, {x1, z0, x1, v0}};
            for (float[] c : corners) {
                consumer.vertex(pose.pose(), c[0], WATER_Y, c[1]).color(0x38, 0x92, 0xCC, 0x98)
                        .uv(c[2], c[3]).overlayCoords(packedOverlay).uv2(packedLight)
                        .normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            }
        }
    }
}
