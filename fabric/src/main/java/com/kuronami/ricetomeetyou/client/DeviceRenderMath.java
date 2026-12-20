package com.kuronami.ricetomeetyou.client;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceKind;

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

/** 器具の描画に使う純粋な計算。GameTest から直接確かめられるように副作用を持たせない。 */
public final class DeviceRenderMath {

    /** 内側の範囲と液面の高さ。x/z は 1/16、y も 1/16 単位。 */
    public record FluidBounds(int minX, int maxX, int minZ, int maxZ, double bottomY, double topY) {

        public float minXBlock() {
            return this.minX / 16.0F;
        }

        public float maxXBlock() {
            return this.maxX / 16.0F;
        }

        public float minZBlock() {
            return this.minZ / 16.0F;
        }

        public float maxZBlock() {
            return this.maxZ / 16.0F;
        }

        public double bottomYBlock() {
            return this.bottomY / 16.0D;
        }

        public double topYBlock() {
            return this.topY / 16.0D;
        }
    }

    public static final FluidBounds POT = new FluidBounds(4, 12, 4, 12, 1.0D, 6.5D);
    public static final FluidBounds FRYER = new FluidBounds(3, 13, 3, 13, 1.0D, 7.0D);

    /** 手の作業中に器具の中で動かす道具のモデルを持つ器具。 */
    private static final Set<DeviceKind> TOOL_MODEL_KINDS = EnumSet.of(
            DeviceKind.SUSHI_OKE, DeviceKind.MORTAR, DeviceKind.PAN,
            DeviceKind.GRILL, DeviceKind.POT, DeviceKind.FRYER,
            DeviceKind.KAKIGORI_SHAVER, DeviceKind.STONE_MILL,
            DeviceKind.TAKOYAKI_PLATE, DeviceKind.TAIYAKI_MOLD);

    /** まな板の CUT 用。器具ではなくブロックなので、器具の種類からは引かない。 */
    //? if >=1.21.11 {
    /*public static final Identifier PREP_TABLE_TOOL_MODEL =
            Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "placed/tool/prep_table");
    *///?} else {
    public static final ResourceLocation PREP_TABLE_TOOL_MODEL =
            //? if >=1.21 {
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "placed/tool/prep_table");
            //?} else {
            /* com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "placed/tool/prep_table");
            *///?}
    //?}

    private static final float BOB_AMPLITUDE = 0.02F;

    private DeviceRenderMath() {
    }

    /** 液面を描く器具だけを返す。蓋付きの器具と液体を入れない器具は null。 */
    public static FluidBounds fluidBounds(DeviceKind kind) {
        if (kind == DeviceKind.POT) {
            return POT;
        }
        if (kind == DeviceKind.FRYER) {
            return FRYER;
        }
        return null;
    }

    /** 底から上限までを量に応じて線形に補間した、ブロック内の液面の高さ。 */
    public static double surfaceY(FluidBounds bounds, int amount, int capacity) {
        double bottom = bounds.bottomYBlock();
        if (capacity <= 0) {
            return bottom;
        }
        double ratio = Math.max(0.0D, Math.min(1.0D, (double) amount / (double) capacity));
        return bottom + (bounds.topYBlock() - bottom) * ratio;
    }

    /** スロットごとに位相をずらした、液面からの上下（ブロック単位）。 */
    public static float bobbingY(long gameTime, float partialTick, int slot) {
        float time = gameTime + partialTick;
        return (float) Math.sin(time * 0.05F + slot * 1.7F) * BOB_AMPLITUDE;
    }

    /**
     * PlacedModels.baked へ渡す id を組み立てる。placed/ は baked 側が付けるので、
     * ここでは device/&lt;器具&gt;/&lt;材料&gt; までを作る。
     */
    //? if >=1.21.11 {
    /*public static Identifier deviceModelId(DeviceKind kind, Identifier itemId) {
        if (kind == null || itemId == null) {
            return null;
        }
        return Identifier.fromNamespaceAndPath(itemId.getNamespace(),
                "device/" + kind.name().toLowerCase(Locale.ROOT) + "/" + itemId.getPath());
    }
    *///?} else {
    public static ResourceLocation deviceModelId(DeviceKind kind, ResourceLocation itemId) {
        if (kind == null || itemId == null) {
            return null;
        }
        return com.kuronami.ricetomeetyou.compat.RL.of(itemId.getNamespace(),
                "device/" + kind.name().toLowerCase(Locale.ROOT) + "/" + itemId.getPath());
    }
    //?}

    /** 手の作業中に器具の中で動かす道具のモデル。持たない器具は null。 */
    //? if >=1.21.11 {
    /*public static Identifier toolModelId(DeviceKind kind) {
        if (kind == null || !TOOL_MODEL_KINDS.contains(kind)) {
            return null;
        }
        return Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID,
                "placed/tool/" + kind.name().toLowerCase(Locale.ROOT));
    }
    *///?} else {
    public static ResourceLocation toolModelId(DeviceKind kind) {
        if (kind == null || !TOOL_MODEL_KINDS.contains(kind)) {
            return null;
        }
        return com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID,
                "placed/tool/" + kind.name().toLowerCase(Locale.ROOT));
    }
    //?}

    /** 器具の中で動かす道具のモデルを持つ器具か。持つ器具は器具ごとの姿勢計算で描く。 */
    public static boolean hasToolModel(DeviceKind kind) {
        return kind != null && TOOL_MODEL_KINDS.contains(kind);
    }

    /** 手を止めた後も回る部分を描き続ける機械か。 */
    public static boolean isPersistentMechanism(DeviceKind kind) {
        return kind == DeviceKind.KAKIGORI_SHAVER || kind == DeviceKind.STONE_MILL;
    }

    /** NativeImage#getPixelRGBA は名前に反して ABGR で返す。ARGB に並べ替える。 */
    public static int abgrToArgb(int abgr) {
        return (abgr & 0xFF00FF00) | ((abgr & 0xFF) << 16) | ((abgr >>> 16) & 0xFF);
    }

    /** 不透明（alpha 半分超）な画素の RGB 平均を 0xAARRGGBB で返す。該当が無ければ 0。 */
    public static int averageOpaqueColor(int[] pixels) {
        long red = 0;
        long green = 0;
        long blue = 0;
        int count = 0;
        for (int pixel : pixels) {
            if (((pixel >>> 24) & 0xFF) < 0x80) {
                continue;
            }
            red += (pixel >>> 16) & 0xFF;
            green += (pixel >>> 8) & 0xFF;
            blue += pixel & 0xFF;
            count++;
        }
        if (count == 0) {
            return 0;
        }
        return 0xFF000000
                | ((int) (red / count) << 16)
                | ((int) (green / count) << 8)
                | (int) (blue / count);
    }
}
