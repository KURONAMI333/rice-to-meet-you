package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.compat.RL;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTablePreview;
import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.PrepTableWorkMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

//? if >=1.21.11 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
*///?} else {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

//? if >=1.21.11 {
/*public final class PrepTableRenderer implements BlockEntityRenderer<PrepTableBlockEntity, PrepTableRenderer.State> {

    private static final PrepTableRenderMath.Cell CUT_MAIN = new PrepTableRenderMath.Cell(0.68D, 0.5D);
    private static final double CUT_SLICE_SCALE = 0.70D;

    public static class State extends BlockEntityRenderState {
        public boolean visible;
        public int light;
        public float angle;
        public int seed;
        public boolean cutting;
        public boolean hideTableKnife;
        public boolean gripping;
        public float progress;
        public PrepTableWorkMotion.GripMode gripMode;
        public BlockStateModel gripPropModel;
        public BlockStateModel formedModel;
        public BlockStateModel cutSliceModel;
        public final ItemStackRenderState material = new ItemStackRenderState();
        public final ItemStackRenderState second = new ItemStackRenderState();
        public final ItemStackRenderState tool = new ItemStackRenderState();
        public float materialScale;
        public PrepTableRenderMath.Cell materialFlat;
        public PrepTableRenderMath.Cell materialPlaced;
        public PrepTableRenderMath.Cell secondFlat;
        public PrepTableRenderMath.Cell secondPlaced;
        public BlockStateModel cuttingModel;
        public BlockStateModel materialModel;
        public BlockStateModel secondModel;
        public BlockStateModel toolModel;
        public boolean materialHorizontal;
        public boolean secondHorizontal;
    }

    private final ItemModelResolver itemModelResolver;

    public PrepTableRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PrepTableBlockEntity table, State state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(table, state, partialTick, cameraPosition, breakProgress);
        ItemStack material = table.material();
        ItemStack second = table.second();
        ItemStack tool = table.tool();
        HandWorkType working = HandWorkClientRenderer.workingTypeAt(table.getBlockPos());
        state.cutting = working == HandWorkType.CUT;
        state.gripping = working == HandWorkType.GRIP;
        state.progress = SkillCheckClient.workProgress();
        state.gripMode = null;
        state.gripPropModel = null;
        state.formedModel = null;
        state.cutSliceModel = null;
        state.cuttingModel = null;
        state.hideTableKnife = false;
        state.visible = !(material.isEmpty() && second.isEmpty() && tool.isEmpty() && working != HandWorkType.CUT);
        if (!state.visible) {
            return;
        }
        state.light = TopLight.of(table, state.lightCoords);
        Direction facing = table.getBlockState().getValue(PrepTableBlock.HORIZONTAL_FACING);
        state.angle = switch (facing) {
            case SOUTH -> 0.0F;
            case EAST -> 90.0F;
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };
        state.seed = (int) table.getBlockPos().asLong();
        ItemStack held = localHeldItem();
        if (state.cutting) {
            boolean hideBlockKnife = hidesBlockCuttingKnife(table, held);
            state.cuttingModel = hideBlockKnife ? null : PlacedModels.bakedAt(DeviceRenderMath.PREP_TABLE_TOOL_MODEL);
            state.hideTableKnife = hideBlockKnife && PrepTags.isKnife(tool);
            PrepTablePreview.Result cut = PrepTablePreview.resolveCut(table.getLevel(), material, second, held, tool);
            state.cutSliceModel = cut == null || cut.itemId() == null ? null : PlacedModels.baked(cut.itemId());
        }
        if (state.gripping) {
            PrepTablePreview.Result preview = PrepTablePreview.resolveGrip(table.getLevel(), material, second, held, tool);
            PrepTableWorkMotion.GripMode mode = preview != null
                    ? preview.mode()
                    : PrepTablePreview.gripMode(material, second, held, tool, null);
            state.gripMode = mode;
            if (mode == PrepTableWorkMotion.GripMode.ROLL) {
                state.gripPropModel = PlacedModels.bakedAt(RL.of("rice_to_meet_you", "placed/tool/makisu"));
            } else if (mode == PrepTableWorkMotion.GripMode.MOLD) {
                state.gripPropModel = PlacedModels.bakedAt(RL.of("rice_to_meet_you", "placed/tool/nerikiri_mold"));
            }
            if (preview != null && preview.itemId() != null) {
                state.formedModel = PlacedModels.baked(preview.itemId());
            }
        }
        if (!material.isEmpty()) {
            Integer strokes = material.get(ModDataComponents.PREP_STROKES);
            state.materialScale = 0.45F - 0.05F * Math.min(3, strokes == null ? 0 : strokes);
            state.materialFlat = PrepTableRenderMath.MATERIAL;
            state.materialPlaced = second.isEmpty()
                    ? PrepTableRenderMath.PLACED_CENTER : PrepTableRenderMath.PLACED_MATERIAL;
            state.materialModel = PlacedModels.baked(BuiltInRegistries.ITEM.getKey(material.getItem()));
            state.materialHorizontal = isHorizontalFish(material);
            itemModelResolver.updateForTopItem(state.material, material, ItemDisplayContext.FIXED,
                    table.getLevel(), null, state.seed);
        }
        if (!second.isEmpty()) {
            state.secondFlat = material.isEmpty()
                    ? PrepTableRenderMath.MATERIAL : PrepTableRenderMath.SECOND;
            state.secondPlaced = material.isEmpty()
                    ? PrepTableRenderMath.PLACED_CENTER : PrepTableRenderMath.PLACED_SECOND;
            state.secondModel = PlacedModels.baked(BuiltInRegistries.ITEM.getKey(second.getItem()));
            state.secondHorizontal = isHorizontalFish(second);
            itemModelResolver.updateForTopItem(state.second, second, ItemDisplayContext.FIXED,
                    table.getLevel(), null, state.seed + 2);
        }
        if (!tool.isEmpty()) {
            state.toolModel = PlacedModels.baked(BuiltInRegistries.ITEM.getKey(tool.getItem()));
            itemModelResolver.updateForTopItem(state.tool, tool, ItemDisplayContext.FIXED,
                    table.getLevel(), null, state.seed + 1);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.visible) {
            return;
        }
        float progress = state.progress;
        PrepTableWorkMotion.GripMode mode = state.gripMode == null
                ? PrepTableWorkMotion.GripMode.SHAPE : state.gripMode;
        boolean propShown = state.gripping && state.gripPropModel != null
                && (mode == PrepTableWorkMotion.GripMode.ROLL || mode == PrepTableWorkMotion.GripMode.MOLD);
        pose.pushPose();
        pose.translate(0.5D, 0.0D, 0.5D);
        pose.rotate(Axis.YP.rotationDegrees(state.angle));
        pose.translate(-0.5D, 0.0D, -0.5D);
        if (state.cutting && state.cuttingModel != null) {
            pose.pushPose();
            pose.translate(PrepTableWorkMotion.cutKnifePose(progress).slideX(), 0.0D, 0.0D);
            HandWorkClientRenderer.applyDeviceTool(pose, HandWorkType.CUT, progress);
            PlacedModels.submit(state.cuttingModel, pose, collector, state.light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        if (state.gripping) {
            if (PrepTableWorkMotion.isFormed(progress) && state.formedModel != null) {
                drawFormed(state.formedModel, mode, progress, pose, collector, state);
            } else {
                drawGripMaterials(state, mode, progress, pose, collector);
            }
        } else if (state.cutting) {
            drawCut(state, progress, pose, collector);
            if (!state.second.isEmpty()) {
                PrepTableRenderMath.Cell cutSecondCell = new PrepTableRenderMath.Cell(0.22D, 0.24D);
                draw(state.second, state.secondModel, state.secondHorizontal, cutSecondCell, cutSecondCell,
                        0.45F, pose, collector, state.light, state);
            }
        } else {
            if (!state.material.isEmpty()) {
                draw(state.material, state.materialModel, state.materialHorizontal, state.materialFlat, state.materialPlaced,
                        state.materialScale, pose, collector, state.light, state);
            }
            if (!state.second.isEmpty()) {
                draw(state.second, state.secondModel, state.secondHorizontal, state.secondFlat, state.secondPlaced,
                        0.45F, pose, collector, state.light, state);
            }
        }
        if (propShown) {
            PrepTableWorkMotion.PropPose prop = mode == PrepTableWorkMotion.GripMode.ROLL
                    ? PrepTableWorkMotion.makisuPose(progress)
                    : PrepTableWorkMotion.moldPose(progress);
            pose.pushPose();
            pose.translate(prop.translateX(), prop.translateY(), prop.translateZ());
            pose.translate(0.5D, PrepTableRenderMath.SURFACE_Y, 0.5D);
            pose.rotate(Axis.XP.rotationDegrees(prop.pitchDeg()));
            pose.rotate(Axis.ZP.rotationDegrees(prop.rollDeg()));
            pose.rotate(Axis.YP.rotationDegrees(prop.yawDeg()));
            pose.scale(prop.scaleX(), prop.scaleY(), prop.scaleZ());
            pose.translate(-0.5D, -PrepTableRenderMath.SURFACE_Y, -0.5D);
            PlacedModels.submit(state.gripPropModel, pose, collector, state.light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        if (!state.tool.isEmpty() && !propShown && !state.hideTableKnife) {
            drawFlat(state.tool, PrepTableRenderMath.TOOL.x(), PrepTableRenderMath.TOOL.z(), 1.015D,
                    0.45F, pose, collector, state.light, state);
        }
        pose.popPose();
    }

    private static void drawGripMaterials(State state, PrepTableWorkMotion.GripMode mode, float progress,
            PoseStack pose, SubmitNodeCollector collector) {
        if (!state.material.isEmpty()) {
            PrepTableWorkMotion.Offset first = PrepTableWorkMotion.firstOffset(mode, progress);
            drawAt(state.material, state.materialModel, state.materialHorizontal,
                    first.x(), first.z(), first.y(), state.materialScale, pose, collector, state);
        }
        if (!state.second.isEmpty()) {
            PrepTableWorkMotion.Offset second = PrepTableWorkMotion.secondOffset(mode, progress);
            drawAt(state.second, state.secondModel, state.secondHorizontal,
                    second.x(), second.z(), second.y(), 0.45F, pose, collector, state);
        }
    }

    private static void drawAt(ItemStackRenderState item, BlockStateModel model, boolean horizontal,
            float cellX, float cellZ, float liftY, float scale,
            PoseStack pose, SubmitNodeCollector collector, State state) {
        if (model != null) {
            PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                    new PrepTableRenderMath.Cell(cellX, cellZ), PrepTableRenderMath.PLACED_SCALE);
            pose.pushPose();
            pose.translate(at.x(), at.y() + liftY, at.z());
            float modelScale = (float) at.scale();
            pose.scale(modelScale, modelScale, modelScale);
            if (horizontal) {
                pose.translate(0.5D, 0.0D, 0.5D);
                pose.rotate(Axis.YP.rotationDegrees(-90.0F));
                pose.translate(-0.5D, 0.0D, -0.5D);
            }
            PlacedModels.submit(model, pose, collector, state.light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
            return;
        }
        drawFlatAt(item, cellX, cellZ, 1.015D + liftY, scale, pose, collector, state);
    }

    private static void drawFormed(BlockStateModel model, PrepTableWorkMotion.GripMode mode, float progress,
            PoseStack pose, SubmitNodeCollector collector, State state) {
        PrepTableWorkMotion.FormedPose formed = PrepTableWorkMotion.formedPose(mode, progress);
        PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                PrepTableRenderMath.PLACED_CENTER, PrepTableRenderMath.PLACED_SCALE);
        pose.pushPose();
        pose.translate(at.x(), at.y(), at.z());
        float modelScale = (float) at.scale();
        pose.scale(modelScale, modelScale, modelScale);
        pose.translate(0.5D, 0.0D, 0.5D);
        pose.translate(0.0D, formed.translateY(), 0.0D);
        pose.scale(formed.scaleX(), formed.scaleY(), formed.scaleZ());
        pose.rotate(Axis.ZP.rotationDegrees(formed.rollDeg()));
        pose.rotate(Axis.XP.rotationDegrees(formed.pitchDeg()));
        pose.translate(-0.5D, 0.0D, -0.5D);
        PlacedModels.submit(model, pose, collector, state.light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    private static void drawCut(State state, float progress, PoseStack pose, SubmitNodeCollector collector) {
        float mainScaleX = PrepTableWorkMotion.cutMainScaleX(progress);
        if (!state.material.isEmpty()) {
            if (state.materialModel != null) {
                PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                        CUT_MAIN, PrepTableRenderMath.PLACED_SCALE);
                pose.pushPose();
                pose.translate(at.x(), at.y(), at.z());
                float modelScale = (float) at.scale();
                pose.scale(modelScale, modelScale, modelScale);
                pose.translate(0.5D, 0.0D, 0.5D);
                pose.scale(mainScaleX, 1.0F, 1.0F);
                if (state.materialHorizontal) {
                    pose.rotate(Axis.YP.rotationDegrees(-90.0F));
                }
                pose.translate(-0.5D, 0.0D, -0.5D);
                PlacedModels.submit(state.materialModel, pose, collector, state.light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            } else {
                drawFlatAt(state.material, (float) CUT_MAIN.x(), (float) CUT_MAIN.z(), 1.015D,
                        state.materialScale, pose, collector, state);
            }
        }
        int count = PrepTableWorkMotion.cutSliceCount(progress);
        if (state.cutSliceModel != null) {
            for (int index = 0; index < count; index++) {
                float x = (float) CUT_MAIN.x() + PrepTableWorkMotion.cutSliceOffsetX(index);
                PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                        new PrepTableRenderMath.Cell(x, CUT_MAIN.z()), CUT_SLICE_SCALE);
                pose.pushPose();
                pose.translate(at.x(), at.y(), at.z());
                float modelScale = (float) at.scale();
                pose.scale(modelScale, modelScale, modelScale);
                pose.translate(0.5D, 0.0D, 0.5D);
                pose.rotate(Axis.YP.rotationDegrees(-90.0F));
                pose.translate(-0.5D, 0.0D, -0.5D);
                PlacedModels.submit(state.cutSliceModel, pose, collector, state.light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
    }

    private static void draw(ItemStackRenderState item, BlockStateModel model, boolean horizontal,
            PrepTableRenderMath.Cell flatCell, PrepTableRenderMath.Cell placedCell, float scale,
            PoseStack pose, SubmitNodeCollector collector, int light, State state) {
        if (model != null) {
            PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                    placedCell, PrepTableRenderMath.PLACED_SCALE);
            pose.pushPose();
            pose.translate(at.x(), at.y(), at.z());
            float modelScale = (float) at.scale();
            pose.scale(modelScale, modelScale, modelScale);
            if (!state.cutting) {
                HandWorkClientRenderer.applyForModel(pose, state.blockPos);
            }
            if (horizontal) {
                // 魚の置きモデルはトロ箱向けの縦向き（頭=+Z, 尾=-Z, 背=-X, 腹=+X）なので、
                // まな板では -90° 回して和食の正位置（左頭・腹手前・横向き）にする。
                pose.translate(0.5D, 0.0D, 0.5D);
                pose.rotate(Axis.YP.rotationDegrees(-90.0F));
                pose.translate(-0.5D, 0.0D, -0.5D);
            }
            PlacedModels.submit(model, pose, collector, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
            return;
        }
        drawFlat(item, flatCell.x(), flatCell.z(), 1.015D, scale, pose, collector, light, state);
    }

    private static boolean isHorizontalFish(ItemStack stack) {
        if (PrepTags.isFish(stack) || LiveFish.isLiveFish(stack)
                || PrepTags.isFillet(stack) || SashimiRules.isPiece(stack)) {
            return true;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return "ara".equals(path) || "daikon".equals(path) || "tamagoyaki".equals(path)
                || "katsuobushi".equals(path) || "tarako".equals(path);
    }

    private static void drawFlat(ItemStackRenderState item, double x, double z, double y, float scale,
            PoseStack pose, SubmitNodeCollector collector, int light, State state) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.rotate(Axis.XP.rotationDegrees(90.0F));
        pose.scale(scale, scale, scale);
        if (!state.cutting) {
            HandWorkClientRenderer.applyFor(pose, state.blockPos);
        }
        item.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    private static boolean hidesBlockCuttingKnife(PrepTableBlockEntity table, ItemStack held) {
        if (!SkillCheckClient.isWorking() || !table.getBlockPos().equals(SkillCheckClient.workingPos())) {
            return false;
        }
        // 1P は CutFirstPersonRenderer が常に実スキン右手で包丁を描画するため必ず抑止。
        // 3P (F5) もメインハンドに包丁を持っている場合は手持ち包丁と重複するため抑止。
        return net.minecraft.client.Minecraft.getInstance().options.getCameraType().isFirstPerson()
                || PrepTags.isKnife(held);
    }

    private static ItemStack localHeldItem() {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        return player == null ? ItemStack.EMPTY : player.getMainHandItem();
    }

    private static void drawFlatAt(ItemStackRenderState item, double x, double z, double y, float scale,
            PoseStack pose, SubmitNodeCollector collector, State state) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.rotate(Axis.XP.rotationDegrees(90.0F));
        pose.scale(scale, scale, scale);
        item.submit(pose, collector, state.light, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
*///?} else {
public final class PrepTableRenderer implements BlockEntityRenderer<PrepTableBlockEntity> {

    private static final PrepTableRenderMath.Cell CUT_MAIN = new PrepTableRenderMath.Cell(0.68D, 0.5D);
    private static final double CUT_SLICE_SCALE = 0.70D;

    public PrepTableRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PrepTableBlockEntity table, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light, int overlay) {
        ItemStack material = table.material();
        ItemStack second = table.second();
        ItemStack tool = table.tool();
        HandWorkType working = HandWorkClientRenderer.workingTypeAt(table.getBlockPos());
        // まな板の上は空でも、切り始めていれば道具（包丁）のモデルを出す
        if (material.isEmpty() && second.isEmpty() && tool.isEmpty() && working != HandWorkType.CUT) {
            return;
        }
        light = TopLight.of(table, light);
        Direction facing = table.getBlockState().getValue(PrepTableBlock.HORIZONTAL_FACING);
        float angle = switch (facing) {
            case SOUTH -> 0.0F;
            case EAST -> 90.0F;
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };
        float progress = working == HandWorkType.GRIP || working == HandWorkType.CUT
                ? SkillCheckClient.workProgress() : 0.0F;
        PrepTableWorkMotion.GripMode mode = PrepTableWorkMotion.GripMode.SHAPE;
        BakedModel gripProp = null;
        BakedModel formed = null;
        BakedModel cutSlice = null;
        ItemStack held = localHeldItem();
        if (working == HandWorkType.GRIP) {
            PrepTablePreview.Result preview = PrepTablePreview.resolveGrip(table.getLevel(), material, second, held, tool);
            mode = preview != null ? preview.mode() : PrepTablePreview.gripMode(material, second, held, tool, null);
            if (mode == PrepTableWorkMotion.GripMode.ROLL) {
                gripProp = PlacedModels.bakedAt(RL.of("rice_to_meet_you", "placed/tool/makisu"));
            } else if (mode == PrepTableWorkMotion.GripMode.MOLD) {
                gripProp = PlacedModels.bakedAt(RL.of("rice_to_meet_you", "placed/tool/nerikiri_mold"));
            }
            if (preview != null && preview.itemId() != null) {
                formed = PlacedModels.baked(preview.itemId());
            }
        }
        if (working == HandWorkType.CUT) {
            PrepTablePreview.Result cut = PrepTablePreview.resolveCut(table.getLevel(), material, second, held, tool);
            cutSlice = cut == null || cut.itemId() == null ? null : PlacedModels.baked(cut.itemId());
        }
        boolean propShown = working == HandWorkType.GRIP && gripProp != null
                && (mode == PrepTableWorkMotion.GripMode.ROLL || mode == PrepTableWorkMotion.GripMode.MOLD);
        boolean hideBlockKnife = working == HandWorkType.CUT && hidesBlockCuttingKnife(table, held);
        boolean hideTableKnife = hideBlockKnife && PrepTags.isKnife(tool);
        pose.pushPose();
        pose.translate(0.5D, 0.0D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.translate(-0.5D, 0.0D, -0.5D);
        int seed = (int) table.getBlockPos().asLong();
        if (working == HandWorkType.CUT && !hideBlockKnife) {
            BakedModel cuttingTool = PlacedModels.bakedAt(DeviceRenderMath.PREP_TABLE_TOOL_MODEL);
            if (cuttingTool != null) {
                pose.pushPose();
                pose.translate(PrepTableWorkMotion.cutKnifePose(progress).slideX(), 0.0D, 0.0D);
                HandWorkClientRenderer.applyDeviceTool(pose, HandWorkType.CUT, progress);
                PlacedModels.render(cuttingTool, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
                pose.popPose();
            }
        }
        if (working == HandWorkType.GRIP) {
            if (PrepTableWorkMotion.isFormed(progress) && formed != null) {
                drawFormed(formed, mode, progress, pose, buffer, light, overlay);
            } else {
                if (!material.isEmpty()) {
                    Integer strokes = ModDataComponents.get(material, ModDataComponents.PREP_STROKES);
                    float scale = 0.45F - 0.05F * Math.min(3, strokes == null ? 0 : strokes);
                    PrepTableWorkMotion.Offset first = PrepTableWorkMotion.firstOffset(mode, progress);
                    drawAt(material, first.x(), first.z(), first.y(), scale, pose, buffer, light, overlay, table, seed);
                }
                if (!second.isEmpty()) {
                    PrepTableWorkMotion.Offset extra = PrepTableWorkMotion.secondOffset(mode, progress);
                    drawAt(second, extra.x(), extra.z(), extra.y(), 0.45F,
                            pose, buffer, light, overlay, table, seed + 2);
                }
            }
        } else if (working == HandWorkType.CUT) {
            Integer strokes = material.isEmpty() ? null
                    : ModDataComponents.get(material, ModDataComponents.PREP_STROKES);
            float scale = 0.45F - 0.05F * Math.min(3, strokes == null ? 0 : strokes);
            drawCut(material, cutSlice, progress, scale, pose, buffer, light, overlay, table, seed);
        } else {
            if (!material.isEmpty()) {
                Integer strokes = ModDataComponents.get(material, ModDataComponents.PREP_STROKES);
                float scale = 0.45F - 0.05F * Math.min(3, strokes == null ? 0 : strokes);
                PrepTableRenderMath.Cell placed = second.isEmpty()
                        ? PrepTableRenderMath.PLACED_CENTER : PrepTableRenderMath.PLACED_MATERIAL;
                draw(material, PrepTableRenderMath.MATERIAL, placed, scale, pose, buffer, light, overlay, table, seed);
            }
            if (!second.isEmpty()) {
                PrepTableRenderMath.Cell placed = material.isEmpty()
                        ? PrepTableRenderMath.PLACED_CENTER : PrepTableRenderMath.PLACED_SECOND;
                // 材料一が空なら平たい絵も板の中ほど（材料一の升目）へ。南端の升目のままだと板の縁からはみ出す
                PrepTableRenderMath.Cell flat = material.isEmpty()
                        ? PrepTableRenderMath.MATERIAL : PrepTableRenderMath.SECOND;
                draw(second, flat, placed, 0.45F, pose, buffer, light, overlay, table, seed + 2);
            }
        }
        if (working == HandWorkType.CUT && !second.isEmpty()) {
            PrepTableRenderMath.Cell cutSecondCell = new PrepTableRenderMath.Cell(0.22D, 0.24D);
            draw(second, cutSecondCell, cutSecondCell, 0.45F, pose, buffer, light, overlay, table, seed + 2);
        }
        if (propShown) {
            PrepTableWorkMotion.PropPose prop = mode == PrepTableWorkMotion.GripMode.ROLL
                    ? PrepTableWorkMotion.makisuPose(progress)
                    : PrepTableWorkMotion.moldPose(progress);
            pose.pushPose();
            pose.translate(prop.translateX(), prop.translateY(), prop.translateZ());
            pose.translate(0.5D, PrepTableRenderMath.SURFACE_Y, 0.5D);
            pose.mulPose(Axis.XP.rotationDegrees(prop.pitchDeg()));
            pose.mulPose(Axis.ZP.rotationDegrees(prop.rollDeg()));
            pose.mulPose(Axis.YP.rotationDegrees(prop.yawDeg()));
            pose.scale(prop.scaleX(), prop.scaleY(), prop.scaleZ());
            pose.translate(-0.5D, -PrepTableRenderMath.SURFACE_Y, -0.5D);
            PlacedModels.render(gripProp, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
            pose.popPose();
        }
        if (!tool.isEmpty() && !propShown && !hideTableKnife) {
            drawFlat(tool, PrepTableRenderMath.TOOL.x(), PrepTableRenderMath.TOOL.z(), 1.015D, 0.45F,
                    pose, buffer, light, overlay, table, seed + 1);
        }
        pose.popPose();
    }

    private static void drawAt(ItemStack stack, float cellX, float cellZ, float liftY, float scale,
                               PoseStack pose, MultiBufferSource buffer, int light, int overlay,
                               PrepTableBlockEntity table, int seed) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        BakedModel placed = PlacedModels.baked(itemId);
        if (placed != null) {
            PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                    new PrepTableRenderMath.Cell(cellX, cellZ), PrepTableRenderMath.PLACED_SCALE);
            pose.pushPose();
            pose.translate(at.x(), at.y() + liftY, at.z());
            float modelScale = (float) at.scale();
            pose.scale(modelScale, modelScale, modelScale);
            if (isHorizontalPrepItem(stack)) {
                pose.translate(0.5D, 0.0D, 0.5D);
                pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
                pose.translate(-0.5D, 0.0D, -0.5D);
            }
            PlacedModels.render(placed, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
            pose.popPose();
            return;
        }
        drawFlatAt(stack, cellX, cellZ, 1.015D + liftY, scale, pose, buffer, light, overlay, table, seed);
    }

    private static void drawFormed(BakedModel model, PrepTableWorkMotion.GripMode mode, float progress,
                                   PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        PrepTableWorkMotion.FormedPose formed = PrepTableWorkMotion.formedPose(mode, progress);
        PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                PrepTableRenderMath.PLACED_CENTER, PrepTableRenderMath.PLACED_SCALE);
        pose.pushPose();
        pose.translate(at.x(), at.y(), at.z());
        float modelScale = (float) at.scale();
        pose.scale(modelScale, modelScale, modelScale);
        pose.translate(0.5D, 0.0D, 0.5D);
        pose.translate(0.0D, formed.translateY(), 0.0D);
        pose.scale(formed.scaleX(), formed.scaleY(), formed.scaleZ());
        pose.mulPose(Axis.ZP.rotationDegrees(formed.rollDeg()));
        pose.mulPose(Axis.XP.rotationDegrees(formed.pitchDeg()));
        pose.translate(-0.5D, 0.0D, -0.5D);
        PlacedModels.render(model, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
        pose.popPose();
    }

    private static void drawCut(ItemStack material, BakedModel sliceModel, float progress, float materialScale,
                                PoseStack pose, MultiBufferSource buffer, int light, int overlay,
                                PrepTableBlockEntity table, int seed) {
        float mainScaleX = PrepTableWorkMotion.cutMainScaleX(progress);
        if (!material.isEmpty()) {
            BakedModel main = PlacedModels.baked(BuiltInRegistries.ITEM.getKey(material.getItem()));
            if (main != null) {
                PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                        CUT_MAIN, PrepTableRenderMath.PLACED_SCALE);
                pose.pushPose();
                pose.translate(at.x(), at.y(), at.z());
                float modelScale = (float) at.scale();
                pose.scale(modelScale, modelScale, modelScale);
                pose.translate(0.5D, 0.0D, 0.5D);
                pose.scale(mainScaleX, 1.0F, 1.0F);
                if (isHorizontalPrepItem(material)) {
                    pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
                }
                pose.translate(-0.5D, 0.0D, -0.5D);
                PlacedModels.render(main, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
                pose.popPose();
            } else {
                drawFlatAt(material, CUT_MAIN.x(), CUT_MAIN.z(), 1.015D, materialScale,
                        pose, buffer, light, overlay, table, seed);
            }
        }
        int count = PrepTableWorkMotion.cutSliceCount(progress);
        if (sliceModel != null) {
            for (int index = 0; index < count; index++) {
                float x = (float) CUT_MAIN.x() + PrepTableWorkMotion.cutSliceOffsetX(index);
                PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                        new PrepTableRenderMath.Cell(x, CUT_MAIN.z()), CUT_SLICE_SCALE);
                pose.pushPose();
                pose.translate(at.x(), at.y(), at.z());
                float modelScale = (float) at.scale();
                pose.scale(modelScale, modelScale, modelScale);
                pose.translate(0.5D, 0.0D, 0.5D);
                pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
                pose.translate(-0.5D, 0.0D, -0.5D);
                PlacedModels.render(sliceModel, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
                pose.popPose();
            }
        }
    }

    /** 立体モデルが有れば面の上に置き、無ければ今までの平たい絵のまま。 */
    private static void draw(ItemStack stack, PrepTableRenderMath.Cell flatCell,
                              PrepTableRenderMath.Cell placedCell, float scale, PoseStack pose,
                              MultiBufferSource buffer, int light, int overlay,
                              PrepTableBlockEntity table, int seed) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        BakedModel placed = PlacedModels.baked(itemId);
        if (placed != null) {
            PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                    placedCell, PrepTableRenderMath.PLACED_SCALE);
            pose.pushPose();
            pose.translate(at.x(), at.y(), at.z());
            float modelScale = (float) at.scale();
            pose.scale(modelScale, modelScale, modelScale);
            if (HandWorkClientRenderer.workingTypeAt(table.getBlockPos()) != HandWorkType.CUT) {
                HandWorkClientRenderer.applyForModel(pose, table.getBlockPos());
            }
            if (isHorizontalPrepItem(stack)) {
                // 魚・柵・刺身などの縦長モデルはまな板上で -90° 回して横向き（左右方向）に揃え、
                // 手前から奥へ振り下ろす包丁と直交させる。
                pose.translate(0.5D, 0.0D, 0.5D);
                pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
                pose.translate(-0.5D, 0.0D, -0.5D);
            }
            PlacedModels.render(placed, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
            pose.popPose();
            return;
        }
        drawFlat(stack, flatCell.x(), flatCell.z(), 1.015D, scale, pose, buffer, light, overlay, table, seed);
    }

    private static boolean isHorizontalPrepItem(ItemStack stack) {
        if (PrepTags.isFish(stack) || LiveFish.isLiveFish(stack)
                || PrepTags.isFillet(stack) || SashimiRules.isPiece(stack)) {
            return true;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return "ara".equals(path) || "daikon".equals(path) || "tamagoyaki".equals(path)
                || "katsuobushi".equals(path) || "tarako".equals(path);
    }

    private static void drawFlat(ItemStack stack, double x, double z, double y, float scale, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay,
                                 PrepTableBlockEntity table, int seed) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.scale(scale, scale, scale);
        if (HandWorkClientRenderer.workingTypeAt(table.getBlockPos()) != HandWorkType.CUT) {
            HandWorkClientRenderer.applyFor(pose, table.getBlockPos());
        }
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                light, overlay, pose, buffer, table.getLevel(), seed);
        pose.popPose();
    }

    private static boolean hidesBlockCuttingKnife(PrepTableBlockEntity table, ItemStack held) {
        if (!SkillCheckClient.isWorking() || !table.getBlockPos().equals(SkillCheckClient.workingPos())) {
            return false;
        }
        // 1P は CutFirstPersonRenderer が常に実スキン右手で包丁を描画するため必ず抑止。
        // 3P (F5) もメインハンドに包丁を持っている場合は手持ち包丁と重複するため抑止。
        return Minecraft.getInstance().options.getCameraType().isFirstPerson() || PrepTags.isKnife(held);
    }

    private static ItemStack localHeldItem() {
        var player = Minecraft.getInstance().player;
        return player == null ? ItemStack.EMPTY : player.getMainHandItem();
    }

    private static void drawFlatAt(ItemStack stack, double x, double z, double y, float scale, PoseStack pose,
                                   MultiBufferSource buffer, int light, int overlay,
                                   PrepTableBlockEntity table, int seed) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                light, overlay, pose, buffer, table.getLevel(), seed);
        pose.popPose();
    }
}
//?}
