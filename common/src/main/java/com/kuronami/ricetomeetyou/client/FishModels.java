package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.fish.FishSpecies;

import net.minecraft.client.model.geom.ModelPart;

//? if >=1.21.11 {
/*import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.fish.CodModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
*///?} else {
import com.kuronami.ricetomeetyou.fish.RiceFish;
import net.minecraft.client.model.CodModel;
import net.minecraft.client.model.EntityModel;
//?}

/**
 * 種別ごとにモデルを選ぶ。octopus/eel/shrimp は専用多関節モデル、残り5種は CodModel。
 */
public final class FishModels {

    private FishModels() {
    }

    //? if >=1.21.11 {
    /*public static EntityModel<LivingEntityRenderState> create(FishSpecies species, ModelPart root) {
        return switch (species) {
            case OCTOPUS -> new OctopusModel(root);
            case EEL -> new EelModel(root);
            case SHRIMP -> new ShrimpModel(root);
            default -> new CodModel(root);
        };
    }
    *///?} else {
    public static EntityModel<RiceFish> create(FishSpecies species, ModelPart root) {
        return switch (species) {
            case OCTOPUS -> new OctopusModel(root);
            case EEL -> new EelModel(root);
            case SHRIMP -> new ShrimpModel(root);
            default -> new CodModel<>(root);
        };
    }
    //?}
}
