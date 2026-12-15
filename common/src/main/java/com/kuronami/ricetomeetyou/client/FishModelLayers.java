package com.kuronami.ricetomeetyou.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * 専用形状の魚（タイ・ウナギ・タコ・エビ）のモデル定義。
 * tuna/bonito/mackerel/yellowtail はバニラ CodModel::createBodyLayer を使う。
 * sea_bream は CodModel で使うため tail_fin 子パートを用意する。
 * eel/octopus/shrimp は専用モデル（EelModel/OctopusModel/ShrimpModel）が駆動する多関節チェーン。
 */
public final class FishModelLayers {

    private FishModelLayers() {
    }

    public static LayerDefinition seaBream() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.5F, -3.0F, 0.0F, 3.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 21.5F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 12)
                .addBox(-1.0F, -2.5F, -3.0F, 2.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 21.5F, 0.0F));
        root.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(11, 12)
                .addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 1.0F), PartPose.offset(0.0F, 21.5F, -3.0F));
        root.addOrReplaceChild("top_fin", CubeListBuilder.create().texOffs(18, 0)
                .addBox(0.0F, -2.0F, 0.0F, 0.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 18.5F, 0.0F));
        root.addOrReplaceChild("right_fin", CubeListBuilder.create().texOffs(18, 12)
                .addBox(-2.0F, 0.0F, -1.0F, 2.0F, 0.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5F, 22.5F, 1.0F, 0.0F, 0.0F, -0.7853982F));
        root.addOrReplaceChild("left_fin", CubeListBuilder.create().texOffs(18, 15)
                .addBox(0.0F, 0.0F, -1.0F, 2.0F, 0.0F, 2.0F),
                PartPose.offsetAndRotation(1.5F, 22.5F, 1.0F, 0.0F, 0.0F, 0.7853982F));
        root.addOrReplaceChild("tail_fin", CubeListBuilder.create().texOffs(20, 18)
                .addBox(0.0F, -2.5F, 0.0F, 0.0F, 5.0F, 4.0F), PartPose.offset(0.0F, 21.5F, 6.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    public static LayerDefinition eel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 22.5F, -6.0F));
        head.addOrReplaceChild("fin_left", CubeListBuilder.create().texOffs(14, 0)
                .addBox(0.0F, -0.5F, 0.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(1.0F, 0.3F, -1.0F, 0.0F, -0.5F, 0.0F));
        head.addOrReplaceChild("fin_right", CubeListBuilder.create().texOffs(14, 0)
                .addBox(-2.0F, -0.5F, 0.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-1.0F, 0.3F, -1.0F, 0.0F, 0.5F, 0.0F));
        PartDefinition seg1 = head.addOrReplaceChild("seg1", CubeListBuilder.create()
                .texOffs(0, 7).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F)
                .texOffs(24, 15).addBox(0.0F, -2.0F, 0.0F, 0.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition seg2 = seg1.addOrReplaceChild("seg2", CubeListBuilder.create()
                .texOffs(14, 7).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F)
                .texOffs(24, 15).addBox(0.0F, -2.0F, 0.0F, 0.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 3.8F));
        PartDefinition seg3 = seg2.addOrReplaceChild("seg3", CubeListBuilder.create()
                .texOffs(28, 7).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F)
                .texOffs(24, 15).addBox(0.0F, -2.0F, 0.0F, 0.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 3.8F));
        PartDefinition seg4 = seg3.addOrReplaceChild("seg4", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F)
                .texOffs(24, 15).addBox(0.0F, -2.0F, 0.0F, 0.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 3.8F));
        seg4.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(12, 15).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 4.0F)
                .texOffs(24, 15).addBox(0.0F, -2.0F, 0.0F, 0.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 2.8F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition octopus() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition mantle = root.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.5F, -3.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(24, 0).addBox(-3.5F, -5.0F, -1.0F, 7.0F, 5.0F, 7.0F)
                .texOffs(0, 10).addBox(-2.5F, -6.0F, 0.5F, 5.0F, 2.0F, 5.0F),
                PartPose.offset(0.0F, 21.0F, 0.0F));
        mantle.addOrReplaceChild("eye_left", CubeListBuilder.create().texOffs(20, 12)
                .addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(2.4F, -2.3F, -2.2F));
        mantle.addOrReplaceChild("eye_right", CubeListBuilder.create().texOffs(20, 12)
                .addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(-2.4F, -2.3F, -2.2F));
        float[][] arms = {
            {2.4F, -1.8F, 2.10F},
            {-2.4F, -1.8F, -2.10F},
            {2.8F, -0.3F, 1.35F},
            {-2.8F, -0.3F, -1.35F},
            {2.4F, 1.2F, 0.68F},
            {-2.4F, 1.2F, -0.68F},
            {1.1F, 2.2F, 0.22F},
            {-1.1F, 2.2F, -0.22F},
        };
        for (int i = 0; i < arms.length; i++) {
            PartDefinition arm = mantle.addOrReplaceChild("arm_" + i, CubeListBuilder.create()
                    .texOffs(0, 18).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F, new CubeDeformation(-0.2F)),
                    PartPose.offsetAndRotation(arms[i][0], 1.0F, arms[i][1], -0.15F, arms[i][2], 0.0F));
            arm.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(16, 18)
                    .addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 5.0F),
                    PartPose.offset(0.0F, 0.0F, 4.6F));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition shrimp() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 21.8F, -2.5F));
        head.addOrReplaceChild("rostrum", CubeListBuilder.create().texOffs(14, 0)
                .addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, -0.3F, -4.0F));
        head.addOrReplaceChild("antenna_left", CubeListBuilder.create().texOffs(22, 0)
                .addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(-0.32F)),
                PartPose.offsetAndRotation(0.7F, -0.3F, -4.0F, -0.15F, -0.35F, 0.0F));
        head.addOrReplaceChild("antenna_right", CubeListBuilder.create().texOffs(22, 0)
                .addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(-0.32F)),
                PartPose.offsetAndRotation(-0.7F, -0.3F, -4.0F, -0.15F, 0.35F, 0.0F));
        float[] legZ = {-3.2F, -2.0F, -0.8F};
        for (int i = 0; i < legZ.length; i++) {
            head.addOrReplaceChild("leg_l" + i, CubeListBuilder.create().texOffs(24, 15)
                    .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.28F)),
                    PartPose.offset(0.7F, 0.9F, legZ[i]));
            head.addOrReplaceChild("leg_r" + i, CubeListBuilder.create().texOffs(24, 15)
                    .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.28F)),
                    PartPose.offset(-0.7F, 0.9F, legZ[i]));
        }
        PartDefinition abd1 = head.addOrReplaceChild("abd1", CubeListBuilder.create().texOffs(0, 8)
                .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, -0.2F));
        PartDefinition abd2 = abd1.addOrReplaceChild("abd2", CubeListBuilder.create().texOffs(12, 8)
                .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(-0.08F)),
                PartPose.offset(0.0F, 0.0F, 2.7F));
        PartDefinition abd3 = abd2.addOrReplaceChild("abd3", CubeListBuilder.create().texOffs(24, 8)
                .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(-0.18F)),
                PartPose.offset(0.0F, 0.0F, 2.7F));
        PartDefinition abd4 = abd3.addOrReplaceChild("abd4", CubeListBuilder.create().texOffs(0, 15)
                .addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 2.7F));
        abd4.addOrReplaceChild("tail_fan", CubeListBuilder.create().texOffs(8, 15)
                .addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F, -0.35F, 0.0F)),
                PartPose.offset(0.0F, 0.0F, 1.8F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
