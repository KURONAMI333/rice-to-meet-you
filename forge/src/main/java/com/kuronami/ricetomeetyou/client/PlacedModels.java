package com.kuronami.ricetomeetyou.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.kuronami.ricetomeetyou.action.HandWorkActionRigs;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
//? if >=1.21.11 {
/*import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.RandomSource;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.minecraftforge.client.model.standalone.StandaloneModelKey;
*///?} else {
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
//?}
import net.minecraft.client.resources.model.ModelManager;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.packs.resources.ResourceManager;
//? if >=26.3 {
/*import net.minecraftforge.model.data.ModelData;
*///?} else {
import net.minecraftforge.client.model.data.ModelData;
//?}

/** Dish models drawn on vessels: assets/&lt;namespace&gt;/models/placed/&lt;dish&gt;.json. */
public final class PlacedModels {

    private static final String FOLDER = "placed/";
    private static final String SUFFIX = ".json";
    private static final String MODELS = "models/";
    private static final String WHOLE = "whole/";
    static final float GHOST_ALPHA = 0.35F;

    //? if >=1.21.11 {
    /*private static final Map<Identifier, StandaloneModelKey<BlockStateModel>> KEYS = new HashMap<>();
    *///?}

    private PlacedModels() {
    }

    //? if >=1.21.11 {
    /*static void registerAll(ResourceManager resources, ModelEvent.RegisterStandalone event) {
        HandWorkActionRigs.reload(resources);
        resources.listResources("models/placed", id -> id.getPath().endsWith(SUFFIX))
                .keySet().forEach(file -> {
                    Identifier modelId = modelIdForFile(file);
                    event.register(keyFor(modelId), SimpleUnbakedStandaloneModel.blockStateModel(modelId));
                });
    }

    private static StandaloneModelKey<BlockStateModel> keyFor(Identifier modelId) {
        return KEYS.computeIfAbsent(modelId, id -> new StandaloneModelKey<>(id::toString));
    }
    *///?} else {
    static void registerAll(ResourceManager resources, Consumer<ResourceLocation> sink) {
        HandWorkActionRigs.reload(resources);
        resources.listResources("models/placed", id -> id.getPath().endsWith(SUFFIX))
                .keySet().forEach(file -> sink.accept(modelIdForFile(file)));
    }
    //?}

    /** models/placed/whole/ramen.json -> ns:placed/whole/ramen (listResources returns the path from the pack root). */
    //? if >=1.21.11 {
    /*public static Identifier modelIdForFile(Identifier file) {
        String path = file.getPath();
        String name = path.substring(MODELS.length(), path.length() - SUFFIX.length());
        return Identifier.fromNamespaceAndPath(file.getNamespace(), name);
    }

    public static Identifier modelId(String itemId) {
        return modelId(Identifier.parse(itemId));
    }

    static Identifier modelId(Identifier itemId) {
        return Identifier.fromNamespaceAndPath(itemId.getNamespace(), FOLDER + itemId.getPath());
    }
    *///?} else {
    public static ResourceLocation modelIdForFile(ResourceLocation file) {
        String path = file.getPath();
        String name = path.substring(MODELS.length(), path.length() - SUFFIX.length());
        return new ResourceLocation(file.getNamespace(), name);
    }

    public static ResourceLocation modelId(String itemId) {
        return modelId(new ResourceLocation(itemId));
    }

    static ResourceLocation modelId(ResourceLocation itemId) {
        return new ResourceLocation(itemId.getNamespace(), FOLDER + itemId.getPath());
    }
    //?}

    /** Returns null when the dish has no placed model, so the caller falls back to item drawing. */
    //? if >=1.21.11 {
    /*static BlockStateModel baked(Identifier itemId) {
        return bakedAt(modelId(itemId));
    }

    static BlockStateModel bakedAt(Identifier modelId) {
        if (modelId == null) {
            return null;
        }
        StandaloneModelKey<BlockStateModel> key = KEYS.get(modelId);
        return key == null ? null : Minecraft.getInstance().getModelManager().getStandaloneModel(key);
    }

    static BlockStateModel bakedWhole(Identifier itemId) {
        return baked(Identifier.fromNamespaceAndPath(itemId.getNamespace(), WHOLE + itemId.getPath()));
    }
    *///?} else {
    static BakedModel baked(ResourceLocation itemId) {
        return bakedAt(modelId(itemId));
    }

    static BakedModel bakedAt(ResourceLocation modelId) {
        if (modelId == null) {
            return null;
        }
        ModelManager manager = Minecraft.getInstance().getModelManager();
        BakedModel model = manager.getModel(new ModelResourceLocation(modelId, "standalone"));
        return model == manager.getMissingModel() ? null : model;
    }

    static BakedModel bakedWhole(ResourceLocation itemId) {
        return baked(new ResourceLocation(itemId.getNamespace(), WHOLE + itemId.getPath()));
    }
    //?}

    //? if >=1.21.11 {
    /*static void submit(BlockStateModel model, PoseStack pose, SubmitNodeCollector collector, int light, int overlay) {
        final var parts = new ArrayList<BlockStateModelPart>();
        model.collectParts(RandomSource.create(42L), parts);
        collector.submitBlockModel(pose, RenderTypes.cutoutMovingBlock(), parts,
                new int[0], light, overlay, 0);
    }

    static void submitGhost(BlockStateModel model, PoseStack pose, SubmitNodeCollector collector, int light, int overlay) {
        final var parts = new ArrayList<BlockStateModelPart>();
        model.collectParts(RandomSource.create(42L), parts);
        collector.submitCustomGeometry(pose, RenderTypes.translucentMovingBlock(), (p, buffer) -> {
            QuadInstance instance = new QuadInstance();
            instance.setLightCoords(light);
            instance.setOverlayCoords(overlay);
            for (BlockStateModelPart part : parts) {
                for (BakedQuad quad : part.getQuads(null)) {
                    for (int vertex = 0; vertex < 4; vertex++) {
                        int color = quad.bakedColors().color(vertex);
                        int alpha = (int) (((color >>> 24) & 0xFF) * 0.35F);
                        instance.setColor(vertex, (color & 0x00FFFFFF) | (alpha << 24));
                    }
                    buffer.putBakedQuad(p, quad, instance);
                }
            }
        });
    }
    *///?} else {
    static void render(BakedModel model, PoseStack pose, VertexConsumer consumer, int light, int overlay) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                pose.last(), consumer, null, model, 1.0F, 1.0F, 1.0F,
                light, overlay, ModelData.EMPTY, RenderType.cutout());
    }
    //?}
}
