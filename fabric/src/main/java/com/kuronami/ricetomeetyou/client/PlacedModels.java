package com.kuronami.ricetomeetyou.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Dish models drawn on vessels: assets/&lt;namespace&gt;/models/placed/&lt;dish&gt;.json. */
public final class PlacedModels {

    private static final String FOLDER = "placed/";
    private static final String SUFFIX = ".json";
    private static final String MODELS = "models/";
    private static final String WHOLE = "whole/";

    private PlacedModels() {
    }

    static void registerAll(ResourceManager resources, Consumer<ModelResourceLocation> sink) {
        resources.listResources("models/placed", id -> id.getPath().endsWith(SUFFIX))
                .keySet().forEach(file -> sink.accept(new ModelResourceLocation(modelIdForFile(file), "standalone")));
    }

    /** models/placed/whole/ramen.json -> ns:placed/whole/ramen (listResources returns the path from the pack root). */
    public static ResourceLocation modelIdForFile(ResourceLocation file) {
        String path = file.getPath();
        String name = path.substring(MODELS.length(), path.length() - SUFFIX.length());
        return com.kuronami.ricetomeetyou.compat.RL.of(file.getNamespace(), name);
    }

    public static ResourceLocation modelId(String itemId) {
        return modelId(com.kuronami.ricetomeetyou.compat.RL.of(itemId));
    }

    static ResourceLocation modelId(ResourceLocation itemId) {
        return com.kuronami.ricetomeetyou.compat.RL.of(itemId.getNamespace(), FOLDER + itemId.getPath());
    }

    /** Returns null when the dish has no placed model, so the caller falls back to item drawing. */
    static BakedModel baked(ResourceLocation itemId) {
        return bakedAt(modelId(itemId));
    }

    /** 完成したモデル id（例: ns:placed/storage/fish_box/salmon）で引く。無ければ null。 */
    static BakedModel bakedAt(ResourceLocation modelId) {
        if (modelId == null) {
            return null;
        }
        ModelManager manager = Minecraft.getInstance().getModelManager();
        BakedModel model = ((FabricBakedModelManager) manager).getModel(modelId);
        return model == null || model == manager.getMissingModel() ? null : model;
    }

    /** Whole-vessel model (block coordinates of the vessel), or null. */
    static BakedModel bakedWhole(ResourceLocation itemId) {
        return baked(com.kuronami.ricetomeetyou.compat.RL.of(itemId.getNamespace(), WHOLE + itemId.getPath()));
    }

    static void render(BakedModel model, PoseStack pose, VertexConsumer consumer, int light, int overlay) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                pose.last(), consumer, null, model, 1.0F, 1.0F, 1.0F,
                light, overlay);
    }
}
