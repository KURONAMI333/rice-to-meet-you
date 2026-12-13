package com.kuronami.ricetomeetyou.client;

import java.util.List;

import com.kuronami.ricetomeetyou.dish.OrderSheet;
import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.network.RamenOrderPayload;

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

    private static final int WIDTH = 396;
    private static final int LEFT = 14;
    private static final int FORM_Y = 26;
    private static final int FORM_W = 88;
    private static final int FORM_H = 20;
    private static final int FORM_GAP = 4;
    private static final int LEVEL_X = 100;
    private static final int LEVEL_Y = 60;
    private static final int ROW_H = 38;
    private static final int LEVEL_W = 50;
    private static final int LEVEL_H = 18;

    private final BlockPos pos;
    private final int[] jiroValues = OrderSheet.defaults(RamenStyles.JIRO);
    private final int[] ichiranValues = OrderSheet.defaults(RamenStyles.ICHIRAN);
    private String dishId = RamenStyles.JIRO;
    private int panelX;
    private int panelY;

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
        this.panelX = (this.width - WIDTH) / 2;
        this.panelY = (this.height - panelHeight()) / 2;

        addRenderableWidget(Button.builder(Component.translatable(OrderSheet.formLangKey(RamenStyles.JIRO)),
                button -> switchForm(RamenStyles.JIRO))
                .pos(this.panelX + LEFT, this.panelY + FORM_Y).size(FORM_W, FORM_H).build());
        addRenderableWidget(Button.builder(Component.translatable(OrderSheet.formLangKey(RamenStyles.ICHIRAN)),
                button -> switchForm(RamenStyles.ICHIRAN))
                .pos(this.panelX + LEFT + FORM_W + FORM_GAP, this.panelY + FORM_Y).size(FORM_W, FORM_H).build());

        List<OrderSheet.Item> items = OrderSheet.itemsFor(this.dishId);
        for (int i = 0; i < items.size(); i++) {
            int row = i;
            for (int level = 0; level < items.get(i).levels(); level++) {
                int step = level;
                addRenderableWidget(Button.builder(
                        Component.translatable(OrderSheet.levelKey(this.dishId, row, step)),
                        button -> values()[row] = step)
                        .pos(this.panelX + LEVEL_X + step * 54, this.panelY + LEVEL_Y + i * ROW_H)
                        .size(LEVEL_W, LEVEL_H)
                        .build());
            }
        }

        addRenderableWidget(Button.builder(Component.translatable(OrderSheet.LANG_PREFIX + ".done"),
                button -> send())
                .pos(this.panelX + LEFT, this.panelY + panelHeight() - 28).size(120, 20).build());
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        drawSelections(graphics);
        graphics.text(this.font, this.title, this.panelX + LEFT, this.panelY + 8, 0xFF2B2218, false);
        List<OrderSheet.Item> items = OrderSheet.itemsFor(this.dishId);
        for (int i = 0; i < items.size(); i++) {
            graphics.text(this.font, Component.translatable(OrderSheet.itemKey(this.dishId, i)),
                    this.panelX + LEFT, this.panelY + LEVEL_Y + 2 + i * ROW_H, 0xFF2B2218, false);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        WashokuGuiPanel.drawPanel(graphics, this.panelX, this.panelY, WIDTH, panelHeight());
        WashokuGuiPanel.drawDivider(graphics, this.panelX + LEFT, this.panelY + 20, WIDTH - LEFT * 2);
    }
    *///?} else {
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21 {
        /*this.renderBackground(graphics);
        *///?}
        super.render(graphics, mouseX, mouseY, partialTick);
        drawSelections(graphics);
        graphics.drawString(this.font, this.title, this.panelX + LEFT, this.panelY + 8, 0x2B2218, false);
        List<OrderSheet.Item> items = OrderSheet.itemsFor(this.dishId);
        for (int i = 0; i < items.size(); i++) {
            graphics.drawString(this.font,
                    Component.translatable(OrderSheet.itemKey(this.dishId, i)),
                    this.panelX + LEFT, this.panelY + LEVEL_Y + 2 + i * ROW_H, 0x2B2218, false);
        }
    }

    @Override
    //? if >=1.21 {
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
    //?} else {
    /*public void renderBackground(GuiGraphics graphics) {
        super.renderBackground(graphics);
    *///?}
        WashokuGuiPanel.drawPanel(graphics, this.panelX, this.panelY, WIDTH, panelHeight());
        WashokuGuiPanel.drawDivider(graphics, this.panelX + LEFT, this.panelY + 20, WIDTH - LEFT * 2);
    }
    //?}

    //? if >=26.1 {
    /*private void drawSelections(GuiGraphicsExtractor graphics) {
    *///?} else {
    private void drawSelections(GuiGraphics graphics) {
    //?}
        int formX = this.panelX + LEFT
                + (RamenStyles.JIRO.equals(this.dishId) ? 0 : FORM_W + FORM_GAP);
        WashokuGuiPanel.drawSelectionBox(graphics, formX - 1, this.panelY + FORM_Y - 1, FORM_W + 2, FORM_H + 2);
        int[] values = values();
        List<OrderSheet.Item> items = OrderSheet.itemsFor(this.dishId);
        for (int i = 0; i < items.size(); i++) {
            int step = values[i];
            WashokuGuiPanel.drawSelectionBox(graphics,
                    this.panelX + LEVEL_X + step * 54 - 1, this.panelY + LEVEL_Y + i * ROW_H - 1,
                    LEVEL_W + 2, LEVEL_H + 2);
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

    private int panelHeight() {
        return 100 + OrderSheet.itemsFor(this.dishId).size() * 38;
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
}
