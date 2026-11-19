package com.kuronami.ricetomeetyou.platform;

import com.kuronami.ricetomeetyou.storage.ItemPort;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

public final class ItemPortHandler implements IItemHandler {

    private final ItemPort port;

    public ItemPortHandler(ItemPort port) {
        this.port = port;
    }

    @Override
    public int getSlots() {
        return this.port.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.port.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return this.port.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return this.port.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return this.port.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return this.port.isItemValid(slot, stack);
    }
}
