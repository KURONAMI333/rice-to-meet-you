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
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.GlowSquidRenderer;
import net.minecraft.client.renderer.entity.SquidRenderer;
import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.GlowSquid;
//? if >=1.21.11 {
/* import net.minecraft.world.entity.animal.squid.Squid;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.squid.Squid;
*///?} else {
import net.minecraft.world.entity.animal.Squid;
//?}
//?}
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.mojang.math.Axis;

import java.lang.reflect.Field;
import java.util.Map;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SquidRenderers {

    public static final ModelLayerLocation SQUID_LAYER = layer("squid");
    public static final ModelLayerLocation GLOW_SQUID_LAYER = layer("glow_squid");

    //? if >=1.21.11 {
    /* private static final Identifier SQUID_TEXTURE = texture("squid.png");
    *///?} else {
    private static final ResourceLocation SQUID_TEXTURE = texture("squid.png");
    //?}
    //? if >=1.21.11 {
    /* private static final Identifier GLOW_SQUID_TEXTURE = texture("glow_squid.png");
    *///?} else {
    private static final ResourceLocation GLOW_SQUID_TEXTURE = texture("glow_squid.png");
    //?}

    private SquidRenderers() {
    }

    private static ModelLayerLocation layer(String name) {
        //? if >=1.21.11 {
        /* return new ModelLayerLocation(Identifier.fromNamespaceAndPath("rice_to_meet_you", name), "main");
        *///?} else {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", name), "main");
        //?}
    }

    //? if >=1.21.11 {
    /* private static Identifier texture(String name) {
    *///?} else {
    private static ResourceLocation texture(String name) {
    //?}
        //? if >=1.21.11 {
        /* return Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/" + name);
        *///?} else {
        return ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/" + name);
        //?}
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SQUID_LAYER, SquidModelImpl::createBodyLayer);
        event.registerLayerDefinition(GLOW_SQUID_LAYER, SquidModelImpl::createBodyLayer);
    }

    /**
     * 最後に登録してこちらのイカを優先する（DESIGN 4.2「こちらのイカを優先」）。
     * 上書きする前の描画（バニラ、または先に登録した他MODの物）を取っておき、設定でバニラに戻した時はそれで描く。
     */
    private static EntityRendererProvider<Squid> previousSquid;
    private static EntityRendererProvider<GlowSquid> previousGlow;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        // 2回目以降の登録では、表に入っているのはこちらの描画なので取り直さない（取り直すと自分を呼び続ける）。
        if (previousSquid == null) {
            previousSquid = previous(EntityType.SQUID,
                context -> new SquidRenderer<>(context,
                        new net.minecraft.client.model.SquidModel<>(context.bakeLayer(ModelLayers.SQUID))));
            previousGlow = previous(EntityType.GLOW_SQUID,
                    context -> new GlowSquidRenderer(context,
                            new net.minecraft.client.model.SquidModel<>(context.bakeLayer(ModelLayers.GLOW_SQUID))));
        }
        EntityRendererProvider<Squid> squidFallback = previousSquid;
        EntityRendererProvider<GlowSquid> glowFallback = previousGlow;
        event.registerEntityRenderer(EntityType.SQUID,
                context -> new Renderer<Squid>(context, SQUID_LAYER, SQUID_TEXTURE, false, squidFallback));
        event.registerEntityRenderer(EntityType.GLOW_SQUID,
                context -> new Renderer<GlowSquid>(context, GLOW_SQUID_LAYER, GLOW_SQUID_TEXTURE, true,
                        glowFallback));
    }

    @SuppressWarnings("unchecked")
    private static <T extends Squid> EntityRendererProvider<T> previous(EntityType<T> type,
            EntityRendererProvider<T> fallback) {
        try {
            Field field = EntityRenderers.class.getDeclaredField("PROVIDERS");
            field.setAccessible(true);
            Object found = ((Map<EntityType<?>, EntityRendererProvider<?>>) field.get(null)).get(type);
            if (found != null) {
                return (EntityRendererProvider<T>) found;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            RiceToMeetYou.LOGGER.warn("Could not read the previous squid renderer; using the vanilla one", e);
        }
        return fallback;
    }

    static final class Renderer<T extends Squid> extends MobRenderer<T, SquidModelImpl<T>> {

        //? if >=1.21.11 {
        /* private final Identifier texture;
        *///?} else {
        private final ResourceLocation texture;
        //?}
        private final boolean glow;
        private final EntityRenderer<T> previous;

        //? if >=1.21.11 {
        /* Renderer(EntityRendererProvider.Context context, ModelLayerLocation layer, Identifier texture,
        *///?} else {
        Renderer(EntityRendererProvider.Context context, ModelLayerLocation layer, ResourceLocation texture,
        //?}
                boolean glow, EntityRendererProvider<T> previous) {
            super(context, new SquidModelImpl<>(context.bakeLayer(layer)), 0.5F);
            this.texture = texture;
            this.glow = glow;
            this.previous = previous.create(context);
        }

        @Override
        //? if >=1.21.11 {
        /* public Identifier getTextureLocation(T squid) {
        *///?} else {
        public ResourceLocation getTextureLocation(T squid) {
        //?}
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
                this.previous.render(squid, entityYaw, partialTick, pose, buffer, packedLight);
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

        /**
         * バニラのイカと同じ向き（体の軸が縦、足が下）で、先の尖った胴・三角のひれ・10本の足（うち2本が長い触腕）。
         * バニラの回転（泳ぐ時に体を傾ける）をそのまま使うため、軸をバニラに合わせてある。
         */
        static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();

            PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 8.0F, 10.0F)
                    .texOffs(0, 18).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 7.0F, 8.0F)
                    .texOffs(0, 34).addBox(-2.5F, -14.0F, -2.5F, 5.0F, 5.0F, 5.0F)
                    .texOffs(0, 44).addBox(-1.0F, -17.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                    PartPose.offset(0.0F, 10.0F, 0.0F));

            body.addOrReplaceChild("fin_left", CubeListBuilder.create().texOffs(40, 0)
                    .addBox(-7.0F, -4.0F, -0.25F, 7.0F, 8.0F, 0.5F),
                    PartPose.offsetAndRotation(-2.5F, -10.0F, 0.0F, 0.0F, 0.0F, -0.35F));
            body.addOrReplaceChild("fin_right", CubeListBuilder.create().texOffs(40, 12)
                    .addBox(0.0F, -4.0F, -0.25F, 7.0F, 8.0F, 0.5F),
                    PartPose.offsetAndRotation(2.5F, -10.0F, 0.0F, 0.0F, 0.0F, 0.35F));

            for (int i = 0; i < TENTACLE_COUNT; i++) {
                double angle = (double) i * Math.PI * 2.0 / TENTACLE_COUNT;
                float x = (float) Math.cos(angle) * 3.4F;
                float z = (float) Math.sin(angle) * 3.4F;
                boolean feeding = i == 0 || i == TENTACLE_COUNT / 2;
                root.addOrReplaceChild("tentacle" + i, CubeListBuilder.create().texOffs(feeding ? 48 : 40, 24)
                        .addBox(-0.6F, 0.0F, -0.6F, 1.2F, feeding ? 14.0F : 9.0F, 1.2F),
                        PartPose.offsetAndRotation(x, 16.0F, z, 0.0F, (float) -angle, 0.0F));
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
            this.leftFin.yRot = Mth.sin(ageInTicks * 0.10F) * 0.25F;
            this.rightFin.yRot = -Mth.sin(ageInTicks * 0.10F) * 0.25F;
            this.body.yRot = Mth.sin(ageInTicks * 0.05F) * 0.05F;
        }
    }
}
