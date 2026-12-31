package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.client.SkillCheckClient;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class SkillCheckSelectedItemNameMixin {

    // 2 引数オーバーロードは Forge パッチ追加メソッドのため SRG リマップ対象外（remap = false）。
    @Inject(method = "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void riceToMeetYou$hideSelectedItemNameDuringSkillCheck(
            GuiGraphics guiGraphics, int yShift, CallbackInfo ci) {
        if (SkillCheckClient.isWorking()) {
            ci.cancel();
        }
    }
}
