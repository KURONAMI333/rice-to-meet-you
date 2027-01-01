package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.CompatDishGate;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.register.CreativeTabOrder.TabGroup;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTab {

    public static final ResourceKey<CreativeModeTab> MAIN_KEY = tabKey("a_kitchen");
    public static final ResourceKey<CreativeModeTab> DISHES_KEY = tabKey("b_dishes");
    public static final ResourceKey<CreativeModeTab> INGREDIENTS_KEY = tabKey("c_ingredients");

    public static final RegistrationProvider<CreativeModeTab> TABS =
            RegistrationProvider.get(Registries.CREATIVE_MODE_TAB, RiceToMeetYou.MODID);

    private ModCreativeTab() {
    }

    private static ResourceKey<CreativeModeTab> tabKey(String path) {
        return ResourceKey.create(
                Registries.CREATIVE_MODE_TAB,
                //? if >=1.21.11 {
                /*net.minecraft.resources.Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, path));
                *///?} else {
                com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, path));
                //?}
    }

    public static void init() {
        registerTab("a_kitchen", "itemGroup.rice_to_meet_you.kitchen",
                () -> new ItemStack(ModItems.KAMADO.get()), TabGroup.MAIN);
        registerTab("b_dishes", "itemGroup.rice_to_meet_you.dishes",
                () -> new ItemStack(ModItems.COOKED_RICE.get()), TabGroup.DISHES);
        registerTab("c_ingredients", "itemGroup.rice_to_meet_you.ingredients",
                () -> new ItemStack(ModCrops.produce("rice").asItem()), TabGroup.INGREDIENTS);
    }

    private static void registerTab(String id, String titleKey,
                                    java.util.function.Supplier<ItemStack> icon, TabGroup group) {
        TABS.register(id, () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable(titleKey))
                .icon(icon)
                //? if >=26.1 {
                /*// 26.x は CreativeModeTab.Output が protected のため、ローダー側のタブ内容イベントから供給する。
                *///?} else {
                .displayItems((parameters, output) -> {
                    orderedItemsForTab(group, parameters.holders()).forEach(output::accept);
                })
                //?}
                .build());
    }

    /** 登録順ではなく進度順（CreativeTabOrder）に並べた全アイテム。 */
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

    /** 指定タブ（MAIN / DISHES / INGREDIENTS）へ入るアイテムを CreativeTabOrder 順で返す。 */
    public static java.util.List<Item> orderedItemsForTab(TabGroup group, HolderLookup.Provider holders) {
        return CreativeTabOrder.orderedItemsForTab(orderedItems(holders), group);
    }

    public static void forEachDisplayStack(TabGroup group, HolderLookup.Provider holders,
                                           java.util.function.Consumer<ItemStack> consumer) {
        orderedItemsForTab(group, holders).forEach(item -> consumer.accept(new ItemStack(item)));
    }
}
