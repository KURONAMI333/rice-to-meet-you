package com.kuronami.ricetomeetyou.platform;

import com.kuronami.ricetomeetyou.storage.ItemPort;

//? if >=1.21.11 {
/* import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class ItemPortHandler extends SnapshotJournal<ItemPortHandler.Snapshot> implements ResourceHandler<ItemResource> {

    private final ItemPort port;

    public ItemPortHandler(ItemPort port) {
        this.port = port;
    }

    @Override
    public int size() {
        return this.port.getSlots();
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(this.port.getStackInSlot(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return this.port.getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return isValid(index, resource) ? this.port.getSlotLimit(index) : 0;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return !resource.isEmpty() && this.port.isItemValid(index, resource.toStack());
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || resource.isEmpty() || index < 0 || index >= size()) {
            return 0;
        }
        ItemStack remainder = this.port.insertItem(index, resource.toStack(amount), true);
        int inserted = amount - remainder.getCount();
        if (inserted <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        this.port.insertItem(index, resource.toStack(amount), false);
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || resource.isEmpty() || index < 0 || index >= size()) {
            return 0;
        }
        if (!getResource(index).equals(resource)) {
            return 0;
        }
        ItemStack simulated = this.port.extractItem(index, amount, true);
        int extracted = simulated.getCount();
        if (extracted <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        this.port.extractItem(index, amount, false);
        return extracted;
    }

    @Override
    protected Snapshot createSnapshot() {
        List<ItemStack> stacks = new ArrayList<>();
        for (int slot = 0; slot < this.port.getSlots(); slot++) {
            stacks.add(this.port.getStackInSlot(slot).copy());
        }
        return new Snapshot(stacks);
    }

    @Override
    protected void revertToSnapshot(Snapshot snapshot) {
        for (int slot = 0; slot < this.port.getSlots(); slot++) {
            ItemStack wanted = snapshot.stacks().get(slot);
            ItemStack current = this.port.getStackInSlot(slot);
            if (ItemStack.isSameItemSameComponents(current, wanted) && current.getCount() == wanted.getCount()) {
                continue;
            }
            for (int guard = 0; guard < 64 && !this.port.getStackInSlot(slot).isEmpty(); guard++) {
                if (this.port.extractItem(slot, 64, false).isEmpty()) {
                    break;
                }
            }
            if (!wanted.isEmpty()) {
                this.port.insertItem(slot, wanted.copy(), false);
            }
        }
    }

    static final class Snapshot {
        private final List<ItemStack> stacks;

        private Snapshot(List<ItemStack> stacks) {
            this.stacks = stacks;
        }

        private List<ItemStack> stacks() {
            return this.stacks;
        }
    }
}
*///?} else {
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
//?}
