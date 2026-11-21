package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.storage.StorageKind;

import net.minecraft.resources.ResourceLocation;

/** 保管ブロックの中身の描画に使う純粋な計算。GameTest から直接確かめられるように副作用を持たせない。 */
public final class StorageRenderMath {

    /** 米びつと甕は、満杯のモデルが容器の底から 10/16 の高さまで使う。 */
    private static final double RICE_BIN_FILL_DEPTH = 10.0D / 16.0D;
    private static final double JAR_FILL_DEPTH = 10.0D / 16.0D;

    private StorageRenderMath() {
    }

    /**
     * 中身を満たすモデルの id。PlacedModels.bakedAt へそのまま渡す。
     * 例: minecraft:salmon を魚箱に入れた状態は minecraft:placed/storage/fish_box/salmon。
     */
    public static ResourceLocation storageModelId(StorageKind kind, ResourceLocation itemId) {
        if (kind == null || itemId == null) {
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(),
                "placed/storage/" + kind.path() + "/" + itemId.getPath());
    }

    /** 満杯のモデルを、段に合わせて下げる量（ブロック単位、0 以下）。 */
    public static double fillOffsetY(StorageKind kind, int stage) {
        double depth = fillDepth(kind);
        if (depth <= 0.0D) {
            return 0.0D;
        }
        int stageCount = kind.stageCount();
        int clamped = Math.max(1, Math.min(stage, stageCount));
        return -((double) (stageCount - clamped) / (double) stageCount) * depth;
    }

    /** 満杯のモデルが使う高さ（ブロック単位）。段で下げる量の元になる。 */
    public static double fillDepth(StorageKind kind) {
        if (kind == StorageKind.RICE_BIN) {
            return RICE_BIN_FILL_DEPTH;
        }
        if (kind == StorageKind.JAR) {
            return JAR_FILL_DEPTH;
        }
        return 0.0D;
    }
}
