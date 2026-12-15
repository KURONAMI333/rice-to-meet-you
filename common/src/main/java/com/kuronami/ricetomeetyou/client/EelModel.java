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
 * ウナギの6節親子チェーン。頭から尾へ位相差をつけたS字波で泳ぐ。
 */
//? if >=1.21.11 {
/*public final class EelModel extends EntityModel<LivingEntityRenderState> {
*///?} else {
public final class EelModel extends HierarchicalModel<RiceFish> {
//?}

    private final ModelPart rootPart;
    private final ModelPart head;
    private final ModelPart finLeft;
    private final ModelPart finRight;
    private final ModelPart seg1;
    private final ModelPart seg2;
    private final ModelPart seg3;
    private final ModelPart seg4;
    private final ModelPart tail;

    public EelModel(ModelPart root) {
        //? if >=1.21.11 {
        /*super(root);
        *///?} else {
        //?}
        this.rootPart = root;
        this.head = root.getChild("head");
        this.finLeft = this.head.getChild("fin_left");
        this.finRight = this.head.getChild("fin_right");
        this.seg1 = this.head.getChild("seg1");
        this.seg2 = this.seg1.getChild("seg2");
        this.seg3 = this.seg2.getChild("seg3");
        this.seg4 = this.seg3.getChild("seg4");
        this.tail = this.seg4.getChild("tail");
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
        float speed = inWater ? 0.32F : 0.60F;
        float amp = inWater ? 1.0F : 1.4F;
        float t = ageInTicks * speed;
        this.head.yRot = 0.14F * amp * Mth.sin(t);
        this.seg1.yRot = 0.24F * amp * Mth.sin(t - 0.85F);
        this.seg2.yRot = 0.34F * amp * Mth.sin(t - 1.70F);
        this.seg3.yRot = 0.42F * amp * Mth.sin(t - 2.55F);
        this.seg4.yRot = 0.48F * amp * Mth.sin(t - 3.40F);
        this.tail.yRot = 0.56F * amp * Mth.sin(t - 4.25F);
        float flap = 0.30F * amp * Mth.sin(t * 1.5F);
        this.finLeft.xRot = flap;
        this.finRight.xRot = flap;
    }
}
