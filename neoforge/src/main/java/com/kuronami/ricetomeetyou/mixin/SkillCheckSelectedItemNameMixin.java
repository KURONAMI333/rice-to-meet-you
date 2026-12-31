package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.client.SkillCheckClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;

@Mixin(Hud.class)
public abstract class SkillCheckSelectedItemNameMixin {

    @Inject(method = "extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;I)V",
            at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$hideSelectedItemNameDuringSkillCheck(
            GuiGraphicsExtractor guiGraphics, int yShift, CallbackInfo ci) {
        if (SkillCheckClient.isWorking()) {
            ci.cancel();
        }
    }
}
*///?} else {
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;

@Mixin(Gui.class)
public abstract class SkillCheckSelectedItemNameMixin {

    @Inject(method = "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V",
            at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$hideSelectedItemNameDuringSkillCheck(
            GuiGraphics guiGraphics, int yShift, CallbackInfo ci) {
        if (SkillCheckClient.isWorking()) {
            ci.cancel();
        }
    }
}
//?}
