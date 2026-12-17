package com.kuronami.ricetomeetyou.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.GatherEffectScreenTooltipsEvent;

//? if <26.1 {
import com.google.common.collect.Ordering;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.ScreenEvent;
//?}

/** インベントリの効果ホバーに、和食 MOD の効果説明を添える。 */
@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
public final class EffectTooltipEvents {

    private EffectTooltipEvents() {
    }

    @SubscribeEvent
    static void addDescription(GatherEffectScreenTooltipsEvent event) {
        MobEffectInstance instance = event.getEffectInstance();
        Font font = Minecraft.getInstance().font;
        List<Component> lines = WashokuEffectTooltip.descriptionLines(instance, font);
        if (!lines.isEmpty()) {
            event.getTooltip().addAll(lines);
        }
    }

    //? if <26.1 {
    /** 1.21.1 の NeoForge は幅の広い表示でホバー用イベントを出さないので、描画後に説明だけ添える。 */
    @SubscribeEvent
    static void addWideDescription(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        if (!(screen instanceof EffectRenderingInventoryScreen<?> effectScreen)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        int i = effectScreen.getGuiLeft() + effectScreen.getXSize() + 2;
        int j = effectScreen.width - i;
        if (j < 120) {
            return;
        }
        List<MobEffectInstance> visible = new ArrayList<>();
        for (MobEffectInstance instance : mc.player.getActiveEffects()) {
            if (ClientHooks.shouldRenderEffect(instance)) {
                visible.add(instance);
            }
        }
        if (visible.isEmpty()) {
            return;
        }
        visible.sort(Ordering.natural());
        int k = visible.size() > 5 ? 132 / (visible.size() - 1) : 33;
        int mouseX = event.getMouseX();
        int mouseY = event.getMouseY();
        if (mouseX < i || mouseX > i + 120) {
            return;
        }
        int rowTop = effectScreen.getGuiTop();
        MobEffectInstance hovered = null;
        for (MobEffectInstance instance : visible) {
            if (mouseY >= rowTop && mouseY <= rowTop + k) {
                hovered = instance;
            }
            rowTop += k;
        }
        if (hovered == null) {
            return;
        }
        List<Component> lines = WashokuEffectTooltip.descriptionLines(hovered, mc.font);
        if (!lines.isEmpty()) {
            event.getGuiGraphics().renderTooltip(mc.font, lines, Optional.empty(), mouseX, mouseY);
        }
    }
    //?}
}
