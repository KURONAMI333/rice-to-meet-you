package com.kuronami.ricetomeetyou.client;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.register.ModEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.CodModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 生け簀の窓から見える水面と泳ぐ魚（描画だけ。実体は湧かせない）。 */
public final class FishTankRenderers {

    private static final ResourceLocation WATER_TEXTURE =
            com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "textures/block/water_still.png");

    private FishTankRenderers() {
    }

    public static void register() {
        BlockEntityRendererRegistry.register(ModBlockEntities.FISH_TANK_TYPE.get(), FishTankRenderer::new);
    }

    public static final class FishTankRenderer implements BlockEntityRenderer<FishTankBlockEntity> {

        private final CodModel<RiceFish> model;

        public FishTankRenderer(BlockEntityRendererProvider.Context context) {
            this.model = new CodModel<>(context.bakeLayer(FishRenderers.TUNA_LAYER));
        }

        @Override
        public void render(FishTankBlockEntity tank, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffer, int packedLight, int packedOverlay) {
            Level level = tank.getLevel();
            if (level == null) {
                return;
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
            BlockPos origin = tank.getBlockPos();
            for (int i = 0; i < fish.size(); i++) {
                ItemStack stack = fish.get(i);
                FishSpecies species = FishSpecies.forFishItem(stack.getItem()).orElse(null);
                if (species == null) {
                    continue;
                }
                EntityType<RiceFish> type = typeFor(species);
                if (type == null) {
                    continue;
                }
                RiceFish display = type.create(level);
                if (display == null) {
                    continue;
                }
                FishSizeData data = FishSizes.data(stack);
                display.setSizeData(data);
                BlockPos cell = waterCells.get(i % waterCells.size());
                float phase = (time * 0.045F) + i * 1.7F;
                poseStack.pushPose();
                poseStack.translate(cell.getX() - origin.getX() + 0.5F + Math.sin(phase) * 0.18F,
                        cell.getY() - origin.getY() + 0.42F + Math.sin(phase * 1.3F) * 0.12F,
                        cell.getZ() - origin.getZ() + 0.5F + Math.cos(phase) * 0.18F);
                poseStack.mulPose(com.mojang.math.Axis.YP.rotation((float) Math.cos(phase) * 0.8F));
                float scale = Math.min(0.8F, Math.max(0.25F, data.size() * 0.36F));
                poseStack.scale(scale, scale, scale);
                ResourceLocation texture = com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you",
                        "textures/entity/fish/" + species.id() + ".png");
                this.model.setupAnim(display, 0.0F, 0.0F, (float) time + i, 0.0F, 0.0F);
                //? if >=1.21 {
                this.model.renderToBuffer(poseStack,
                        buffer.getBuffer(RenderType.entityCutout(texture)),
                        packedLight, packedOverlay, 0xFFFFFFFF);
                //?} else {
                /*this.model.renderToBuffer(poseStack,
                        buffer.getBuffer(RenderType.entityCutout(texture)),
                        packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
                *///?}
                poseStack.popPose();
            }
            if (tank.hasWater()) {
                renderSurface(poseStack, buffer, packedLight, packedOverlay);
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
                //? if >=1.21 {
                consumer.addVertex(pose, c[0], 0.93F, c[1]).setColor(0x3F, 0x76, 0xE4, 0xC0)
                        .setUv(c[2], c[3]).setOverlay(packedOverlay).setLight(packedLight)
                        .setNormal(pose, 0.0F, 1.0F, 0.0F);
                //?} else {
                /*consumer.vertex(pose.pose(), c[0], 0.93F, c[1]).color(0x3F, 0x76, 0xE4, 0xC0)
                        .uv(c[2], c[3]).overlayCoords(packedOverlay).uv2(packedLight)
                        .normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
                *///?}
            }
        }

        private static EntityType<RiceFish> typeFor(FishSpecies species) {
            return switch (species) {
                case TUNA -> ModEntities.TUNA.get();
                case SHRIMP -> ModEntities.SHRIMP.get();
                case BONITO -> ModEntities.BONITO.get();
                case SEA_BREAM -> ModEntities.SEA_BREAM.get();
                case MACKEREL -> ModEntities.MACKEREL.get();
                case YELLOWTAIL -> ModEntities.YELLOWTAIL.get();
                case OCTOPUS -> ModEntities.OCTOPUS.get();
                case EEL -> ModEntities.EEL.get();
            };
        }
    }
}
