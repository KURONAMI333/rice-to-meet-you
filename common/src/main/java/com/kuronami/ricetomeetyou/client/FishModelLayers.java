package com.kuronami.ricetomeetyou.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * 専用形状の魚（タイ・ウナギ・タコ・エビ）のモデル定義。
 * 箱と UV は textures_r1/gen_fish_entities.py の *_boxes() が正本。
 * tuna/bonito/mackerel/yellowtail はバニラ CodModel::createBodyLayer を使う。
 * CodModel は tail_fin 子パートを必須とするため、全定義に用意する。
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
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 22.0F, -2.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 6)
                .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 22.0F, -2.0F));
        root.addOrReplaceChild("tail_fin", CubeListBuilder.create().texOffs(0, 18)
                .addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 22.0F, 7.0F));
        root.addOrReplaceChild("top_fin", CubeListBuilder.create().texOffs(18, 0)
                .addBox(0.0F, -2.0F, 0.0F, 0.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 22.0F, -1.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    public static LayerDefinition octopus() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.5F, -4.0F, -3.0F, 5.0F, 4.0F, 5.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 10)
                .addBox(-2.0F, -5.0F, -2.5F, 4.0F, 1.0F, 4.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
        root.addOrReplaceChild("left_fin", CubeListBuilder.create().texOffs(18, 0)
                .addBox(1.8F, -0.5F, 0.0F, 1.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 22.0F, 0.0F, 0.0F, 0.32F, 0.0F));
        root.addOrReplaceChild("right_fin", CubeListBuilder.create().texOffs(18, 0)
                .addBox(-2.8F, -0.5F, 0.0F, 1.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 22.0F, 0.0F, 0.0F, -0.32F, 0.0F));
        // 後ろ4本の足は tail_fin 配下にぶら下げる。CodModel が tail_fin を振るので一緒に揺れる。
        PartDefinition tail = root.addOrReplaceChild("tail_fin", CubeListBuilder.create().texOffs(0, 17)
                .addBox(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), PartPose.offset(0.0F, 22.0F, 2.0F));
        tail.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(0, 17)
                .addBox(-2.0F, -1.0F, 0.0F, 1.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.22F, 0.0F));
        tail.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(0, 17)
                .addBox(-0.7F, -0.5F, 0.0F, 1.0F, 1.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.06F, 0.0F));
        tail.addOrReplaceChild("arm_2", CubeListBuilder.create().texOffs(0, 17)
                .addBox(0.3F, -0.5F, 0.0F, 1.0F, 1.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.06F, 0.0F));
        tail.addOrReplaceChild("arm_3", CubeListBuilder.create().texOffs(0, 17)
                .addBox(1.2F, -1.0F, 0.0F, 1.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.22F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    public static LayerDefinition shrimp() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.0F, -1.5F, -3.0F, 2.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 7)
                .addBox(-1.0F, -1.5F, 0.0F, 2.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
        root.addOrReplaceChild("left_fin", CubeListBuilder.create().texOffs(16, 0)
                .addBox(1.1F, -1.0F, -7.0F, 0.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 22.0F, 0.0F, 0.0F, 0.28F, 0.0F));
        root.addOrReplaceChild("right_fin", CubeListBuilder.create().texOffs(16, 0)
                .addBox(-1.1F, -1.0F, -7.0F, 0.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 22.0F, 0.0F, 0.0F, -0.28F, 0.0F));
        root.addOrReplaceChild("tail_fin", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-0.5F, -1.0F, 0.0F, 1.0F, 1.0F, 3.0F)
                .texOffs(14, 16).addBox(-2.0F, -0.5F, 2.5F, 4.0F, 0.0F, 2.0F),
                PartPose.offset(0.0F, 22.0F, 5.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }
}
