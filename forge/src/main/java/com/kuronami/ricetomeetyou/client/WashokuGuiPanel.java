package com.kuronami.ricetomeetyou.client;

//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
*///?} else {
import com.kuronami.ricetomeetyou.compat.RL;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
//?}

/**
 * 和風GUIテクスチャ（{@code textures/gui/washoku_panel.png} 64x64）の9-slice描画。
 * パネル本体 (0,0)-(48,48) は四隅12x12、辺と中央は24px単位でタイル繰り返しし、
 * 引き伸ばしでドットが粗くならないようにする。
 * 選択ハイライト (0,48)-(16,64) は四隅3x3、中央10x10は透明。
 * 区切り線 (16,48)-(48,50) は幅32・高さ2を横方向にタイル繰り返しする。
 */
public final class WashokuGuiPanel {

    private static final int TEX_SIZE = 64;
    //? if >=26.1 {
    /*private static final Identifier TEX =
            Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/gui/washoku_panel.png");
    *///?} else {
    private static final ResourceLocation TEX = RL.of("rice_to_meet_you", "textures/gui/washoku_panel.png");
    //?}

    private static final int PANEL_C = 12;
    private static final int PANEL_TILE = 24;
    private static final int PANEL_EDGE_SRC = 12;
    private static final int PANEL_FAR_SRC = 36;

    private static final int SEL_C = 3;
    private static final int SEL_TILE = 10;
    private static final int SEL_SRC_Y = 48;
    private static final int SEL_FAR_SRC = 13;

    private static final int DIV_SRC_X = 16;
    private static final int DIV_SRC_Y = 48;
    private static final int DIV_TILE = 32;
    private static final int DIV_H = 2;

    private WashokuGuiPanel() {
    }

    //? if >=26.1 {
    /*public static void drawPanel(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
    *///?} else {
    public static void drawPanel(GuiGraphics graphics, int x, int y, int w, int h) {
    //?}
        if (w <= 0 || h <= 0) {
            return;
        }
        int c = PANEL_C;
        blit(graphics, x, y, 0, 0, c, c, c, c);
        blit(graphics, x + w - c, y, PANEL_FAR_SRC, 0, c, c, c, c);
        blit(graphics, x, y + h - c, 0, PANEL_FAR_SRC, c, c, c, c);
        blit(graphics, x + w - c, y + h - c, PANEL_FAR_SRC, PANEL_FAR_SRC, c, c, c, c);
        tileRow(graphics, x + c, y, w - 2 * c, PANEL_TILE, PANEL_EDGE_SRC, 0, PANEL_C);
        tileRow(graphics, x + c, y + h - c, w - 2 * c, PANEL_TILE, PANEL_EDGE_SRC, PANEL_FAR_SRC, PANEL_C);
        tileCol(graphics, x, y + c, h - 2 * c, PANEL_TILE, 0, PANEL_EDGE_SRC, PANEL_C);
        tileCol(graphics, x + w - c, y + c, h - 2 * c, PANEL_TILE, PANEL_FAR_SRC, PANEL_EDGE_SRC, PANEL_C);
        for (int cy = y + c; cy < y + h - c; cy += PANEL_TILE) {
            for (int cx = x + c; cx < x + w - c; cx += PANEL_TILE) {
                int cw = Math.min(PANEL_TILE, x + w - c - cx);
                int ch = Math.min(PANEL_TILE, y + h - c - cy);
                blit(graphics, cx, cy, PANEL_EDGE_SRC, PANEL_EDGE_SRC, cw, ch, cw, ch);
            }
        }
    }

    //? if >=26.1 {
    /*public static void drawDivider(GuiGraphicsExtractor graphics, int x, int y, int w) {
    *///?} else {
    public static void drawDivider(GuiGraphics graphics, int x, int y, int w) {
    //?}
        tileRow(graphics, x, y, w, DIV_TILE, DIV_SRC_X, DIV_SRC_Y, DIV_H);
    }

    //? if >=26.1 {
    /*public static void drawSelectionBox(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
    *///?} else {
    public static void drawSelectionBox(GuiGraphics graphics, int x, int y, int w, int h) {
    //?}
        if (w <= 0 || h <= 0) {
            return;
        }
        int c = SEL_C;
        blit(graphics, x, y, 0, SEL_SRC_Y, c, c, c, c);
        blit(graphics, x + w - c, y, SEL_FAR_SRC, SEL_SRC_Y, c, c, c, c);
        blit(graphics, x, y + h - c, 0, SEL_SRC_Y + SEL_FAR_SRC, c, c, c, c);
        blit(graphics, x + w - c, y + h - c, SEL_FAR_SRC, SEL_SRC_Y + SEL_FAR_SRC, c, c, c, c);
        tileRow(graphics, x + c, y, w - 2 * c, SEL_TILE, c, SEL_SRC_Y, c);
        tileRow(graphics, x + c, y + h - c, w - 2 * c, SEL_TILE, c, SEL_SRC_Y + SEL_FAR_SRC, c);
        tileCol(graphics, x, y + c, h - 2 * c, SEL_TILE, 0, SEL_SRC_Y + c, c);
        tileCol(graphics, x + w - c, y + c, h - 2 * c, SEL_TILE, SEL_FAR_SRC, SEL_SRC_Y + c, c);
        // 中央は透明なので何も描かない。
    }

    //? if >=26.1 {
    /*private static void tileRow(GuiGraphicsExtractor graphics, int x, int y, int len, int tile, int su, int sv, int sh) {
    *///?} else {
    private static void tileRow(GuiGraphics graphics, int x, int y, int len, int tile, int su, int sv, int sh) {
    //?}
        for (int off = 0; off < len; off += tile) {
            int chunk = Math.min(tile, len - off);
            blit(graphics, x + off, y, su, sv, chunk, sh, chunk, sh);
        }
    }

    //? if >=26.1 {
    /*private static void tileCol(GuiGraphicsExtractor graphics, int x, int y, int len, int tile, int su, int sv, int sw) {
    *///?} else {
    private static void tileCol(GuiGraphics graphics, int x, int y, int len, int tile, int su, int sv, int sw) {
    //?}
        for (int off = 0; off < len; off += tile) {
            int chunk = Math.min(tile, len - off);
            blit(graphics, x, y + off, su, sv, sw, chunk, sw, chunk);
        }
    }

    //? if >=26.1 {
    /*private static void blit(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int w, int h, int srcW, int srcH) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEX, x, y, (float) u, (float) v, w, h, srcW, srcH, TEX_SIZE, TEX_SIZE);
    *///?} else {
    private static void blit(GuiGraphics graphics, int x, int y, int u, int v, int w, int h, int srcW, int srcH) {
        graphics.blit(TEX, x, y, w, h, (float) u, (float) v, srcW, srcH, TEX_SIZE, TEX_SIZE);
    //?}
    }
}
