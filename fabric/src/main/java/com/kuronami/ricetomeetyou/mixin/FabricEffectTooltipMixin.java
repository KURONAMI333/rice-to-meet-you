//? if >=26.1 {
/*package com.kuronami.ricetomeetyou.mixin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.google.common.collect.Ordering;
import com.kuronami.ricetomeetyou.client.WashokuEffectTooltip;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 26.x のバニラ EffectsInInventory に、ホバー中の効果の説明ツールチップを足す。
@Mixin(EffectsInInventory.class)
public abstract class FabricEffectTooltipMixin {

    @Shadow
    private AbstractContainerScreen<?> screen;

    @Shadow
    private Minecraft minecraft;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void riceToMeetYou$addDescription(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.minecraft.player == null || this.minecraft.level == null) {
            return;
        }
        AbstractContainerScreen<?> container = this.screen;
        ContainerScreenAccessor access = (ContainerScreenAccessor) (Object) container;
        int xo = access.riceToMeetYou$leftPos() + access.riceToMeetYou$imageWidth() + 2;
        int availableWidth = container.width - xo;
        if (availableWidth < 32) {
            return;
        }
        Collection<MobEffectInstance> active = this.minecraft.player.getActiveEffects();
        if (active.isEmpty()) {
            return;
        }
        int maxWidth = availableWidth >= 120 ? availableWidth - 7 : 32;
        int yStep = active.size() > 5 ? 132 / (active.size() - 1) : 33;
        List<MobEffectInstance> sorted = Ordering.natural().sortedCopy(active);
        int y = access.riceToMeetYou$topPos();
        Font font = container.getFont();
        for (MobEffectInstance instance : sorted) {
            Component name = riceToMeetYou$effectName(instance);
            Component duration = MobEffectUtil.formatDuration(instance, 1.0F,
                    this.minecraft.level.tickRateManager().tickrate());
            int nameWidth = 32 + font.width(name) + 7;
            int durationWidth = 32 + font.width(duration) + 7;
            int textureWidth = Math.min(maxWidth, Math.max(nameWidth, durationWidth));
            int maxTextWidth = textureWidth - 32 - 7;
            boolean compact = maxTextWidth <= 0 || font.width(name) > maxTextWidth;
            if (mouseX >= xo && mouseX <= xo + textureWidth && mouseY >= y && mouseY <= y + yStep) {
                List<Component> description = WashokuEffectTooltip.descriptionLines(instance, font);
                if (!description.isEmpty()) {
                    List<Component> lines = new ArrayList<>();
                    lines.add(WashokuEffectTooltip.styleWashokuTitle(instance, name));
                    if (compact) {
                        lines.add(duration);
                    }
                    lines.addAll(description);
                    graphics.setTooltipForNextFrame(font,
                            lines.stream().map(Component::getVisualOrderText).toList(),
                            Optional.empty(), DefaultTooltipPositioner.INSTANCE, mouseX, mouseY, true, null);
                }
                return;
            }
            y += yStep;
        }
    }

    private static Component riceToMeetYou$effectName(MobEffectInstance instance) {
        MutableComponent name = instance.getEffect().value().getDisplayName().copy();
        if (instance.getAmplifier() >= 1 && instance.getAmplifier() <= 9) {
            name.append(CommonComponents.SPACE)
                    .append(Component.translatable("enchantment.level." + (instance.getAmplifier() + 1)));
        }
        return name;
    }
}
*///?}
