package com.kuronami.ricetomeetyou.client;

import java.util.ArrayList;
import java.util.List;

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

    //? if <26.1 {
    /** 同じフレームで効果ツールチップのイベントが説明を足したか。描画後の広い表示と二重に出さない。 */
    private static boolean compactDescriptionAdded;
    //?}

    private EffectTooltipEvents() {
    }

    @SubscribeEvent
    static void addDescription(GatherEffectScreenTooltipsEvent event) {
        //? if <26.1 {
        if (compactDescriptionAdded) {
            return;
        }
        //?}
        MobEffectInstance instance = event.getEffectInstance();
        if (!WashokuEffectTooltip.isWashokuEffect(instance)) {
            return;
        }
        List<Component> tooltip = event.getTooltip();
        if (!tooltip.isEmpty()) {
            tooltip.set(0, WashokuEffectTooltip.styleWashokuTitle(instance, tooltip.get(0)));
        }
        Font font = Minecraft.getInstance().font;
        List<Component> lines = WashokuEffectTooltip.descriptionLines(instance, font);
        if (!lines.isEmpty()) {
            tooltip.addAll(lines);
            //? if <26.1 {
            compactDescriptionAdded = true;
            //?}
        }
    }

    //? if <26.1 {
    /** 1.21.1 の NeoForge は幅の広い表示でホバー用イベントを出さないので、描画後に説明だけ添える。 */
    @SubscribeEvent
    static void addWideDescription(ScreenEvent.Render.Post event) {
        boolean compactAdded = compactDescriptionAdded;
        compactDescriptionAdded = false;
        if (compactAdded) {
            return;
        }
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
        if (k <= 0) {
            return;
        }
        int mouseX = event.getMouseX();
        int mouseY = event.getMouseY();
        if (mouseX < i || mouseX > i + 120) {
            return;
        }
        int rowTop = effectScreen.getGuiTop();
        if (mouseY < rowTop) {
            return;
        }
        int row = (mouseY - rowTop) / k;
        if (row >= visible.size()) {
            return;
        }
        MobEffectInstance hovered = visible.get(row);
        List<Component> lines = WashokuEffectTooltip.wideTooltipLines(hovered, mc.font);
        if (!lines.isEmpty()) {
            WashokuEffectTooltip.renderClamped(event.getGuiGraphics(), mc.font, lines, i, 120,
                    rowTop + row * k);
        }
    }
    //?}
}
