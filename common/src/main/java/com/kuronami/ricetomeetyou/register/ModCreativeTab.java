package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.CompatDishGate;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTab {

    public static final ResourceKey<CreativeModeTab> MAIN_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            //? if >=1.21.11 {
            /*net.minecraft.resources.Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "main"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "main"));
            //?}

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
                    orderedItems(parameters.holders()).forEach(output::accept);
                })
                *///?}
                .build());
    }

    /** 登録順ではなく進度順（CreativeTabOrder）に並べたアイテム。 */
    public static java.util.List<Item> orderedItems() {
        return orderedItems(null);
    }

    public static java.util.List<Item> orderedItems(HolderLookup.Provider holders) {
        java.util.List<Item> items = new java.util.ArrayList<>();
        ModItems.ITEMS.getEntries().forEach(holder -> {
            Item item = holder.get();
            if (CompatDishGate.isUnlocked(item, holders)) {
                items.add(item);
            }
        });
        return CreativeTabOrder.orderedItems(items);
    }

    /** 1.21.2+ は CreativeModeTab.Output が protected で common から埋められないため、ローダー側のタブ内容イベントから使う。 */
    public static void forEachDisplayStack(java.util.function.Consumer<ItemStack> consumer) {
        forEachDisplayStack(null, consumer);
    }

    public static void forEachDisplayStack(HolderLookup.Provider holders,
                                           java.util.function.Consumer<ItemStack> consumer) {
        orderedItems(holders).forEach(item -> consumer.accept(new ItemStack(item)));
    }
}
