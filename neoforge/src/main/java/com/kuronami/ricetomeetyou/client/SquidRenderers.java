package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.entity.SquidAppearance;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.SquidRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.GlowSquid;
import net.minecraft.world.entity.animal.Squid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.mojang.math.Axis;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SquidRenderers {

    public static final ModelLayerLocation SQUID_LAYER = layer("squid");
    public static final ModelLayerLocation GLOW_SQUID_LAYER = layer("glow_squid");

    private static final ResourceLocation SQUID_TEXTURE = texture("squid.png");
    private static final ResourceLocation GLOW_SQUID_TEXTURE = texture("glow_squid.png");

    private SquidRenderers() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", name), "main");
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/" + name);
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SQUID_LAYER, SquidModelImpl::createBodyLayer);
        event.registerLayerDefinition(GLOW_SQUID_LAYER, SquidModelImpl::createBodyLayer);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityType.SQUID,
                context -> new Renderer<Squid>(context, SQUID_LAYER, SQUID_TEXTURE, false));
        event.registerEntityRenderer(EntityType.GLOW_SQUID,
                context -> new Renderer<GlowSquid>(context, GLOW_SQUID_LAYER, GLOW_SQUID_TEXTURE, true));
    }

    static final class Renderer<T extends Squid> extends MobRenderer<T, SquidModelImpl<T>> {

        private final ResourceLocation texture;
        private final boolean glow;
        private final SquidRenderer<T> vanilla;

        Renderer(EntityRendererProvider.Context context, ModelLayerLocation layer, ResourceLocation texture,
                boolean glow) {
            super(context, new SquidModelImpl<>(context.bakeLayer(layer)), 0.5F);
            this.texture = texture;
            this.glow = glow;
            this.vanilla = new SquidRenderer<>(context,
                    new net.minecraft.client.model.SquidModel<>(context.bakeLayer(ModelLayers.SQUID)));
        }

        @Override
        public ResourceLocation getTextureLocation(T squid) {
            return this.texture;
        }

        @Override
        protected void setupRotations(T squid, PoseStack pose, float bob, float yBodyRot, float partialTick,
                float scale) {
            float xRot = Mth.lerp(partialTick, squid.xBodyRotO, squid.xBodyRot);
            float zRot = Mth.lerp(partialTick, squid.zBodyRotO, squid.zBodyRot);
            pose.translate(0.0F, 0.5F, 0.0F);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - yBodyRot));
            pose.mulPose(Axis.XP.rotationDegrees(xRot));
            pose.mulPose(Axis.YP.rotationDegrees(zRot));
            pose.translate(0.0F, -1.2F, 0.0F);
        }

        @Override
        protected float getBob(T squid, float partialTick) {
            return Mth.lerp(partialTick, squid.oldTentacleAngle, squid.tentacleAngle);
        }

        @Override
        protected int getBlockLightLevel(T squid, BlockPos pos) {
            if (this.glow && squid instanceof GlowSquid glowSquid) {
                int level = (int) Mth.clampedLerp(0.0F, 15.0F,
                        1.0F - (float) glowSquid.getDarkTicksRemaining() / 10.0F);
                return level == 15 ? 15 : Math.max(level, super.getBlockLightLevel(squid, pos));
            }
            return super.getBlockLightLevel(squid, pos);
        }

        @Override
        public void render(T squid, float entityYaw, float partialTick, PoseStack pose, MultiBufferSource buffer,
                int packedLight) {
            if (!SquidAppearance.replaceVanillaSquid()) {
                this.vanilla.render(squid, entityYaw, partialTick, pose, buffer, packedLight);
                return;
            }
            super.render(squid, entityYaw, partialTick, pose, buffer, packedLight);
        }
    }

    static final class SquidModelImpl<T extends Squid> extends HierarchicalModel<T> {

        private static final int TENTACLE_COUNT = 10;

        private final ModelPart root;
        private final ModelPart body;
        private final ModelPart leftFin;
        private final ModelPart rightFin;
        private final ModelPart[] tentacles = new ModelPart[TENTACLE_COUNT];

        SquidModelImpl(ModelPart root) {
            this.root = root;
            this.body = root.getChild("body");
            this.leftFin = this.body.getChild("fin_left");
            this.rightFin = this.body.getChild("fin_right");
            for (int i = 0; i < TENTACLE_COUNT; i++) {
                this.tentacles[i] = root.getChild("tentacle" + i);
            }
        }

        static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();

            PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-5.0F, -5.0F, -6.0F, 10.0F, 10.0F, 10.0F)
                    .texOffs(0, 20).addBox(-4.0F, -4.0F, 4.0F, 8.0F, 8.0F, 6.0F)
                    .texOffs(0, 34).addBox(-2.5F, -2.5F, 10.0F, 5.0F, 5.0F, 5.0F)
                    .texOffs(0, 44).addBox(-1.0F, -1.0F, 15.0F, 2.0F, 2.0F, 3.0F),
                    PartPose.offset(0.0F, 8.0F, 0.0F));

            body.addOrReplaceChild("fin_left", CubeListBuilder.create().texOffs(40, 0)
                    .addBox(-7.0F, 0.0F, -2.0F, 7.0F, 0.5F, 8.0F),
                    PartPose.offsetAndRotation(-4.0F, -1.0F, 7.0F, 0.0F, -0.30F, 0.22F));
            body.addOrReplaceChild("fin_right", CubeListBuilder.create().texOffs(40, 12)
                    .addBox(0.0F, 0.0F, -2.0F, 7.0F, 0.5F, 8.0F),
                    PartPose.offsetAndRotation(4.0F, -1.0F, 7.0F, 0.0F, 0.30F, -0.22F));

            for (int i = 0; i < TENTACLE_COUNT; i++) {
                double angle = (double) i * Math.PI * 2.0 / TENTACLE_COUNT;
                float x = (float) Math.cos(angle) * 3.4F;
                float z = (float) Math.sin(angle) * 3.4F - 5.0F;
                root.addOrReplaceChild("tentacle" + i, CubeListBuilder.create().texOffs(40, 24)
                        .addBox(-0.6F, 0.0F, -0.6F, 1.2F, 11.0F, 1.2F),
                        PartPose.offsetAndRotation(x, 15.0F, z, 0.0F, (float) angle, 0.0F));
            }

            return LayerDefinition.create(mesh, 64, 64);
        }

        @Override
        public ModelPart root() {
            return this.root;
        }

        @Override
        public void setupAnim(T squid, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                float headPitch) {
            for (int i = 0; i < TENTACLE_COUNT; i++) {
                this.tentacles[i].xRot = Mth.sin(ageInTicks * 0.18F + (float) i) * 0.22F;
                this.tentacles[i].zRot = Mth.cos(ageInTicks * 0.14F + (float) i) * 0.16F;
            }
            this.leftFin.zRot = 0.22F + Mth.sin(ageInTicks * 0.10F) * 0.10F;
            this.rightFin.zRot = -0.22F - Mth.sin(ageInTicks * 0.10F) * 0.10F;
            this.body.xRot = Mth.sin(ageInTicks * 0.08F) * 0.05F;
        }
    }
}
