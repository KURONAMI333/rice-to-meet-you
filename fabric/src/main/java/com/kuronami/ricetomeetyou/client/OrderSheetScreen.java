package com.kuronami.ricetomeetyou.client;

import java.util.List;
import java.util.function.BooleanSupplier;

import com.kuronami.ricetomeetyou.dish.OrderSheet;
import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.network.RamenOrderPayload;

import net.minecraft.client.gui.Font;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class OrderSheetScreen extends Screen {

    private static final int PAD = 14;
    private static final int HEADER_SEAL_Y = 10;
    private static final int HEADER_TITLE_Y = 14;
    private static final int DIVIDER_Y = 28;
    private static final int TAB_Y = 32;
    private static final int TAB_H = 19;
    private static final int TAB_GAP = 4;
    private static final int TAB_MIN_W = 64;
    private static final int GRID_TOP = TAB_Y + TAB_H - 1;
    private static final int DEFAULT_ROW_H = 26;
    private static final int MIN_ROW_H = 22;
    private static final int DONE_GAP = 8;
    private static final int DONE_H = 22;
    private static final int BOTTOM_PAD = 12;
    private static final int LABEL_PAD = 14;
    private static final int LABEL_MIN_W = 64;
    private static final int CELL_TEXT_PAD = 14;
    private static final int CELL_MIN_W = 38;
    private static final int MIN_CHOICES_W = 240;
    private static final int SCREEN_MARGIN = 6;

    private final BlockPos pos;
    private final int[] jiroValues = OrderSheet.defaults(RamenStyles.JIRO);
    private final int[] ichiranValues = OrderSheet.defaults(RamenStyles.ICHIRAN);
    private String dishId = RamenStyles.JIRO;
    private int panelX;
    private int panelY;
    private int panelWidth = 360;
    private int panelHeight = 200;
    private int gridX;
    private int gridY;
    private int gridW;
    private int gridHeight;
    private int labelColW = LABEL_MIN_W;
    private int rowH = DEFAULT_ROW_H;
    private int[][] cellXs = new int[0][];

    public OrderSheetScreen(BlockPos pos, RamenOrderData initial) {
        super(Component.translatable(OrderSheet.LANG_PREFIX));
        this.pos = pos;
        if (initial != null) {
            int[] values = initial.values();
            if (RamenStyles.JIRO.equals(initial.form())) {
                this.dishId = RamenStyles.JIRO;
                System.arraycopy(values, 0, this.jiroValues, 0, Math.min(values.length, this.jiroValues.length));
            } else if (RamenStyles.ICHIRAN.equals(initial.form())) {
                this.dishId = RamenStyles.ICHIRAN;
                System.arraycopy(values, 0, this.ichiranValues, 0,
                        Math.min(values.length, this.ichiranValues.length));
            }
        }
    }

    @Override
    protected void init() {
        super.init();
        List<OrderSheet.Item> items = OrderSheet.itemsFor(this.dishId);

        int measuredLabelW = LABEL_MIN_W;
        for (int i = 0; i < items.size(); i++) {
            Component itemLabel = Component.translatable(OrderSheet.itemKey(this.dishId, i));
            measuredLabelW = Math.max(measuredLabelW, this.font.width(itemLabel) + LABEL_PAD);
        }

        int[][] minCellWidths = new int[items.size()][];
        int maxChoicesNeeded = MIN_CHOICES_W;
        for (int r = 0; r < items.size(); r++) {
            int levels = items.get(r).levels();
            minCellWidths[r] = new int[levels];
            int rowSum = 0;
            for (int c = 0; c < levels; c++) {
                Component levelLabel = Component.translatable(OrderSheet.levelKey(this.dishId, r, c));
                int w = Math.max(CELL_MIN_W, this.font.width(levelLabel) + CELL_TEXT_PAD);
                minCellWidths[r][c] = w;
                rowSum += w;
            }
            maxChoicesNeeded = Math.max(maxChoicesNeeded, rowSum);
        }

        Component jiroLabel = Component.translatable(OrderSheet.formLangKey(RamenStyles.JIRO));
        Component ichiranLabel = Component.translatable(OrderSheet.formLangKey(RamenStyles.ICHIRAN));
        int jiroTabW = Math.max(TAB_MIN_W, this.font.width(jiroLabel) + 20);
        int ichiranTabW = Math.max(TAB_MIN_W, this.font.width(ichiranLabel) + 20);
        int tabsTotalW = jiroTabW + TAB_GAP + ichiranTabW;

        int titleMinW = this.font.width(this.title) + WashokuGuiPanel.SEAL_SIZE + 12;
        Component doneLabel = Component.translatable(OrderSheet.LANG_PREFIX + ".done");
        int doneMinW = Math.max(112, this.font.width(doneLabel) + 32);

        int desiredContentW = Math.max(
                Math.max(measuredLabelW + maxChoicesNeeded, tabsTotalW),
                Math.max(titleMinW, doneMinW));
        int maxPanelW = Math.max(200, this.width - SCREEN_MARGIN * 2);
        this.panelWidth = Math.min(maxPanelW, desiredContentW + PAD * 2);
        int contentW = this.panelWidth - PAD * 2;
        this.labelColW = Math.min(measuredLabelW, Math.max(48, (contentW * 2) / 5));
        int choicesAreaW = Math.max(60, contentW - this.labelColW);

        int fixedH = GRID_TOP + DONE_GAP + DONE_H + BOTTOM_PAD;
        int rowCount = Math.max(1, items.size());
        int maxRowH = Math.max(MIN_ROW_H, (this.height - SCREEN_MARGIN * 2 - fixedH) / rowCount);
        this.rowH = Math.min(DEFAULT_ROW_H, maxRowH);
        this.gridHeight = rowCount * this.rowH;
        this.panelHeight = fixedH + this.gridHeight;

        this.panelX = (this.width - this.panelWidth) / 2;
        this.panelY = (this.height - this.panelHeight) / 2;
        this.gridX = this.panelX + PAD;
        this.gridY = this.panelY + GRID_TOP;
        this.gridW = contentW;

        // フォーム切替タブ（和紙上端に接するカテゴリタブ）
        int tabScaleMax = contentW - TAB_GAP;
        if (jiroTabW + ichiranTabW > tabScaleMax) {
            int half = Math.max(40, tabScaleMax / 2);
            jiroTabW = half;
            ichiranTabW = Math.max(40, tabScaleMax - half);
        }
        addRenderableWidget(new FormTabButton(
                this.gridX, this.panelY + TAB_Y, jiroTabW, TAB_H,
                jiroLabel, button -> switchForm(RamenStyles.JIRO),
                this.font, () -> RamenStyles.JIRO.equals(this.dishId)));
        addRenderableWidget(new FormTabButton(
                this.gridX + jiroTabW + TAB_GAP, this.panelY + TAB_Y, ichiranTabW, TAB_H,
                ichiranLabel, button -> switchForm(RamenStyles.ICHIRAN),
                this.font, () -> RamenStyles.ICHIRAN.equals(this.dishId)));

        // 各行の選択肢マス目（実測幅に応じて均等配分・絶対に隣の枠と被らせない）
        this.cellXs = new int[items.size()][];
        for (int r = 0; r < items.size(); r++) {
            int levels = items.get(r).levels();
            int[] widths = distributeRowWidths(minCellWidths[r], choicesAreaW);
            this.cellXs[r] = new int[levels];
            int row = r;
            int offsetX = 0;
            for (int c = 0; c < levels; c++) {
                this.cellXs[r][c] = offsetX;
                int step = c;
                int cellW = widths[c];
                addRenderableWidget(new OrderOptionButton(
                        this.gridX + this.labelColW + offsetX,
                        this.gridY + r * this.rowH,
                        cellW,
                        this.rowH,
                        Component.translatable(OrderSheet.levelKey(this.dishId, row, step)),
                        button -> values()[row] = step,
                        this.font,
                        () -> values()[row] == step));
                offsetX += cellW;
            }
        }

        // 確定ボタン（朱漆＆金縁の特別木札）
        int doneW = Math.min(contentW, doneMinW);
        addRenderableWidget(new ConfirmOrderButton(
                this.panelX + (this.panelWidth - doneW) / 2,
                this.gridY + this.gridHeight + DONE_GAP,
                doneW,
                DONE_H,
                doneLabel,
                button -> send(),
                this.font));
    }

    private static int[] distributeRowWidths(int[] minWidths, int totalW) {
        int count = minWidths.length;
        int[] widths = new int[count];
        if (count == 0) {
            return widths;
        }
        int sumMin = 0;
        for (int w : minWidths) {
            sumMin += w;
        }
        if (totalW >= sumMin) {
            int extra = totalW - sumMin;
            int share = extra / count;
            int rem = extra % count;
            for (int i = 0; i < count; i++) {
                widths[i] = minWidths[i] + share + (i < rem ? 1 : 0);
            }
            return widths;
        }
        int used = 0;
        for (int i = 0; i < count; i++) {
            if (i == count - 1) {
                widths[i] = Math.max(12, totalW - used);
            } else {
                widths[i] = Math.max(12, (minWidths[i] * totalW) / Math.max(1, sumMin));
                used += widths[i];
            }
        }
        return widths;
    }

    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        drawSheetText(graphics);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        drawSheetBackground(graphics);
    }
    *///?} else if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        drawSheetText(graphics);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawSheetBackground(graphics);
    }
    *///?} else {
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21 {
        /*this.renderBackground(graphics);
        *///?}
        super.render(graphics, mouseX, mouseY, partialTick);
        drawSheetText(graphics);
    }

    @Override
    //? if >=1.21 {
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
    //?} else {
    /*public void renderBackground(GuiGraphics graphics) {
        super.renderBackground(graphics);
    *///?}
        drawSheetBackground(graphics);
    }
    //?}

    //? if >=26.1 {
    /*private void drawSheetBackground(GuiGraphicsExtractor graphics) {
    *///?} else {
    private void drawSheetBackground(GuiGraphics graphics) {
    //?}
        WashokuGuiPanel.drawPanel(graphics, this.panelX, this.panelY, this.panelWidth, this.panelHeight);
        WashokuGuiPanel.drawSealStamp(graphics,
                this.panelX + this.panelWidth - PAD - WashokuGuiPanel.SEAL_SIZE,
                this.panelY + HEADER_SEAL_Y);
        WashokuGuiPanel.drawDivider(graphics, this.panelX + 12, this.panelY + DIVIDER_Y, this.panelWidth - 24);

        // 和紙上の細い朱罫線グリッド（外枠＋項目列仕切り＋行罫線＋マス目縦線）
        WashokuGuiPanel.drawRuleBox(graphics, this.gridX, this.gridY, this.gridW, this.gridHeight,
                WashokuGuiPanel.COLOR_RULE_VERMILION_STRONG);
        WashokuGuiPanel.drawVLine(graphics, this.gridX + this.labelColW, this.gridY, this.gridHeight,
                WashokuGuiPanel.COLOR_RULE_VERMILION_STRONG);

        List<OrderSheet.Item> items = OrderSheet.itemsFor(this.dishId);
        for (int r = 0; r < items.size(); r++) {
            int rowTop = this.gridY + r * this.rowH;
            if (r > 0) {
                WashokuGuiPanel.drawHLine(graphics, this.gridX + 1, rowTop, this.gridW - 2,
                        WashokuGuiPanel.COLOR_RULE_VERMILION);
            }
            if (r < this.cellXs.length) {
                int[] rowXs = this.cellXs[r];
                for (int c = 1; c < rowXs.length; c++) {
                    WashokuGuiPanel.drawVLine(graphics, this.gridX + this.labelColW + rowXs[c],
                            rowTop + 1, this.rowH - 2, WashokuGuiPanel.COLOR_RULE_VERMILION);
                }
            }
        }
    }

    //? if >=26.1 {
    /*private void drawSheetText(GuiGraphicsExtractor graphics) {
    *///?} else {
    private void drawSheetText(GuiGraphics graphics) {
    //?}
        WashokuGuiPanel.drawInkText(graphics, this.font, this.title,
                this.panelX + PAD, this.panelY + HEADER_TITLE_Y, WashokuGuiPanel.COLOR_TITLE_INK);
        List<OrderSheet.Item> items = OrderSheet.itemsFor(this.dishId);
        for (int i = 0; i < items.size(); i++) {
            int rowTop = this.gridY + i * this.rowH;
            WashokuGuiPanel.drawClippedOrScrollingText(graphics, this.font,
                    Component.translatable(OrderSheet.itemKey(this.dishId, i)),
                    this.gridX + 6, rowTop, this.gridX + this.labelColW - 4, rowTop + this.rowH,
                    WashokuGuiPanel.COLOR_INK);
        }
    }

    private void switchForm(String form) {
        if (form.equals(this.dishId)) {
            return;
        }
        this.dishId = form;
        clearWidgets();
        init();
    }

    private int[] values() {
        return RamenStyles.JIRO.equals(this.dishId) ? this.jiroValues : this.ichiranValues;
    }

    private void send() {
        //? if >=1.21 {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
                new RamenOrderPayload(this.pos, this.dishId, values()));
        //?} else {
        /*net.minecraft.network.FriendlyByteBuf buf = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
        new RamenOrderPayload(this.pos, this.dishId, values()).write(buf);
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(RamenOrderPayload.ID, buf);
        *///?}
        //? if >=26.2 {
        /*this.minecraft.gui.setScreen(null);
        *///?} else {
        this.minecraft.setScreen(null);
        //?}
    }

    private static final class FormTabButton extends Button {

        private final Font font;
        private final BooleanSupplier selected;

        FormTabButton(int x, int y, int width, int height, Component message, Button.OnPress onPress,
                Font font, BooleanSupplier selected) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.font = font;
            this.selected = selected;
        }

        //? if >=26.4 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics) {
            boolean isSelected = this.selected.getAsBoolean();
            WashokuGuiPanel.drawCategoryTab(graphics, getX(), getY(), getWidth(), getHeight(), isSelected);
            int color = (isSelected || (this.isHovered() || this.isFocused()))
                    ? WashokuGuiPanel.COLOR_VERMILION_INK
                    : WashokuGuiPanel.COLOR_INK;
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 4, getY(), getX() + getWidth() - 4, getY() + getHeight(), color);
        }
        *///?} else if >=26.1 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            boolean isSelected = this.selected.getAsBoolean();
            WashokuGuiPanel.drawCategoryTab(graphics, getX(), getY(), getWidth(), getHeight(), isSelected);
            int color = (isSelected || (this.isHovered() || this.isFocused()))
                    ? WashokuGuiPanel.COLOR_VERMILION_INK
                    : WashokuGuiPanel.COLOR_INK;
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 4, getY(), getX() + getWidth() - 4, getY() + getHeight(), color);
        }
        *///?} else {
        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean isSelected = this.selected.getAsBoolean();
            WashokuGuiPanel.drawCategoryTab(graphics, getX(), getY(), getWidth(), getHeight(), isSelected);
            int color = (isSelected || (this.isHovered() || this.isFocused()))
                    ? WashokuGuiPanel.COLOR_VERMILION_INK
                    : WashokuGuiPanel.COLOR_INK;
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 4, getY(), getX() + getWidth() - 4, getY() + getHeight(), color);
        }
        //?}
    }

    private static final class OrderOptionButton extends Button {

        private final Font font;
        private final BooleanSupplier selected;

        OrderOptionButton(int x, int y, int width, int height, Component message, Button.OnPress onPress,
                Font font, BooleanSupplier selected) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.font = font;
            this.selected = selected;
        }

        //? if >=26.4 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics) {
            boolean isSelected = this.selected.getAsBoolean();
            if (!isSelected && (this.isHovered() || this.isFocused())) {
                graphics.fill(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + getHeight() - 1,
                        WashokuGuiPanel.COLOR_CELL_HOVER);
            }
            if (isSelected) {
                int textW = this.font.width(getMessage());
                int circleH = Math.min(getHeight() - 2, 24);
                int circleW = Math.min(getWidth() - 2, Math.max(circleH + 4, textW + 14));
                int cx = getX() + (getWidth() - circleW) / 2;
                int cy = getY() + (getHeight() - circleH) / 2;
                WashokuGuiPanel.drawVermilionCircle(graphics, cx, cy, circleW, circleH);
            }
            int color = (isSelected || (this.isHovered() || this.isFocused()))
                    ? WashokuGuiPanel.COLOR_VERMILION_INK
                    : WashokuGuiPanel.COLOR_INK;
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 3, getY(), getX() + getWidth() - 3, getY() + getHeight(), color);
        }
        *///?} else if >=26.1 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            boolean isSelected = this.selected.getAsBoolean();
            if (!isSelected && (this.isHovered() || this.isFocused())) {
                graphics.fill(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + getHeight() - 1,
                        WashokuGuiPanel.COLOR_CELL_HOVER);
            }
            if (isSelected) {
                int textW = this.font.width(getMessage());
                int circleH = Math.min(getHeight() - 2, 24);
                int circleW = Math.min(getWidth() - 2, Math.max(circleH + 4, textW + 14));
                int cx = getX() + (getWidth() - circleW) / 2;
                int cy = getY() + (getHeight() - circleH) / 2;
                WashokuGuiPanel.drawVermilionCircle(graphics, cx, cy, circleW, circleH);
            }
            int color = (isSelected || (this.isHovered() || this.isFocused()))
                    ? WashokuGuiPanel.COLOR_VERMILION_INK
                    : WashokuGuiPanel.COLOR_INK;
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 3, getY(), getX() + getWidth() - 3, getY() + getHeight(), color);
        }
        *///?} else {
        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean isSelected = this.selected.getAsBoolean();
            if (!isSelected && (this.isHovered() || this.isFocused())) {
                graphics.fill(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + getHeight() - 1,
                        WashokuGuiPanel.COLOR_CELL_HOVER);
            }
            if (isSelected) {
                int textW = this.font.width(getMessage());
                int circleH = Math.min(getHeight() - 2, 24);
                int circleW = Math.min(getWidth() - 2, Math.max(circleH + 4, textW + 14));
                int cx = getX() + (getWidth() - circleW) / 2;
                int cy = getY() + (getHeight() - circleH) / 2;
                WashokuGuiPanel.drawVermilionCircle(graphics, cx, cy, circleW, circleH);
            }
            int color = (isSelected || (this.isHovered() || this.isFocused()))
                    ? WashokuGuiPanel.COLOR_VERMILION_INK
                    : WashokuGuiPanel.COLOR_INK;
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 3, getY(), getX() + getWidth() - 3, getY() + getHeight(), color);
        }
        //?}
    }

    private static final class ConfirmOrderButton extends Button {

        private final Font font;

        ConfirmOrderButton(int x, int y, int width, int height, Component message, Button.OnPress onPress, Font font) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.font = font;
        }

        //? if >=26.4 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics) {
            WashokuGuiPanel.WoodButtonState state = this.active
                    ? WashokuGuiPanel.WoodButtonState.SELECTED
                    : WashokuGuiPanel.WoodButtonState.DISABLED;
            WashokuGuiPanel.drawWoodButton(graphics, getX(), getY(), getWidth(), getHeight(), state);
            if (this.active && (this.isHovered() || this.isFocused())) {
                WashokuGuiPanel.drawSelectionBox(graphics, getX() - 1, getY() - 1, getWidth() + 2, getHeight() + 2);
            }
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 6, getY(), getX() + getWidth() - 6, getY() + getHeight(),
                    WashokuGuiPanel.woodButtonTextColor(state));
        }
        *///?} else if >=26.1 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            WashokuGuiPanel.WoodButtonState state = this.active
                    ? WashokuGuiPanel.WoodButtonState.SELECTED
                    : WashokuGuiPanel.WoodButtonState.DISABLED;
            WashokuGuiPanel.drawWoodButton(graphics, getX(), getY(), getWidth(), getHeight(), state);
            if (this.active && (this.isHovered() || this.isFocused())) {
                WashokuGuiPanel.drawSelectionBox(graphics, getX() - 1, getY() - 1, getWidth() + 2, getHeight() + 2);
            }
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 6, getY(), getX() + getWidth() - 6, getY() + getHeight(),
                    WashokuGuiPanel.woodButtonTextColor(state));
        }
        *///?} else {
        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            WashokuGuiPanel.WoodButtonState state = this.active
                    ? WashokuGuiPanel.WoodButtonState.SELECTED
                    : WashokuGuiPanel.WoodButtonState.DISABLED;
            WashokuGuiPanel.drawWoodButton(graphics, getX(), getY(), getWidth(), getHeight(), state);
            if (this.active && (this.isHovered() || this.isFocused())) {
                WashokuGuiPanel.drawSelectionBox(graphics, getX() - 1, getY() - 1, getWidth() + 2, getHeight() + 2);
            }
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 6, getY(), getX() + getWidth() - 6, getY() + getHeight(),
                    WashokuGuiPanel.woodButtonTextColor(state));
        }
        //?}
    }
}
