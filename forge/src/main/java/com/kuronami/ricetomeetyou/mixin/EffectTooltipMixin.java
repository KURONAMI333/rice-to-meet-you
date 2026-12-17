package com.kuronami.ricetomeetyou.mixin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.kuronami.ricetomeetyou.client.WashokuEffectTooltip;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** インベントリの効果ホバーに、和食 MOD の効果説明を添える。 */
@Mixin(EffectRenderingInventoryScreen.class)
public abstract class EffectTooltipMixin {

    @Shadow
    protected int leftPos;

    @Shadow
    protected int topPos;

    @Shadow
    protected int imageWidth;

    @Shadow
    protected int width;

    @Redirect(method = "renderEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;II)V"))
    private void riceToMeetYou$addCompactDescription(GuiGraphics graphics, Font font, List<Component> lines,
            Optional<TooltipComponent> tooltipComponent, int mouseX, int mouseY) {
        List<Component> augmented = lines;
        MobEffectInstance hovered = riceToMeetYou$findEffect(lines);
        if (hovered != null) {
            List<Component> description = WashokuEffectTooltip.descriptionLines(hovered, font);
            if (!description.isEmpty()) {
                augmented = new ArrayList<>(lines);
                augmented.addAll(description);
            }
        }
        graphics.renderTooltip(font, augmented, tooltipComponent, mouseX, mouseY);
    }

    @Inject(method = "renderEffects", at = @At("TAIL"))
    private void riceToMeetYou$addWideDescription(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        int i = this.leftPos + this.imageWidth + 2;
        int j = this.width - i;
        if (j < 120) {
            return;
        }
        List<MobEffectInstance> visible = new ArrayList<>();
        for (MobEffectInstance instance : mc.player.getActiveEffects()) {
            if (ForgeHooksClient.shouldRenderEffect(instance)) {
                visible.add(instance);
            }
        }
        if (visible.isEmpty()) {
            return;
        }
        visible.sort(null);
        int k = visible.size() > 5 ? 132 / (visible.size() - 1) : 33;
        if (mouseX < i || mouseX > i + 120) {
            return;
        }
        int rowTop = this.topPos;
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
            graphics.renderTooltip(mc.font, lines, Optional.empty(), mouseX, mouseY);
        }
    }

    private static MobEffectInstance riceToMeetYou$findEffect(List<Component> lines) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || lines.isEmpty()) {
            return null;
        }
        String target = lines.get(0).getString();
        for (MobEffectInstance instance : mc.player.getActiveEffects()) {
            if (riceToMeetYou$effectName(instance).getString().equals(target)) {
                return instance;
            }
        }
        return null;
    }

    private static Component riceToMeetYou$effectName(MobEffectInstance instance) {
        MutableComponent name = instance.getEffect().getDisplayName().copy();
        if (instance.getAmplifier() >= 1 && instance.getAmplifier() <= 9) {
            name.append(CommonComponents.SPACE)
                    .append(Component.translatable("enchantment.level." + (instance.getAmplifier() + 1)));
        }
        return name;
    }
}
