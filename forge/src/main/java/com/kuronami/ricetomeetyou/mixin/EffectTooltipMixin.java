package com.kuronami.ricetomeetyou.mixin;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.client.WashokuEffectTooltip;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** インベントリの効果ホバーに、和食 MOD の効果説明を添える。 */
@Mixin(EffectRenderingInventoryScreen.class)
public abstract class EffectTooltipMixin<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {

    protected EffectTooltipMixin(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    /** 同じ描画でコンパクト表示のツールチップへ説明を足したか。広い表示の描画と二重にならないようにする。 */
    private static boolean riceToMeetYou$compactDescriptionAdded;

    @Inject(method = "renderEffects", at = @At("HEAD"))
    private void riceToMeetYou$resetFrame(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        riceToMeetYou$compactDescriptionAdded = false;
    }

    @ModifyArg(method = "renderEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;II)V"),
            index = 1)
    private List<Component> riceToMeetYou$addCompactDescription(List<Component> lines) {
        if (riceToMeetYou$compactDescriptionAdded) {
            return lines;
        }
        MobEffectInstance hovered = riceToMeetYou$findEffect(lines);
        if (hovered != null) {
            List<Component> description = WashokuEffectTooltip.descriptionLines(hovered, Minecraft.getInstance().font);
            List<Component> augmented = new ArrayList<>(lines);
            if (!augmented.isEmpty()) {
                augmented.set(0, WashokuEffectTooltip.styleWashokuTitle(hovered, augmented.get(0)));
            }
            if (!description.isEmpty()) {
                augmented.addAll(description);
                riceToMeetYou$compactDescriptionAdded = true;
                return augmented;
            }
            return augmented;
        }
        return lines;
    }

    @Inject(method = "renderEffects", at = @At("TAIL"))
    private void riceToMeetYou$addWideDescription(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        boolean compactAdded = riceToMeetYou$compactDescriptionAdded;
        riceToMeetYou$compactDescriptionAdded = false;
        if (compactAdded) {
            return;
        }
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
        if (k <= 0) {
            return;
        }
        if (mouseX < i || mouseX > i + 120) {
            return;
        }
        int rowTop = this.topPos;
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
            WashokuEffectTooltip.renderClamped(graphics, mc.font, lines, i, 120, rowTop + row * k);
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
