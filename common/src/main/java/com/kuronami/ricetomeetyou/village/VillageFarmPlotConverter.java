package com.kuronami.ricetomeetyou.village;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 村の畑パッチ（連続したバニラ作物区画）を約 30% の確率で和食作物へ変換する純粋ロジック。
 *
 * <p>バニラ構造物（NBT / jigsaw pool）を一切書き換えず、バニラ4作物
 * （wheat / carrots / potatoes / beetroots）のみを対象とするため、バニラや他村MODの
 * 独自作物・建築と競合しない。1つの連続した畑区画は同じ1種類の作物へ揃える。
 */
public final class VillageFarmPlotConverter {

    /** 変換確率（%）。残り約 70% はバニラ作物のまま残す。 */
    public static final int CONVERSION_PERCENT = 30;

    public enum BiomeClimate {
        COLD,
        TEMPERATE,
        WARM;

        public static BiomeClimate fromBaseTemperature(float temp) {
            if (temp < 0.35F) {
                return COLD;
            }
            if (temp >= 0.95F) {
                return WARM;
            }
            return TEMPERATE;
        }
    }

    public record PlotCrop(int x, int y, int z, int age, int maxAge, boolean nearWater) {
    }

    public record CropPlot(List<PlotCrop> cells, int minX, int minY, int minZ,
                           int centerX, int centerY, int centerZ, boolean allNearWater) {
    }

    private static final List<String> COLD_CROPS = List.of(
            "daikon", "buckwheat", "scallion", "cabbage", "garlic");

    private static final List<String> TEMPERATE_CROPS = List.of(
            "onion", "scallion", "soybean", "daikon", "cabbage",
            "glutinous_rice", "adzuki", "tea", "strawberry");

    private static final List<String> WARM_CROPS = List.of(
            "chili", "adzuki", "ginger", "soybean", "onion");

    private static final int[][] CARDINAL = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

    private VillageFarmPlotConverter() {
    }

    /**
     * 同じ Y 段で 4 近傍に接する作物セル同士を 1 つの畑区画へまとめる。
     */
    public static List<CropPlot> groupPlots(List<PlotCrop> crops) {
        if (crops == null || crops.isEmpty()) {
            return List.of();
        }
        Map<Long, PlotCrop> byKey = new HashMap<>(crops.size() * 2);
        for (PlotCrop c : crops) {
            byKey.put(packPos(c.x(), c.y(), c.z()), c);
        }
        List<CropPlot> plots = new ArrayList<>();
        ArrayDeque<PlotCrop> queue = new ArrayDeque<>();
        for (PlotCrop start : crops) {
            long startKey = packPos(start.x(), start.y(), start.z());
            if (!byKey.containsKey(startKey)) {
                continue;
            }
            List<PlotCrop> cells = new ArrayList<>();
            byKey.remove(startKey);
            queue.add(start);
            int minX = start.x();
            int minY = start.y();
            int minZ = start.z();
            long sumX = 0;
            long sumY = 0;
            long sumZ = 0;
            boolean allWater = true;
            while (!queue.isEmpty()) {
                PlotCrop cur = queue.poll();
                cells.add(cur);
                if (cur.x() < minX) minX = cur.x();
                if (cur.y() < minY) minY = cur.y();
                if (cur.z() < minZ) minZ = cur.z();
                sumX += cur.x();
                sumY += cur.y();
                sumZ += cur.z();
                if (!cur.nearWater()) allWater = false;
                for (int[] d : CARDINAL) {
                    long nk = packPos(cur.x() + d[0], cur.y(), cur.z() + d[1]);
                    PlotCrop next = byKey.remove(nk);
                    if (next != null) {
                        queue.add(next);
                    }
                }
            }
            int n = cells.size();
            plots.add(new CropPlot(
                    cells, minX, minY, minZ,
                    (int) (sumX / n), (int) (sumY / n), (int) (sumZ / n),
                    allWater));
        }
        plots.sort(Comparator.comparingInt(CropPlot::minY)
                .thenComparingInt(CropPlot::minX)
                .thenComparingInt(CropPlot::minZ));
        return plots;
    }

    /**
     * 畑区画を変換対象にするかを決定論的に判定する（約 30%）。
     */
    public static boolean shouldConvertPlot(long worldSeed, int minX, int minY, int minZ) {
        long h = mixHash(worldSeed, minX, minY, minZ, 0x51A7F3C29B104E7DL);
        int bucket = (int) Long.remainderUnsigned(h, 100L);
        return bucket < CONVERSION_PERCENT;
    }

    /**
     * 変換対象の畑区画に対して気候・水路隣接に応じた和食作物 ID を 1 つ選ぶ。
     * {@code allNearWater} が true（区画内の全セルが水に隣接）のときだけ稲（rice）を候補に含める。
     */
    public static String pickCropForPlot(long worldSeed, int minX, int minY, int minZ,
                                         BiomeClimate climate, boolean allNearWater) {
        long h = mixHash(worldSeed, minX, minY, minZ, 0x2F9E4A7C6D38B153L);
        if (allNearWater && climate != BiomeClimate.COLD) {
            int waterRoll = (int) Long.remainderUnsigned(h, 100L);
            if (waterRoll < 40) {
                return "rice";
            }
            h = mixHash(h, minX, minY, minZ, 0x7C15D9E3A4B82061L);
        }
        List<String> pool = switch (climate) {
            case COLD -> COLD_CROPS;
            case WARM -> WARM_CROPS;
            case TEMPERATE -> TEMPERATE_CROPS;
        };
        int idx = (int) Long.remainderUnsigned(h, pool.size());
        return pool.get(idx);
    }

    /**
     * バニラ作物の成長段階を変換先作物の maxAge へ比例写像する。
     */
    public static int mapAge(int vanillaAge, int vanillaMaxAge, int targetMaxAge) {
        if (targetMaxAge <= 0) {
            return 0;
        }
        if (vanillaMaxAge <= 0) {
            return Math.min(vanillaAge, targetMaxAge);
        }
        int clamped = Math.max(0, Math.min(vanillaMaxAge, vanillaAge));
        return Math.round((float) clamped * targetMaxAge / (float) vanillaMaxAge);
    }

    private static long packPos(int x, int y, int z) {
        return (((long) x & 0x3FFFFFFL) << 38)
                | (((long) z & 0x3FFFFFFL) << 12)
                | ((long) y & 0xFFFL);
    }

    private static long mixHash(long seed, int x, int y, int z, long salt) {
        long h = seed ^ salt;
        h ^= (long) x * 0x9E3779B97F4A7C15L;
        h = Long.rotateLeft(h, 27) * 0xBF58476D1CE4E5B9L;
        h ^= (long) z * 0x94D049BB133111EBL;
        h = Long.rotateLeft(h, 31) * 0x94D049BB133111EBL;
        h ^= (long) y * 0xD6E8FEB86659FD93L;
        h ^= (h >>> 30);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 27);
        h *= 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }
}
