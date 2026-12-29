package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import java.util.List;
import net.minecraft.core.BlockPos;

/**
 * 連結生け簀クラスター全体を使った原寸大（wild 1.0x 基準）遊泳レイアウト計算。
 * 単一セル閉じ込め・過度な縮小を排し、連結水槽の横幅・奥行・高さ全体を使って
 * 魚体がガラスや底砂・水面へ突き抜けない安全な軌道と進行方向（頭側 -Z）を算出する。
 */
public final class FishTankSwimLayout {

    /** ガラス壁の内側安全余白（枠厚 1.5px = 0.094 ブロックの内側）。 */
    private static final float WALL_MARGIN = 0.10F;
    /** 2px 底砂（0.125）より上で、魚体底が砂へ埋まらないアンカー下限。 */
    private static final float Y_MIN_OFFSET = 0.40F;
    /** 水面（0.89）より下で、背びれが水面へ突き抜けないアンカー上限（1段水槽時）。 */
    private static final float Y_MAX_OFFSET = 0.52F;
    /** 2段以上の水槽での上層アンカー上限。 */
    private static final float Y_MAX_TALL_OFFSET = 0.56F;
    /** 最小表示倍率（極狭 1x1 水槽の最終安全下限）。 */
    private static final float MIN_SCALE = 0.45F;
    /** 最大表示倍率（トロフィー級個体の上限）。 */
    private static final float MAX_SCALE = 1.40F;

    private FishTankSwimLayout() {
    }

    /** 生け簀内の1尾の描画姿勢（origin ブロック原点からの相対座標・ラジアン Y 回転・倍率）。 */
    public record SwimPose(double x, double y, double z, float yaw, float scale) {
    }

    /** 連結水域の相対バウンディングボックス。 */
    public record Bounds(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        public int spanX() {
            return (this.maxX - this.minX) + 1;
        }

        public int spanY() {
            return (this.maxY - this.minY) + 1;
        }

        public int spanZ() {
            return (this.maxZ - this.minZ) + 1;
        }
    }

    /** 連結クラスター内で最小座標の 1 ブロックだけを魚描画アンカーとして選び、重複描画を防ぐ。 */
    public static boolean isCanonicalAnchor(BlockPos pos, List<FishTankBlockEntity> cluster) {
        if (cluster.isEmpty()) {
            return false;
        }
        BlockPos min = cluster.get(0).getBlockPos();
        for (int i = 1; i < cluster.size(); i++) {
            BlockPos candidate = cluster.get(i).getBlockPos();
            if (candidate.compareTo(min) < 0) {
                min = candidate;
            }
        }
        return pos.equals(min);
    }

    /** 魚種モデルの半長（scale=1.0 時の前後最大半径、ブロック単位）。 */
    public static float halfLength(FishSpecies species) {
        return switch (species) {
            case TUNA -> 0.78F;
            case EEL -> 0.66F;
            case YELLOWTAIL -> 0.60F;
            case OCTOPUS, SHRIMP -> 0.50F;
            default -> 0.54F;
        };
    }

    /** 魚種モデルの半幅（scale=1.0 時の左右最大半径、ブロック単位）。 */
    public static float halfWidth(FishSpecies species) {
        return switch (species) {
            case TUNA -> 0.34F;
            case OCTOPUS -> 0.20F;
            case SHRIMP -> 0.14F;
            case EEL -> 0.12F;
            default -> 0.24F;
        };
    }

    /** 水域セル群の軸並行バウンディングボックスを算出する。 */
    public static Bounds boundsOf(List<BlockPos> waterCells) {
        BlockPos first = waterCells.get(0);
        int minX = first.getX();
        int maxX = minX;
        int minY = first.getY();
        int maxY = minY;
        int minZ = first.getZ();
        int maxZ = minZ;
        for (int i = 1; i < waterCells.size(); i++) {
            BlockPos p = waterCells.get(i);
            if (p.getX() < minX) minX = p.getX();
            if (p.getX() > maxX) maxX = p.getX();
            if (p.getY() < minY) minY = p.getY();
            if (p.getY() > maxY) maxY = p.getY();
            if (p.getZ() < minZ) minZ = p.getZ();
            if (p.getZ() > maxZ) maxZ = p.getZ();
        }
        return new Bounds(minX, maxX, minY, maxY, minZ, maxZ);
    }

    /**
     * 野生魚と同一の {@code data.size()}（標準 1.0x 原寸大）を基本とし、
     * 1x1 単独水槽など物理的に魚体が収まらない場合のみガラス内に収まる倍率へ最小限に補正する。
     */
    public static float resolveScale(FishSizeData data, FishSpecies species, int spanX, int spanY, int spanZ) {
        float wild = Math.max(0.55F, Math.min(MAX_SCALE, data.size()));
        float maxSpan = Math.max(spanX, spanZ) - (WALL_MARGIN * 2.0F);
        float minSpan = Math.min(spanX, spanZ) - (WALL_MARGIN * 2.0F);
        float byLong = (maxSpan * 0.48F) / halfLength(species);
        float byWidth = (minSpan * 0.46F) / halfWidth(species);
        float maxAllowed = Math.min(byLong, byWidth);
        return Math.max(MIN_SCALE, Math.min(wild, maxAllowed));
    }

    /**
     * クラスター水域全体を使った滑らかな楕円・往復遊泳姿勢を算出する。
     * GeckoLib 魚モデルはローカル {@code -Z} が頭側のため、速度ベクトル {@code (vx, vz)} に対し
     * {@code atan2(-vx, -vz)} で常に頭を進行方向へ向ける。
     */
    public static SwimPose computePose(int index, int total, double timeTicks,
                                       FishSpecies species, FishSizeData data,
                                       BlockPos origin, List<BlockPos> waterCells) {
        Bounds bounds = boundsOf(waterCells);
        int spanX = bounds.spanX();
        int spanY = bounds.spanY();
        int spanZ = bounds.spanZ();
        float scale = resolveScale(data, species, spanX, spanY, spanZ);

        float halfLen = halfLength(species) * scale;
        float clearX = (spanZ >= 2 ? halfLen * 0.75F : halfLen * 0.90F) + WALL_MARGIN;
        float clearZ = (spanX >= 2 ? halfLen * 0.75F : halfLen * 0.90F) + WALL_MARGIN;

        double rx = Math.max(0.0D, (spanX * 0.5D) - clearX);
        double rz = Math.max(0.0D, (spanZ * 0.5D) - clearZ);

        // 複数尾が同じ軌道に重ならないよう、黄金角と周回方向・速度差・レーン幅で分散させる
        int safeTotal = Math.max(1, total);
        double laneScale = 0.72D + 0.28D * ((index % 3) / 2.0D);
        double effRx = rx * laneScale;
        double effRz = rz * laneScale;

        double dir = (index % 2 == 0) ? 1.0D : -1.0D;
        double speed = 0.026D + (index % 4) * 0.0045D;
        double phase = (timeTicks * speed * dir) + (index * 2.3999632D);

        double cx = ((bounds.minX() + bounds.maxX() + 1) * 0.5D) - origin.getX();
        double cz = ((bounds.minZ() + bounds.maxZ() + 1) * 0.5D) - origin.getZ();

        double x;
        double z;
        double vx;
        double vz;
        if (effRx >= 0.04D && effRz >= 0.04D) {
            // 連結 2D 水槽（例: 3x1x2）：クラスター全域を滑らかな楕円周回
            x = cx + effRx * Math.cos(phase);
            z = cz + effRz * Math.sin(phase);
            vx = -effRx * Math.sin(phase) * dir;
            vz = effRz * Math.cos(phase) * dir;
        } else if (effRx >= 0.04D) {
            // 細長い X 方向連結水槽（例: 3x1x1）：X 軸往復＋滑らかな折り返し
            double turnZ = Math.min(0.06D, Math.max(0.02D, (spanZ * 0.5D) - (halfWidth(species) * scale) - WALL_MARGIN));
            x = cx + effRx * Math.cos(phase);
            z = cz + turnZ * Math.sin(phase);
            vx = -effRx * Math.sin(phase) * dir;
            vz = turnZ * Math.cos(phase) * dir;
        } else if (effRz >= 0.04D) {
            // 細長い Z 方向連結水槽（例: 1x1x3）：Z 軸往復＋滑らかな折り返し
            double turnX = Math.min(0.06D, Math.max(0.02D, (spanX * 0.5D) - (halfWidth(species) * scale) - WALL_MARGIN));
            x = cx + turnX * Math.cos(phase);
            z = cz + effRz * Math.sin(phase);
            vx = -turnX * Math.sin(phase) * dir;
            vz = effRz * Math.cos(phase) * dir;
        } else {
            // 1x1 単独水槽：中央付近でゆったり旋回（ガラス貫通なし）
            double hoverR = 0.04D;
            x = cx + hoverR * Math.cos(phase);
            z = cz + hoverR * Math.sin(phase);
            vx = -hoverR * Math.sin(phase) * dir;
            vz = hoverR * Math.cos(phase) * dir;
        }

        float yaw = (float) Math.atan2(-vx, -vz);

        double yMin = (bounds.minY() - origin.getY()) + Y_MIN_OFFSET;
        double yMax = (bounds.maxY() - origin.getY()) + (spanY >= 2 ? Y_MAX_TALL_OFFSET : Y_MAX_OFFSET);
        double laneY = (index + 0.5D) / safeTotal;
        double baseY = yMin + (yMax - yMin) * (0.20D + 0.60D * laneY);
        double bobAmp = Math.min(0.07D, (yMax - yMin) * 0.25D);
        double y = Math.max(yMin, Math.min(yMax, baseY + Math.sin(timeTicks * 0.035D + index * 1.7D) * bobAmp));

        return new SwimPose(x, y, z, yaw, scale);
    }
}
