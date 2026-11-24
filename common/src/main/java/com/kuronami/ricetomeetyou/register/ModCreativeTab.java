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
                .icon(() -> new ItemStack(ModItems.COOKED_RICE.get()))
                //? if >=1.21.2 {
                //?} else {
                /*.displayItems((parameters, output) -> {
                    ModItems.ITEMS.getEntries().forEach(holder -> output.accept(holder.get()));
                })
                *///?}
                .build());
    }

    /** 1.21.2+ は CreativeModeTab.Output が protected で common から埋められないため、ローダー側のタブ内容イベントから使う。 */
    public static void forEachDisplayStack(java.util.function.Consumer<ItemStack> consumer) {
        ModItems.ITEMS.getEntries().forEach(holder -> consumer.accept(new ItemStack(holder.get())));
    }
}
