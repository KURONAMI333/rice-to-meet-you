package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;

//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ServingVesselScreen extends AbstractContainerScreen<ServingVesselMenu> {

    private static final int PAD = 14;
    private static final int TOP = 26;
    private static final int BUTTON_W = 136;
    private static final int BUTTON_H = 20;
    private static final int STEP = 22;
    private static final int COLUMN_GAP = 4;
    private static final int LABEL_PAD = 12;
    private static final int MIN_BUTTON_W = 48;
    private static final int ICON_W = 22;
    private static final int MIN_IMAGE_W = 120;
    private static final int SCREEN_MARGIN = 4;

    private int panelWidth = 160;
    private int panelHeight = 96;
    private int buttonW = BUTTON_W;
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
        int maxRows = Math.max(1, (this.height - TOP - PAD) / STEP);
        int columns = (n + maxRows - 1) / maxRows;
        this.rows = (n + columns - 1) / columns;
        // ボタンの幅は一番長い料理名に合わせ、列を並べて画面の幅を超えるなら縮める（収まらない名前はボタンが流して見せる）。
        int widest = 0;
        for (String choice : choices) {
            //? if >=26.1 {
            /*widest = Math.max(widest, this.font.width(label(choice)) + LABEL_PAD + ICON_W * 2);
            *///?} else {
            widest = Math.max(widest, this.font.width(label(choice)) + LABEL_PAD + ICON_W);
            //?}
        }
        int fit = (this.width - SCREEN_MARGIN * 2 - PAD * 2 - (columns - 1) * COLUMN_GAP) / columns;
        this.buttonW = Math.max(MIN_BUTTON_W, Math.min(Math.min(BUTTON_W, widest), fit));
        this.panelWidth = Math.max(MIN_IMAGE_W, PAD * 2 + columns * buttonW + (columns - 1) * COLUMN_GAP);
        this.panelHeight = TOP + rows * STEP + PAD - (STEP - BUTTON_H);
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
        for (int i = 0; i < choices.size(); i++) {
            String choice = choices.get(i);
            Component label = label(choice);
            int index = i;
            addRenderableWidget(new DishChoiceButton(x + PAD + (i / rows) * (buttonW + COLUMN_GAP), y + TOP + (i % rows) * STEP, buttonW, BUTTON_H, label, button -> {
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
            }, iconFor(choice)));
        }
    }

    //? if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        WashokuGuiPanel.drawPanel(graphics, x, y, this.panelWidth, this.panelHeight);
        WashokuGuiPanel.drawDivider(graphics, x + 12, y + 20, this.panelWidth - 24);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(this.font, this.title, 12, 8, 0xFF2B2218, false);
    }
    *///?} else {
    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        WashokuGuiPanel.drawPanel(graphics, x, y, this.imageWidth, this.imageHeight);
        WashokuGuiPanel.drawDivider(graphics, x + 12, y + 20, this.imageWidth - 24);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 12, 8, 0x2B2218, false);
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

        private final ItemStack icon;

        DishChoiceButton(int x, int y, int width, int height, Component message, Button.OnPress onPress, ItemStack icon) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.icon = icon;
        }

        //? if >=26.1 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            extractDefaultSprite(graphics);
            extractScrollingStringOverContents(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE), getMessage(), ICON_W);
            if (!this.icon.isEmpty()) {
                graphics.item(this.icon, getX() + 3, getY() + 2);
            }
        }
        *///?} else {
        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            super.renderWidget(graphics, mouseX, mouseY, partialTick);
            if (!this.icon.isEmpty()) {
                graphics.renderItem(this.icon, getX() + 3, getY() + 2);
            }
        }

        @Override
        public void renderString(GuiGraphics graphics, net.minecraft.client.gui.Font font, int color) {
            renderScrollingString(graphics, font, getMessage(), getX() + ICON_W, getY(), getX() + getWidth() - 4, getY() + getHeight(), color);
        }
        //?}
    }
}
