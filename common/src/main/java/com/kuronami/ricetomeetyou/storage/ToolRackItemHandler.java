package com.kuronami.ricetomeetyou.storage;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

public final class ToolRackItemHandler extends ItemStackHandler {

    private final ToolRackBlockEntity owner;

    public ToolRackItemHandler(ToolRackBlockEntity owner) {
        super(StorageRules.TOOL_RACK_CAPACITY);
        this.owner = owner;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return StorageRules.acceptsTool(StackView.id(stack), StackView.tags(stack));
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.owner.setChanged();
        this.owner.syncToClients();
    }
}
