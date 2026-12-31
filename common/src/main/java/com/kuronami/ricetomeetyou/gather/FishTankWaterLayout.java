package com.kuronami.ricetomeetyou.gather;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;

/**
 * 連結生け簀クラスターの共有水量（1 ブロック = 1000mB）から、
 * 底の砂床から上段へ重力順に満ちる 3D 水体の各セル高さを求める。
 */
public final class FishTankWaterLayout {

    public static final int MB_PER_BLOCK = 1000;
    /** 底砂の上面。最下段セルの水はこの高さから始まる。 */
    public static final float SAND_TOP_Y = 0.125F;
    /** 最上段セルの水面上限（セル上端 1.0 の手前で止める）。 */
    public static final float TOP_WATER_CAP_Y = 0.89F;
    /** これ以下の厚みは描かない・泳げる水とみなさない。 */
    public static final float MIN_VISIBLE_THICKNESS = 0.03F;
    /** 広い水槽に少量の水がある時でも底砂上に確保する最小見かけ水深（1ブロック基準）。 */
    public static final float MIN_BOTTOM_WATER_DEPTH = 0.15F;
    /** 表示水位の補間時定数（秒。排水後 0.45 秒以内で水面が消える軽快な応答）。 */
    public static final float DISPLAY_SMOOTHING_SECONDS = 0.08F;
    /** 目標水量との差がこの値（mB、1 ブロック比 0.5%）以下なら即スナップする。 */
    public static final float DISPLAY_SNAP_EPSILON_MB = 5.0F;

    private FishTankWaterLayout() {
    }

    /** 1 セル分の水体。yMin / yMax はセル内ローカル高さ（0..1）。 */
    public record CellWater(BlockPos pos, float yMin, float yMax) {
        public float thickness() {
            return Math.max(0.0F, this.yMax - this.yMin);
        }

        public boolean hasWater() {
            return thickness() >= MIN_VISIBLE_THICKNESS;
        }
    }

    /** クラスター全体の水量と、各セルの水体・水面のワールド Y。 */
    public record WaterVolume(int waterMb, int capacityMb, double surfaceWorldY, List<CellWater> cells,
                              Map<BlockPos, CellWater> byPos) {
        public boolean hasWater() {
            return this.waterMb > 0 && !this.cells.isEmpty();
        }

        public List<BlockPos> swimmableCells() {
            List<BlockPos> result = new ArrayList<>();
            for (CellWater cell : this.cells) {
                if (cell.hasWater()) {
                    result.add(cell.pos());
                }
            }
            return result;
        }
    }

    /** クラスターの全セルと合計水量から、重力順（下段優先・同段は均等）の水体を計算する。 */
    public static WaterVolume compute(List<BlockPos> positions, float waterMb) {
        return compute(positions, null, null, waterMb);
    }

    public static WaterVolume compute(List<BlockPos> positions, Set<BlockPos> hasDown, Set<BlockPos> hasUp,
                                      float waterMb) {
        if (positions == null || positions.isEmpty()) {
            return new WaterVolume(0, 0, 0.0D, List.of(), Collections.emptyMap());
        }
        List<BlockPos> unique = dedupe(positions);
        Set<BlockPos> members = new HashSet<>(unique);
        int capacity = unique.size() * MB_PER_BLOCK;
        int clamped = (int) Math.max(0.0F, Math.min(capacity, waterMb));

        unique.sort((a, b) -> {
            if (a.getY() != b.getY()) return Integer.compare(a.getY(), b.getY());
            if (a.getZ() != b.getZ()) return Integer.compare(a.getZ(), b.getZ());
            return Integer.compare(a.getX(), b.getX());
        });
        Map<Integer, List<BlockPos>> layers = new LinkedHashMap<>();
        for (BlockPos pos : unique) {
            layers.computeIfAbsent(pos.getY(), key -> new ArrayList<>()).add(pos);
        }

        List<CellWater> result = new ArrayList<>(unique.size());
        Map<BlockPos, CellWater> byPos = new LinkedHashMap<>();
        int remaining = clamped;
        float surface = Float.NEGATIVE_INFINITY;
        for (List<BlockPos> layer : layers.values()) {
            int layerCapacity = layer.size() * MB_PER_BLOCK;
            float fill = layerCapacity <= 0 ? 0.0F
                    : Math.min(1.0F, (float) remaining / (float) layerCapacity);
            remaining -= Math.min(remaining, layerCapacity);
            for (BlockPos pos : layer) {
                boolean openBelow = hasDown != null ? hasDown.contains(pos) : members.contains(pos.below());
                boolean openAbove = hasUp != null ? hasUp.contains(pos) : members.contains(pos.above());
                float bottom = openBelow ? 0.0F : SAND_TOP_Y;
                float topLimit = openAbove ? 1.0F : TOP_WATER_CAP_Y;
                float space = Math.max(0.0F, topLimit - bottom);
                float height = fill <= 0.0F ? 0.0F
                        : (!openBelow ? Math.min(space, Math.max(MIN_BOTTOM_WATER_DEPTH, space * fill))
                                : space * fill);
                float top = bottom + height;
                CellWater cell = new CellWater(pos, bottom, top);
                result.add(cell);
                byPos.put(pos, cell);
                if (fill > 0.0F) {
                    surface = Math.max(surface, pos.getY() + top);
                }
            }
        }
        double surfaceWorldY = surface > Float.NEGATIVE_INFINITY ? surface : 0.0D;
        return new WaterVolume(clamped, capacity, surfaceWorldY, List.copyOf(result),
                Collections.unmodifiableMap(byPos));
    }

    /** 表示用の水位を滑らかに目標へ寄せる。deltaSeconds は前フレームからの経過秒。 */
    public static float stepDisplayWater(float displayedMb, float targetMb, float deltaSeconds) {
        if (!Float.isFinite(displayedMb)) {
            return targetMb;
        }
        float delta = targetMb - displayedMb;
        if (Math.abs(delta) <= DISPLAY_SNAP_EPSILON_MB) {
            return targetMb;
        }
        float step = Math.max(0.0F, deltaSeconds);
        float factor = 1.0F - (float) Math.exp(-step / DISPLAY_SMOOTHING_SECONDS);
        float next = displayedMb + (delta * factor);
        return Math.abs(targetMb - next) <= DISPLAY_SNAP_EPSILON_MB ? targetMb : next;
    }

    /** 現在の水量で実際に水があるセル（魚が泳げる水柱）。 */
    public static List<BlockPos> swimmableWaterCells(WaterVolume volume) {
        return volume.swimmableCells();
    }

    public static List<BlockPos> swimmableWaterCells(List<BlockPos> cells, double waterMb) {
        return compute(cells, null, null, (float) waterMb).swimmableCells();
    }

    /** 指定範囲内にある水の最も高いワールド Y。範囲内に水が無ければ全体の水面を返す。 */
    public static float maxWaterYInBounds(WaterVolume volume, FishTankSwimLayout.Bounds bounds) {
        float best = Float.NEGATIVE_INFINITY;
        for (CellWater cell : volume.cells()) {
            if (!cell.hasWater()) {
                continue;
            }
            BlockPos pos = cell.pos();
            if (pos.getX() < bounds.minX() || pos.getX() > bounds.maxX()
                    || pos.getY() < bounds.minY() || pos.getY() > bounds.maxY()
                    || pos.getZ() < bounds.minZ() || pos.getZ() > bounds.maxZ()) {
                continue;
            }
            best = Math.max(best, pos.getY() + cell.yMax());
        }
        return best > Float.NEGATIVE_INFINITY ? best : (float) volume.surfaceWorldY();
    }

    public static double maxWaterYInBounds(List<BlockPos> cells, double waterMb,
                                           int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        WaterVolume volume = compute(cells, null, null, (float) waterMb);
        return maxWaterYInBounds(volume, new FishTankSwimLayout.Bounds(minX, maxX, minY, maxY, minZ, maxZ));
    }

    public static double maxWaterYInBounds(List<BlockPos> cells, double waterMb,
                                           FishTankSwimLayout.Bounds bounds) {
        return maxWaterYInBounds(cells, waterMb, bounds.minX(), bounds.maxX(), bounds.minY(), bounds.maxY(),
                bounds.minZ(), bounds.maxZ());
    }

    private static List<BlockPos> dedupe(List<BlockPos> cells) {
        List<BlockPos> unique = new ArrayList<>(cells.size());
        Set<BlockPos> seen = new HashSet<>();
        for (BlockPos pos : cells) {
            if (pos != null && seen.add(pos.immutable())) {
                unique.add(pos.immutable());
            }
        }
        return unique;
    }
}
