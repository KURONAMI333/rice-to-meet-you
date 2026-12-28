package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.compat.gecko.FishTankGeoProxy;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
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
import net.minecraftforge.client.event.EntityRenderersEvent;

/** 生け簀の窓から見える水面と泳ぐ魚（描画だけ。実体は湧かせない）。 */
public final class FishTankRenderers {

    private static final ResourceLocation WATER_TEXTURE =
            new ResourceLocation("minecraft", "textures/block/water_still.png");

    private FishTankRenderers() {
    }

    /** 泳ぐ中心を収める安全域（ブロック内の相対座標）。 */
    private static final float SWIM_MIN = 0.18F;
    private static final float SWIM_MAX = 0.82F;
    /** ガラスの内側（0.06..0.94）に魚体が収まる最大半径。 */
    private static final float MAX_EXTENT = 0.32F;

    /** 魚モデルの原点から、水平方向に最も遠い頂点までの距離（ブロック、scale=1）。 */
    private static float bodyRadius(FishSpecies species) {
        return switch (species) {
            case EEL -> 0.77F;
            case SHRIMP -> 0.85F;
            case OCTOPUS -> 0.69F;
            case SEA_BREAM -> 0.63F;
            default -> 0.69F;
        };
    }

    /** 魚体がガラス外に出ないよう、泳ぐ中心を安全域と魚体半径の両方から収める。 */
    private static float swimCenter(float offset, float extent) {
        float min = Math.max(SWIM_MIN, 0.06F + extent);
        float max = Math.min(SWIM_MAX, 0.94F - extent);
        if (min > max) {
            return 0.5F;
        }
        return Math.min(max, Math.max(min, 0.5F + offset));
    }

    /** 魚体がガラス内に収まる最大まで縮めた表示倍率。 */
    private static float bodyScale(float scale, FishSpecies species) {
        float radius = bodyRadius(species);
        if (radius * scale <= MAX_EXTENT) {
            return scale;
        }
        return MAX_EXTENT / radius;
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.FISH_TANK_TYPE.get(), FishTankRenderer::new);
    }

    public static final class FishTankRenderer implements BlockEntityRenderer<FishTankBlockEntity> {

        public FishTankRenderer(BlockEntityRendererProvider.Context context) {
        }

        @Override
        public void render(FishTankBlockEntity tank, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffer, int packedLight, int packedOverlay) {
            Level level = tank.getLevel();
            if (level == null) {
                return;
            }
            if (tank.hasWater()) {
                renderSurface(poseStack, buffer, packedLight, packedOverlay);
            }
            List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, tank.getBlockPos());
            if (cluster.isEmpty() || cluster.get(0) != tank) {
                return;
            }
            List<BlockPos> waterCells = cluster.stream().filter(FishTankBlockEntity::hasWater)
                    .map(FishTankBlockEntity::getBlockPos).toList();
            if (waterCells.isEmpty()) {
                return;
            }
            long time = level.getGameTime() + (long) partialTick;
            List<ItemStack> fish = FishTankBlockEntity.allFish(cluster);
            for (int i = 0; i < fish.size(); i++) {
                ItemStack stack = fish.get(i);
                FishSpecies species = FishSpecies.forFishItem(stack.getItem()).orElse(null);
                if (species == null) {
                    continue;
                }
                FishSizeData data = FishSizes.data(stack);
                BlockPos cell = waterCells.get(i % waterCells.size());
                float phase = (time * 0.045F) + i * 1.7F;
                float scale = bodyScale(Math.min(0.8F, Math.max(0.25F, data.size() * 0.36F)), species);
                float extent = bodyRadius(species) * scale;
                poseStack.pushPose();
                poseStack.translate(cell.getX() - tank.getBlockPos().getX()
                        + swimCenter((float) Math.sin(phase) * 0.18F, extent),
                        cell.getY() - tank.getBlockPos().getY() + 0.42F + Math.sin(phase * 1.3F) * 0.12F,
                        cell.getZ() - tank.getBlockPos().getZ()
                        + swimCenter((float) Math.cos(phase) * 0.18F, extent));
                poseStack.mulPose(com.mojang.math.Axis.YP.rotation((float) Math.cos(phase) * 0.8F));
                poseStack.scale(scale, scale, scale);
                FishTankGeoProxy.render(poseStack, buffer, packedLight, partialTick, species, tank.getBlockPos(), i);
                poseStack.popPose();
            }
        }

        private static void renderSurface(PoseStack poseStack, MultiBufferSource buffer,
                                          int packedLight, int packedOverlay) {
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(WATER_TEXTURE));
            PoseStack.Pose pose = poseStack.last();
            // entityTranslucent は色と法線が要る。欠けると水を入れた生け簀を描いた時点で落ちた。
            // water_still.png は 32 コマの縦長（16×512）で色の無い灰色。1コマ目だけを使い、バニラの水の色で塗る。
            float frame = 1.0F / 32.0F;
            float[][] corners = {{0.06F, 0.06F, 0.0F, 0.0F}, {0.06F, 0.94F, 0.0F, frame},
                    {0.94F, 0.94F, 1.0F, frame}, {0.94F, 0.06F, 1.0F, 0.0F}};
            for (float[] c : corners) {
                consumer.vertex(pose.pose(), c[0], 0.93F, c[1]).color(0x3F, 0x76, 0xE4, 0xC0)
                        .uv(c[2], c[3]).overlayCoords(packedOverlay).uv2(packedLight)
                        .normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
            }
        }
    }
}
