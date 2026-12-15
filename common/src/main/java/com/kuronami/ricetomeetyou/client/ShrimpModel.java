package com.kuronami.ricetomeetyou.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

//? if >=1.21.11 {
/*import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
*///?} else {
import com.kuronami.ricetomeetyou.fish.RiceFish;
import net.minecraft.client.model.HierarchicalModel;
//?}

/**
 * エビの5節親子チェーン。弓なりの基礎姿勢に縦屈伸と横揺れを重ね、触角と脚も動かす。
 */
//? if >=1.21.11 {
/*public final class ShrimpModel extends EntityModel<LivingEntityRenderState> {
*///?} else {
public final class ShrimpModel extends HierarchicalModel<RiceFish> {
//?}

    private final ModelPart rootPart;
    private final ModelPart antennaLeft;
    private final ModelPart antennaRight;
    private final ModelPart[] legs = new ModelPart[6];
    private final ModelPart abd1;
    private final ModelPart abd2;
    private final ModelPart abd3;
    private final ModelPart abd4;
    private final ModelPart tailFan;

    public ShrimpModel(ModelPart root) {
        //? if >=1.21.11 {
        /*super(root);
        *///?} else {
        //?}
        this.rootPart = root;
        ModelPart head = root.getChild("head");
        this.antennaLeft = head.getChild("antenna_left");
        this.antennaRight = head.getChild("antenna_right");
        for (int i = 0; i < 3; i++) {
            this.legs[i] = head.getChild("leg_l" + i);
            this.legs[i + 3] = head.getChild("leg_r" + i);
        }
        this.abd1 = head.getChild("abd1");
        this.abd2 = this.abd1.getChild("abd2");
        this.abd3 = this.abd2.getChild("abd3");
        this.abd4 = this.abd3.getChild("abd4");
        this.tailFan = this.abd4.getChild("tail_fan");
    }

    //? if >=1.21.11 {
    /*
    *///?} else {
    @Override
    public ModelPart root() {
        return this.rootPart;
    }
    //?}

    //? if >=1.21.11 {
    /*@Override
    public void setupAnim(LivingEntityRenderState state) {
        animate(state.ageInTicks, state.isInWater);
    }
    *///?} else {
    @Override
    public void setupAnim(RiceFish entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        animate(ageInTicks, entity.isInWater());
    }
    //?}

    private void animate(float ageInTicks, boolean inWater) {
        float speed = inWater ? 0.30F : 0.60F;
        float amp = inWater ? 1.0F : 1.35F;
        float t = ageInTicks * speed;
        this.abd1.xRot = -0.12F + 0.14F * amp * Mth.sin(t);
        this.abd2.xRot = -0.18F + 0.20F * amp * Mth.sin(t - 0.7F);
        this.abd3.xRot = -0.22F + 0.26F * amp * Mth.sin(t - 1.4F);
        this.abd4.xRot = -0.18F + 0.30F * amp * Mth.sin(t - 2.1F);
        this.tailFan.xRot = -0.10F + 0.34F * amp * Mth.sin(t - 2.8F);
        this.abd1.yRot = 0.10F * amp * Mth.sin(t - 0.35F);
        this.abd2.yRot = 0.16F * amp * Mth.sin(t - 1.05F);
        this.abd3.yRot = 0.22F * amp * Mth.sin(t - 1.75F);
        this.abd4.yRot = 0.28F * amp * Mth.sin(t - 2.45F);
        this.antennaLeft.yRot = -0.35F + 0.18F * amp * Mth.sin(t * 0.7F);
        this.antennaRight.yRot = 0.35F + 0.18F * amp * Mth.sin(t * 0.7F + 0.6F);
        this.antennaLeft.xRot = -0.15F + 0.10F * amp * Mth.sin(t * 0.9F);
        this.antennaRight.xRot = -0.15F + 0.10F * amp * Mth.sin(t * 0.9F + 0.6F);
        for (int i = 0; i < this.legs.length; i++) {
            int side = i / 3;
            int pair = i % 3;
            float phase = t * 2.0F - pair * 0.9F + side * 3.14159F;
            this.legs[i].xRot = 0.35F * amp * Mth.sin(phase);
        }
    }
}
