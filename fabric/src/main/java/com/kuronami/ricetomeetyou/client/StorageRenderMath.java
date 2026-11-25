package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.storage.StorageKind;

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

/** 保管ブロックの中身の描画に使う純粋な計算。GameTest から直接確かめられるように副作用を持たせない。 */
public final class StorageRenderMath {

    /** 中身1つ分の置き場所。x/y/z はブロック単位、yawDeg は升目の中心まわりの Y 回転。 */
    public record CellPlacement(double x, double y, double z, float yawDeg) {
    }

    /** 米びつと甕は、満杯のモデルが容器の底から 10/16 の高さまで使う。 */
    private static final double RICE_BIN_FILL_DEPTH = 10.0D / 16.0D;
    private static final double JAR_FILL_DEPTH = 10.0D / 16.0D;

    private StorageRenderMath() {
    }

    /**
     * 中身を満たすモデルの id。PlacedModels.bakedAt へそのまま渡す。
     * 例: minecraft:salmon を魚箱に入れた状態は minecraft:placed/storage/fish_box/salmon。
     */
    //? if >=1.21.11 {
    /*public static Identifier storageModelId(StorageKind kind, Identifier itemId) {
        if (kind == null || itemId == null) {
            return null;
        }
        return Identifier.fromNamespaceAndPath(itemId.getNamespace(),
                "placed/storage/" + kind.path() + "/" + itemId.getPath());
    }
    *///?} else {
    public static ResourceLocation storageModelId(StorageKind kind, ResourceLocation itemId) {
        if (kind == null || itemId == null) {
            return null;
        }
        return com.kuronami.ricetomeetyou.compat.RL.of(itemId.getNamespace(),
                "placed/storage/" + kind.path() + "/" + itemId.getPath());
    }
    //?}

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

    /**
     * 升目に並べる種類の中身の置き場所。籠は1升に2個を寄せて置き、魚箱は下に2匹並べて3匹目を上に重ねる。
     * それ以外の種類は升目の並べ方を変えないので null を返す。
     */
    public static CellPlacement cellPlacement(StorageKind kind, int index, int stage) {
        if (kind == null) {
            return null;
        }
        if (kind == StorageKind.BASKET) {
            // 段1で1升、段4で2升。1升に2個入るので、2個目は少し横へ寄せて回す。
            int cells = Math.max(1, (stage + 1) / 2);
            float[] cell = kind.placement().cell(index / 2, cells, 1);
            if ((index & 1) == 0) {
                return new CellPlacement(cell[0], kind.placement().surfaceY(), cell[1], 0.0F);
            }
            return new CellPlacement(cell[0] + 0.75D / 16.0D, kind.placement().surfaceY() + 1.0D / 16.0D,
                    cell[1], 90.0F);
        }
        if (kind == StorageKind.FISH_BOX) {
            // 魚（幅 6・長さ 9）は z 方向へ縦に寝かせる。箱の内側 x 2..14 に2匹がちょうど並び、
            // 3匹目は中央で一段上に重ねる。2匹目は頭を逆へ向けて1匹ずつ読めるようにする
            double y = kind.placement().surfaceY();
            int visible = visibleCount(kind, stage);
            if (visible == 1) {
                return new CellPlacement(8.0D / 16.0D, y, 8.0D / 16.0D, 0.0F);
            }
            if (index == 0) {
                return new CellPlacement(5.0D / 16.0D, y, 8.0D / 16.0D, 0.0F);
            }
            if (index == 1) {
                return new CellPlacement(11.0D / 16.0D, y, 8.0D / 16.0D, 180.0F);
            }
            return new CellPlacement(8.0D / 16.0D, y + FISH_STACK_RISE, 8.0D / 16.0D, 0.0F);
        }
        return null;
    }

    /**
     * 立体の置き物が無い中身（バニラの鮭・フグ・熱帯魚など）を平たいアイテムの絵で描く時の置き場所。
     * x/z はブロック単位、y は器の面（surfaceY）からの高さ。魚箱は下に2匹（x 5/16・11/16）、3匹目を中央で
     * 2.5/16 上げて 1/16 手前に出す（同じ面に重ねると絵がちらつく）。それ以外の種類は null（升目の並べ方のまま）。
     */
    public static CellPlacement spritePlacement(StorageKind kind, int index, int stage) {
        if (kind != StorageKind.FISH_BOX) {
            return null;
        }
        int visible = visibleCount(kind, stage);
        if (visible == 1) {
            return new CellPlacement(8.0D / 16.0D, 0.0D, 8.0D / 16.0D, 0.0F);
        }
        if (index == 0) {
            return new CellPlacement(5.0D / 16.0D, 0.0D, 7.5D / 16.0D, 0.0F);
        }
        if (index == 1) {
            return new CellPlacement(11.0D / 16.0D, 0.0D, 7.5D / 16.0D, 0.0F);
        }
        return new CellPlacement(8.0D / 16.0D, 2.5D / 16.0D, 8.5D / 16.0D, 0.0F);
    }

    /** 重ねた魚を下の2匹の上に載せる高さ（魚の厚み 2/16）。 */
    private static final double FISH_STACK_RISE = 2.0D / 16.0D;

    /**
     * 升目に並べる中身を実際に描く数。魚箱は箱に収まる3匹（下2・上1）までにし、段4も3匹で描く。
     * それ以外の種類は段の数をそのまま描く。
     */
    public static int visibleCount(StorageKind kind, int stage) {
        int count = Math.max(1, stage);
        if (kind == StorageKind.FISH_BOX) {
            return Math.min(count, 3);
        }
        return count;
    }
}
