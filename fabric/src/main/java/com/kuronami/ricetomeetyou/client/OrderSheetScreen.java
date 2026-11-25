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

    private static final int WIDTH = 380;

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
                .pos(this.panelX + 8, this.panelY + 26).size(88, 20).build());
        addRenderableWidget(Button.builder(Component.translatable(OrderSheet.formLangKey(RamenStyles.ICHIRAN)),
                button -> switchForm(RamenStyles.ICHIRAN))
                .pos(this.panelX + 100, this.panelY + 26).size(88, 20).build());

        List<OrderSheet.Item> items = OrderSheet.itemsFor(this.dishId);
        for (int i = 0; i < items.size(); i++) {
            int row = i;
            for (int level = 0; level < items.get(i).levels(); level++) {
                int step = level;
                addRenderableWidget(Button.builder(
                        Component.translatable(OrderSheet.levelKey(this.dishId, row, step)),
                        button -> values()[row] = step)
                        .pos(this.panelX + 100 + step * 54, this.panelY + 60 + i * 38)
                        .size(50, 18)
                        .build());
            }
        }

        addRenderableWidget(Button.builder(Component.translatable(OrderSheet.LANG_PREFIX + ".done"),
                button -> send())
                .pos(this.panelX + 8, this.panelY + panelHeight() - 28).size(120, 20).build());
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(this.font, this.title, this.panelX + 8, this.panelY + 8, 0xFFFFFFFF, false);
        List<OrderSheet.Item> items = OrderSheet.itemsFor(this.dishId);
        for (int i = 0; i < items.size(); i++) {
            graphics.text(this.font, Component.translatable(OrderSheet.itemKey(this.dishId, i)),
                    this.panelX + 8, this.panelY + 62 + i * 38, 0xFFFFFFFF, false);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(this.panelX, this.panelY, this.panelX + WIDTH,
                this.panelY + panelHeight(), 0xE0101010);
    }
    *///?} else {
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(this.font, this.title, this.panelX + 8, this.panelY + 8, 0xFFFFFF, false);
        List<OrderSheet.Item> items = OrderSheet.itemsFor(this.dishId);
        for (int i = 0; i < items.size(); i++) {
            graphics.drawString(this.font,
                    Component.translatable(OrderSheet.itemKey(this.dishId, i)),
                    this.panelX + 8, this.panelY + 62 + i * 38, 0xFFFFFF, false);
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
        graphics.fill(this.panelX, this.panelY, this.panelX + WIDTH,
                this.panelY + panelHeight(), 0xE0101010);
    }
    //?}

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
