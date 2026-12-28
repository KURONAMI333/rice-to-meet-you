package com.kuronami.ricetomeetyou.client;

import java.util.function.BooleanSupplier;

import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;

import net.minecraft.client.gui.Font;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ServingVesselScreen extends AbstractContainerScreen<ServingVesselMenu> {

    private static final int PAD = 12;
    private static final int HEADER_SEAL_Y = 9;
    private static final int HEADER_TITLE_Y = 13;
    private static final int DIVIDER_Y = 27;
    private static final int TOP = 33;
    private static final int MAX_BUTTON_W = 180;
    private static final int MIN_COMFORT_W = 96;
    private static final int BUTTON_H = 21;
    private static final int STEP = 23;
    private static final int COLUMN_GAP = 6;
    private static final int MAX_COLUMNS = 3;
    private static final int MAX_ROWS_PER_PAGE = 6;
    private static final int FOOTER_GAP = 6;
    private static final int FOOTER_H = 18;
    private static final int PAGE_BTN_W = 24;
    private static final int PAGE_LABEL_W = 48;
    private static final int MIN_BUTTON_W = 64;
    private static final int ICON_X_OFFSET = 4;
    private static final int TEXT_LEFT_OFFSET = 23;
    private static final int TEXT_RIGHT_PAD = 5;
    private static final int MIN_IMAGE_W = 140;
    private static final int SCREEN_MARGIN = 6;

    private int panelWidth = 160;
    private int panelHeight = 96;
    private int buttonW = MAX_BUTTON_W;
    private int rows = 1;
    private int page = 0;
    private int totalPages = 1;
    private boolean pageInitialized = false;
    private int footerY = 0;

    public ServingVesselScreen(ServingVesselMenu menu, Inventory inventory, Component title) {
        //? if >=26.1 {
        /*super(menu, inventory, title, 160, 96);
        *///?} else {
        super(menu, inventory, title);
        this.imageWidth = 160;
        this.imageHeight = 96;
        //?}
    }

    private static Component label(String choice) {
        return Component.translatable("item." + choice.replace(':', '.'));
    }

    @Override
    protected void init() {
        var choices = this.menu.choices();
        int n = Math.max(1, choices.size());

        // 最長料理名から必要幅を実測し、文字が切れない木札幅を基準に列数を決める（最大3列・必要時はページ送り）。
        int widest = MIN_COMFORT_W;
        for (String choice : choices) {
            widest = Math.max(widest, this.font.width(label(choice)) + TEXT_LEFT_OFFSET + TEXT_RIGHT_PAD + 4);
        }
        int desiredW = Math.min(MAX_BUTTON_W, widest);
        int availW = Math.max(MIN_BUTTON_W, this.width - SCREEN_MARGIN * 2 - PAD * 2);
        int maxCols = Math.max(1, Math.min(MAX_COLUMNS, (availW + COLUMN_GAP) / (desiredW + COLUMN_GAP)));

        int maxRowsNoFooter = Math.min(MAX_ROWS_PER_PAGE,
                Math.max(1, (this.height - SCREEN_MARGIN * 2 - TOP - PAD + (STEP - BUTTON_H)) / STEP));
        boolean paginated = n > maxCols * maxRowsNoFooter;

        int columns;
        int perPage;
        if (!paginated) {
            this.totalPages = 1;
            this.page = 0;
            columns = Math.min(maxCols, (n + maxRowsNoFooter - 1) / maxRowsNoFooter);
            this.rows = (n + columns - 1) / columns;
            perPage = n;
        } else {
            int maxRowsWithFooter = Math.min(MAX_ROWS_PER_PAGE,
                    Math.max(1, (this.height - SCREEN_MARGIN * 2 - TOP - FOOTER_GAP - FOOTER_H - PAD
                            + (STEP - BUTTON_H)) / STEP));
            columns = maxCols;
            this.rows = maxRowsWithFooter;
            perPage = Math.max(1, columns * this.rows);
            this.totalPages = (n + perPage - 1) / perPage;
            if (!this.pageInitialized) {
                int selected = this.menu.selected();
                if (selected >= 0 && selected < choices.size()) {
                    this.page = selected / perPage;
                }
                this.pageInitialized = true;
            }
            this.page = Math.max(0, Math.min(this.page, this.totalPages - 1));
        }

        int fit = (availW - (columns - 1) * COLUMN_GAP) / columns;
        this.buttonW = Math.max(MIN_BUTTON_W, Math.min(desiredW, fit));

        int titleMinPanelW = PAD * 2 + this.font.width(this.title) + WashokuGuiPanel.SEAL_SIZE + 10;
        int gridW = columns * this.buttonW + (columns - 1) * COLUMN_GAP;
        this.panelWidth = Math.max(Math.max(MIN_IMAGE_W, titleMinPanelW), PAD * 2 + gridW);
        if (columns == 1) {
            this.buttonW = Math.min(MAX_BUTTON_W, Math.max(this.buttonW, this.panelWidth - PAD * 2));
            gridW = this.buttonW;
        }
        int gridH = this.rows * STEP - (STEP - BUTTON_H);
        this.footerY = TOP + gridH + FOOTER_GAP;
        this.panelHeight = TOP + gridH + (paginated ? FOOTER_GAP + FOOTER_H : 0) + PAD;

        //? if >=26.1 {
        /*super.init();
        this.leftPos = (this.width - this.panelWidth) / 2;
        this.topPos = (this.height - this.panelHeight) / 2;
        *///?} else {
        this.imageWidth = this.panelWidth;
        this.imageHeight = this.panelHeight;
        super.init();
        //?}
        int x = this.leftPos;
        int y = this.topPos;
        int gridStartX = x + (this.panelWidth - gridW) / 2;
        int start = this.page * perPage;
        int end = Math.min(choices.size(), start + perPage);
        for (int i = start; i < end; i++) {
            String choice = choices.get(i);
            Component label = label(choice);
            int index = i;
            int local = i - start;
            addRenderableWidget(new DishChoiceButton(
                    gridStartX + (local / this.rows) * (this.buttonW + COLUMN_GAP),
                    y + TOP + (local % this.rows) * STEP,
                    this.buttonW,
                    BUTTON_H,
                    label,
                    button -> {
                        // 選択はサーバーのメニュー（clickMenuButton）へ送る。クライアント側は影の表示のためだけに持つ。
                        this.menu.select(index);
                        if (this.minecraft.gameMode != null) {
                            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index);
                        }
                        if ((RamenStyles.ICHIRAN.equals(choice) || RamenStyles.JIRO.equals(choice))
                                && this.menu.pos() != null && this.minecraft.player != null) {
                            var pos = this.menu.pos();
                            // 器の画面をサーバー側でも閉じてから用紙を出す（開いたままだとインベントリ操作が効かなくなる）。
                            this.minecraft.player.closeContainer();
                            //? if >=26.2 {
                            /*this.minecraft.gui.setScreen(new OrderSheetScreen(pos,
                                    RamenOrderData.of(choice, choice, new int[0])));
                            *///?} else {
                            this.minecraft.setScreen(new OrderSheetScreen(pos,
                                    RamenOrderData.of(choice, choice, new int[0])));
                            //?}
                        }
                    },
                    this.font,
                    iconFor(choice),
                    () -> this.menu.selected() == index));
        }

        if (this.totalPages > 1) {
            int centerX = x + this.panelWidth / 2;
            int navY = y + this.footerY;
            PageNavButton prev = new PageNavButton(
                    centerX - PAGE_LABEL_W / 2 - PAGE_BTN_W, navY, PAGE_BTN_W, FOOTER_H,
                    Component.literal("<"), button -> turnPage(-1), this.font);
            prev.active = this.page > 0;
            addRenderableWidget(prev);

            PageNavButton next = new PageNavButton(
                    centerX + PAGE_LABEL_W / 2, navY, PAGE_BTN_W, FOOTER_H,
                    Component.literal(">"), button -> turnPage(1), this.font);
            next.active = this.page < this.totalPages - 1;
            addRenderableWidget(next);
        }
    }

    private void turnPage(int delta) {
        int next = Math.max(0, Math.min(this.totalPages - 1, this.page + delta));
        if (next == this.page) {
            return;
        }
        this.page = next;
        clearWidgets();
        init();
    }

    //? if >=26.4 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = this.leftPos;
        int y = this.topPos;
        WashokuGuiPanel.drawPanel(graphics, x, y, this.panelWidth, this.panelHeight);
        WashokuGuiPanel.drawSealStamp(graphics, x + this.panelWidth - PAD - WashokuGuiPanel.SEAL_SIZE, y + HEADER_SEAL_Y);
        WashokuGuiPanel.drawDivider(graphics, x + 12, y + DIVIDER_Y, this.panelWidth - 24);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        WashokuGuiPanel.drawInkText(graphics, this.font, this.title, PAD, HEADER_TITLE_Y, WashokuGuiPanel.COLOR_TITLE_INK);
        if (this.totalPages > 1) {
            String pageText = (this.page + 1) + " / " + this.totalPages;
            int tw = this.font.width(pageText);
            WashokuGuiPanel.drawInkText(graphics, this.font, Component.literal(pageText),
                    (this.panelWidth - tw) / 2, this.footerY + (FOOTER_H - 8) / 2, WashokuGuiPanel.COLOR_INK);
        }
    }
    *///?} else if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        WashokuGuiPanel.drawPanel(graphics, x, y, this.panelWidth, this.panelHeight);
        WashokuGuiPanel.drawSealStamp(graphics, x + this.panelWidth - PAD - WashokuGuiPanel.SEAL_SIZE, y + HEADER_SEAL_Y);
        WashokuGuiPanel.drawDivider(graphics, x + 12, y + DIVIDER_Y, this.panelWidth - 24);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        WashokuGuiPanel.drawInkText(graphics, this.font, this.title, PAD, HEADER_TITLE_Y, WashokuGuiPanel.COLOR_TITLE_INK);
        if (this.totalPages > 1) {
            String pageText = (this.page + 1) + " / " + this.totalPages;
            int tw = this.font.width(pageText);
            WashokuGuiPanel.drawInkText(graphics, this.font, Component.literal(pageText),
                    (this.panelWidth - tw) / 2, this.footerY + (FOOTER_H - 8) / 2, WashokuGuiPanel.COLOR_INK);
        }
    }
    *///?} else {
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21 {
        /*this.renderBackground(graphics);
        *///?}
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        WashokuGuiPanel.drawPanel(graphics, x, y, this.imageWidth, this.imageHeight);
        WashokuGuiPanel.drawSealStamp(graphics, x + this.imageWidth - PAD - WashokuGuiPanel.SEAL_SIZE, y + HEADER_SEAL_Y);
        WashokuGuiPanel.drawDivider(graphics, x + 12, y + DIVIDER_Y, this.imageWidth - 24);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        WashokuGuiPanel.drawInkText(graphics, this.font, this.title, PAD, HEADER_TITLE_Y, WashokuGuiPanel.COLOR_TITLE_INK);
        if (this.totalPages > 1) {
            String pageText = (this.page + 1) + " / " + this.totalPages;
            int tw = this.font.width(pageText);
            WashokuGuiPanel.drawInkText(graphics, this.font, Component.literal(pageText),
                    (this.imageWidth - tw) / 2, this.footerY + (FOOTER_H - 8) / 2, WashokuGuiPanel.COLOR_INK);
        }
    }
    //?}

    private static ItemStack iconFor(String choice) {
        //? if >=1.21.11 {
        /*Item item = BuiltInRegistries.ITEM.get(net.minecraft.resources.Identifier.parse(choice)).map(h -> h.value()).orElse(Items.AIR);
        *///?} else {
        Item item = BuiltInRegistries.ITEM.get(com.kuronami.ricetomeetyou.compat.RL.of(choice));
        //?}
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    private static final class PageNavButton extends Button {

        private final Font font;

        PageNavButton(int x, int y, int width, int height, Component message, Button.OnPress onPress, Font font) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.font = font;
        }

        private WashokuGuiPanel.WoodButtonState state() {
            if (!this.active) {
                return WashokuGuiPanel.WoodButtonState.DISABLED;
            }
            if ((this.isHovered() || this.isFocused())) {
                return WashokuGuiPanel.WoodButtonState.HOVER;
            }
            return WashokuGuiPanel.WoodButtonState.NORMAL;
        }

        //? if >=26.4 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics) {
            WashokuGuiPanel.WoodButtonState state = state();
            WashokuGuiPanel.drawWoodButton(graphics, getX(), getY(), getWidth(), getHeight(), state);
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 2, getY(), getX() + getWidth() - 2, getY() + getHeight(),
                    WashokuGuiPanel.woodButtonTextColor(state));
        }
        *///?} else if >=26.1 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            WashokuGuiPanel.WoodButtonState state = state();
            WashokuGuiPanel.drawWoodButton(graphics, getX(), getY(), getWidth(), getHeight(), state);
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 2, getY(), getX() + getWidth() - 2, getY() + getHeight(),
                    WashokuGuiPanel.woodButtonTextColor(state));
        }
        *///?} else {
        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            WashokuGuiPanel.WoodButtonState state = state();
            WashokuGuiPanel.drawWoodButton(graphics, getX(), getY(), getWidth(), getHeight(), state);
            WashokuGuiPanel.drawCenteredOrScrollingText(graphics, this.font, getMessage(),
                    getX() + 2, getY(), getX() + getWidth() - 2, getY() + getHeight(),
                    WashokuGuiPanel.woodButtonTextColor(state));
        }
        //?}
    }

    private static final class DishChoiceButton extends Button {

        private final Font font;
        private final ItemStack icon;
        private final BooleanSupplier selected;

        DishChoiceButton(int x, int y, int width, int height, Component message, Button.OnPress onPress,
                Font font, ItemStack icon, BooleanSupplier selected) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.font = font;
            this.icon = icon;
            this.selected = selected;
        }

        private WashokuGuiPanel.WoodButtonState state() {
            if (!this.active) {
                return WashokuGuiPanel.WoodButtonState.DISABLED;
            }
            if (this.selected.getAsBoolean()) {
                return WashokuGuiPanel.WoodButtonState.SELECTED;
            }
            if ((this.isHovered() || this.isFocused())) {
                return WashokuGuiPanel.WoodButtonState.HOVER;
            }
            return WashokuGuiPanel.WoodButtonState.NORMAL;
        }

        //? if >=26.4 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics) {
            WashokuGuiPanel.WoodButtonState state = state();
            WashokuGuiPanel.drawWoodButton(graphics, getX(), getY(), getWidth(), getHeight(), state);
            if (!this.icon.isEmpty()) {
                graphics.item(this.icon, getX() + ICON_X_OFFSET, getY() + (getHeight() - 16) / 2);
            }
            WashokuGuiPanel.drawClippedOrScrollingText(graphics, this.font, getMessage(),
                    getX() + TEXT_LEFT_OFFSET, getY(), getX() + getWidth() - TEXT_RIGHT_PAD, getY() + getHeight(),
                    WashokuGuiPanel.woodButtonTextColor(state));
        }
        *///?} else if >=26.1 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            WashokuGuiPanel.WoodButtonState state = state();
            WashokuGuiPanel.drawWoodButton(graphics, getX(), getY(), getWidth(), getHeight(), state);
            if (!this.icon.isEmpty()) {
                graphics.item(this.icon, getX() + ICON_X_OFFSET, getY() + (getHeight() - 16) / 2);
            }
            WashokuGuiPanel.drawClippedOrScrollingText(graphics, this.font, getMessage(),
                    getX() + TEXT_LEFT_OFFSET, getY(), getX() + getWidth() - TEXT_RIGHT_PAD, getY() + getHeight(),
                    WashokuGuiPanel.woodButtonTextColor(state));
        }
        *///?} else {
        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            WashokuGuiPanel.WoodButtonState state = state();
            WashokuGuiPanel.drawWoodButton(graphics, getX(), getY(), getWidth(), getHeight(), state);
            if (!this.icon.isEmpty()) {
                graphics.renderItem(this.icon, getX() + ICON_X_OFFSET, getY() + (getHeight() - 16) / 2);
            }
            WashokuGuiPanel.drawClippedOrScrollingText(graphics, this.font, getMessage(),
                    getX() + TEXT_LEFT_OFFSET, getY(), getX() + getWidth() - TEXT_RIGHT_PAD, getY() + getHeight(),
                    WashokuGuiPanel.woodButtonTextColor(state));
        }
        //?}
    }
}
