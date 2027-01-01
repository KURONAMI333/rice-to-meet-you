package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.gather.ThrownHarpoonEntity;
import com.kuronami.ricetomeetyou.vfx.CatenaryMath;
import com.kuronami.ricetomeetyou.vfx.HarpoonRopeMath;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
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
                        state.ropeTension, state.ropeLightStart, state.ropeLightEnd);
            });
        }
        if (state.modelVisible) {
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0F);
            poseStack.rotateDegrees(Axis.ZP, state.xRot + 90.0F);
            collector.submitModel(this.model, Unit.INSTANCE, poseStack, TEXTURE,
                    state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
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

    private int ropeLight(ThrownHarpoonEntity entity, Vec3 pos) {
        BlockPos bp = BlockPos.containing(pos);
        return LightCoordsUtil.pack(this.getBlockLightLevel(entity, bp), this.getSkyLightLevel(entity, bp));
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
        Vec3 origin = new Vec3(state.x, state.y, state.z);
        CatenaryMath.Vec3f tailOffset = HarpoonRopeMath.tailOffset(
                (float) Math.toRadians(state.xRot), (float) Math.toRadians(state.yRot));
        Vec3 tail = origin.add(tailOffset.x(), tailOffset.y(), tailOffset.z());
        state.modelVisible = entity.isStuckSynced()
                || !HarpoonRopeMesh.isModelClippedByFirstPersonCamera(
                        owner, this.entityRenderDispatcher.camera, origin, tail);
        state.ropeVisible = entity.shouldShowRope() && owner != null;
        if (state.ropeVisible) {
            if (HarpoonRopeMesh.isBehindFirstPersonCamera(owner, this.entityRenderDispatcher.camera, tail)) {
                state.ropeVisible = false;
            } else {
                Vec3 hand = HarpoonRopeMesh.handAnchor(owner, partialTick, this.entityRenderDispatcher.camera,
                        entity.isOffhandThrow());
                state.ropeStartX = (float) (hand.x - origin.x);
                state.ropeStartY = (float) (hand.y - origin.y);
                state.ropeStartZ = (float) (hand.z - origin.z);
                state.ropeEndX = (float) (tail.x - origin.x);
                state.ropeEndY = (float) (tail.y - origin.y);
                state.ropeEndZ = (float) (tail.z - origin.z);
                state.ropeTension = entity.getRopeTension(partialTick);
                state.ropeLightStart = this.ropeLight(entity, hand);
                state.ropeLightEnd = this.ropeLight(entity, tail);
            }
        }
    }

    public static final class State extends EntityRenderState {
        public float xRot;
        public float yRot;
        public boolean modelVisible = true;
        public boolean ropeVisible;
        public float ropeTension;
        public int ropeLightStart;
        public int ropeLightEnd;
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

    private int ropeLight(ThrownHarpoonEntity entity, Vec3 pos) {
        BlockPos bp = BlockPos.containing(pos);
        return net.minecraft.client.renderer.LightTexture.pack(
                this.getBlockLightLevel(entity, bp), this.getSkyLightLevel(entity, bp));
    }

    @Override
    public void render(ThrownHarpoonEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float yaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        Entity owner = entity.resolveOwner();
        Vec3 origin = new Vec3(
                Mth.lerp((double) partialTicks, entity.xOld, entity.getX()),
                Mth.lerp((double) partialTicks, entity.yOld, entity.getY()),
                Mth.lerp((double) partialTicks, entity.zOld, entity.getZ()));
        CatenaryMath.Vec3f tailOffset =
                HarpoonRopeMath.tailOffset((float) Math.toRadians(pitch), (float) Math.toRadians(yaw));
        Vec3 tail = origin.add(tailOffset.x(), tailOffset.y(), tailOffset.z());
        if (entity.shouldShowRope() && owner != null) {
            if (!HarpoonRopeMesh.isBehindFirstPersonCamera(owner, this.entityRenderDispatcher.camera, tail)) {
                Vec3 hand = HarpoonRopeMesh.handAnchor(owner, partialTicks, this.entityRenderDispatcher.camera,
                        entity.isOffhandThrow());
                float tension = entity.getRopeTension(partialTicks);
                int lightStart = this.ropeLight(entity, hand);
                int lightEnd = this.ropeLight(entity, tail);
                float sx = (float) (hand.x - origin.x);
                float sy = (float) (hand.y - origin.y);
                float sz = (float) (hand.z - origin.z);
                float ex = (float) (tail.x - origin.x);
                float ey = (float) (tail.y - origin.y);
                float ez = (float) (tail.z - origin.z);
                VertexConsumer rope = buffer.getBuffer(RenderType.entityCutout(ROPE_TEXTURE));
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
                HarpoonRopeMesh.emit(emitter, ropePose, sx, sy, sz, ex, ey, ez, tension, lightStart, lightEnd);
            }
        }
        if (entity.isStuckSynced()
                || !HarpoonRopeMesh.isModelClippedByFirstPersonCamera(
                        owner, this.entityRenderDispatcher.camera, origin, tail)) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(pitch + 90.0F));
            VertexConsumer vertex = buffer.getBuffer(this.model.renderType(TEXTURE));
            //? if >=1.21 {
            this.model.renderToBuffer(poseStack, vertex, packedLight, OverlayTexture.NO_OVERLAY);
            //?} else {
            /*this.model.renderToBuffer(poseStack, vertex, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            *///?}
            poseStack.popPose();
        }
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

/** 持ち主の手元から、銛の尾部へ伸びる麻縄を6角柱チューブで描く。 */
final class HarpoonRopeMesh {

    private HarpoonRopeMesh() {
    }

    static Vec3 handAnchor(Entity owner, float partialTick, Camera camera, boolean offhand) {
        Minecraft mc = Minecraft.getInstance();
        int armSign = 1;
        if (owner instanceof Player player) {
            armSign = HarpoonRopeMath.armSign(player.getMainArm() == HumanoidArm.RIGHT, offhand);
        }
        if (owner == mc.player && mc.options.getCameraType().isFirstPerson() && camera != null) {
            int fov = Math.max(1, mc.options.fov().get());
            double viewBobbingScale = 960.0 / (double) fov;
            //? if >=1.21.11 {
            /*Vec3 offset = camera.getNearPlane((float) fov)
                    .getPointOnPlane(armSign * 1.12F, -1.02F)
                    .scale(viewBobbingScale);
            *///?} else {
            Vec3 offset = camera.getNearPlane()
                    .getPointOnPlane(armSign * 1.12F, -1.02F)
                    .scale(viewBobbingScale);
            //?}
            return HarpoonRopeMesh.cameraPosition(camera).add(offset);
        }
        Vec3 eye = owner.getEyePosition(partialTick);
        if (!(owner instanceof LivingEntity living)) {
            return eye;
        }
        float bodyRot = Mth.rotLerp(partialTick, living.yBodyRotO, living.yBodyRot);
        float bodyRad = (float) Math.toRadians(bodyRot);
        float cos = Mth.cos(bodyRad);
        float sin = Mth.sin(bodyRad);
        float scale = living.getScale();
        float side = armSign * 0.35F * scale;
        float fwd = 0.8F * scale;
        float up = (living.isCrouching() ? -0.1875F * scale : 0.0F) - 0.45F * scale;
        float swim = living.getSwimAmount(partialTick);
        if (swim > 0.0F) {
            float target = living.isInWater() ? -90.0F - living.getXRot() : -90.0F;
            float tiltRad = (float) Math.toRadians(Mth.lerp(swim, 0.0F, target));
            float ct = Mth.cos(tiltRad);
            float st = Mth.sin(tiltRad);
            float tiltedUp = up * ct + fwd * st;
            float tiltedFwd = -up * st + fwd * ct;
            up = tiltedUp;
            fwd = tiltedFwd;
        }
        double sideX = -cos * side;
        double sideZ = -sin * side;
        double fwdX = -sin * fwd;
        double fwdZ = cos * fwd;
        return eye.add(sideX + fwdX, up, sideZ + fwdZ);
    }

    static boolean isModelClippedByFirstPersonCamera(Entity owner, Camera camera, Vec3 origin, Vec3 tail) {
        Minecraft mc = Minecraft.getInstance();
        if (owner != mc.player || !mc.options.getCameraType().isFirstPerson() || camera == null) {
            return false;
        }
        Vec3 camPos = cameraPosition(camera);
        //? if >=1.21.11 {
        /*org.joml.Vector3fc fwd = camera.forwardVector();
        return HarpoonRopeMath.isModelClippedByFirstPersonCamera(
                origin.x, origin.y, origin.z, tail.x, tail.y, tail.z,
                camPos.x, camPos.y, camPos.z, fwd.x(), fwd.y(), fwd.z());
        *///?} else {
        org.joml.Vector3f fwd = camera.getLookVector();
        return HarpoonRopeMath.isModelClippedByFirstPersonCamera(
                origin.x, origin.y, origin.z, tail.x, tail.y, tail.z,
                camPos.x, camPos.y, camPos.z, fwd.x(), fwd.y(), fwd.z());
        //?}
    }

    static boolean isBehindFirstPersonCamera(Entity owner, Camera camera, Vec3 tail) {
        Minecraft mc = Minecraft.getInstance();
        if (owner != mc.player || !mc.options.getCameraType().isFirstPerson() || camera == null) {
            return false;
        }
        Vec3 camPos = cameraPosition(camera);
        //? if >=1.21.11 {
        /*org.joml.Vector3fc fwd = camera.forwardVector();
        double dot = (tail.x - camPos.x) * fwd.x()
                + (tail.y - camPos.y) * fwd.y()
                + (tail.z - camPos.z) * fwd.z();
        *///?} else {
        org.joml.Vector3f fwd = camera.getLookVector();
        double dot = (tail.x - camPos.x) * fwd.x()
                + (tail.y - camPos.y) * fwd.y()
                + (tail.z - camPos.z) * fwd.z();
        //?}
        return dot < 0.25D;
    }

    private static Vec3 cameraPosition(Camera camera) {
        //? if >=1.21.11 {
        /*return camera.position();
        *///?} else {
        return camera.getPosition();
        //?}
    }

    static void emit(RopeEmitter out, PoseStack.Pose pose, float sx, float sy, float sz,
            float ex, float ey, float ez, float tension, int lightStart, int lightEnd) {
        CatenaryMath.Vec3f a = new CatenaryMath.Vec3f(sx, sy, sz);
        CatenaryMath.Vec3f b = new CatenaryMath.Vec3f(ex, ey, ez);
        float dist = b.sub(a).length();
        if (dist < 0.03F) {
            return;
        }
        int segments = HarpoonRopeMath.segmentCount(dist);
        float slack = HarpoonRopeMath.tensionSlack(tension, dist);
        CatenaryMath.Vec3f[] points = CatenaryMath.sampleCatenary(
                a, b, segments, dist + slack, 1.0F, 0.0F, 1.35F, 0.0F);
        CatenaryMath.ChainFrame[] frames = CatenaryMath.buildParallelTransportFrames(points);
        HarpoonRopeMath.TubeVertex[] vertices = HarpoonRopeMath.buildTube(
                frames, HarpoonRopeMath.ROPE_SIDES, HarpoonRopeMath.ROPE_RADIUS);
        for (HarpoonRopeMath.TubeVertex vertex : vertices) {
            int light = lerpLight(lightStart, lightEnd, vertex.along());
            CatenaryMath.Vec3f p = vertex.position();
            CatenaryMath.Vec3f n = vertex.normal();
            out.emit(pose, p.x(), p.y(), p.z(), vertex.u(), vertex.v(), n.x(), n.y(), n.z(), light);
        }
    }

    private static int lerpLight(int start, int end, float t) {
        //? if >=1.21.11 {
        /*int block = Math.round(Mth.lerp(t, LightCoordsUtil.block(start), LightCoordsUtil.block(end)));
        int sky = Math.round(Mth.lerp(t, LightCoordsUtil.sky(start), LightCoordsUtil.sky(end)));
        return LightCoordsUtil.pack(block, sky);
        *///?} else {
        int block = Math.round(Mth.lerp(t, net.minecraft.client.renderer.LightTexture.block(start),
                net.minecraft.client.renderer.LightTexture.block(end)));
        int sky = Math.round(Mth.lerp(t, net.minecraft.client.renderer.LightTexture.sky(start),
                net.minecraft.client.renderer.LightTexture.sky(end)));
        return net.minecraft.client.renderer.LightTexture.pack(block, sky);
        //?}
    }
}
