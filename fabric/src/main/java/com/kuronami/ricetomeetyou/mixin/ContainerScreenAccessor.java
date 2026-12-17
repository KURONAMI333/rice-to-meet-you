package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {

    @Accessor("leftPos")
    int riceToMeetYou$leftPos();

    @Accessor("topPos")
    int riceToMeetYou$topPos();

    @Accessor("imageWidth")
    int riceToMeetYou$imageWidth();
}
