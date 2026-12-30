package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.fish.FishSizeData;

import net.minecraft.core.BlockPos;

/** 生け簀の試作用のルール（DESIGN l.838-839, l.936: 水の体積で匹数、魚の体が収まる広さ、増えない）。 */
public final class FishTankRules {

    /** 一辺の上限（試作値）。 */
    public static final int MAX_SIDE = 8;

    /** 水の入った1ブロックあたりの匹数（試作値）。 */
    public static final int FISH_PER_WATER_BLOCK = 4;

    /** 魚1尾あたりに必要な水量（mB）。 */
    public static final int WATER_MB_PER_FISH = FishTankWaterLayout.MB_PER_BLOCK / FISH_PER_WATER_BLOCK;

    private FishTankRules() {
    }

    public static int capacity(int waterBlocks) {
        return Math.max(0, waterBlocks) * FISH_PER_WATER_BLOCK;
    }

    /** クラスター合計水量（mB）から収容可能な魚数を算出する（1尾 = 250mB）。 */
    public static int capacityForWaterMb(int waterMb) {
        return Math.max(0, waterMb) / WATER_MB_PER_FISH;
    }

    /** 魚の体の長さ（ブロック）。個体の大きさをそのまま使う。 */
    public static int bodyLength(FishSizeData fish) {
        return Math.max(1, (int) Math.ceil(fish.size()));
    }

    /** 魚の体の高さ（ブロック）。長さの6割として試す。 */
    public static int bodyHeight(FishSizeData fish) {
        return Math.max(1, (int) Math.ceil(fish.size() * 0.6F));
    }

    /** 直方体の内側の寸法に、この魚の体が収まるか。 */
    public static boolean fits(FishSizeData fish, int width, int height, int depth) {
        return Math.max(width, depth) >= bodyLength(fish) && height >= bodyHeight(fish);
    }

    public record Shape(BlockPos min, BlockPos max) {

        public int width() {
            return this.max.getX() - this.min.getX() + 1;
        }

        public int height() {
            return this.max.getY() - this.min.getY() + 1;
        }

        public int depth() {
            return this.max.getZ() - this.min.getZ() + 1;
        }

        public int volume() {
            return width() * height() * depth();
        }

        public boolean withinLimit() {
            return width() <= MAX_SIDE && height() <= MAX_SIDE && depth() <= MAX_SIDE;
        }

        public Shape grow(BlockPos pos) {
            return new Shape(
                    new BlockPos(Math.min(this.min.getX(), pos.getX()),
                            Math.min(this.min.getY(), pos.getY()), Math.min(this.min.getZ(), pos.getZ())),
                    new BlockPos(Math.max(this.max.getX(), pos.getX()),
                            Math.max(this.max.getY(), pos.getY()), Math.max(this.max.getZ(), pos.getZ())));
        }
    }
}
