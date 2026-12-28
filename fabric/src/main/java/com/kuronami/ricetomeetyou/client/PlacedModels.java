package com.kuronami.ricetomeetyou.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.kuronami.ricetomeetyou.action.HandWorkActionRigs;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;

//? if >=1.21.11 {
/*import com.mojang.blaze3d.vertex.QuadInstance;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
*///?} else {
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
//?}

/** Dish models drawn on vessels: assets/&lt;namespace&gt;/models/placed/&lt;dish&gt;.json. */
public final class PlacedModels {

    private static final String FOLDER = "placed/";
    private static final String SUFFIX = ".json";
    private static final String MODELS = "models/";
    private static final String WHOLE = "whole/";

    /** 器の空き升目に出す影の濃さ。全バージョンで同じ値にする。 */
    static final float GHOST_ALPHA = 0.35F;

    //? if >=1.21.11 {
    /*private static final Map<Identifier, ExtraModelKey<BlockStateModel>> KEYS = new HashMap<>();

    private static ExtraModelKey<BlockStateModel> keyFor(Identifier modelId) {
        return KEYS.computeIfAbsent(modelId, id -> ExtraModelKey.create(id::toString));
    }
    *///?}

    private PlacedModels() {
    }

    //? if >=1.21.11 {
    /*static void registerAll(ModelLoadingPlugin.Context context) {
        ResourceManager resources = Minecraft.getInstance().getResourceManager();
        HandWorkActionRigs.reload(resources);
        resources.listResources("models/placed", id -> id.getPath().endsWith(SUFFIX))
                .keySet().forEach(file -> {
                    Identifier modelId = modelIdForFile(file);
                    context.addModel(keyFor(modelId), SimpleUnbakedExtraModel.blockStateModel(modelId));
                });
    }
    *///?} else {
    static void registerAll(ResourceManager resources, Consumer<ModelResourceLocation> sink) {
        HandWorkActionRigs.reload(resources);
        resources.listResources("models/placed", id -> id.getPath().endsWith(SUFFIX))
                .keySet().forEach(file -> sink.accept(new ModelResourceLocation(modelIdForFile(file), "standalone")));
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
        return com.kuronami.ricetomeetyou.compat.RL.of(file.getNamespace(), name);
    }

    public static ResourceLocation modelId(String itemId) {
        return modelId(com.kuronami.ricetomeetyou.compat.RL.of(itemId));
    }

    static ResourceLocation modelId(ResourceLocation itemId) {
        return com.kuronami.ricetomeetyou.compat.RL.of(itemId.getNamespace(), FOLDER + itemId.getPath());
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
        ExtraModelKey<BlockStateModel> key = KEYS.get(modelId);
        return key == null ? null : ((FabricModelManager) Minecraft.getInstance().getModelManager()).getModel(key);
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
        BakedModel model = ((FabricBakedModelManager) manager).getModel(modelId);
        return model == null || model == manager.getMissingModel() ? null : model;
    }

    static BakedModel bakedWhole(ResourceLocation itemId) {
        return baked(com.kuronami.ricetomeetyou.compat.RL.of(itemId.getNamespace(), WHOLE + itemId.getPath()));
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
            instance.setColor(0x59FFFFFF);
            instance.setLightCoords(light);
            instance.setOverlayCoords(overlay);
            for (BlockStateModelPart part : parts) {
                for (BakedQuad quad : part.getQuads(null)) {
                    buffer.putBakedQuad(p, quad, instance);
                }
            }
        });
    }
    *///?} else {
    static void render(BakedModel model, PoseStack pose, VertexConsumer consumer, int light, int overlay) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                pose.last(), consumer, null, model, 1.0F, 1.0F, 1.0F,
                light, overlay);
    }
    //?}
}
