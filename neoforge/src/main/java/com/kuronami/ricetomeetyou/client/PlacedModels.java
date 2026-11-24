package com.kuronami.ricetomeetyou.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
//? if >=1.21.11 {
/*import net.minecraft.client.renderer.rendertype.RenderType;
*///?} else {
import net.minecraft.client.renderer.RenderType;
//?}
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
//? if >=1.21.11 {
/* import net.minecraft.client.resources.model.ModelIdentifier;
*///?} else {
import net.minecraft.client.resources.model.ModelResourceLocation;
//?}
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.packs.resources.ResourceManager;
//? if >=26.3 {
/*import net.neoforged.neoforge.model.data.ModelData;
*///?} else {
import net.neoforged.neoforge.client.model.data.ModelData;
//?}

/** Dish models drawn on vessels: assets/&lt;namespace&gt;/models/placed/&lt;dish&gt;.json. */
public final class PlacedModels {

    private static final String FOLDER = "placed/";
    private static final String SUFFIX = ".json";
    private static final String MODELS = "models/";
    private static final String WHOLE = "whole/";

    private PlacedModels() {
    }

    //? if >=1.21.11 {
    /* static void registerAll(ResourceManager resources, Consumer<ModelIdentifier> sink) {
    *///?} else {
    static void registerAll(ResourceManager resources, Consumer<ModelResourceLocation> sink) {
    //?}
        resources.listResources("models/placed", id -> id.getPath().endsWith(SUFFIX))
                //? if >=1.21.11 {
                /* .keySet().forEach(file -> sink.accept(ModelIdentifier.standalone(modelIdForFile(file))));
                *///?} else {
                .keySet().forEach(file -> sink.accept(ModelResourceLocation.standalone(modelIdForFile(file))));
                //?}
    }

    /** models/placed/whole/ramen.json -> ns:placed/whole/ramen (listResources returns the path from the pack root). */
    //? if >=1.21.11 {
    /* public static Identifier modelIdForFile(Identifier file) {
    *///?} else {
    public static ResourceLocation modelIdForFile(ResourceLocation file) {
    //?}
        String path = file.getPath();
        String name = path.substring(MODELS.length(), path.length() - SUFFIX.length());
        //? if >=1.21.11 {
        /* return Identifier.fromNamespaceAndPath(file.getNamespace(), name);
        *///?} else {
        return ResourceLocation.fromNamespaceAndPath(file.getNamespace(), name);
        //?}
    }

    //? if >=1.21.11 {
    /* public static Identifier modelId(String itemId) {
    *///?} else {
    public static ResourceLocation modelId(String itemId) {
    //?}
        //? if >=1.21.11 {
        /* return modelId(Identifier.parse(itemId));
        *///?} else {
        return modelId(ResourceLocation.parse(itemId));
        //?}
    }

    //? if >=1.21.11 {
    /* static Identifier modelId(Identifier itemId) {
    *///?} else {
    static ResourceLocation modelId(ResourceLocation itemId) {
    //?}
        //? if >=1.21.11 {
        /* return Identifier.fromNamespaceAndPath(itemId.getNamespace(), FOLDER + itemId.getPath());
        *///?} else {
        return ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(), FOLDER + itemId.getPath());
        //?}
    }

    /** Returns null when the dish has no placed model, so the caller falls back to item drawing. */
    //? if >=1.21.11 {
    /* static BakedModel baked(Identifier itemId) {
    *///?} else {
    static BakedModel baked(ResourceLocation itemId) {
    //?}
        return bakedAt(modelId(itemId));
    }

    /** 完成したモデル id（例: ns:placed/storage/fish_box/salmon）で引く。無ければ null。 */
    //? if >=1.21.11 {
    /* static BakedModel bakedAt(Identifier modelId) {
    *///?} else {
    static BakedModel bakedAt(ResourceLocation modelId) {
    //?}
        if (modelId == null) {
            return null;
        }
        ModelManager manager = Minecraft.getInstance().getModelManager();
        //? if >=1.21.11 {
        /* BakedModel model = manager.getModel(ModelIdentifier.standalone(modelId));
        *///?} else {
        BakedModel model = manager.getModel(ModelResourceLocation.standalone(modelId));
        //?}
        return model == manager.getMissingModel() ? null : model;
    }

    /** Whole-vessel model (block coordinates of the vessel), or null. */
    //? if >=1.21.11 {
    /* static BakedModel bakedWhole(Identifier itemId) {
    *///?} else {
    static BakedModel bakedWhole(ResourceLocation itemId) {
    //?}
        //? if >=1.21.11 {
        /* return baked(Identifier.fromNamespaceAndPath(itemId.getNamespace(), WHOLE + itemId.getPath()));
        *///?} else {
        return baked(ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(), WHOLE + itemId.getPath()));
        //?}
    }

    static void render(BakedModel model, PoseStack pose, VertexConsumer consumer, int light, int overlay) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                pose.last(), consumer, null, model, 1.0F, 1.0F, 1.0F,
                light, overlay, ModelData.EMPTY, RenderType.cutout());
    }
}
