package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;

/**
 * 連結生け簀クラスター全体を使った原寸大（wild 1.0x 基準）遊泳レイアウト計算。
 * 全魚種・全回転角 {@code yaw} において、魚体の前後半長・左右半幅がガラス内壁・底砂川石・
 * 水面のいずれにも突き抜けない厳密な幾何クランプを保証する。
 */
public final class FishTankSwimLayout {

    /** ガラス内面（0.059）および外枠内縁（1.52px = 0.095 ブロック）より内側を保つ厳密な安全余白。 */
    public static final float WALL_MARGIN = 0.095F;
    /** 2px 底砂（0.125）＋川石（0.16）より十分上を保つアンカー下限（FishTankGeoProxy OFFSET_Y=-0.84 基準）。 */
    private static final float Y_MIN_OFFSET = 0.48F;
    /** 背高魚種（マグロ・タイ等、背びれ +0.36）が水面 0.89 を超えない 1 段水槽上限。 */
    private static final float Y_MAX_TALL_FIN_OFFSET = 0.53F;
    /** 低体高魚種（ウナギ・エビ・タコ・サバ等）が水柱を広く使える 1 段水槽上限。 */
    private static final float Y_MAX_SLIM_OFFSET = 0.60F;
    /** 2 段以上の水槽での上層アンカー上限。 */
    private static final float Y_MAX_MULTI_TIER_OFFSET = 0.66F;
    /** 極狭 1x1 水槽の最小倍率安全下限。 */
    private static final float MIN_SCALE = 0.42F;
    /** トロフィー個体の最大倍率上限。 */
    private static final float MAX_SCALE = 1.40F;
    /** 魚の腹が底砂・川石へめり込まないアンカー下限（既存の Y_MIN_OFFSET と同じ）。 */
    public static final double FLOOR_MIN_Y = 0.48D;
    /** セル上端から魚の背びれを離す余白。 */
    public static final double CEILING_MARGIN = 0.11D;
    /** 現在の水面から魚の背びれを離す余白。 */
    public static final double WATER_SURFACE_MARGIN = 0.02D;

    private FishTankSwimLayout() {
    }

    /** 生け簀内の 1 尾の描画姿勢（origin ブロック原点からの相対座標・ラジアン Y 回転・倍率）。 */
    public record SwimPose(double x, double y, double z, float yaw, float scale) {
    }

    /** 連結水域の軸並行バウンディングボックス。 */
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

    /** 魚種モデルの前後半長（scale=1.0 時、geo 実測最大半径、ブロック単位）。 */
    public static float halfLength(FishSpecies species) {
        return switch (species) {
            case TUNA -> 0.82F;
            case EEL -> 0.72F;
            case YELLOWTAIL -> 0.64F;
            case OCTOPUS, SHRIMP -> 0.54F;
            default -> 0.58F;
        };
    }

    /** 魚種モデルの左右半幅（scale=1.0 時、geo 実測最大半径、ブロック単位）。 */
    public static float halfWidth(FishSpecies species) {
        return switch (species) {
            case TUNA -> 0.38F;
            case OCTOPUS -> 0.22F;
            case SHRIMP -> 0.14F;
            case EEL -> 0.12F;
            default -> 0.26F;
        };
    }

    /** 魚種モデルの背びれ上端オフセット（scale=1.0 時、FishTankGeoProxy 補正後）。 */
    public static float topExtent(FishSpecies species) {
        return switch (species) {
            case TUNA, SEA_BREAM -> 0.36F;
            case YELLOWTAIL, OCTOPUS -> 0.23F;
            case BONITO, MACKEREL -> 0.17F;
            case SHRIMP -> 0.05F;
            case EEL -> -0.08F;
        };
    }

    /** 魚種モデルの腹側下端オフセット（scale=1.0 時、正値＝アンカーより下の張り出し量）。 */
    public static float bottomExtent(FishSpecies species) {
        return switch (species) {
            case TUNA, OCTOPUS -> 0.27F;
            case BONITO, MACKEREL, YELLOWTAIL -> 0.24F;
            case SEA_BREAM, EEL, SHRIMP -> 0.21F;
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

    /** 水域セル群（{@link BlockPos}）へ完全に含まれる最大体積の軸平行直方体を返す。 */
    public static Bounds swimBoundsOfPositions(List<BlockPos> waterCells) {
        if (waterCells == null || waterCells.isEmpty()) {
            return new Bounds(0, 0, 0, 0, 0, 0);
        }
        List<int[]> arrays = new ArrayList<>(waterCells.size());
        for (BlockPos cell : waterCells) {
            arrays.add(new int[]{cell.getX(), cell.getY(), cell.getZ()});
        }
        return swimBoundsOf(arrays);
    }

    /**
     * 水域セル群（各要素 {x, y, z}）へ完全に含まれる最大体積の軸平行直方体を返す。
     * 全域が直方体なら外接直方体をそのまま返し、非直方体なら同体積は水平面積、その次に
     * (minY, minZ, minX, maxY, maxZ, maxX) の小さい順で決定的に選ぶ。
     */
    public static Bounds swimBoundsOf(List<int[]> waterCells) {
        if (waterCells.isEmpty()) {
            return new Bounds(0, 0, 0, 0, 0, 0);
        }
        int[] first = waterCells.get(0);
        int minX = first[0];
        int maxX = first[0];
        int minY = first[1];
        int maxY = first[1];
        int minZ = first[2];
        int maxZ = first[2];
        for (int i = 1; i < waterCells.size(); i++) {
            int[] c = waterCells.get(i);
            if (c[0] < minX) minX = c[0];
            if (c[0] > maxX) maxX = c[0];
            if (c[1] < minY) minY = c[1];
            if (c[1] > maxY) maxY = c[1];
            if (c[2] < minZ) minZ = c[2];
            if (c[2] > maxZ) maxZ = c[2];
        }
        int spanX = maxX - minX + 1;
        int spanY = maxY - minY + 1;
        int spanZ = maxZ - minZ + 1;
        int volume = spanX * spanY * spanZ;
        boolean[] filled = new boolean[volume];
        int unique = 0;
        for (int[] c : waterCells) {
            int index = ((c[1] - minY) * spanZ + (c[2] - minZ)) * spanX + (c[0] - minX);
            if (index >= 0 && index < volume && !filled[index]) {
                filled[index] = true;
                unique++;
            }
        }
        if (unique == volume) {
            return new Bounds(minX, maxX, minY, maxY, minZ, maxZ);
        }
        int[][] masks = new int[spanY][spanZ];
        for (int dy = 0; dy < spanY; dy++) {
            for (int dz = 0; dz < spanZ; dz++) {
                int mask = 0;
                for (int dx = 0; dx < spanX && dx < 31; dx++) {
                    if (filled[((dy * spanZ) + dz) * spanX + dx]) {
                        mask |= 1 << dx;
                    }
                }
                masks[dy][dz] = mask;
            }
        }
        int fullXMask = spanX >= 31 ? -1 : (1 << spanX) - 1;
        Bounds best = null;
        int bestVolume = 0;
        int bestArea = 0;
        for (int y0 = 0; y0 < spanY; y0++) {
            int[] zMasks = new int[spanZ];
            Arrays.fill(zMasks, fullXMask);
            for (int y1 = y0; y1 < spanY; y1++) {
                for (int z = 0; z < spanZ; z++) {
                    zMasks[z] &= masks[y1][z];
                }
                int dy = y1 - y0 + 1;
                for (int z0 = 0; z0 < spanZ; z0++) {
                    int xMask = fullXMask;
                    for (int z1 = z0; z1 < spanZ; z1++) {
                        xMask &= zMasks[z1];
                        if (xMask == 0) {
                            break;
                        }
                        int runStart = -1;
                        int runLength = 0;
                        int bestStart = -1;
                        int bestLength = 0;
                        for (int dx = 0; dx <= spanX; dx++) {
                            boolean on = dx < spanX && ((xMask >>> dx) & 1) != 0;
                            if (on) {
                                if (runStart < 0) {
                                    runStart = dx;
                                }
                                runLength++;
                            } else {
                                if (runLength > bestLength) {
                                    bestLength = runLength;
                                    bestStart = runStart;
                                }
                                runStart = -1;
                                runLength = 0;
                            }
                        }
                        if (bestLength == 0) {
                            continue;
                        }
                        int dz = z1 - z0 + 1;
                        int candVolume = bestLength * dy * dz;
                        int candArea = bestLength * dz;
                        Bounds cand = new Bounds(
                                minX + bestStart, minX + bestStart + bestLength - 1,
                                minY + y0, minY + y1,
                                minZ + z0, minZ + z1);
                        if (isBetterSwimBounds(cand, candVolume, candArea, best, bestVolume, bestArea)) {
                            best = cand;
                            bestVolume = candVolume;
                            bestArea = candArea;
                        }
                    }
                }
            }
        }
        return best != null ? best : new Bounds(minX, maxX, minY, maxY, minZ, maxZ);
    }

    private static boolean isBetterSwimBounds(Bounds cand, int candVolume, int candArea,
                                              Bounds best, int bestVolume, int bestArea) {
        if (best == null) {
            return true;
        }
        if (candVolume != bestVolume) {
            return candVolume > bestVolume;
        }
        if (candArea != bestArea) {
            return candArea > bestArea;
        }
        if (cand.minY() != best.minY()) {
            return cand.minY() < best.minY();
        }
        if (cand.minZ() != best.minZ()) {
            return cand.minZ() < best.minZ();
        }
        if (cand.minX() != best.minX()) {
            return cand.minX() < best.minX();
        }
        if (cand.maxY() != best.maxY()) {
            return cand.maxY() < best.maxY();
        }
        if (cand.maxZ() != best.maxZ()) {
            return cand.maxZ() < best.maxZ();
        }
        return cand.maxX() < best.maxX();
    }

    /**
     * 野生魚と同一の {@code data.size()}（標準 1.0x 原寸大）を基本とし、
     * ガラス内壁・1 段高水柱余白・小型水槽の回遊余白を満たす上限倍率を返す。
     * 大型水槽（{@code minSpan >= 3} または {@code spanY >= 2 && maxSpan >= 3}、例: 4x2x3 / 3x2x2）では
     * 全 8 魚種が 1.0x 原寸大となる。
     */
    public static float resolveScale(FishSizeData data, FishSpecies species, int spanX, int spanY, int spanZ) {
        float wild = Math.max(0.55F, Math.min(MAX_SCALE, data.size()));
        int minSpan = Math.min(spanX, spanZ);
        int maxSpan = Math.max(spanX, spanZ);
        float maxHalfExtent = Math.max(0.10F, (minSpan * 0.5F) - WALL_MARGIN);
        float diagRadius = (float) Math.hypot(halfLength(species), halfWidth(species));
        float maxAllowed = maxHalfExtent / diagRadius;
        if (spanY == 1) {
            float bodySpan = Math.max(0.0F, topExtent(species)) + bottomExtent(species);
            if (bodySpan > 0.0F) {
                maxAllowed = Math.min(maxAllowed, 0.48F / bodySpan);
            }
        }
        boolean largeTank = (minSpan >= 3) || (spanY >= 2 && maxSpan >= 3);
        if (!largeTank) {
            float halfLen = halfLength(species);
            if (spanY == 1 && maxSpan <= 2) {
                maxAllowed = Math.min(maxAllowed, 0.42F / halfLen);
            } else if (spanY == 2 && maxSpan <= 2) {
                maxAllowed = Math.min(maxAllowed, 0.56F / halfLen);
            }
        }
        return Math.max(MIN_SCALE, Math.min(wild, maxAllowed));
    }

    /**
     * クラスター水域全体を使った滑らかな楕円・往復遊泳姿勢を算出する。
     * GeckoLib 魚モデルはローカル {@code -Z} が頭側のため、速度ベクトル {@code (vx, vz)} に対し
     * {@code atan2(-vx, -vz)} で常に頭を進行方向へ向け、最後に射影バウンディングで厳密クランプする。
     */
    public static SwimPose computePose(int index, int total, double timeTicks,
                                       FishSpecies species, FishSizeData data,
                                       BlockPos origin, List<BlockPos> waterCells) {
        Bounds bounds = swimBoundsOfPositions(waterCells);
        // 水の指定が無い既存呼び出しは、その水域の最上段の標準水面上限（セル上端 + 0.89）を水面とみなす。
        double defaultSurfaceWorldY = bounds.maxY() + FishTankWaterLayout.TOP_WATER_CAP_Y;
        return computePose(index, total, timeTicks, species, data, origin, bounds, defaultSurfaceWorldY);
    }

    /**
     * 現在の水面（ワールド Y）を渡して、魚が水面上へ飛び出さないよう背びれを水面下に収める。
     * 水位が低い時は背びれを水面下に優先して収め、底砂へのめり込みは最小限にする。
     */
    public static SwimPose computePose(int index, int total, double timeTicks,
                                       FishSpecies species, FishSizeData data,
                                       BlockPos origin, Bounds bounds, double waterSurfaceWorldY) {
        int spanX = bounds.spanX();
        int spanY = bounds.spanY();
        int spanZ = bounds.spanZ();
        float scale = resolveScale(data, species, spanX, spanY, spanZ);
        double sandFloorLocalY = (bounds.minY() - origin.getY()) + FishTankWaterLayout.SAND_TOP_Y;
        double waterTopLocalY = Math.min(bounds.maxY() + 1 - CEILING_MARGIN,
                waterSurfaceWorldY - WATER_SURFACE_MARGIN) - origin.getY();
        double availableDepth = Math.max(0.02D, waterTopLocalY - sandFloorLocalY);
        double bodyHeight = (Math.max(0.0F, topExtent(species)) + bottomExtent(species)) * (double) scale;
        if (Double.isFinite(availableDepth) && bodyHeight > availableDepth) {
            scale = (float) Math.max(0.04D, scale * (availableDepth / bodyHeight));
        }

        double halfLen = halfLength(species) * scale;
        double halfWid = halfWidth(species) * scale;

        // 旋回中も頭・尾がガラスへ近づきすぎない厳密な軌道安全余白（halfLen * 1.05 + WALL_MARGIN）
        double clearX = (halfLen * 1.05D) + WALL_MARGIN;
        double clearZ = (halfLen * 1.05D) + WALL_MARGIN;

        double rx = Math.max(0.0D, (spanX * 0.5D) - clearX);
        double rz = Math.max(0.0D, (spanZ * 0.5D) - clearZ);

        int safeTotal = Math.max(1, total);
        boolean compactTank = (spanY == 1) || (Math.min(spanX, spanZ) <= 2);
        double laneScale;
        double dir;
        double speed;
        double phase;
        if (compactTank) {
            laneScale = 0.82D + 0.14D * ((index % 3) / 2.0D);
            dir = 1.0D;
            speed = 0.024D;
            phase = (timeTicks * speed) + (2.0D * Math.PI * index / safeTotal);
        } else {
            laneScale = 0.74D + 0.26D * ((index % 3) / 2.0D);
            dir = (index % 2 == 0) ? 1.0D : -1.0D;
            speed = 0.024D + (index % 4) * 0.004D;
            phase = (timeTicks * speed * dir) + (index * 2.3999632D);
        }
        double effRx = rx * laneScale;
        double effRz = rz * laneScale;

        double cx = ((bounds.minX() + bounds.maxX() + 1) * 0.5D) - origin.getX();
        double cz = ((bounds.minZ() + bounds.maxZ() + 1) * 0.5D) - origin.getZ();

        double x;
        double z;
        double vx;
        double vz;
        if (effRx >= 0.04D && effRz >= 0.04D) {
            // 連結 2D 水槽：クラスター全域を滑らかな楕円周回
            x = cx + effRx * Math.cos(phase);
            z = cz + effRz * Math.sin(phase);
            vx = -effRx * Math.sin(phase) * dir;
            vz = effRz * Math.cos(phase) * dir;
        } else if (effRx >= 0.04D) {
            // 長辺 X 沿いの細長い楕円（例: 3x1x2 の原寸マグロ・3x1x1 の連結水槽）
            double turnZ = Math.min(0.08D, Math.max(0.02D, (spanZ * 0.5D) - halfWid - WALL_MARGIN));
            x = cx + effRx * Math.cos(phase);
            z = cz + turnZ * Math.sin(phase);
            vx = -effRx * Math.sin(phase) * dir;
            vz = turnZ * Math.cos(phase) * dir;
        } else if (effRz >= 0.04D) {
            // 長辺 Z 沿いの細長い楕円（例: 2x1x3 の原寸マグロ・1x1x3 の連結水槽）
            double turnX = Math.min(0.08D, Math.max(0.02D, (spanX * 0.5D) - halfWid - WALL_MARGIN));
            x = cx + turnX * Math.cos(phase);
            z = cz + effRz * Math.sin(phase);
            vx = -turnX * Math.sin(phase) * dir;
            vz = effRz * Math.cos(phase) * dir;
        } else {
            // 1x1 単独水槽：中央付近でゆったり旋回
            double hoverR = Math.min(0.03D, Math.max(0.0D, (Math.min(spanX, spanZ) * 0.5D) - halfLen - WALL_MARGIN));
            x = cx + hoverR * Math.cos(phase);
            z = cz + hoverR * Math.sin(phase);
            vx = -Math.sin(phase) * dir;
            vz = Math.cos(phase) * dir;
        }

        float yaw = (float) Math.atan2(-vx, -vz);

        // 最終厳密クランプ：任意の yaw での射影半径 (extX, extZ) がガラス内壁 WALL_MARGIN の内側へ 1px もはみ出さない
        double sinY = Math.abs(Math.sin(yaw));
        double cosY = Math.abs(Math.cos(yaw));
        double extX = (halfLen * sinY) + (halfWid * cosY);
        double extZ = (halfLen * cosY) + (halfWid * sinY);
        double minSafeX = (bounds.minX() - origin.getX()) + WALL_MARGIN + extX;
        double maxSafeX = (bounds.maxX() + 1 - origin.getX()) - WALL_MARGIN - extX;
        double minSafeZ = (bounds.minZ() - origin.getZ()) + WALL_MARGIN + extZ;
        double maxSafeZ = (bounds.maxZ() + 1 - origin.getZ()) - WALL_MARGIN - extZ;
        x = (minSafeX <= maxSafeX) ? Math.max(minSafeX, Math.min(maxSafeX, x)) : cx;
        z = (minSafeZ <= maxSafeZ) ? Math.max(minSafeZ, Math.min(maxSafeZ, z)) : cz;

        // 垂直安全帯：底砂・3D川石（0.16）へのめり込みゼロ、かつ背びれが現水位の水面を突き破らない
        double yMin = (bounds.minY() - origin.getY()) + FLOOR_MIN_Y;
        double singleTierMax = (topExtent(species) >= 0.30F) ? Y_MAX_TALL_FIN_OFFSET : Y_MAX_SLIM_OFFSET;
        double oldMax = (bounds.maxY() - origin.getY())
                + (spanY >= 2 ? Y_MAX_MULTI_TIER_OFFSET : singleTierMax);
        double topOffset = topExtent(species) * (double) scale;
        double bottomOffset = bottomExtent(species) * (double) scale;
        double surfaceMax = waterTopLocalY - topOffset;
        double yMax = Math.min(oldMax, surfaceMax);
        double minSafeBodyY = sandFloorLocalY + bottomOffset;
        double laneY = (index + 0.5D) / safeTotal;
        double y;
        if (yMax >= yMin) {
            double frac = spanY >= 2 ? (0.12D + 0.76D * laneY) : (0.20D + 0.60D * laneY);
            double baseY = yMin + (yMax - yMin) * frac;
            double bobAmp = Math.min(spanY >= 2 ? 0.07D : 0.045D,
                    (yMax - yMin) * (spanY >= 2 ? 0.22D : 0.25D));
            double bob = Math.sin(timeTicks * 0.032D + index * 1.7D) * bobAmp;
            y = Math.max(yMin, Math.min(yMax, baseY + bob));
        } else if (surfaceMax >= minSafeBodyY) {
            y = 0.5D * (minSafeBodyY + surfaceMax);
        } else {
            y = minSafeBodyY;
        }
        double cellMax = bounds.maxY() + 1 - origin.getY();
        y = Math.min(cellMax, y);

        return new SwimPose(x, y, z, yaw, scale);
    }
}
