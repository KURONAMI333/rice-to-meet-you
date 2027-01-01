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
     * 皿・寿司下駄の少量盛り（1〜4品）は均等対称に美しく並べ、1品のみの器も中央へ据える。
     */
    public float[] renderPosition(int cell, int totalItems) {
        return renderPosition(cell, 0, totalItems);
    }

    /** 器の有効セル集合内で昇順 {@code ordinal} 番目（総数 {@code totalItems}）の描画位置。 */
    public float[] renderPosition(int cell, int ordinal, int totalItems) {
        if (isStacking()) {
            return stackCell(cell);
        }
        if (totalItems <= 1) {
            return shape.center();
        }
        if ("plate".equals(this.id) && ordinal >= 0 && ordinal < totalItems) {
            if (totalItems == 2) {
                float x = ordinal == 0 ? 6.0F / 16.0F : 10.0F / 16.0F;
                return new float[]{x, 8.0F / 16.0F};
            }
            if (totalItems == 3) {
                float x = (4.8F + ordinal * 3.2F) / 16.0F;
                return new float[]{x, 8.0F / 16.0F};
            }
            if (totalItems == 4) {
                float x = (ordinal % 2 == 0) ? 6.0F / 16.0F : 10.0F / 16.0F;
                float z = (ordinal / 2 == 0) ? 6.4F / 16.0F : 9.6F / 16.0F;
                return new float[]{x, z};
            }
        }
        if ("sushi_geta".equals(this.id) && totalItems == 2 && ordinal >= 0 && ordinal < 2) {
            float x = ordinal == 0 ? 5.8F / 16.0F : 10.2F / 16.0F;
            return new float[]{x, 8.0F / 16.0F};
        }
        return shape.cell(cell, columns, rows);
    }

    /** 積み物の升目。下の段から埋まり、段ごとに中央へ寄せてピラミッド状に積む。3つ目は serveY からの持ち上げ分。 */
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
        double centerX = (shape.serveMinX() + shape.serveMaxX()) / 2.0D;
        double centerZ = (shape.serveMinZ() + shape.serveMaxZ()) / 2.0D;
        int baseCols = Math.max(1, (int) Math.ceil(Math.sqrt(tiers.get(0))));
        double span = Math.min(shape.serveMaxX() - shape.serveMinX(), shape.serveMaxZ() - shape.serveMinZ());
        double step = Math.min(2.6D, span / baseCols);
        double x = centerX + (column - (tierColumns - 1) / 2.0D) * step;
        double z = centerZ + (row - (tierRows - 1) / 2.0D) * step;
        return new float[]{(float) (x / 16.0D), (float) (z / 16.0D), (float) (tier * (2.0D / 16.0D))};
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
