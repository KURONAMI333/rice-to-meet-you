package com.kuronami.ricetomeetyou.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

class ItemPortTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    /** 更新パケットやチャンクの読み直しで、サーバーで空になった枠がクライアントに残らないこと。 */
    @Test
    void deserializingAnEmptyPortClearsSlotsThatWereFilled() {
        //? if >=1.21.11 {
        /*HolderLookup.Provider registries = VanillaRegistries.createWorldLookup();
        var emptyInput = net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, registries, new CompoundTag());

        ItemPort client = new ItemPort(3, 64, stack -> true);
        client.insertItem(1, new ItemStack(Items.WHEAT, 5), false);
        client.deserialize(emptyInput);
        *///?} else if >=1.21 {
        HolderLookup.Provider registries = VanillaRegistries.createLookup();
        ItemPort empty = new ItemPort(3, 64, stack -> true);
        CompoundTag emptyTag = empty.serialize(registries);

        ItemPort client = new ItemPort(3, 64, stack -> true);
        client.insertItem(1, new ItemStack(Items.WHEAT, 5), false);
        client.deserialize(registries, emptyTag);
        //?} else {
        /*ItemPort empty = new ItemPort(3, 64, stack -> true);
        CompoundTag emptyTag = empty.serialize();

        ItemPort client = new ItemPort(3, 64, stack -> true);
        client.insertItem(1, new ItemStack(Items.WHEAT, 5), false);
        client.deserialize(emptyTag);
        *///?}

        for (int i = 0; i < client.getSlots(); i++) {
            assertTrue(client.getStackInSlot(i).isEmpty(), "slot " + i + " kept a stale stack");
        }
    }

    /** 成分（出来・大きさ・毒印）の違う物は、同じアイテムでも同じ枠に重ならないこと（パイプ・ホッパー経由）。 */
    @Test
    void doesNotStackItemsWithDifferentComponents() {
        ItemPort port = new ItemPort(1, 64, stack -> true);
        ItemStack marked = new ItemStack(Items.COD, 3);
        com.kuronami.ricetomeetyou.compat.ItemStacks.setCustomName(marked, Component.literal("superb"));
        port.insertItem(0, marked, false);

        ItemStack plain = new ItemStack(Items.COD, 2);
        ItemStack rest = port.insertItem(0, plain, false);

        assertEquals(2, rest.getCount(), "a stack with different components was merged");
        assertEquals(3, port.getStackInSlot(0).getCount());
        assertEquals("superb", com.kuronami.ricetomeetyou.compat.ItemStacks.customName(port.getStackInSlot(0)).getString());

        ItemStack same = marked.copyWithCount(4);
        assertTrue(port.insertItem(0, same, false).isEmpty(), "an identical stack was refused");
        assertEquals(7, port.getStackInSlot(0).getCount());
    }
}
