package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.entity.SquidAppearance;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
//? if >=26.3 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
*///?}
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.GlowSquidRenderer;
import net.minecraft.client.renderer.entity.SquidRenderer;
import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.animal.squid.Squid;
*///?} else {
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.GlowSquid;
import net.minecraft.world.entity.animal.Squid;
//?}
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.lang.reflect.Field;
import java.util.Map;

//? if >=1.21.11 {
/*@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
public final class SquidRenderers {

    public static final ModelLayerLocation SQUID_LAYER = layer("squid");
    public static final ModelLayerLocation GLOW_SQUID_LAYER = layer("glow_squid");

    private static final Identifier SQUID_TEXTURE = texture("squid.png");
    private static final Identifier GLOW_SQUID_TEXTURE = texture("glow_squid.png");

    private SquidRenderers() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath("rice_to_meet_you", name), "main");
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/" + name);
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SQUID_LAYER, SquidModelImpl::createBodyLayer);
        event.registerLayerDefinition(GLOW_SQUID_LAYER, SquidModelImpl::createBodyLayer);
    }

    // 最後に登録してこちらのイカを優先する（DESIGN 4.2「こちらのイカを優先」）。
    // 上書きする前の描画（バニラ、または先に登録した他MODの物）を取っておき、設定でバニラに戻した時はそれで描く。
    private static EntityRendererProvider<Squid> previousSquid;
    private static EntityRendererProvider<GlowSquid> previousGlow;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        // 2回目以降の登録では、表に入っているのはこちらの描画なので取り直さない（取り直すと自分を呼び続ける）。
        if (previousSquid == null) {
            previousSquid = previous(EntityTypes.SQUID,
                    context -> new SquidRenderer<>(context,
                            new net.minecraft.client.model.animal.squid.SquidModel(
                                    context.bakeLayer(ModelLayers.SQUID)),
                            new net.minecraft.client.model.animal.squid.SquidModel(
                                    context.bakeLayer(ModelLayers.SQUID_BABY))));
            previousGlow = previous(EntityTypes.GLOW_SQUID,
                    context -> new net.minecraft.client.renderer.entity.GlowSquidRenderer(context,
                            new net.minecraft.client.model.animal.squid.SquidModel(
                                    context.bakeLayer(ModelLayers.GLOW_SQUID)),
                            new net.minecraft.client.model.animal.squid.SquidModel(
                                    context.bakeLayer(ModelLayers.GLOW_SQUID_BABY))));
        }
        EntityRendererProvider<Squid> squidFallback = previousSquid;
        EntityRendererProvider<GlowSquid> glowFallback = previousGlow;
        event.registerEntityRenderer(EntityTypes.SQUID,
                context -> new Renderer<Squid>(context, SQUID_LAYER, SQUID_TEXTURE, false, squidFallback));
        event.registerEntityRenderer(EntityTypes.GLOW_SQUID,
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

    static final class SquidState extends net.minecraft.client.renderer.entity.state.SquidRenderState {
        public int glowLight;
    }

    static final class Renderer<T extends Squid> extends net.minecraft.client.renderer.entity.AgeableMobRenderer<T, SquidState, SquidModelImpl<T>> {

        private final Identifier texture;
        private final boolean glow;
        private final net.minecraft.client.renderer.entity.EntityRenderer<T, SquidRenderState> previous;

        Renderer(EntityRendererProvider.Context context, ModelLayerLocation layer, Identifier texture,
                boolean glow, EntityRendererProvider<T> previous) {
            super(context, new SquidModelImpl<>(context.bakeLayer(layer)),
                    new SquidModelImpl<>(context.bakeLayer(layer)), 0.5F);
            this.texture = texture;
            this.glow = glow;
            @SuppressWarnings("unchecked")
            net.minecraft.client.renderer.entity.EntityRenderer<T, SquidRenderState> delegate =
                    (net.minecraft.client.renderer.entity.EntityRenderer<T, SquidRenderState>) previous.create(context);
            this.previous = delegate;
        }

        @Override
        public SquidState createRenderState() {
            return new SquidState();
        }

        @Override
        public void submit(SquidState state, PoseStack pose, SubmitNodeCollector collector,
                CameraRenderState camera) {
            if (!SquidAppearance.replaceVanillaSquid()) {
                this.previous.submit(state, pose, collector, camera);
                return;
            }
            super.submit(state, pose, collector, camera);
        }

        @Override
        public void extractRenderState(T squid, SquidState state, float partialTick) {
            super.extractRenderState(squid, state, partialTick);
            state.tentacleAngle = Mth.lerp(partialTick, squid.oldTentacleAngle, squid.tentacleAngle);
            state.xBodyRot = Mth.lerp(partialTick, squid.xBodyRotO, squid.xBodyRot);
            state.zBodyRot = Mth.lerp(partialTick, squid.zBodyRotO, squid.zBodyRot);
            if (this.glow && squid instanceof GlowSquid glowSquid) {
                int level = (int) Mth.clampedLerp(0.0F, 15.0F,
                        1.0F - (float) glowSquid.getDarkTicksRemaining() / 10.0F);
                state.glowLight = level == 15 ? 15
                        : Math.max(level, super.getBlockLightLevel(squid, squid.blockPosition()));
            }
        }

        @Override
        public Identifier getTextureLocation(SquidState state) {
            return this.texture;
        }

        @Override
        protected void setupRotations(SquidState state, PoseStack pose, float bodyRot, float scale) {
            pose.translate(0.0F, state.isBaby ? 0.25F : 0.5F, 0.0F);
            pose.rotateDegrees(Axis.YP, 180.0F - bodyRot);
            pose.rotateDegrees(Axis.XP, state.xBodyRot);
            pose.rotateDegrees(Axis.YP, state.zBodyRot);
            pose.translate(0.0F, state.isBaby ? -0.6F : -1.2F, 0.0F);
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
    }

    static final class SquidModelImpl<T extends Squid> extends net.minecraft.client.model.EntityModel<SquidState> {

        private static final int TENTACLE_COUNT = 10;

        private final ModelPart body;
        private final ModelPart leftFin;
        private final ModelPart rightFin;
        private final ModelPart[] tentacleBases = new ModelPart[TENTACLE_COUNT];
        private final ModelPart[] tentacleTips = new ModelPart[TENTACLE_COUNT];

        SquidModelImpl(ModelPart root) {
            super(root);
            this.body = root.getChild("body");
            this.leftFin = this.body.getChild("fin_left");
            this.rightFin = this.body.getChild("fin_right");
            for (int i = 0; i < TENTACLE_COUNT; i++) {
                this.tentacleBases[i] = root.getChild("tentacle" + i);
                this.tentacleTips[i] = this.tentacleBases[i].getChild("tip");
            }
        }

        // バニラのイカと同じ向き（体の軸が縦、足が下）で、先の尖った胴・三角のひれ・10本の足（うち2本が長い触腕）。
        // バニラの回転（泳ぐ時に体を傾ける）をそのまま使うため、軸をバニラに合わせてある。
        static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();

            PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F)
                    .texOffs(0, 15).addBox(-2.5F, -9.0F, -2.5F, 5.0F, 5.0F, 5.0F)
                    .texOffs(21, 15).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                    PartPose.offset(0.0F, 8.0F, 0.0F));

            body.addOrReplaceChild("fin_left", CubeListBuilder.create().texOffs(26, 0)
                    .addBox(0.0F, -2.5F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.25F)),
                    PartPose.offsetAndRotation(0.2F, -9.5F, 0.0F, 0.0F, 0.0F, 0.68F));
            body.addOrReplaceChild("fin_right", CubeListBuilder.create().texOffs(26, 0).mirror()
                    .addBox(-3.0F, -2.5F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.25F)),
                    PartPose.offsetAndRotation(-0.2F, -9.5F, 0.0F, 0.0F, 0.0F, -0.68F));

            root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 26)
                    .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 4.0F, 5.0F),
                    PartPose.offset(0.0F, 12.0F, 0.0F));

            for (int i = 0; i < TENTACLE_COUNT; i++) {
                double angle = (double) i * Math.PI * 2.0 / TENTACLE_COUNT;
                float x = (float) Math.cos(angle) * 2.1F;
                float z = (float) Math.sin(angle) * 2.1F;
                boolean feeding = i == 0 || i == TENTACLE_COUNT / 2;
                PartDefinition tentacle = root.addOrReplaceChild("tentacle" + i,
                        CubeListBuilder.create().texOffs(feeding ? 34 : 22, 26)
                                .addBox(-0.5F, 0.0F, -0.5F, 1.0F, feeding ? 7.0F : 6.0F, 1.0F),
                        PartPose.offsetAndRotation(x, 16.0F, z, 0.0F, (float) (-angle + Math.PI / 2.0), 0.0F));
                tentacle.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(feeding ? 40 : 28, 26)
                                .addBox(feeding ? -1.0F : -0.5F, 0.0F, -0.5F, feeding ? 2.0F : 1.0F,
                                        feeding ? 6.0F : 5.0F, 1.0F,
                                        feeding ? new CubeDeformation(-0.15F, 0.0F, -0.25F)
                                                : new CubeDeformation(-0.12F)),
                        PartPose.offset(0.0F, feeding ? 6.8F : 5.8F, 0.0F));
            }

            return LayerDefinition.create(mesh, 64, 64);
        }

        @Override
        public void setupAnim(SquidState state) {
            float tentacleAngle = state.tentacleAngle;
            float age = state.ageInTicks;
            for (int i = 0; i < TENTACLE_COUNT; i++) {
                this.tentacleBases[i].xRot = tentacleAngle * 0.72F + 0.08F * Mth.sin(age * 0.22F + i * 0.6F);
                this.tentacleTips[i].xRot = tentacleAngle * 0.35F + 0.20F * Mth.sin(age * 0.22F + i * 0.6F - 1.1F);
            }
            this.leftFin.yRot = 0.22F * Mth.sin(age * 0.24F);
            this.rightFin.yRot = -0.22F * Mth.sin(age * 0.24F);
        }
    }
}
*///?} else {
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

        private final ResourceLocation texture;
        private final boolean glow;
        private final net.minecraft.client.renderer.entity.EntityRenderer<T> previous;

        Renderer(EntityRendererProvider.Context context, ModelLayerLocation layer, ResourceLocation texture,
                boolean glow, EntityRendererProvider<T> previous) {
            super(context, new SquidModelImpl<>(context.bakeLayer(layer)), 0.5F);
            this.texture = texture;
            this.glow = glow;
            this.previous = previous.create(context);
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
        public void render(T squid, float entityYaw, float partialTick, PoseStack pose,
                net.minecraft.client.renderer.MultiBufferSource buffer, int packedLight) {
            if (!SquidAppearance.replaceVanillaSquid()) {
                this.previous.render(squid, entityYaw, partialTick, pose, buffer, packedLight);
                return;
            }
            super.render(squid, entityYaw, partialTick, pose, buffer, packedLight);
        }
    }

    static final class SquidModelImpl<T extends Squid> extends net.minecraft.client.model.HierarchicalModel<T> {

        private static final int TENTACLE_COUNT = 10;

        private final ModelPart root;
        private final ModelPart body;
        private final ModelPart leftFin;
        private final ModelPart rightFin;
        private final ModelPart[] tentacleBases = new ModelPart[TENTACLE_COUNT];
        private final ModelPart[] tentacleTips = new ModelPart[TENTACLE_COUNT];

        SquidModelImpl(ModelPart root) {
            this.root = root;
            this.body = root.getChild("body");
            this.leftFin = this.body.getChild("fin_left");
            this.rightFin = this.body.getChild("fin_right");
            for (int i = 0; i < TENTACLE_COUNT; i++) {
                this.tentacleBases[i] = root.getChild("tentacle" + i);
                this.tentacleTips[i] = this.tentacleBases[i].getChild("tip");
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
                    .texOffs(0, 0).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F)
                    .texOffs(0, 15).addBox(-2.5F, -9.0F, -2.5F, 5.0F, 5.0F, 5.0F)
                    .texOffs(21, 15).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                    PartPose.offset(0.0F, 8.0F, 0.0F));

            body.addOrReplaceChild("fin_left", CubeListBuilder.create().texOffs(26, 0)
                    .addBox(0.0F, -2.5F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.25F)),
                    PartPose.offsetAndRotation(0.2F, -9.5F, 0.0F, 0.0F, 0.0F, 0.68F));
            body.addOrReplaceChild("fin_right", CubeListBuilder.create().texOffs(26, 0).mirror()
                    .addBox(-3.0F, -2.5F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.25F)),
                    PartPose.offsetAndRotation(-0.2F, -9.5F, 0.0F, 0.0F, 0.0F, -0.68F));

            root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 26)
                    .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 4.0F, 5.0F),
                    PartPose.offset(0.0F, 12.0F, 0.0F));

            for (int i = 0; i < TENTACLE_COUNT; i++) {
                double angle = (double) i * Math.PI * 2.0 / TENTACLE_COUNT;
                float x = (float) Math.cos(angle) * 2.1F;
                float z = (float) Math.sin(angle) * 2.1F;
                boolean feeding = i == 0 || i == TENTACLE_COUNT / 2;
                PartDefinition tentacle = root.addOrReplaceChild("tentacle" + i,
                        CubeListBuilder.create().texOffs(feeding ? 34 : 22, 26)
                                .addBox(-0.5F, 0.0F, -0.5F, 1.0F, feeding ? 7.0F : 6.0F, 1.0F),
                        PartPose.offsetAndRotation(x, 16.0F, z, 0.0F, (float) (-angle + Math.PI / 2.0), 0.0F));
                tentacle.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(feeding ? 40 : 28, 26)
                                .addBox(feeding ? -1.0F : -0.5F, 0.0F, -0.5F, feeding ? 2.0F : 1.0F,
                                        feeding ? 6.0F : 5.0F, 1.0F,
                                        feeding ? new CubeDeformation(-0.15F, 0.0F, -0.25F)
                                                : new CubeDeformation(-0.12F)),
                        PartPose.offset(0.0F, feeding ? 6.8F : 5.8F, 0.0F));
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
            // 第4引数は SquidRenderer.getBob が返す tentacleAngle（バニラの仕様）。波の位相には tickCount を使う。
            float tentacleAngle = ageInTicks;
            float age = squid.tickCount;
            for (int i = 0; i < TENTACLE_COUNT; i++) {
                this.tentacleBases[i].xRot = tentacleAngle * 0.72F + 0.08F * Mth.sin(age * 0.22F + i * 0.6F);
                this.tentacleTips[i].xRot = tentacleAngle * 0.35F + 0.20F * Mth.sin(age * 0.22F + i * 0.6F - 1.1F);
            }
            this.leftFin.yRot = 0.22F * Mth.sin(age * 0.24F);
            this.rightFin.yRot = -0.22F * Mth.sin(age * 0.24F);
        }
    }
}
//?}
