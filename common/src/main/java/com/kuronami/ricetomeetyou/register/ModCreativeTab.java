package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTab {

    public static final RegistrationProvider<CreativeModeTab> TABS =
            RegistrationProvider.get(Registries.CREATIVE_MODE_TAB, RiceToMeetYou.MODID);

    private ModCreativeTab() {
    }

    public static void init() {
        TABS.register("main", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup.rice_to_meet_you"))
                .icon(() -> new ItemStack(ModItems.BASKET.get()))
                .displayItems((parameters, output) -> {
                    output.accept(ModItems.TOOL_RACK.get());
                    output.accept(ModItems.BASKET.get());
                    output.accept(ModItems.RICE_BIN.get());
                    output.accept(ModItems.JAR.get());
                    output.accept(ModItems.FISH_BOX.get());
                    output.accept(ModItems.HANGING.get());
                })
                .build());
    }
}
