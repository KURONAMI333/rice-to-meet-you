package com.kuronami.ricetomeetyou.storage;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

class ItemPortTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    /** 更新パケットやチャンクの読み直しで、サーバーで空になった枠がクライアントに残らないこと。 */
    @Test
    void deserializingAnEmptyPortClearsSlotsThatWereFilled() {
        HolderLookup.Provider registries = VanillaRegistries.createLookup();
        ItemPort empty = new ItemPort(3, 64, stack -> true);
        CompoundTag emptyTag = empty.serialize(registries);

        ItemPort client = new ItemPort(3, 64, stack -> true);
        client.insertItem(1, new ItemStack(Items.WHEAT, 5), false);
        client.deserialize(registries, emptyTag);

        for (int i = 0; i < client.getSlots(); i++) {
            assertTrue(client.getStackInSlot(i).isEmpty(), "slot " + i + " kept a stale stack");
        }
    }
}
