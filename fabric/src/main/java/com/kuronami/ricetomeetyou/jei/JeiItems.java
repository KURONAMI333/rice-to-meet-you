package com.kuronami.ricetomeetyou.jei;

import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class JeiItems {

    private JeiItems() {
    }

    static Item item(String id) {
        //? if >=1.21.11 {
        /* Identifier location = id.contains(":")
        *///?} else {
        ResourceLocation location = id.contains(":")
        //?}
                //? if >=1.21.11 {
                /* ? Identifier.parse(id)
                *///?} else if >=1.21 {
                ? ResourceLocation.parse(id)
                //?} else {
                /* ? com.kuronami.ricetomeetyou.compat.RL.of(id)
                *///?}
                //? if >=1.21.11 {
                /* : Identifier.fromNamespaceAndPath("rice_to_meet_you", id);
                *///?} else if >=1.21 {
                : ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", id);
                //?} else {
                /* : com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", id);
                *///?}
        //? if >=26.1 {
        /* Item item = BuiltInRegistries.ITEM.get(location).map(holder -> holder.value()).orElse(null);
        *///?} else {

        Item item = BuiltInRegistries.ITEM.get(location);
        //?}
        return item == null ? Items.AIR : item;
    }

    static ItemStack stack(String id) {
        Item item = item(id);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }
}
