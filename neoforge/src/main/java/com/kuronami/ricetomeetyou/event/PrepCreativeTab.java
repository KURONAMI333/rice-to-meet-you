package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class PrepCreativeTab {

    private static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS = tab("functional_blocks");
    private static final ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES = tab("tools_and_utilities");
    private static final ResourceKey<CreativeModeTab> FOOD_AND_DRINKS = tab("food_and_drinks");

    private PrepCreativeTab() {
    }

    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == FUNCTIONAL_BLOCKS) {
            event.accept(new net.minecraft.world.item.ItemStack(ModItems.PREP_TABLE_ITEM.get()));
        }
        if (event.getTabKey() == TOOLS_AND_UTILITIES) {
            event.accept(new net.minecraft.world.item.ItemStack(ModItems.KNIFE.get()));
        }
        if (event.getTabKey() == FOOD_AND_DRINKS) {
            event.accept(new net.minecraft.world.item.ItemStack(ModItems.SALMON_FILLET.get()));
            event.accept(new net.minecraft.world.item.ItemStack(ModItems.PUFFERFISH_FILLET.get()));
        }
    }

    private static ResourceKey<CreativeModeTab> tab(String name) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath("minecraft", name));
    }
}
