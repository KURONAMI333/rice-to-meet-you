package com.kuronami.ricetomeetyou.client;

import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

import java.util.EnumMap;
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

//? if >=1.21.11 {
/*import net.minecraft.client.model.animal.fish.CodModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
*///?} else {
import net.minecraft.client.model.CodModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
//?}
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 生け簀の窓から見える水面と泳ぐ魚（描画だけ。実体は湧かせない）。 */
public final class FishTankRenderers {

    //? if >=1.21.11 {
    /* private static final Identifier WATER_TEXTURE =
    *///?} else {
    private static final ResourceLocation WATER_TEXTURE =
    //?}
            //? if >=1.21.11 {
            /* Identifier.fromNamespaceAndPath("minecraft", "textures/block/water_still.png");
            *///?} else if >=1.21 {
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/water_still.png");
            //?} else {
            /*com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "textures/block/water_still.png");
            *///?}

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

    public static void register() {
        BlockEntityRendererRegistry.register(ModBlockEntities.FISH_TANK_TYPE.get(), FishTankRenderer::new);
    }

    //? if >=1.21.11 {
    /*public static final class FishTankRenderer
            implements BlockEntityRenderer<FishTankBlockEntity, FishTankRenderer.State> {

        public static class State extends BlockEntityRenderState {
            public int light;
            public boolean hasWater;
            public List<Fish> fish = List.of();
        }

        private record Fish(Vec3 position, float yaw, float scale, Identifier texture, float age, FishSpecies species) {
        }

        private final EnumMap<FishSpecies, EntityModel<LivingEntityRenderState>> models = new EnumMap<>(FishSpecies.class);
        private final LivingEntityRenderState animation = new LivingEntityRenderState();

        public FishTankRenderer(BlockEntityRendererProvider.Context context) {
            for (FishSpecies species : FishSpecies.values()) {
                this.models.put(species, FishModels.create(species, context.bakeLayer(layerFor(species))));
            }
        }
        private static net.minecraft.client.model.geom.ModelLayerLocation layerFor(FishSpecies species) {
            return switch (species) {
                case TUNA -> FishRenderers.TUNA_LAYER;
                case SHRIMP -> FishRenderers.SHRIMP_LAYER;
                case BONITO -> FishRenderers.BONITO_LAYER;
                case SEA_BREAM -> FishRenderers.SEA_BREAM_LAYER;
                case MACKEREL -> FishRenderers.MACKEREL_LAYER;
                case YELLOWTAIL -> FishRenderers.YELLOWTAIL_LAYER;
                case OCTOPUS -> FishRenderers.OCTOPUS_LAYER;
                case EEL -> FishRenderers.EEL_LAYER;
            };
        }


        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(FishTankBlockEntity tank, State state, float partialTick,
                Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
            BlockEntityRenderer.super.extractRenderState(tank, state, partialTick, cameraPosition, breakProgress);
            Level level = tank.getLevel();
            if (level == null) {
                state.hasWater = false;
                return;
            }
            state.hasWater = tank.hasWater();
            state.light = TopLight.of(tank, state.lightCoords);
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
            var prepared = new java.util.ArrayList<Fish>();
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
                RiceFish display = type.create(level, EntitySpawnReason.COMMAND);
                if (display == null) {
                    continue;
                }
                FishSizeData data = FishSizes.data(stack);
                display.setSizeData(data);
                BlockPos cell = waterCells.get(i % waterCells.size());
                float phase = (time * 0.045F) + i * 1.7F;
                float scale = bodyScale(Math.min(0.8F, Math.max(0.25F, data.size() * 0.36F)), species);
                float extent = bodyRadius(species) * scale;
                Vec3 position = new Vec3(cell.getX() - tank.getBlockPos().getX()
                        + swimCenter((float) Math.sin(phase) * 0.18F, extent),
                        cell.getY() - tank.getBlockPos().getY() + 0.42F + Math.sin(phase * 1.3F) * 0.12F,
                        cell.getZ() - tank.getBlockPos().getZ()
                        + swimCenter((float) Math.cos(phase) * 0.18F, extent));
                float yaw = (float) Math.cos(phase) * 0.8F;
                Identifier texture = Identifier.fromNamespaceAndPath("rice_to_meet_you",
                        "textures/entity/fish/" + species.id() + ".png");
                prepared.add(new Fish(position, yaw, scale, texture, (float) time + i, species));
            }
            state.fish = prepared;
        }

        @Override
        public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
            if (state.hasWater) {
                renderSurface(poseStack, collector);
            }
            for (Fish fish : state.fish) {
                poseStack.pushPose();
                poseStack.translate(fish.position());
                poseStack.rotate(com.mojang.math.Axis.YP.rotation(fish.yaw()));
                poseStack.scale(fish.scale(), fish.scale(), fish.scale());
                // エンティティと同じ向きに揃える（上下反転と原点の高さ補正）。
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                poseStack.translate(0.0F, -1.5F, 0.0F);
                animation.ageInTicks = fish.age();
                animation.isInWater = true;
                EntityModel<LivingEntityRenderState> model = this.models.get(fish.species());
                if (model == null) {
                    poseStack.popPose();
                    continue;
                }
                model.setupAnim(animation);
                collector.submitModel(model, animation, poseStack,
                        RenderTypes.entityCutout(fish.texture()), state.light, OverlayTexture.NO_OVERLAY,
                        0xFFFFFFFF, null, 0);
                poseStack.popPose();
            }
        }

        private static void renderSurface(PoseStack poseStack, SubmitNodeCollector collector) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WATER_TEXTURE), (p, buffer) -> {
                // entityTranslucent は色と法線が要る。欠けると水を入れた生け簀を描いた時点で落ちた。
                // water_still.png は 32 コマの縦長（16×512）で色の無い灰色。1コマ目だけを使い、バニラの水の色で塗る。
                float frame = 1.0F / 32.0F;
                float[][] corners = {{0.06F, 0.06F, 0.0F, 0.0F}, {0.06F, 0.94F, 0.0F, frame},
                        {0.94F, 0.94F, 1.0F, frame}, {0.94F, 0.06F, 1.0F, 0.0F}};
                for (float[] c : corners) {
                    buffer.addVertex(p, c[0], 0.93F, c[1]).setColor(0x3F, 0x76, 0xE4, 0xC0)
                            .setUv(c[2], c[3]).setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(15728880).setNormal(p, 0.0F, 1.0F, 0.0F);
                }
            });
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
*///?} else {
    public static final class FishTankRenderer implements BlockEntityRenderer<FishTankBlockEntity> {

        private final EnumMap<FishSpecies, EntityModel<RiceFish>> models = new EnumMap<>(FishSpecies.class);

        public FishTankRenderer(BlockEntityRendererProvider.Context context) {
            for (FishSpecies species : FishSpecies.values()) {
                this.models.put(species, FishModels.create(species, context.bakeLayer(layerFor(species))));
            }
        }
        private static net.minecraft.client.model.geom.ModelLayerLocation layerFor(FishSpecies species) {
            return switch (species) {
                case TUNA -> FishRenderers.TUNA_LAYER;
                case SHRIMP -> FishRenderers.SHRIMP_LAYER;
                case BONITO -> FishRenderers.BONITO_LAYER;
                case SEA_BREAM -> FishRenderers.SEA_BREAM_LAYER;
                case MACKEREL -> FishRenderers.MACKEREL_LAYER;
                case YELLOWTAIL -> FishRenderers.YELLOWTAIL_LAYER;
                case OCTOPUS -> FishRenderers.OCTOPUS_LAYER;
                case EEL -> FishRenderers.EEL_LAYER;
            };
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
                // エンティティと同じ向きに揃える（上下反転と原点の高さ補正）。
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                poseStack.translate(0.0F, -1.5F, 0.0F);
                ResourceLocation texture = com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you",
                        "textures/entity/fish/" + species.id() + ".png");
                EntityModel<RiceFish> model = this.models.get(species);
                if (model == null) {
                    poseStack.popPose();
                    continue;
                }
                model.setupAnim(display, 0.0F, 0.0F, (float) time + i, 0.0F, 0.0F);
                //? if >=1.21 {
                model.renderToBuffer(poseStack,
                        buffer.getBuffer(RenderType.entityCutout(texture)),
                        packedLight, packedOverlay, 0xFFFFFFFF);
                //?} else {
                /*model.renderToBuffer(poseStack,
                        buffer.getBuffer(RenderType.entityCutout(texture)),
                        packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
                *///?}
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
//?}
