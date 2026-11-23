package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ServingVesselScreen extends AbstractContainerScreen<ServingVesselMenu> {

    public ServingVesselScreen(ServingVesselMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 160;
        this.imageHeight = 140;
    }

    @Override
    protected void init() {
        super.init();
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        var choices = this.menu.choices();
        for (int i = 0; i < choices.size(); i++) {
            String choice = choices.get(i);
            Component label = Component.translatable("item." + choice.replace(':', '.'));
            int index = i;
            addRenderableWidget(Button.builder(label, button -> this.menu.select(index))
                    .pos(x + 12, y + 20 + i * 22)
                    .size(136, 20)
                    .build());
        }
        if (com.kuronami.ricetomeetyou.serving.VesselCatalog.DONBURI.id()
                .equals(this.menu.definition().id()) && this.menu.vessel() != null) {
            var vessel = this.menu.vessel();
            addRenderableWidget(Button.builder(
                    Component.translatable(com.kuronami.ricetomeetyou.dish.OrderSheet.LANG_PREFIX),
                    button -> this.minecraft.setScreen(new OrderSheetScreen(
                            vessel.getBlockPos(), vessel.ramenOrder())))
                    .pos(x + 12, y + 22 + choices.size() * 22)
                    .size(136, 20)
                    .build());
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF373737);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 12, 8, 0xFFFFFF, false);
    }
}
