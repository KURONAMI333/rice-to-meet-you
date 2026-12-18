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

    private static final int PAD = 14;
    private static final int HEADER_SEAL_Y = 10;
    private static final int HEADER_TITLE_Y = 14;
    private static final int DIVIDER_Y = 28;
    private static final int TOP = 34;
    private static final int MAX_BUTTON_W = 180;
    private static final int BUTTON_H = 22;
    private static final int STEP = 25;
    private static final int COLUMN_GAP = 6;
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
        // 料理の数に合わせて枠を伸ばし、画面の高さに収まらなければ列を増やす。
        int n = Math.max(1, choices.size());
        int maxRows = Math.max(1, (this.height - SCREEN_MARGIN * 2 - TOP - PAD + (STEP - BUTTON_H)) / STEP);
        int columns = (n + maxRows - 1) / maxRows;
        this.rows = (n + columns - 1) / columns;

        // ボタン幅はアイコン領域(x+4..20)と余白・最長料理名から実測し、画面幅を超える場合のみ縮めてスクロール表示する。
        int widest = 0;
        for (String choice : choices) {
            widest = Math.max(widest, this.font.width(label(choice)) + TEXT_LEFT_OFFSET + TEXT_RIGHT_PAD + 2);
        }
        int fit = (this.width - SCREEN_MARGIN * 2 - PAD * 2 - (columns - 1) * COLUMN_GAP) / columns;
        this.buttonW = Math.max(MIN_BUTTON_W, Math.min(Math.min(MAX_BUTTON_W, widest), fit));

        int titleMinPanelW = PAD * 2 + this.font.width(this.title) + WashokuGuiPanel.SEAL_SIZE + 10;
        int gridW = columns * this.buttonW + (columns - 1) * COLUMN_GAP;
        this.panelWidth = Math.max(Math.max(MIN_IMAGE_W, titleMinPanelW), PAD * 2 + gridW);
        if (columns == 1) {
            this.buttonW = Math.min(MAX_BUTTON_W, Math.max(this.buttonW, this.panelWidth - PAD * 2));
            gridW = this.buttonW;
        }
        this.panelHeight = TOP + this.rows * STEP - (STEP - BUTTON_H) + PAD;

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
        for (int i = 0; i < choices.size(); i++) {
            String choice = choices.get(i);
            Component label = label(choice);
            int index = i;
            addRenderableWidget(new DishChoiceButton(
                    gridStartX + (i / this.rows) * (this.buttonW + COLUMN_GAP),
                    y + TOP + (i % this.rows) * STEP,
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
    }

    //? if >=26.1 {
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
            if (this.isHoveredOrFocused()) {
                return WashokuGuiPanel.WoodButtonState.HOVER;
            }
            return WashokuGuiPanel.WoodButtonState.NORMAL;
        }

        //? if >=26.1 {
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
