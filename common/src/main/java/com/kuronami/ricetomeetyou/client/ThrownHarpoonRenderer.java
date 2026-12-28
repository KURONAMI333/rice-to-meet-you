package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.gather.ThrownHarpoonEntity;
import com.kuronami.ricetomeetyou.vfx.CatenaryMath;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
*///?} else {
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.culling.Frustum;
//?}

/** 投げた銛を進行方向へ向けて3D描画し、持ち主の手元から麻縄ロープを伸ばす。 */
//? if >=1.21.11 {
/*public final class ThrownHarpoonRenderer extends EntityRenderer<ThrownHarpoonEntity, ThrownHarpoonRenderer.State> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/thrown_harpoon.png");
    private static final Identifier ROPE_TEXTURE =
            Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/harpoon_rope.png");

    private final ThrownHarpoonModel model;

    public ThrownHarpoonRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ThrownHarpoonModel(context.bakeLayer(ThrownHarpoonModel.LAYER));
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.ropeVisible) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(ROPE_TEXTURE), (pose, buffer) -> {
                RopeEmitter emitter = (p, x, y, z, u, v, nx, ny, nz, light) -> buffer.addVertex(p, x, y, z)
                        .setColor(255, 255, 255, 255)
                        .setUv(u, v)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(p, nx, ny, nz);
                HarpoonRopeMesh.emit(emitter, pose, state.ropeStartX, state.ropeStartY, state.ropeStartZ,
                        state.ropeEndX, state.ropeEndY, state.ropeEndZ,
                        state.ropeTaut, state.ropeTime, state.lightCoords, true);
            });
        }
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0F);
        poseStack.rotateDegrees(Axis.ZP, state.xRot + 90.0F);
        collector.submitModel(this.model, Unit.INSTANCE, poseStack, TEXTURE,
                state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    protected AABB getBoundingBoxForCulling(ThrownHarpoonEntity entity, float partialTicks) {
        AABB box = super.getBoundingBoxForCulling(entity, partialTicks);
        Entity owner = entity.resolveOwner();
        if (entity.shouldShowRope() && owner != null) {
            box = box.minmax(owner.getBoundingBox()).inflate(1.0);
        }
        return box;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ThrownHarpoonEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.xRot = entity.getXRot(partialTick);
        state.yRot = entity.getYRot(partialTick);
        Entity owner = entity.resolveOwner();
        state.ropeVisible = entity.shouldShowRope() && owner != null;
        if (state.ropeVisible) {
            Vec3 origin = new Vec3(state.x, state.y, state.z);
            Vec3 hand = HarpoonRopeMesh.handAnchor(owner, partialTick, this.entityRenderDispatcher.camera);
            Vec3 tail = new Vec3(entity.getX(partialTick), entity.getY(partialTick), entity.getZ(partialTick))
                    .add(entity.getViewVector(partialTick).scale(-1.5));
            state.ropeStartX = (float) (hand.x - origin.x);
            state.ropeStartY = (float) (hand.y - origin.y);
            state.ropeStartZ = (float) (hand.z - origin.z);
            state.ropeEndX = (float) (tail.x - origin.x);
            state.ropeEndY = (float) (tail.y - origin.y);
            state.ropeEndZ = (float) (tail.z - origin.z);
            state.ropeTaut = entity.isReturning() || entity.hasHookedLoot();
            state.ropeTime = entity.tickCount + partialTick;
        }
    }

    public static final class State extends EntityRenderState {
        public float xRot;
        public float yRot;
        public boolean ropeVisible;
        public boolean ropeTaut;
        public float ropeTime;
        public float ropeStartX;
        public float ropeStartY;
        public float ropeStartZ;
        public float ropeEndX;
        public float ropeEndY;
        public float ropeEndZ;
    }
}
*///?} else {
public final class ThrownHarpoonRenderer extends EntityRenderer<ThrownHarpoonEntity> {

    private static final ResourceLocation TEXTURE =
            RL.of("rice_to_meet_you", "textures/entity/thrown_harpoon.png");
    private static final ResourceLocation ROPE_TEXTURE =
            RL.of("rice_to_meet_you", "textures/entity/harpoon_rope.png");

    private final ThrownHarpoonModel model;

    public ThrownHarpoonRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ThrownHarpoonModel(context.bakeLayer(ThrownHarpoonModel.LAYER));
    }

    @Override
    public boolean shouldRender(ThrownHarpoonEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        if (super.shouldRender(entity, frustum, camX, camY, camZ)) {
            return true;
        }
        Entity owner = entity.resolveOwner();
        if (!entity.shouldShowRope() || owner == null) {
            return false;
        }
        AABB box = entity.getBoundingBox().minmax(owner.getBoundingBox()).inflate(1.0);
        return frustum.isVisible(box);
    }

    @Override
    public void render(ThrownHarpoonEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        Entity owner = entity.resolveOwner();
        if (entity.shouldShowRope() && owner != null) {
            Vec3 origin = new Vec3(entity.getX(partialTicks), entity.getY(partialTicks), entity.getZ(partialTicks));
            Vec3 hand = HarpoonRopeMesh.handAnchor(owner, partialTicks, this.entityRenderDispatcher.camera);
            Vec3 tail = new Vec3(entity.getX(partialTicks), entity.getY(partialTicks), entity.getZ(partialTicks))
                    .add(entity.getViewVector(partialTicks).scale(-1.5));
            boolean taut = entity.isReturning() || entity.hasHookedLoot();
            float time = entity.tickCount + partialTicks;
            float sx = (float) (hand.x - origin.x);
            float sy = (float) (hand.y - origin.y);
            float sz = (float) (hand.z - origin.z);
            float ex = (float) (tail.x - origin.x);
            float ey = (float) (tail.y - origin.y);
            float ez = (float) (tail.z - origin.z);
            VertexConsumer rope = buffer.getBuffer(RenderType.entityCutoutNoCull(ROPE_TEXTURE));
            PoseStack.Pose ropePose = poseStack.last();
            RopeEmitter emitter = (p, x, y, z, u, v, nx, ny, nz, light) -> {
                //? if >=1.21 {
                rope.addVertex(p.pose(), x, y, z)
                        .setColor(255, 255, 255, 255)
                        .setUv(u, v)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(p, nx, ny, nz);
                //?} else {
                /*org.joml.Vector3f pos = p.pose().transformPosition(new org.joml.Vector3f(x, y, z));
                org.joml.Vector3f normal = p.normal().transform(new org.joml.Vector3f(nx, ny, nz));
                rope.vertex(pos.x, pos.y, pos.z)
                        .color(255, 255, 255, 255)
                        .uv(u, v)
                        .overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(light)
                        .normal(normal.x, normal.y, normal.z)
                        .endVertex();
                *///?}
            };
            HarpoonRopeMesh.emit(emitter, ropePose, sx, sy, sz, ex, ey, ez, taut, time, packedLight, false);
        }
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) + 90.0F));
        VertexConsumer vertex = buffer.getBuffer(this.model.renderType(TEXTURE));
        //? if >=1.21 {
        this.model.renderToBuffer(poseStack, vertex, packedLight, OverlayTexture.NO_OVERLAY);
        //?} else {
        /*this.model.renderToBuffer(poseStack, vertex, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        *///?}
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownHarpoonEntity entity) {
        return TEXTURE;
    }
}
//?}

@FunctionalInterface
interface RopeEmitter {
    void emit(PoseStack.Pose pose, float x, float y, float z, float u, float v,
            float nx, float ny, float nz, int light);
}

/** 持ち主の右手付近から、銛の尾部へ伸びる麻縄の1フレーム分を描く。 */
final class HarpoonRopeMesh {

    private static final int SEGMENTS = 20;
    private static final float HALF_WIDTH = 0.042F;

    private HarpoonRopeMesh() {
    }

    static Vec3 handAnchor(Entity owner, float partialTick, Camera camera) {
        Minecraft mc = Minecraft.getInstance();
        if (owner == mc.player && mc.options.getCameraType().isFirstPerson() && camera != null) {
            int armSign = owner instanceof Player player && player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
            int fov = Math.max(1, mc.options.fov().get());
            double viewBobbingScale = 960.0 / (double) fov;
            //? if >=1.21.11 {
            /*Vec3 offset = camera.getNearPlane((float) fov)
                    .getPointOnPlane(armSign * 0.62F, -0.34F)
                    .scale(viewBobbingScale);
            *///?} else {
            Vec3 offset = camera.getNearPlane()
                    .getPointOnPlane(armSign * 0.62F, -0.34F)
                    .scale(viewBobbingScale);
            //?}
            return owner.getEyePosition(partialTick).add(offset);
        }
        Vec3 look = owner.getViewVector(partialTick);
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        if (flat.lengthSqr() < 1.0E-4) {
            flat = new Vec3(0.0, 0.0, 1.0);
        } else {
            flat = flat.normalize();
        }
        Vec3 right = flat.cross(new Vec3(0.0, 1.0, 0.0));
        return owner.getEyePosition(partialTick)
                .add(look.scale(0.30))
                .add(right.scale(0.24))
                .add(0.0, -0.42, 0.0);
    }

    static void emit(RopeEmitter out, PoseStack.Pose pose, float sx, float sy, float sz,
            float ex, float ey, float ez, boolean taut, float time, int light, boolean doubleSided) {
        CatenaryMath.Vec3f a = new CatenaryMath.Vec3f(sx, sy, sz);
        CatenaryMath.Vec3f b = new CatenaryMath.Vec3f(ex, ey, ez);
        float dist = b.sub(a).length();
        if (dist < 0.03F) {
            return;
        }
        float rest = taut ? dist : dist + 0.08F + dist * 0.014F;
        float whipAmp = taut ? 0.0F : 0.035F;
        CatenaryMath.Vec3f[] points = CatenaryMath.sampleCatenary(
                a, b, SEGMENTS, rest, 1.0F, whipAmp, 1.35F, time * 0.42F);
        CatenaryMath.ChainFrame[] frames = CatenaryMath.buildParallelTransportFrames(points);
        float vAcc = 0.0F;
        for (int i = 0; i < SEGMENTS; i++) {
            CatenaryMath.ChainFrame f0 = frames[i];
            CatenaryMath.ChainFrame f1 = frames[i + 1];
            float v0 = vAcc;
            float v1 = vAcc + f1.origin().sub(f0.origin()).length();
            vAcc = v1;
            emitRibbon(out, pose, f0, f1, f0.normal(), f1.normal(), v0, v1, light, doubleSided);
            emitRibbon(out, pose, f0, f1, f0.binormal(), f1.binormal(), v0, v1, light, doubleSided);
        }
    }

    private static void emitRibbon(RopeEmitter out, PoseStack.Pose pose, CatenaryMath.ChainFrame f0,
            CatenaryMath.ChainFrame f1, CatenaryMath.Vec3f axis0, CatenaryMath.Vec3f axis1,
            float v0, float v1, int light, boolean doubleSided) {
        CatenaryMath.Vec3f p0 = f0.origin().sub(axis0.scale(HALF_WIDTH));
        CatenaryMath.Vec3f p1 = f0.origin().add(axis0.scale(HALF_WIDTH));
        CatenaryMath.Vec3f p2 = f1.origin().add(axis1.scale(HALF_WIDTH));
        CatenaryMath.Vec3f p3 = f1.origin().sub(axis1.scale(HALF_WIDTH));
        emitVertex(out, pose, p0, 0.0F, v0, light);
        emitVertex(out, pose, p1, 1.0F, v0, light);
        emitVertex(out, pose, p2, 1.0F, v1, light);
        emitVertex(out, pose, p3, 0.0F, v1, light);
        if (doubleSided) {
            emitVertex(out, pose, p3, 0.0F, v1, light);
            emitVertex(out, pose, p2, 1.0F, v1, light);
            emitVertex(out, pose, p1, 1.0F, v0, light);
            emitVertex(out, pose, p0, 0.0F, v0, light);
        }
    }

    private static void emitVertex(RopeEmitter out, PoseStack.Pose pose, CatenaryMath.Vec3f point,
            float u, float v, int light) {
        out.emit(pose, point.x(), point.y(), point.z(), u, v, 0.0F, 1.0F, 0.0F, light);
    }
}
