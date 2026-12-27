package com.kuronami.ricetomeetyou.serving;

import java.util.List;
import java.util.Objects;

public record VesselDefinition(String id, int capacity, int columns, int rows,
                               List<String> shadow, String dishId, List<String> menu,
                               VesselShape shape, String acceptedItem, List<Integer> tiers) {

    public VesselDefinition(String id, int capacity, int columns, int rows,
                            List<String> shadow, String dishId, VesselShape shape) {
        this(id, capacity, columns, rows, shadow, dishId, List.of(), shape);
    }

    public VesselDefinition(String id, int capacity, int columns, int rows,
                            List<String> shadow, String dishId, List<String> menu, VesselShape shape) {
        this(id, capacity, columns, rows, shadow, dishId, menu, shape, "", List.of());
    }

    public VesselDefinition(String id, int capacity, int columns, int rows,
                            List<String> shadow, String dishId) {
        this(id, capacity, columns, rows, shadow, dishId, List.of(), VesselShape.full());
    }

    public VesselDefinition {
        shadow = List.copyOf(shadow);
        menu = Objects.requireNonNull(menu);
        shape = Objects.requireNonNull(shape);
        acceptedItem = acceptedItem == null ? "" : acceptedItem;
        tiers = List.copyOf(tiers);
    }

    public boolean acceptsItem(String itemId) {
        if (itemId == null || itemId.isEmpty()) {
            return false;
        }
        if (!acceptedItem.isEmpty()) {
            return acceptedItem.equals(itemId);
        }
        if (VesselCatalog.byId(this.id) != null) {
            return VesselCatalog.acceptsItem(this.id, itemId);
        }
        return true;
    }

    public boolean isStacking() {
        return !tiers.isEmpty();
    }

    /**
     * 料理1品の描画位置（ブロック内 x, z、積み物は第3要素に持ち上げ分）。
     * 皿のように列・行とも偶数で中央セルが存在しない器に料理が1品だけ載っている時は、
     * 縁へ偏って飛び出さないよう載せる面の中央へ据える。
     */
    public float[] renderPosition(int cell, int totalItems) {
        if (isStacking()) {
            return stackCell(cell);
        }
        if (totalItems == 1 && (columns % 2 == 0) && (rows % 2 == 0)) {
            return shape.center();
        }
        return shape.cell(cell, columns, rows);
    }

    /** 積み物の升目。下の段から埋まり、段ごとに中央へ寄せて高さを変える。3つ目は器の盛る高さ（serveY）からの持ち上げ分で、描く側が serveY を足す。 */
    public float[] stackCell(int cell) {
        if (!isStacking()) {
            return shape.cell(cell, columns, rows);
        }
        int tier = 0;
        int local = cell;
        for (int i = 0; i < tiers.size(); i++) {
            if (local < tiers.get(i)) {
                tier = i;
                break;
            }
            local -= tiers.get(i);
        }
        int size = tiers.get(tier);
        int tierColumns = (int) Math.ceil(Math.sqrt(size));
        int tierRows = (int) Math.ceil((double) size / tierColumns);
        int column = local % tierColumns;
        int row = local / tierColumns;
        double x = lerp(shape.serveMinX(), shape.serveMaxX(), tierColumns, column);
        double z = lerp(shape.serveMinZ(), shape.serveMaxZ(), tierRows, row);
        return new float[]{(float) (x / 16.0D), (float) (z / 16.0D), (float) (tier * 0.22D)};
    }

    public int tierOf(int cell) {
        int tier = 0;
        int rest = cell;
        for (int i = 0; i < tiers.size(); i++) {
            if (rest < tiers.get(i)) {
                return tier + i;
            }
            rest -= tiers.get(i);
        }
        return Math.max(0, tiers.size() - 1);
    }

    private static double lerp(double min, double max, int count, int index) {
        return count == 1 ? (min + max) / 2.0D : min + (max - min) * index / (count - 1);
    }

    public PlacementGrid grid() {
        return new PlacementGrid(this.columns, this.rows, this.capacity);
    }
}
