package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.compat.gecko.FishTankGeoProxy;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.gather.FishTankBlock;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.FishTankSwimLayout;
import com.kuronami.ricetomeetyou.gather.FishTankWaterLayout;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

//? if >=1.21.11 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
*///?} else {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
//? if <26.4 {
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//?}

/** 生け簀の3D立体水体・シームレス外周ガラスと、連結クラスター全域を原寸大で泳ぐ魚（描画専用）。 */
public final class FishTankRenderers {

    private static final float WATER_INSET = 0.075F;
    private static final float GLASS_INSET = 0.045F;
    private static final int WATER_RED = 0x38;
    private static final int WATER_GREEN = 0x9A;
    private static final int WATER_BLUE = 0xD6;
    private static final int WATER_TOP_ALPHA = 0x8E;
    private static final int WATER_SIDE_ALPHA = 0x78;
    private static final int WATER_UNDERSIDE_ALPHA = 0x58;
    private static final float FACE_EPSILON = 1.0E-4F;
    private static final int WATER_ANIM_MAX_ENTRIES = 512;
    private static final long WATER_ANIM_STALE_MILLIS = 30_000L;
    private static final Direction[] HORIZONTAL = {
            Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    private static final Map<BlockPos, WaterAnimState> WATER_ANIM = new HashMap<>();

    //? if >=1.21.11 {
    /*private static final Identifier WATER_TEXTURE = RL.of("minecraft", "textures/block/water_still.png");
    private static final Identifier GLASS_TEXTURE =
            RL.of(RiceToMeetYou.MODID, "textures/block/fish_tank_glass.png");
    *///?}

    private FishTankRenderers() {
    }

    private static boolean hasEarlierNeighbor(FishTankBlockEntity tank) {
        BlockState state = tank.getBlockState();
        return state.getBlock() instanceof FishTankBlock
                && (state.getValue(FishTankBlock.DOWN)
                        || state.getValue(FishTankBlock.NORTH)
                        || state.getValue(FishTankBlock.WEST));
    }

    private static final class WaterAnimState {
        float displayMb;
        long lastNanos;
        long lastTouchedMillis;
    }

    private static float updateDisplayWater(BlockPos origin, float targetWaterMb) {
        long nowNanos = System.nanoTime();
        long nowMillis = System.currentTimeMillis();
        WaterAnimState state = WATER_ANIM.get(origin);
        if (state == null) {
            state = new WaterAnimState();
            state.displayMb = targetWaterMb;
            state.lastNanos = nowNanos;
            state.lastTouchedMillis = nowMillis;
            WATER_ANIM.put(origin, state);
            pruneWaterAnim(nowMillis);
            return state.displayMb;
        }
        state.lastTouchedMillis = nowMillis;
        float deltaSeconds = (nowNanos - state.lastNanos) / 1_000_000_000.0F;
        state.lastNanos = nowNanos;
        if (deltaSeconds < 0.0F) {
            deltaSeconds = 0.0F;
        } else if (deltaSeconds > 0.25F) {
            deltaSeconds = 0.25F;
        }
        state.displayMb = FishTankWaterLayout.stepDisplayWater(state.displayMb, targetWaterMb, deltaSeconds);
        return state.displayMb;
    }

    private static void pruneWaterAnim(long nowMillis) {
        WATER_ANIM.entrySet().removeIf(entry ->
                nowMillis - entry.getValue().lastTouchedMillis > WATER_ANIM_STALE_MILLIS);
        if (WATER_ANIM.size() <= WATER_ANIM_MAX_ENTRIES) {
            return;
        }
        BlockPos oldestKey = null;
        long oldestTouched = Long.MAX_VALUE;
        for (Map.Entry<BlockPos, WaterAnimState> entry : WATER_ANIM.entrySet()) {
            if (entry.getValue().lastTouchedMillis < oldestTouched) {
                oldestTouched = entry.getValue().lastTouchedMillis;
                oldestKey = entry.getKey();
            }
        }
        if (oldestKey != null) {
            WATER_ANIM.remove(oldestKey);
        }
    }

    private static final class ClusterGeometry {
        final List<BlockPos> positions;
        final Set<BlockPos> clusterSet;
        final Set<BlockPos> hasDown;
        final Set<BlockPos> hasUp;

        ClusterGeometry(List<FishTankBlockEntity> cluster) {
            this.positions = new ArrayList<>(cluster.size());
            this.clusterSet = new HashSet<>();
            for (FishTankBlockEntity member : cluster) {
                BlockPos pos = member.getBlockPos().immutable();
                this.positions.add(pos);
                this.clusterSet.add(pos);
            }
            this.hasDown = new HashSet<>();
            this.hasUp = new HashSet<>();
            for (BlockPos pos : this.positions) {
                if (this.clusterSet.contains(pos.below())) {
                    this.hasDown.add(pos);
                }
                if (this.clusterSet.contains(pos.above())) {
                    this.hasUp.add(pos);
                }
            }
        }
    }

    private enum Face {
        TOP, UNDERSIDE, NORTH, SOUTH, WEST, EAST
    }

    private static Face faceOf(Direction direction) {
        return switch (direction) {
            case NORTH -> Face.NORTH;
            case SOUTH -> Face.SOUTH;
            case WEST -> Face.WEST;
            case EAST -> Face.EAST;
            default -> Face.TOP;
        };
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose,
                               float x, float y, float z, int red, int green, int blue, int alpha,
                               float u, float v, int light, float nx, float ny, float nz) {
        //? if >=1.21 {
        consumer.addVertex(pose, x, y, z).setColor(red, green, blue, alpha)
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, nx, ny, nz);
        //?} else {
        /*consumer.vertex(pose.pose(), x, y, z).color(red, green, blue, alpha)
                .uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.normal(), nx, ny, nz).endVertex();
        *///?}
    }

    private static void emitFace(VertexConsumer consumer, PoseStack.Pose pose, int light, Face face,
                                 float x0, float x1, float y0, float y1, float z0, float z1,
                                 int red, int green, int blue, int alpha,
                                 float uMin, float uMax, float vMin, float vMax) {
        switch (face) {
            case TOP -> {
                vertex(consumer, pose, x0, y1, z0, red, green, blue, alpha, uMin, vMin, light, 0.0F, 1.0F, 0.0F);
                vertex(consumer, pose, x0, y1, z1, red, green, blue, alpha, uMin, vMax, light, 0.0F, 1.0F, 0.0F);
                vertex(consumer, pose, x1, y1, z1, red, green, blue, alpha, uMax, vMax, light, 0.0F, 1.0F, 0.0F);
                vertex(consumer, pose, x1, y1, z0, red, green, blue, alpha, uMax, vMin, light, 0.0F, 1.0F, 0.0F);
            }
            case UNDERSIDE -> {
                vertex(consumer, pose, x0, y1, z0, red, green, blue, alpha, uMin, vMin, light, 0.0F, -1.0F, 0.0F);
                vertex(consumer, pose, x1, y1, z0, red, green, blue, alpha, uMax, vMin, light, 0.0F, -1.0F, 0.0F);
                vertex(consumer, pose, x1, y1, z1, red, green, blue, alpha, uMax, vMax, light, 0.0F, -1.0F, 0.0F);
                vertex(consumer, pose, x0, y1, z1, red, green, blue, alpha, uMin, vMax, light, 0.0F, -1.0F, 0.0F);
            }
            case NORTH -> {
                vertex(consumer, pose, x1, y1, z0, red, green, blue, alpha, uMax, vMin, light, 0.0F, 0.0F, -1.0F);
                vertex(consumer, pose, x1, y0, z0, red, green, blue, alpha, uMax, vMax, light, 0.0F, 0.0F, -1.0F);
                vertex(consumer, pose, x0, y0, z0, red, green, blue, alpha, uMin, vMax, light, 0.0F, 0.0F, -1.0F);
                vertex(consumer, pose, x0, y1, z0, red, green, blue, alpha, uMin, vMin, light, 0.0F, 0.0F, -1.0F);
            }
            case SOUTH -> {
                vertex(consumer, pose, x0, y1, z1, red, green, blue, alpha, uMin, vMin, light, 0.0F, 0.0F, 1.0F);
                vertex(consumer, pose, x0, y0, z1, red, green, blue, alpha, uMin, vMax, light, 0.0F, 0.0F, 1.0F);
                vertex(consumer, pose, x1, y0, z1, red, green, blue, alpha, uMax, vMax, light, 0.0F, 0.0F, 1.0F);
                vertex(consumer, pose, x1, y1, z1, red, green, blue, alpha, uMax, vMin, light, 0.0F, 0.0F, 1.0F);
            }
            case WEST -> {
                vertex(consumer, pose, x0, y1, z0, red, green, blue, alpha, uMin, vMin, light, -1.0F, 0.0F, 0.0F);
                vertex(consumer, pose, x0, y0, z0, red, green, blue, alpha, uMin, vMax, light, -1.0F, 0.0F, 0.0F);
                vertex(consumer, pose, x0, y0, z1, red, green, blue, alpha, uMax, vMax, light, -1.0F, 0.0F, 0.0F);
                vertex(consumer, pose, x0, y1, z1, red, green, blue, alpha, uMax, vMin, light, -1.0F, 0.0F, 0.0F);
            }
            case EAST -> {
                vertex(consumer, pose, x1, y1, z1, red, green, blue, alpha, uMax, vMin, light, 1.0F, 0.0F, 0.0F);
                vertex(consumer, pose, x1, y0, z1, red, green, blue, alpha, uMax, vMax, light, 1.0F, 0.0F, 0.0F);
                vertex(consumer, pose, x1, y0, z0, red, green, blue, alpha, uMin, vMax, light, 1.0F, 0.0F, 0.0F);
                vertex(consumer, pose, x1, y1, z0, red, green, blue, alpha, uMin, vMin, light, 1.0F, 0.0F, 0.0F);
            }
        }
    }

    private static void emitWaterFaces(VertexConsumer consumer, PoseStack.Pose pose, int light,
                                       FishTankWaterLayout.WaterVolume volume, Set<BlockPos> clusterSet,
                                       BlockPos origin, float uMin, float uMax, float vMin, float vMax) {
        for (FishTankWaterLayout.CellWater cell : volume.cells()) {
            if (!cell.hasWater()) {
                continue;
            }
            BlockPos pos = cell.pos();
            float dx = pos.getX() - origin.getX();
            float dy = pos.getY() - origin.getY();
            float dz = pos.getZ() - origin.getZ();
            float x0 = dx + (clusterSet.contains(pos.west()) ? 0.0F : WATER_INSET);
            float x1 = dx + (clusterSet.contains(pos.east()) ? 1.0F : (1.0F - WATER_INSET));
            float z0 = dz + (clusterSet.contains(pos.north()) ? 0.0F : WATER_INSET);
            float z1 = dz + (clusterSet.contains(pos.south()) ? 1.0F : (1.0F - WATER_INSET));
            float localY0 = cell.yMin();
            float localY1 = cell.yMax();
            if (localY1 <= localY0) {
                continue;
            }
            FishTankWaterLayout.CellWater above = volume.byPos().get(pos.above());
            boolean coveredAbove = clusterSet.contains(pos.above()) && above != null && above.hasWater();
            if (!coveredAbove) {
                emitFace(consumer, pose, light, Face.TOP, x0, x1, dy + localY0, dy + localY1, z0, z1,
                        WATER_RED, WATER_GREEN, WATER_BLUE, WATER_TOP_ALPHA, uMin, uMax, vMin, vMax);
                emitFace(consumer, pose, light, Face.UNDERSIDE, x0, x1, dy + localY0, dy + localY1, z0, z1,
                        WATER_RED, WATER_GREEN, WATER_BLUE, WATER_UNDERSIDE_ALPHA, uMin, uMax, vMin, vMax);
            }
            for (Direction direction : HORIZONTAL) {
                BlockPos neighbor = pos.relative(direction);
                float sideLocalY0;
                if (!clusterSet.contains(neighbor)) {
                    sideLocalY0 = localY0;
                } else {
                    FishTankWaterLayout.CellWater neighborCell = volume.byPos().get(neighbor);
                    float neighborMaxY = (neighborCell != null && neighborCell.hasWater())
                            ? neighborCell.yMax() : 0.0F;
                    if (neighborMaxY >= localY1 - FACE_EPSILON) {
                        continue;
                    }
                    sideLocalY0 = Math.max(localY0, neighborMaxY);
                }
                if (localY1 <= sideLocalY0 + FACE_EPSILON) {
                    continue;
                }
                float sideVMin = vMin + (vMax - vMin) * (1.0F - localY1);
                float sideVMax = vMin + (vMax - vMin) * (1.0F - sideLocalY0);
                emitFace(consumer, pose, light, faceOf(direction), x0, x1, dy + sideLocalY0, dy + localY1, z0, z1,
                        WATER_RED, WATER_GREEN, WATER_BLUE, WATER_SIDE_ALPHA, uMin, uMax, sideVMin, sideVMax);
            }
        }
    }

    private static void emitGlassFaces(VertexConsumer consumer, PoseStack.Pose pose, int light,
                                       List<BlockPos> positions, Set<BlockPos> clusterSet,
                                       Set<BlockPos> hasDown, Set<BlockPos> hasUp, BlockPos origin,
                                       float uMin, float uMax, float vMin, float vMax) {
        for (BlockPos pos : positions) {
            float dx = pos.getX() - origin.getX();
            float dy = pos.getY() - origin.getY();
            float dz = pos.getZ() - origin.getZ();
            float x0 = dx + (clusterSet.contains(pos.west()) ? 0.0F : GLASS_INSET);
            float x1 = dx + (clusterSet.contains(pos.east()) ? 1.0F : (1.0F - GLASS_INSET));
            float z0 = dz + (clusterSet.contains(pos.north()) ? 0.0F : GLASS_INSET);
            float z1 = dz + (clusterSet.contains(pos.south()) ? 1.0F : (1.0F - GLASS_INSET));
            float y0 = dy + (hasDown.contains(pos) ? 0.0F : 0.125F);
            float y1 = dy + (hasUp.contains(pos) ? 1.0F : 0.90F);
            for (Direction direction : HORIZONTAL) {
                if (clusterSet.contains(pos.relative(direction))) {
                    continue;
                }
                emitFace(consumer, pose, light, faceOf(direction), x0, x1, y0, y1, z0, z1,
                        0xFF, 0xFF, 0xFF, 0xFF, uMin, uMax, vMin, vMax);
            }
        }
    }

    //? if >=26.4 {
    /*public static void register() {
        NeoForgeClientRegistrar.blockEntityRenderer(ModBlockEntities.FISH_TANK_TYPE, FishTankRenderer::new);
    }
    *///?} else {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.FISH_TANK_TYPE.get(), FishTankRenderer::new);
    }
    //?}

    //? if >=1.21.11 {
    /*public static final class FishTankRenderer
            implements BlockEntityRenderer<FishTankBlockEntity, FishTankRenderer.State> {

        public static class State extends BlockEntityRenderState {
            public int light;
            public int waterFrame;
            public float partialTick;
            public BlockPos tankPos = BlockPos.ZERO;
            public List<Fish> fish = List.of();
            public FishTankWaterLayout.WaterVolume volume;
            public List<BlockPos> positions = List.of();
            public Set<BlockPos> clusterSet = Set.of();
            public Set<BlockPos> hasDown = Set.of();
            public Set<BlockPos> hasUp = Set.of();
        }

        private record Fish(Vec3 position, float yaw, float scale, int index, FishSpecies species) {
        }

        public FishTankRenderer(BlockEntityRendererProvider.Context context) {
        }

        @Override
        public boolean shouldRenderOffScreen() {
            return true;
        }

        @Override
        public AABB getRenderBoundingBox(FishTankBlockEntity blockEntity) {
            return new AABB(blockEntity.getBlockPos()).inflate(8.0D);
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(FishTankBlockEntity tank, State state, float partialTick,
                Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
            BlockEntityRenderer.super.extractRenderState(tank, state, partialTick, cameraPosition, breakProgress);
            state.fish = List.of();
            state.volume = null;
            state.positions = List.of();
            state.clusterSet = Set.of();
            state.hasDown = Set.of();
            state.hasUp = Set.of();
            Level level = tank.getLevel();
            if (level == null || hasEarlierNeighbor(tank)) {
                return;
            }
            BlockPos origin = tank.getBlockPos();
            state.waterFrame = (int) ((level.getGameTime() / 2L) % 32L);
            state.light = TopLight.of(tank, state.lightCoords);
            state.partialTick = partialTick;
            state.tankPos = origin;
            List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, origin);
            if (cluster.isEmpty() || !FishTankSwimLayout.isCanonicalAnchor(origin, cluster)) {
                return;
            }
            ClusterGeometry geometry = new ClusterGeometry(cluster);
            float targetWaterMb = FishTankBlockEntity.totalWaterMb(cluster);
            float displayWaterMb = updateDisplayWater(origin.immutable(), targetWaterMb);
            FishTankWaterLayout.WaterVolume volume = FishTankWaterLayout.compute(
                    geometry.positions, geometry.hasDown, geometry.hasUp, displayWaterMb);
            state.volume = volume;
            state.positions = geometry.positions;
            state.clusterSet = geometry.clusterSet;
            state.hasDown = geometry.hasDown;
            state.hasUp = geometry.hasUp;
            List<BlockPos> swimCells = FishTankWaterLayout.swimmableWaterCells(volume);
            List<ItemStack> fish = FishTankBlockEntity.allFish(cluster);
            if (fish.isEmpty() || swimCells.isEmpty()) {
                return;
            }
            FishTankSwimLayout.Bounds swimBounds = FishTankSwimLayout.swimBoundsOfPositions(swimCells);
            float maxWaterY = FishTankWaterLayout.maxWaterYInBounds(volume, swimBounds);
            double timeTicks = level.getGameTime() + (double) partialTick;
            var prepared = new ArrayList<Fish>(fish.size());
            for (int i = 0; i < fish.size(); i++) {
                ItemStack stack = fish.get(i);
                FishSpecies species = FishSpecies.forFishItem(stack.getItem()).orElse(null);
                if (species == null) {
                    continue;
                }
                FishSizeData data = FishSizes.data(stack);
                FishTankSwimLayout.SwimPose swim = FishTankSwimLayout.computePose(
                        i, fish.size(), timeTicks, species, data, origin, swimBounds, maxWaterY);
                prepared.add(new Fish(new Vec3(swim.x(), swim.y(), swim.z()), swim.yaw(), swim.scale(), i, species));
            }
            state.fish = prepared;
        }

        @Override
        public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
            if (state.volume == null) {
                return;
            }
            for (Fish fish : state.fish) {
                poseStack.pushPose();
                poseStack.translate(fish.position());
                poseStack.rotate(com.mojang.math.Axis.YP.rotation(fish.yaw()));
                poseStack.scale(fish.scale(), fish.scale(), fish.scale());
                FishTankGeoProxy.submit(poseStack, collector, camera, state.light, state.partialTick,
                        fish.species(), state.tankPos, fish.index());
                poseStack.popPose();
            }
            submitWater(poseStack, collector, state);
            submitGlass(poseStack, collector, state);
        }

        private static void submitWater(PoseStack poseStack, SubmitNodeCollector collector, State state) {
            float vMin = state.waterFrame / 32.0F;
            float vMax = (state.waterFrame + 1) / 32.0F;
            collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(WATER_TEXTURE), (p, buffer) ->
                    emitWaterFaces(buffer, p, state.light, state.volume, state.clusterSet, state.tankPos,
                            0.0F, 1.0F, vMin, vMax));
        }

        private static void submitGlass(PoseStack poseStack, SubmitNodeCollector collector, State state) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(GLASS_TEXTURE), (p, buffer) ->
                    emitGlassFaces(buffer, p, state.light, state.positions, state.clusterSet,
                            state.hasDown, state.hasUp, state.tankPos, 0.0F, 1.0F, 0.0F, 1.0F));
        }
    }
    *///?} else {
    public static final class FishTankRenderer implements BlockEntityRenderer<FishTankBlockEntity> {

        public FishTankRenderer(BlockEntityRendererProvider.Context context) {
        }

        @Override
        public boolean shouldRenderOffScreen(FishTankBlockEntity tank) {
            return true;
        }

        @Override
        public AABB getRenderBoundingBox(FishTankBlockEntity blockEntity) {
            return new AABB(blockEntity.getBlockPos()).inflate(8.0D);
        }

        @Override
        public void render(FishTankBlockEntity tank, float partialTick, PoseStack poseStack,
                           MultiBufferSource buffer, int packedLight, int packedOverlay) {
            Level level = tank.getLevel();
            if (level == null || hasEarlierNeighbor(tank)) {
                return;
            }
            BlockPos origin = tank.getBlockPos();
            List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(level, origin);
            if (cluster.isEmpty() || !FishTankSwimLayout.isCanonicalAnchor(origin, cluster)) {
                return;
            }
            ClusterGeometry geometry = new ClusterGeometry(cluster);
            float targetWaterMb = FishTankBlockEntity.totalWaterMb(cluster);
            float displayWaterMb = updateDisplayWater(origin.immutable(), targetWaterMb);
            FishTankWaterLayout.WaterVolume volume = FishTankWaterLayout.compute(
                    geometry.positions, geometry.hasDown, geometry.hasUp, displayWaterMb);
            List<BlockPos> swimCells = FishTankWaterLayout.swimmableWaterCells(volume);
            List<ItemStack> fish = FishTankBlockEntity.allFish(cluster);
            if (!fish.isEmpty() && !swimCells.isEmpty()) {
                FishTankSwimLayout.Bounds swimBounds = FishTankSwimLayout.swimBoundsOfPositions(swimCells);
                float maxWaterY = FishTankWaterLayout.maxWaterYInBounds(volume, swimBounds);
                double timeTicks = level.getGameTime() + (double) partialTick;
                for (int i = 0; i < fish.size(); i++) {
                    ItemStack stack = fish.get(i);
                    FishSpecies species = FishSpecies.forFishItem(stack.getItem()).orElse(null);
                    if (species == null) {
                        continue;
                    }
                    FishSizeData data = FishSizes.data(stack);
                    FishTankSwimLayout.SwimPose swim = FishTankSwimLayout.computePose(
                            i, fish.size(), timeTicks, species, data, origin, swimBounds, maxWaterY);
                    poseStack.pushPose();
                    poseStack.translate(swim.x(), swim.y(), swim.z());
                    poseStack.mulPose(com.mojang.math.Axis.YP.rotation(swim.yaw()));
                    poseStack.scale(swim.scale(), swim.scale(), swim.scale());
                    FishTankGeoProxy.render(poseStack, buffer, packedLight, partialTick, species, origin, i);
                    poseStack.popPose();
                }
            }
            Minecraft minecraft = Minecraft.getInstance();
            TextureAtlasSprite waterSprite = minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(RL.of("minecraft", "block/water_still"));
            TextureAtlasSprite glassSprite = minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(RL.of(RiceToMeetYou.MODID, "block/fish_tank_glass"));
            VertexConsumer consumer = buffer.getBuffer(Sheets.translucentCullBlockSheet());
            PoseStack.Pose pose = poseStack.last();
            emitWaterFaces(consumer, pose, packedLight, volume, geometry.clusterSet, origin,
                    waterSprite.getU0(), waterSprite.getU1(), waterSprite.getV0(), waterSprite.getV1());
            emitGlassFaces(consumer, pose, packedLight, geometry.positions, geometry.clusterSet,
                    geometry.hasDown, geometry.hasUp, origin,
                    glassSprite.getU0(), glassSprite.getU1(), glassSprite.getV0(), glassSprite.getV1());
        }
    }
    //?}
}
