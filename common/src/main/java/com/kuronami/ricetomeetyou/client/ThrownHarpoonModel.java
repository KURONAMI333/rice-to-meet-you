package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.compat.RL;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderType;
*///?} else {
import net.minecraft.client.renderer.RenderType;
//?}
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Unit;
*///?}

/** 投げた銛の3Dモデル（軸・口金・穂先・左右の返し）。 */
//? if >=1.21.11 {
/*public final class ThrownHarpoonModel extends Model<Unit> {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(RL.of("rice_to_meet_you", "thrown_harpoon"), "main");

    public ThrownHarpoonModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
    }
*///?} else {
public final class ThrownHarpoonModel extends Model {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(RL.of("rice_to_meet_you", "thrown_harpoon"), "main");

    private final ModelPart root;

    public ThrownHarpoonModel(ModelPart root) {
        super(RenderType::entitySolid);
        this.root = root;
    }

    //? if >=1.21 {
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
            int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
    //?} else {
    /*@Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
    *///?}
//?}

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // -Y = 進行方向（穂先・刺さり側）、+Y = 後方（木柄・ロープ接続側）。
        root.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(6, 8)
                .addBox(-1.0F, -6.0F, -0.5F, 2.0F, 6.0F, 1.0F), PartPose.ZERO);
        root.addOrReplaceChild("barb_l", CubeListBuilder.create().texOffs(14, 8)
                .addBox(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.8F, -4.5F, 0.0F, 0.0F, 0.0F, -0.35F));
        root.addOrReplaceChild("barb_r", CubeListBuilder.create().texOffs(14, 8).mirror()
                .addBox(-1.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-0.8F, -4.5F, 0.0F, 0.0F, 0.0F, 0.35F));
        root.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(6, 0)
                .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("shaft", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-0.5F, 3.0F, -0.5F, 1.0F, 22.0F, 1.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }
}
