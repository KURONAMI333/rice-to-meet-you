package com.kuronami.ricetomeetyou.storage;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

public final class FoodContainerItemHandler extends ItemStackHandler {

    private final StorageKind kind;
    private final FoodContainerBlockEntity owner;

    public FoodContainerItemHandler(StorageKind kind, FoodContainerBlockEntity owner) {
        super(1);
        this.kind = kind;
        this.owner = owner;
    }

    @Override
    public int getSlotLimit(int slot) {
        return this.kind.capacity();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        String incoming = StackView.id(stack);
        if (!StorageRules.acceptsFood(this.kind, incoming, StackView.tags(stack))) {
            return false;
        }
        ItemStack stored = this.getStackInSlot(0);
        String storedId = stored.isEmpty() ? null : StackView.id(stored);
        return StorageRules.canInsert(storedId, incoming, stored.getCount(), this.kind.capacity());
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.owner.setChanged();
        this.owner.syncToClients();
    }
}
