package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.work.HandWorkType;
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

    public static class State extends BlockEntityRenderState {
        public boolean visible;
        public int light;
        public float angle;
        public int seed;
        public boolean cutting;
        public float progress;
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
        state.cutting = working == HandWorkType.CUT;
        state.progress = SkillCheckClient.workProgress();
        if (state.cutting) {
            state.cuttingModel = PlacedModels.bakedAt(DeviceRenderMath.PREP_TABLE_TOOL_MODEL);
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
        pose.pushPose();
        pose.translate(0.5D, 0.0D, 0.5D);
        pose.rotate(Axis.YP.rotationDegrees(state.angle));
        pose.translate(-0.5D, 0.0D, -0.5D);
        if (state.cutting && state.cuttingModel != null) {
            pose.pushPose();
            HandWorkClientRenderer.applyDeviceTool(pose, HandWorkType.CUT, state.progress);
            PlacedModels.submit(state.cuttingModel, pose, collector, state.light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        if (!state.material.isEmpty()) {
            draw(state.material, state.materialModel, state.materialHorizontal, state.materialFlat, state.materialPlaced,
                    state.materialScale, pose, collector, state.light, state);
        }
        if (!state.second.isEmpty()) {
            draw(state.second, state.secondModel, state.secondHorizontal, state.secondFlat, state.secondPlaced,
                    0.45F, pose, collector, state.light, state);
        }
        if (!state.tool.isEmpty()) {
            drawFlat(state.tool, PrepTableRenderMath.TOOL.x(), PrepTableRenderMath.TOOL.z(), 1.015D,
                    0.45F, pose, collector, state.light, state);
        }
        pose.popPose();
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
}
*///?} else {
public final class PrepTableRenderer implements BlockEntityRenderer<PrepTableBlockEntity> {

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
        pose.pushPose();
        pose.translate(0.5D, 0.0D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.translate(-0.5D, 0.0D, -0.5D);
        int seed = (int) table.getBlockPos().asLong();
        if (working == HandWorkType.CUT) {
            BakedModel cuttingTool = PlacedModels.bakedAt(DeviceRenderMath.PREP_TABLE_TOOL_MODEL);
            if (cuttingTool != null) {
                pose.pushPose();
                HandWorkClientRenderer.applyDeviceTool(pose, HandWorkType.CUT, SkillCheckClient.workProgress());
                PlacedModels.render(cuttingTool, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
                pose.popPose();
            }
        }
        if (!material.isEmpty()) {
            Integer strokes = material.get(ModDataComponents.PREP_STROKES);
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
        if (!tool.isEmpty()) {
            drawFlat(tool, PrepTableRenderMath.TOOL.x(), PrepTableRenderMath.TOOL.z(), 1.015D, 0.45F,
                    pose, buffer, light, overlay, table, seed + 1);
        }
        pose.popPose();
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
}
//?}
