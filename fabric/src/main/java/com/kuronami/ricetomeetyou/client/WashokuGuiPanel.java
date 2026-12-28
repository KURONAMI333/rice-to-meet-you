package com.kuronami.ricetomeetyou.client;

import net.minecraft.client.gui.Font;
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
*///?} else if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
*///?} else {
import com.kuronami.ricetomeetyou.compat.RL;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.network.chat.Component;

/**
 * 和風GUIテクスチャの9-slice・部品描画ヘルパー。
 * {@code textures/gui/washoku_panel.png} (64x64) のパネル・区切り線・選択枠と、
 * {@code textures/gui/washoku_menu_widgets.png} (256x256) の木札ボタン・タブ・朱丸ハンコ・落款印を描画する。
 */
public final class WashokuGuiPanel {

    public enum WoodButtonState {
        NORMAL,
        HOVER,
        SELECTED,
        DISABLED
    }

    /** パネル題字の濃い墨色。 */
    public static final int COLOR_TITLE_INK = 0xFF2B2218;
    /** 通常木札・和紙本文の濃い墨色。 */
    public static final int COLOR_INK = 0xFF342416;
    /** ホバー木札・強調の濃い朱墨。 */
    public static final int COLOR_VERMILION_INK = 0xFF5E1810;
    /** 選択済み朱漆木札の和紙白。 */
    public static final int COLOR_WASHI_WHITE = 0xFFFFF6E4;
    /** 無効木札の枯木文字色。 */
    public static final int COLOR_MUTED_WOOD = 0xFF6E6252;
    /** 和紙注文用紙の内側朱罫線。 */
    public static final int COLOR_RULE_VERMILION = 0x99B83227;
    /** 和紙注文用紙の外枠・区切り朱罫線。 */
    public static final int COLOR_RULE_VERMILION_STRONG = 0xCCB83227;
    /** 注文用紙マス目のホバー時の淡い朱の滲み。 */
    public static final int COLOR_CELL_HOVER = 0x26C83C28;

    private static final int TEX_SIZE = 64;
    private static final int WIDGETS_TEX_SIZE = 256;
    //? if >=26.1 {
    /*private static final Identifier TEX =
            Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/gui/washoku_panel.png");
    private static final Identifier WIDGETS_TEX =
            Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/gui/washoku_menu_widgets.png");
    *///?} else {
    private static final ResourceLocation TEX = RL.of("rice_to_meet_you", "textures/gui/washoku_panel.png");
    private static final ResourceLocation WIDGETS_TEX =
            RL.of("rice_to_meet_you", "textures/gui/washoku_menu_widgets.png");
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

    private static final int WOOD_U = 0;
    private static final int WOOD_V_NORMAL = 0;
    private static final int WOOD_V_HOVER = 28;
    private static final int WOOD_V_SELECTED = 56;
    private static final int WOOD_V_DISABLED = 84;
    private static final int WOOD_W = 96;
    private static final int WOOD_H = 24;
    private static final int WIDGET_BORDER = 4;

    private static final int TAB_U = 104;
    private static final int TAB_V_UNSELECTED = 0;
    private static final int TAB_V_SELECTED = 24;
    private static final int TAB_W = 48;
    private static final int TAB_H = 20;

    private static final int CIRCLE_U = 160;
    private static final int CIRCLE_V = 0;
    private static final int CIRCLE_SRC_SIZE = 32;

    private static final int SEAL_U = 160;
    private static final int SEAL_V = 36;
    public static final int SEAL_SIZE = 16;

    private WashokuGuiPanel() {
    }

    public static int woodButtonTextColor(WoodButtonState state) {
        return switch (state) {
            case NORMAL -> COLOR_INK;
            case HOVER -> COLOR_VERMILION_INK;
            case SELECTED -> COLOR_WASHI_WHITE;
            case DISABLED -> COLOR_MUTED_WOOD;
        };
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
    /*public static void drawWoodButton(GuiGraphicsExtractor graphics, int x, int y, int w, int h, WoodButtonState state) {
    *///?} else {
    public static void drawWoodButton(GuiGraphics graphics, int x, int y, int w, int h, WoodButtonState state) {
    //?}
        int sv = switch (state) {
            case NORMAL -> WOOD_V_NORMAL;
            case HOVER -> WOOD_V_HOVER;
            case SELECTED -> WOOD_V_SELECTED;
            case DISABLED -> WOOD_V_DISABLED;
        };
        drawWidgetNineSlice(graphics, x, y, w, h, WOOD_U, sv, WOOD_W, WOOD_H, WIDGET_BORDER);
    }

    //? if >=26.1 {
    /*public static void drawCategoryTab(GuiGraphicsExtractor graphics, int x, int y, int w, int h, boolean selected) {
    *///?} else {
    public static void drawCategoryTab(GuiGraphics graphics, int x, int y, int w, int h, boolean selected) {
    //?}
        int sv = selected ? TAB_V_SELECTED : TAB_V_UNSELECTED;
        drawWidgetNineSlice(graphics, x, y, w, h, TAB_U, sv, TAB_W, TAB_H, WIDGET_BORDER);
    }

    //? if >=26.1 {
    /*public static void drawVermilionCircle(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
    *///?} else {
    public static void drawVermilionCircle(GuiGraphics graphics, int x, int y, int w, int h) {
    //?}
        if (w <= 0 || h <= 0) {
            return;
        }
        blitWidget(graphics, x, y, CIRCLE_U, CIRCLE_V, w, h, CIRCLE_SRC_SIZE, CIRCLE_SRC_SIZE);
    }

    //? if >=26.1 {
    /*public static void drawSealStamp(GuiGraphicsExtractor graphics, int x, int y) {
    *///?} else {
    public static void drawSealStamp(GuiGraphics graphics, int x, int y) {
    //?}
        blitWidget(graphics, x, y, SEAL_U, SEAL_V, SEAL_SIZE, SEAL_SIZE, SEAL_SIZE, SEAL_SIZE);
    }

    //? if >=26.1 {
    /*public static void drawInkText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
        graphics.text(font, text, x, y, color, false);
    *///?} else {
    public static void drawInkText(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x, y, color, false);
    //?}
    }

    //? if >=26.1 {
    /*public static void drawClippedOrScrollingText(GuiGraphicsExtractor graphics, Font font, Component text,
            int left, int top, int right, int bottom, int color) {
    *///?} else {
    public static void drawClippedOrScrollingText(GuiGraphics graphics, Font font, Component text,
            int left, int top, int right, int bottom, int color) {
    //?}
        drawScrollingText(graphics, font, text, left, top, right, bottom, color, false);
    }

    //? if >=26.1 {
    /*public static void drawCenteredOrScrollingText(GuiGraphicsExtractor graphics, Font font, Component text,
            int left, int top, int right, int bottom, int color) {
    *///?} else {
    public static void drawCenteredOrScrollingText(GuiGraphics graphics, Font font, Component text,
            int left, int top, int right, int bottom, int color) {
    //?}
        drawScrollingText(graphics, font, text, left, top, right, bottom, color, true);
    }

    //? if >=26.1 {
    /*public static void drawRuleBox(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
    *///?} else {
    public static void drawRuleBox(GuiGraphics graphics, int x, int y, int w, int h, int color) {
    //?}
        if (w <= 0 || h <= 0) {
            return;
        }
        graphics.fill(x, y, x + w, y + 1, color);
        graphics.fill(x, y + h - 1, x + w, y + h, color);
        graphics.fill(x, y, x + 1, y + h, color);
        graphics.fill(x + w - 1, y, x + w, y + h, color);
    }

    //? if >=26.1 {
    /*public static void drawHLine(GuiGraphicsExtractor graphics, int x, int y, int w, int color) {
    *///?} else {
    public static void drawHLine(GuiGraphics graphics, int x, int y, int w, int color) {
    //?}
        if (w > 0) {
            graphics.fill(x, y, x + w, y + 1, color);
        }
    }

    //? if >=26.1 {
    /*public static void drawVLine(GuiGraphicsExtractor graphics, int x, int y, int h, int color) {
    *///?} else {
    public static void drawVLine(GuiGraphics graphics, int x, int y, int h, int color) {
    //?}
        if (h > 0) {
            graphics.fill(x, y, x + 1, y + h, color);
        }
    }

    //? if >=26.1 {
    /*private static void drawScrollingText(GuiGraphicsExtractor graphics, Font font, Component text,
            int left, int top, int right, int bottom, int color, boolean centerWhenFits) {
    *///?} else {
    private static void drawScrollingText(GuiGraphics graphics, Font font, Component text,
            int left, int top, int right, int bottom, int color, boolean centerWhenFits) {
    //?}
        int availW = right - left;
        if (availW <= 0 || bottom <= top) {
            return;
        }
        int textW = font.width(text);
        int textY = (top + bottom - font.lineHeight) / 2 + 1;
        if (textW <= availW) {
            int drawX = centerWhenFits ? left + (availW - textW) / 2 : left;
            drawInkText(graphics, font, text, drawX, textY, color);
            return;
        }
        int overflow = textW - availW;
        double seconds = System.currentTimeMillis() / 1000.0;
        double period = Math.max(overflow * 0.5, 3.0);
        double phase = Math.sin((Math.PI / 2.0) * Math.cos((Math.PI * 2.0) * seconds / period)) / 2.0 + 0.5;
        int offset = (int) Math.round(phase * overflow);
        graphics.enableScissor(left, top, right, bottom);
        drawInkText(graphics, font, text, left - offset, textY, color);
        graphics.disableScissor();
    }

    //? if >=26.1 {
    /*private static void drawWidgetNineSlice(GuiGraphicsExtractor graphics, int x, int y, int w, int h,
            int su, int sv, int sw, int sh, int border) {
    *///?} else {
    private static void drawWidgetNineSlice(GuiGraphics graphics, int x, int y, int w, int h,
            int su, int sv, int sw, int sh, int border) {
    //?}
        if (w <= 0 || h <= 0) {
            return;
        }
        int bx = Math.min(border, w / 2);
        int by = Math.min(border, h / 2);
        int midW = w - bx * 2;
        int midH = h - by * 2;
        int innerW = sw - border * 2;
        int innerH = sh - border * 2;

        if (bx > 0 && by > 0) {
            blitWidget(graphics, x, y, su, sv, bx, by, bx, by);
            blitWidget(graphics, x + w - bx, y, su + sw - bx, sv, bx, by, bx, by);
            blitWidget(graphics, x, y + h - by, su, sv + sh - by, bx, by, bx, by);
            blitWidget(graphics, x + w - bx, y + h - by, su + sw - bx, sv + sh - by, bx, by, bx, by);
        }
        if (midW > 0 && by > 0) {
            tileWidgetRow(graphics, x + bx, y, midW, innerW, su + border, sv, by);
            tileWidgetRow(graphics, x + bx, y + h - by, midW, innerW, su + border, sv + sh - by, by);
        }
        if (midH > 0 && bx > 0) {
            if (midH <= innerH) {
                int vOff = (innerH - midH) / 2;
                blitWidget(graphics, x, y + by, su, sv + border + vOff, bx, midH, bx, midH);
                blitWidget(graphics, x + w - bx, y + by, su + sw - bx, sv + border + vOff, bx, midH, bx, midH);
            } else {
                tileWidgetCol(graphics, x, y + by, midH, innerH, su, sv + border, bx);
                tileWidgetCol(graphics, x + w - bx, y + by, midH, innerH, su + sw - bx, sv + border, bx);
            }
        }
        if (midW > 0 && midH > 0) {
            for (int cy = y + by; cy < y + h - by; cy += innerH) {
                int ch = Math.min(innerH, y + h - by - cy);
                int srcV = (midH <= innerH) ? sv + border + (innerH - midH) / 2 : sv + border;
                for (int cx = x + bx; cx < x + w - bx; cx += innerW) {
                    int cw = Math.min(innerW, x + w - bx - cx);
                    blitWidget(graphics, cx, cy, su + border, srcV, cw, ch, cw, ch);
                }
            }
        }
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
    /*private static void tileWidgetRow(GuiGraphicsExtractor graphics, int x, int y, int len, int tile, int su, int sv, int sh) {
    *///?} else {
    private static void tileWidgetRow(GuiGraphics graphics, int x, int y, int len, int tile, int su, int sv, int sh) {
    //?}
        for (int off = 0; off < len; off += tile) {
            int chunk = Math.min(tile, len - off);
            blitWidget(graphics, x + off, y, su, sv, chunk, sh, chunk, sh);
        }
    }

    //? if >=26.1 {
    /*private static void tileWidgetCol(GuiGraphicsExtractor graphics, int x, int y, int len, int tile, int su, int sv, int sw) {
    *///?} else {
    private static void tileWidgetCol(GuiGraphics graphics, int x, int y, int len, int tile, int su, int sv, int sw) {
    //?}
        for (int off = 0; off < len; off += tile) {
            int chunk = Math.min(tile, len - off);
            blitWidget(graphics, x, y + off, su, sv, sw, chunk, sw, chunk);
        }
    }

    //? if >=26.4 {
    /*private static void blit(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int w, int h, int srcW, int srcH) {
        graphics.blit(GuiPipeline.TEXTURED, TEX, x, y, (float) u, (float) v, w, h, srcW, srcH, TEX_SIZE, TEX_SIZE);
    *///?} else if >=26.1 {
    /*private static void blit(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int w, int h, int srcW, int srcH) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEX, x, y, (float) u, (float) v, w, h, srcW, srcH, TEX_SIZE, TEX_SIZE);
    *///?} else {
    private static void blit(GuiGraphics graphics, int x, int y, int u, int v, int w, int h, int srcW, int srcH) {
        graphics.blit(TEX, x, y, w, h, (float) u, (float) v, srcW, srcH, TEX_SIZE, TEX_SIZE);
    //?}
    }

    //? if >=26.4 {
    /*private static void blitWidget(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int w, int h, int srcW, int srcH) {
        graphics.blit(GuiPipeline.TEXTURED, WIDGETS_TEX, x, y, (float) u, (float) v, w, h, srcW, srcH,
                WIDGETS_TEX_SIZE, WIDGETS_TEX_SIZE);
    *///?} else if >=26.1 {
    /*private static void blitWidget(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int w, int h, int srcW, int srcH) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS_TEX, x, y, (float) u, (float) v, w, h, srcW, srcH,
                WIDGETS_TEX_SIZE, WIDGETS_TEX_SIZE);
    *///?} else {
    private static void blitWidget(GuiGraphics graphics, int x, int y, int u, int v, int w, int h, int srcW, int srcH) {
        graphics.blit(WIDGETS_TEX, x, y, w, h, (float) u, (float) v, srcW, srcH, WIDGETS_TEX_SIZE, WIDGETS_TEX_SIZE);
    //?}
    }
}
