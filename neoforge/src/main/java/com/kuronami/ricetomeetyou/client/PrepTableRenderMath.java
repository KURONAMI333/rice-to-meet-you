package com.kuronami.ricetomeetyou.client;

/** 調理台の描画位置。副作用を持たせず GameTest から確かめられるように純粋な計算だけを置く。 */
public final class PrepTableRenderMath {

    /** まな板の上面。立体モデルの底面（y=0）をここに置く。 */
    public static final double SURFACE_Y = 1.0D;

    /** 材料一・材料二・道具の平たい絵と同じ升目。 */
    public static final Cell MATERIAL = new Cell(0.5D, 0.625D);
    public static final Cell SECOND = new Cell(0.5D, 0.875D);
    public static final Cell TOOL = new Cell(0.5D, 0.125D);

    /** 立体モデルの外形。16 単位で幅 6（中心から 3）と見積もる（代表5品は幅 3〜6、丸の鮪だけ 8）。 */
    public static final double MODEL_HALF_WIDTH = 3.0D / 16.0D;

    /**
     * 立体材料の倍率と升目。平たい絵の分岐には使わない。
     * 1 倍に置き、モデルの 1 単位 = 1 画素をブロックと参考MOD（卓上に材料を 1 倍で置く）の画素に揃える。
     * 幅 6 のモデルは 0.375 ブロックで、材料一と材料二を左右に 0.44 離して並べても重ならない。
     */
    public static final double PLACED_SCALE = 1.0D;
    public static final Cell PLACED_CENTER = new Cell(0.5D, 0.5D);
    public static final Cell PLACED_MATERIAL = new Cell(0.28D, 0.5D);
    public static final Cell PLACED_SECOND = new Cell(0.72D, 0.5D);

    private PrepTableRenderMath() {
    }

    public record Cell(double x, double z) {
    }

    public record Placement(double x, double y, double z, double scale) {
    }

    /** 平たい絵と同じ位置に底面を置く（倍率 1）。 */
    public static Placement placedOrigin(Cell cell) {
        return placedOrigin(cell, 1.0D);
    }

    /**
     * モデルの中心下 (8, 0, 8) を軸に scale 倍して升目へ置く。
     * x/z の平行移動を 0.5*scale だけ引くので、拡大後もモデルの中心は升目に合い、
     * y は原点（底面）から伸びるため上面の高さは変わらない。
     */
    public static Placement placedOrigin(Cell cell, double scale) {
        return new Placement(cell.x() - 0.5D * scale, SURFACE_Y, cell.z() - 0.5D * scale, scale);
    }
}
