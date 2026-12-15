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
 * タコの外套と8本の2関節アーム。水中はゆっくり、陸上では速く大きく波打つ。
 */
//? if >=1.21.11 {
/*public final class OctopusModel extends EntityModel<LivingEntityRenderState> {
*///?} else {
public final class OctopusModel extends HierarchicalModel<RiceFish> {
//?}

    private static final float[] BASE_Y_ROT = {2.10F, -2.10F, 1.35F, -1.35F, 0.68F, -0.68F, 0.22F, -0.22F};

    private final ModelPart rootPart;
    private final ModelPart mantle;
    private final ModelPart[] arms = new ModelPart[8];
    private final ModelPart[] tips = new ModelPart[8];

    public OctopusModel(ModelPart root) {
        //? if >=1.21.11 {
        /*super(root);
        *///?} else {
        //?}
        this.rootPart = root;
        this.mantle = root.getChild("mantle");
        for (int i = 0; i < this.arms.length; i++) {
            this.arms[i] = this.mantle.getChild("arm_" + i);
            this.tips[i] = this.arms[i].getChild("tip");
        }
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
        float speed = inWater ? 0.24F : 0.45F;
        float amp = inWater ? 1.0F : 1.35F;
        float t = ageInTicks * speed;
        this.mantle.xRot = 0.08F * Mth.sin(t * 0.55F);
        for (int i = 0; i < this.arms.length; i++) {
            float phase = t - i * 0.785F;
            this.arms[i].xRot = -0.15F + amp * 0.26F * Mth.sin(phase);
            this.arms[i].yRot = BASE_Y_ROT[i] + amp * 0.16F * Mth.cos(t * 0.85F - i * 0.785F);
            this.tips[i].xRot = 0.22F + amp * 0.38F * Mth.sin(phase - 1.0F);
            this.tips[i].yRot = amp * 0.24F * Mth.sin(t * 0.85F - i * 0.785F - 0.9F);
        }
    }
}
