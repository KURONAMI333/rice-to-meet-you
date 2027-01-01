package com.kuronami.ricetomeetyou.client;


import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.compat.gecko.DonabeLidRenderer;
import com.kuronami.ricetomeetyou.serving.ServingVesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselBlock;
import com.kuronami.ricetomeetyou.serving.DonabeBlock;
import com.kuronami.ricetomeetyou.serving.VesselShape;
import com.kuronami.ricetomeetyou.serving.VesselStyle;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.PrepTableWorkMotion;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

//? if >=1.21.11 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
*///?} else {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
//?}
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

//? if >=1.21.11 {
/*public class VesselRenderer implements BlockEntityRenderer<VesselBlockEntity, VesselRenderer.State> {

    public static class State extends BlockEntityRenderState {
        public int light;
        public double sink;
        public double serveY;
        public double dishY;
        public double shadowY;
        public Direction facing;
        public List<Cell> cells = List.of();
        public List<Ghost> ghosts = List.of();
        public boolean mixing;
        public boolean hasLid;
        public boolean lidOpen;
        public boolean lidOff;
        public VesselStyle lidStyle = VesselStyle.DEFAULT;
        public float lidPartialTick;
        public float progress;
        public BlockStateModel chasenModel;
        public BlockStateModel matchaModel;
        public BlockStateModel donabeModel;
        public int donabeLight;
    }

    private record Cell(float[] position, double raised, float scaleY, BlockStateModel whole, BlockStateModel placed,
                        ItemStackRenderState item, int light) {
    }

    private record Ghost(float[] position, BlockStateModel placed, ItemStackRenderState item) {
    }

    private final ItemModelResolver itemModelResolver;

    public VesselRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    private static int superbLight(int light) {
        return net.minecraft.util.LightCoordsUtil.pack(
                Math.max(net.minecraft.util.LightCoordsUtil.block(light), 14),
                Math.max(net.minecraft.util.LightCoordsUtil.sky(light), 14));
    }

    @Override
    public void extractRenderState(VesselBlockEntity vessel, State state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(vessel, state, partialTick, cameraPosition, breakProgress);
        Map<Integer, ItemStack> cells = vessel.contents().cellsForPersistence();
        // 座卓など低い天板の上では、器のブロックモデル（*_sink<N>）と同じ分だけ中身も下げる。
        state.sink = VesselBlock.sinkOffset(vessel.getBlockState());
        state.facing = vessel.getBlockState().getValue(VesselBlock.FACING);
        var grid = vessel.definition().grid();
        VesselShape shape = vessel.definition().shape();
        state.serveY = shape.serveY();
        state.dishY = shape.serveY() + 0.225D;
        state.shadowY = shape.serveY() + 0.19D;
        state.light = TopLight.of(vessel, state.lightCoords);
        state.hasLid = vessel.getBlockState().getBlock() instanceof DonabeBlock;
        state.lidOpen = state.hasLid && vessel.getBlockState().getValue(DonabeBlock.OPEN);
        state.lidOff = state.hasLid && vessel.getBlockState().getValue(DonabeBlock.LID_OFF);
        state.lidStyle = state.hasLid && vessel.getBlockState().hasProperty(VesselStyle.STYLE)
                ? vessel.getBlockState().getValue(VesselStyle.STYLE) : VesselStyle.DEFAULT;
        state.lidPartialTick = partialTick;
        state.mixing = HandWorkClientRenderer.workingTypeAt(vessel.getBlockPos()) == HandWorkType.MIX;
        state.progress = state.mixing ? SkillCheckClient.workProgress() : 0.0F;
        state.chasenModel = state.mixing
                ? PlacedModels.bakedAt(RL.of("rice_to_meet_you", "placed/tool/chawan")) : null;
        state.matchaModel = null;
        if (state.mixing && PrepTableWorkMotion.isMatchaFormed(state.progress)) {
            BlockStateModel matcha = PlacedModels.bakedWhole(RL.of("rice_to_meet_you", "matcha"));
            state.matchaModel = matcha != null ? matcha : PlacedModels.baked(RL.of("rice_to_meet_you", "matcha"));
        }
        state.donabeModel = null;
        state.donabeLight = state.light;
        if (state.hasLid && !cells.isEmpty() && cells.size() <= 4) {
            int totalBites = 0;
            for (Integer cellKey : cells.keySet()) {
                totalBites += vessel.contents().bitesRemaining(cellKey);
            }
            int donabeLevel = Math.max(1, Math.min(4, Math.max(cells.size(), totalBites)));
            ItemStack first = cells.values().iterator().next();
            Identifier firstId = BuiltInRegistries.ITEM.getKey(first.getItem());
            BlockStateModel donabe = PlacedModels.bakedAt(
                    RL.of(firstId.getNamespace(), "placed/donabe/" + firstId.getPath() + "_" + donabeLevel));
            if (donabe != null) {
                state.donabeModel = donabe;
                for (ItemStack entry : cells.values()) {
                    if (ModDataComponents.getQuality(entry) == Quality.SUPERB) {
                        state.donabeLight = superbLight(state.light);
                        break;
                    }
                }
            }
        }
        var prepared = new java.util.ArrayList<Cell>();
        if (state.donabeModel == null) {
            var renderedWhole = new java.util.HashSet<Identifier>();
            var orderedCells = new java.util.TreeMap<>(cells);
            int ordinal = 0;
            for (Map.Entry<Integer, ItemStack> entry : orderedCells.entrySet()) {
                int cellKey = entry.getKey();
                ItemStack stack = entry.getValue();
                float[] position = vessel.definition().renderPosition(cellKey, ordinal++, orderedCells.size());
                double raised = vessel.definition().isStacking() ? position[2] : 0.0D;
                Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                int maxPortions = vessel.contents().maxPortions(cellKey);
                int remaining = vessel.contents().bitesRemaining(cellKey);
                BlockStateModel biteModel = null;
                float scaleY = 1.0F;
                if (remaining < maxPortions) {
                    biteModel = PlacedModels.bakedAt(
                            RL.of(itemId.getNamespace(), "placed/bites/" + itemId.getPath() + "_" + remaining));
                    if (biteModel == null) {
                        scaleY = 0.42F + 0.58F * ((float) remaining / (float) maxPortions);
                    }
                }
                BlockStateModel whole = biteModel != null ? null : PlacedModels.bakedWhole(itemId);
                if (whole != null && !renderedWhole.add(itemId)) {
                    continue;
                }
                BlockStateModel placed = biteModel != null ? biteModel : (whole == null ? PlacedModels.baked(itemId) : null);
                ItemStackRenderState item = new ItemStackRenderState();
                if (whole == null && placed == null) {
                    itemModelResolver.updateForTopItem(item, stack, ItemDisplayContext.FIXED,
                            vessel.getLevel(), null, (int) vessel.getBlockPos().asLong());
                }
                int cellLight = ModDataComponents.getQuality(stack) == Quality.SUPERB ? superbLight(state.light) : state.light;
                prepared.add(new Cell(position, raised, scaleY, whole, placed, item, cellLight));
            }
        }
        state.cells = prepared;
        var ghosts = new java.util.ArrayList<Ghost>();
        if (!state.hasLid) {
            List<String> shadow = vessel.shadowItems();
            for (int index = 0; index < shadow.size(); index++) {
                if (cells.containsKey(index)) {
                    continue;
                }
                Identifier id = Identifier.tryParse(shadow.get(index));
                if (id == null) {
                    continue;
                }
                Item item = BuiltInRegistries.ITEM.getValue(id);
                if (item == Items.AIR) {
                    continue;
                }
                float[] position = shape.cell(index, grid.columns(), grid.rows());
                BlockStateModel placed = PlacedModels.baked(id);
                ItemStackRenderState itemState = new ItemStackRenderState();
                if (placed == null) {
                    itemModelResolver.updateForTopItem(itemState, new ItemStack(item), ItemDisplayContext.FIXED,
                            vessel.getLevel(), null, (int) vessel.getBlockPos().asLong());
                }
                ghosts.add(new Ghost(position, placed, itemState));
            }
        }
        state.ghosts = ghosts;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0D, state.sink, 0.0D);
        pose.translate(0.5D, 0.0D, 0.5D);
        pose.rotate(Axis.YP.rotationDegrees(facingDegrees(state.facing)));
        pose.translate(-0.5D, 0.0D, -0.5D);
        if (state.mixing && state.matchaModel != null) {
            PlacedModels.submit(state.matchaModel, pose, collector, state.light, OverlayTexture.NO_OVERLAY);
        } else if (state.donabeModel != null) {
            PlacedModels.submit(state.donabeModel, pose, collector, state.donabeLight, OverlayTexture.NO_OVERLAY);
        } else {
            for (Cell cell : state.cells) {
                pose.pushPose();
                if (cell.whole() != null) {
                    // 器ごとのモデルは器のブロック座標で描いてあるので、升目に関係なく原点に1回描く。
                    // 器の内側いっぱいに広がるので手の動きは掛けない（回すと角が器の縁を抜ける）。
                    if (cell.scaleY() < 0.999F) {
                        pose.translate(0.0D, state.serveY, 0.0D);
                        pose.scale(1.0F, cell.scaleY(), 1.0F);
                        pose.translate(0.0D, -state.serveY, 0.0D);
                    }
                    PlacedModels.submit(cell.whole(), pose, collector, cell.light(), OverlayTexture.NO_OVERLAY);
                } else if (cell.placed() != null) {
                    pose.translate(cell.position()[0] - 0.5D, state.serveY + cell.raised(), cell.position()[1] - 0.5D);
                    if (cell.scaleY() < 0.999F) {
                        pose.scale(1.0F, cell.scaleY(), 1.0F);
                    }
                    HandWorkClientRenderer.applyForModel(pose, state.blockPos);
                    PlacedModels.submit(cell.placed(), pose, collector, cell.light(), OverlayTexture.NO_OVERLAY);
                } else {
                    pose.translate(cell.position()[0], state.dishY + cell.raised(), cell.position()[1]);
                    if (cell.scaleY() < 0.999F) {
                        pose.translate(0.0D, -0.225D * (1.0F - cell.scaleY()), 0.0D);
                        pose.scale(0.45F, 0.45F * cell.scaleY(), 0.45F);
                    } else {
                        pose.scale(0.45F, 0.45F, 0.45F);
                    }
                    HandWorkClientRenderer.applyFor(pose, state.blockPos);
                    cell.item().submit(pose, collector, cell.light(), OverlayTexture.NO_OVERLAY, 0);
                }
                pose.popPose();
            }
            for (Ghost ghost : state.ghosts) {
                pose.pushPose();
                if (ghost.placed() != null) {
                    pose.translate(ghost.position()[0] - 0.5D, state.serveY, ghost.position()[1] - 0.5D);
                    PlacedModels.submitGhost(ghost.placed(), pose, collector, state.light, OverlayTexture.NO_OVERLAY);
                } else {
                    pose.translate(ghost.position()[0], state.shadowY, ghost.position()[1]);
                    pose.scale(0.38F, 0.38F, 0.38F);
                    ghost.item().submit(pose, new GhostItemSubmit(collector, PlacedModels.GHOST_ALPHA), state.light,
                            OverlayTexture.NO_OVERLAY, 0);
                }
                pose.popPose();
            }
        }
        if (state.mixing && state.chasenModel != null) {
            PrepTableWorkMotion.ChasenPose chasen = PrepTableWorkMotion.chasenPose(state.progress);
            pose.pushPose();
            pose.translate(0.5D, 0.35D, 0.5D);
            pose.translate(chasen.translateX(), chasen.translateY(), chasen.translateZ());
            pose.rotate(Axis.XP.rotationDegrees(chasen.pitchDeg()));
            pose.rotate(Axis.ZP.rotationDegrees(chasen.rollDeg()));
            pose.rotate(Axis.YP.rotationDegrees(chasen.yawDeg()));
            pose.translate(-0.5D, -0.35D, -0.5D);
            PlacedModels.submit(state.chasenModel, pose, collector, state.light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        if (state.hasLid && !state.lidOff) {
            DonabeLidRenderer.submit(pose, collector, camera, state.light, state.lidPartialTick,
                    state.lidOpen, state.blockPos, state.lidStyle);
        }
        pose.popPose();
    }

    private static float facingDegrees(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            default -> 0.0F;
        };
    }
}
*///?} else {
public class VesselRenderer implements BlockEntityRenderer<ServingVesselBlockEntity> {

    private static float facingDegrees(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            default -> 0.0F;
        };
    }

    private static int superbLight(int light) {
        return net.minecraft.client.renderer.LightTexture.pack(
                Math.max(net.minecraft.client.renderer.LightTexture.block(light), 14),
                Math.max(net.minecraft.client.renderer.LightTexture.sky(light), 14));
    }

    @Override
    public void render(ServingVesselBlockEntity vessel, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        light = TopLight.of(vessel, light);
        Map<Integer, ItemStack> cells = vessel.contents().cellsForPersistence();
        // 座卓など低い天板の上では、器のブロックモデル（*_sink<N>）と同じ分だけ中身も下げる。
        double sink = VesselBlock.sinkOffset(vessel.getBlockState());
        Direction facing = vessel.getBlockState().getValue(VesselBlock.FACING);
        boolean mixing = HandWorkClientRenderer.workingTypeAt(vessel.getBlockPos()) == HandWorkType.MIX;
        float progress = mixing ? SkillCheckClient.workProgress() : 0.0F;
        BakedModel chasenModel = mixing
                ? PlacedModels.bakedAt(RL.of("rice_to_meet_you", "placed/tool/chawan")) : null;
        BakedModel matchaModel = null;
        if (mixing && PrepTableWorkMotion.isMatchaFormed(progress)) {
            matchaModel = PlacedModels.bakedWhole(RL.of("rice_to_meet_you", "matcha"));
            if (matchaModel == null) {
                matchaModel = PlacedModels.baked(RL.of("rice_to_meet_you", "matcha"));
            }
        }
        pose.pushPose();
        pose.translate(0.0D, sink, 0.0D);
        pose.translate(0.5D, 0.0D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(facingDegrees(facing)));
        pose.translate(-0.5D, 0.0D, -0.5D);
        var grid = vessel.definition().grid();
        VesselShape shape = vessel.definition().shape();
        double dishY = shape.serveY() + 0.225D;
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        if (matchaModel != null) {
            PlacedModels.render(matchaModel, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
        } else {
            boolean isDonabe = vessel.getBlockState().getBlock() instanceof DonabeBlock;
            BakedModel donabeModel = null;
            int donabeLight = light;
            if (isDonabe && !cells.isEmpty() && cells.size() <= 4) {
                int totalBites = 0;
                for (Integer cellKey : cells.keySet()) {
                    totalBites += vessel.contents().bitesRemaining(cellKey);
                }
                int donabeLevel = Math.max(1, Math.min(4, Math.max(cells.size(), totalBites)));
                ResourceLocation firstId = BuiltInRegistries.ITEM.getKey(cells.values().iterator().next().getItem());
                donabeModel = PlacedModels.bakedAt(
                        RL.of(firstId.getNamespace(), "placed/donabe/" + firstId.getPath() + "_" + donabeLevel));
                if (donabeModel != null) {
                    for (ItemStack entry : cells.values()) {
                        if (ModDataComponents.getQuality(entry) == Quality.SUPERB) {
                            donabeLight = superbLight(light);
                            break;
                        }
                    }
                }
            }
            if (donabeModel != null) {
                PlacedModels.render(donabeModel, pose, buffer.getBuffer(RenderType.cutout()), donabeLight, overlay);
            } else {
                var renderedWhole = new java.util.HashSet<ResourceLocation>();
                var orderedCells = new java.util.TreeMap<>(cells);
                int ordinal = 0;
                for (Map.Entry<Integer, ItemStack> entry : orderedCells.entrySet()) {
                    int cellKey = entry.getKey();
                    ItemStack stack = entry.getValue();
                    float[] position = vessel.definition().renderPosition(cellKey, ordinal++, orderedCells.size());
                    double raised = vessel.definition().isStacking() ? position[2] : 0.0D;
                    int cellLight = ModDataComponents.getQuality(stack) == Quality.SUPERB ? superbLight(light) : light;
                    ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    int maxPortions = vessel.contents().maxPortions(cellKey);
                    int remaining = vessel.contents().bitesRemaining(cellKey);
                    BakedModel biteModel = null;
                    float scaleY = 1.0F;
                    if (remaining < maxPortions) {
                        biteModel = PlacedModels.bakedAt(
                                RL.of(itemId.getNamespace(), "placed/bites/" + itemId.getPath() + "_" + remaining));
                        if (biteModel == null) {
                            scaleY = 0.42F + 0.58F * ((float) remaining / (float) maxPortions);
                        }
                    }
                    BakedModel whole = biteModel != null ? null : PlacedModels.bakedWhole(itemId);
                    if (whole != null && !renderedWhole.add(itemId)) {
                        continue;
                    }
                    pose.pushPose();
                    BakedModel placed = biteModel != null ? biteModel : (whole == null ? PlacedModels.baked(itemId) : null);
                    if (whole != null) {
                        // 器ごとのモデルは器のブロック座標で描いてあるので、升目に関係なく原点に1回描く。
                        // 器の内側いっぱいに広がるので手の動きは掛けない（回すと角が器の縁を抜ける）。
                        if (scaleY < 0.999F) {
                            pose.translate(0.0D, shape.serveY(), 0.0D);
                            pose.scale(1.0F, scaleY, 1.0F);
                            pose.translate(0.0D, -shape.serveY(), 0.0D);
                        }
                        PlacedModels.render(whole, pose, buffer.getBuffer(RenderType.cutout()), cellLight, overlay);
                    } else if (placed != null) {
                        pose.translate(position[0] - 0.5D, shape.serveY() + raised, position[1] - 0.5D);
                        if (scaleY < 0.999F) {
                            pose.scale(1.0F, scaleY, 1.0F);
                        }
                        HandWorkClientRenderer.applyForModel(pose, vessel.getBlockPos());
                        PlacedModels.render(placed, pose, buffer.getBuffer(RenderType.cutout()), cellLight, overlay);
                    } else {
                        pose.translate(position[0], dishY + raised, position[1]);
                        if (scaleY < 0.999F) {
                            pose.translate(0.0D, -0.225D * (1.0F - scaleY), 0.0D);
                            pose.scale(0.45F, 0.45F * scaleY, 0.45F);
                        } else {
                            pose.scale(0.45F, 0.45F, 0.45F);
                        }
                        HandWorkClientRenderer.applyFor(pose, vessel.getBlockPos());
                        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED,
                                cellLight, overlay, pose, buffer, vessel.getLevel(), 0);
                    }
                    pose.popPose();
                }
                if (!isDonabe) {
                    renderShadow(vessel, grid.columns(), grid.rows(), cells, itemRenderer, pose, buffer, light, overlay);
                }
            }
        }
        if (mixing && chasenModel != null) {
            PrepTableWorkMotion.ChasenPose chasen = PrepTableWorkMotion.chasenPose(progress);
            pose.pushPose();
            pose.translate(0.5D, 0.35D, 0.5D);
            pose.translate(chasen.translateX(), chasen.translateY(), chasen.translateZ());
            pose.mulPose(Axis.XP.rotationDegrees(chasen.pitchDeg()));
            pose.mulPose(Axis.ZP.rotationDegrees(chasen.rollDeg()));
            pose.mulPose(Axis.YP.rotationDegrees(chasen.yawDeg()));
            pose.translate(-0.5D, -0.35D, -0.5D);
            PlacedModels.render(chasenModel, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
            pose.popPose();
        }
        if (vessel.getBlockState().getBlock() instanceof DonabeBlock
                && !vessel.getBlockState().getValue(DonabeBlock.LID_OFF)) {
            VesselStyle lidStyle = vessel.getBlockState().hasProperty(VesselStyle.STYLE)
                    ? vessel.getBlockState().getValue(VesselStyle.STYLE) : VesselStyle.DEFAULT;
            DonabeLidRenderer.render(pose, buffer, light, partialTick,
                    vessel.getBlockState().getValue(DonabeBlock.OPEN), vessel.getBlockPos(), lidStyle);
        }
        pose.popPose();
    }

    private static void renderShadow(ServingVesselBlockEntity vessel, int columns, int rows,
                                     Map<Integer, ItemStack> cells, ItemRenderer itemRenderer,
                                     PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        List<String> shadow = vessel.shadowItems();
        if (shadow.isEmpty()) {
            return;
        }
        VesselShape shape = vessel.definition().shape();
        double shadowY = shape.serveY() + 0.19D;
        MultiBufferSource translucent = renderType -> new GhostVertexConsumer(
                buffer.getBuffer(RenderType.entityTranslucent(
                        net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS)));
        for (int index = 0; index < shadow.size(); index++) {
            if (cells.containsKey(index)) {
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(shadow.get(index));
            if (id == null) {
                continue;
            }
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item == Items.AIR) {
                continue;
            }
            float[] position = shape.cell(index, columns, rows);
            pose.pushPose();
            BakedModel placed = PlacedModels.baked(id);
            if (placed != null) {
                pose.translate(position[0] - 0.5D, shape.serveY(), position[1] - 0.5D);
                PlacedModels.render(placed, pose, translucent.getBuffer(RenderType.cutout()), light, overlay);
            } else {
                pose.translate(position[0], shadowY, position[1]);
                pose.scale(0.38F, 0.38F, 0.38F);
                itemRenderer.renderStatic(new ItemStack(item), ItemDisplayContext.FIXED,
                        light, overlay, pose, translucent, vessel.getLevel(), 0);
            }
            pose.popPose();
        }
    }

    //? if >=1.21 {
    private static final class GhostVertexConsumer implements VertexConsumer {

        private final VertexConsumer delegate;

        private GhostVertexConsumer(VertexConsumer delegate) {
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            this.delegate.setColor(red, green, blue, (int) (alpha * PlacedModels.GHOST_ALPHA));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            this.delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.delegate.setNormal(x, y, z);
            return this;
        }
    }
    //?} else {
    /*private static final class GhostVertexConsumer implements VertexConsumer {

        private final VertexConsumer delegate;

        private GhostVertexConsumer(VertexConsumer delegate) {
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            this.delegate.color(red, green, blue, (int) (alpha * PlacedModels.GHOST_ALPHA));
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            this.delegate.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            this.delegate.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            this.delegate.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            this.delegate.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            this.delegate.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
            this.delegate.defaultColor(red, green, blue, alpha);
        }

        @Override
        public void unsetDefaultColor() {
            this.delegate.unsetDefaultColor();
        }
    }
    *///?}
}
//?}
