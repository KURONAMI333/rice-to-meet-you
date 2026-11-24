package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderType;
*///?} else {
import net.minecraft.client.renderer.RenderType;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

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
            drawFlat(tool, PrepTableRenderMath.TOOL.x(), PrepTableRenderMath.TOOL.z(), 1.05D, 0.45F,
                    pose, buffer, light, overlay, table, seed + 1);
        }
        pose.popPose();
    }

    /** 立体モデルが有れば面の上に置き、無ければ今までの平たい絵のまま。 */
    private static void draw(ItemStack stack, PrepTableRenderMath.Cell flatCell,
                              PrepTableRenderMath.Cell placedCell, float scale, PoseStack pose,
                              MultiBufferSource buffer, int light, int overlay,
                              PrepTableBlockEntity table, int seed) {
        //? if >=1.21.11 {
        /* Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        *///?} else {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        //?}
        BakedModel placed = PlacedModels.baked(itemId);
        if (placed != null) {
            PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(
                    placedCell, PrepTableRenderMath.PLACED_SCALE);
            pose.pushPose();
            pose.translate(at.x(), at.y(), at.z());
            float modelScale = (float) at.scale();
            pose.scale(modelScale, modelScale, modelScale);
            HandWorkClientRenderer.applyForModel(pose, table.getBlockPos());
            PlacedModels.render(placed, pose, buffer.getBuffer(RenderType.cutout()), light, overlay);
            pose.popPose();
            return;
        }
        drawFlat(stack, flatCell.x(), flatCell.z(), 1.05D, scale, pose, buffer, light, overlay, table, seed);
    }

    private static void drawFlat(ItemStack stack, double x, double z, double y, float scale, PoseStack pose,
                                 MultiBufferSource buffer, int light, int overlay,
                                 PrepTableBlockEntity table, int seed) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(scale, scale, scale);
        HandWorkClientRenderer.applyFor(pose, table.getBlockPos());
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                light, overlay, pose, buffer, table.getLevel(), seed);
        pose.popPose();
    }
}
