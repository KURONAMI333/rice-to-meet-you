package com.kuronami.ricetomeetyou.client;

/** 調理台の描画位置。副作用を持たせず GameTest から確かめられるように純粋な計算だけを置く。 */
public final class PrepTableRenderMath {

    /** まな板の上面。立体モデルの底面（y=0）をここに置く。 */
    public static final double SURFACE_Y = 1.0D;

    /** 材料一・材料二・道具の平たい絵と同じ升目。 */
    public static final Cell MATERIAL = new Cell(0.5D, 0.625D);
    public static final Cell SECOND = new Cell(0.5D, 0.875D);
    public static final Cell TOOL = new Cell(0.5D, 0.125D);

    private PrepTableRenderMath() {
    }

    public record Cell(double x, double z) {
    }

    public record Placement(double x, double y, double z) {
    }

    /** モデルの中心 (0.5, 0.5) を升目に合わせ、底面を面に置く時の平行移動。 */
    public static Placement placedOrigin(Cell cell) {
        return new Placement(cell.x() - 0.5D, SURFACE_Y, cell.z() - 0.5D);
    }
}
