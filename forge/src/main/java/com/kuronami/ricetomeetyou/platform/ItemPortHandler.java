package com.kuronami.ricetomeetyou.platform;

import com.kuronami.ricetomeetyou.storage.ItemPort;

//? if >=1.21.11 {
/* import net.minecraft.world.item.ItemStack;
import net.minecraftforge.transfer.ResourceHandler;
import net.minecraftforge.transfer.item.ItemResource;
import net.minecraftforge.transfer.transaction.SnapshotJournal;
import net.minecraftforge.transfer.transaction.TransactionContext;

// 26.x の transfer API へ ItemPort を見せる。
// ItemPort の口は器・罠・生け簀などの独自の出し入れ（受け付けない向き・出力だけ抜ける等）を通すので、
// 中身を直接書き戻す手段が無い。取り消し（ホッパーの試し入れ等で transaction が abort される）で
// 出し入れを逆向きに通すと、入らない口・抜けない口で品が増えたり消えたりする。
// そこで transaction の間は口へ触れず、入れた数・抜いた数を枠ごとに積んでおき、
// root の commit で初めて口へ通す。同じ枠への出し入れの混在は断る。
public final class ItemPortHandler extends SnapshotJournal<ItemPortHandler.Pending[]> implements ResourceHandler<ItemResource> {

    private final ItemPort port;
    private Pending[] pending;

    public ItemPortHandler(ItemPort port) {
        this.port = port;
        this.pending = new Pending[port.getSlots()];
    }

    @Override
    public int size() {
        return this.port.getSlots();
    }

    @Override
    public ItemResource getResource(int index) {
        ItemResource real = ItemResource.of(this.port.getStackInSlot(index));
        Pending p = this.pending[index];
        if (p != null && p.inserted > 0 && real.isEmpty()) {
            return p.resource;
        }
        if (p != null && p.extracted > 0 && this.port.getStackInSlot(index).getCount() <= p.extracted) {
            return ItemResource.EMPTY;
        }
        return real;
    }

    @Override
    public long getAmountAsLong(int index) {
        Pending p = this.pending[index];
        int real = this.port.getStackInSlot(index).getCount();
        return p == null ? real : Math.max(0, real + p.inserted - p.extracted);
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return resource.isEmpty() || isValid(index, resource) ? this.port.getSlotLimit(index) : 0;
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
        Pending p = this.pending[index];
        if (p != null && (p.extracted > 0 || (p.inserted > 0 && !p.resource.equals(resource)))) {
            return 0;
        }
        int before = p == null ? 0 : p.inserted;
        ItemStack remainder = this.port.insertItem(index, resource.toStack(before + amount), true);
        int inserted = before + amount - remainder.getCount() - before;
        if (inserted <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        this.pending[index] = new Pending(resource, before + inserted, 0);
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || resource.isEmpty() || index < 0 || index >= size()) {
            return 0;
        }
        Pending p = this.pending[index];
        if (p != null && p.inserted > 0) {
            return 0;
        }
        if (!ItemResource.of(this.port.getStackInSlot(index)).equals(resource)) {
            return 0;
        }
        int before = p == null ? 0 : p.extracted;
        ItemStack simulated = this.port.extractItem(index, before + amount, true);
        if (simulated.isEmpty() || !resource.matches(simulated)) {
            return 0;
        }
        int extracted = simulated.getCount() - before;
        if (extracted <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        this.pending[index] = new Pending(resource, 0, before + extracted);
        return extracted;
    }

    @Override
    protected Pending[] createSnapshot() {
        return this.pending.clone();
    }

    @Override
    protected void revertToSnapshot(Pending[] snapshot) {
        this.pending = snapshot;
    }

    @Override
    protected void onRootCommit(Pending[] originalState) {
        Pending[] applied = this.pending;
        this.pending = new Pending[applied.length];
        for (int slot = 0; slot < applied.length; slot++) {
            Pending p = applied[slot];
            if (p == null) {
                continue;
            }
            if (p.inserted > 0) {
                this.port.insertItem(slot, p.resource.toStack(p.inserted), false);
            } else if (p.extracted > 0) {
                this.port.extractItem(slot, p.extracted, false);
            }
        }
    }

    record Pending(ItemResource resource, int inserted, int extracted) {
    }
}
*///?} else {
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

import java.util.function.Supplier;

public final class ItemPortHandler implements IItemHandler, ICapabilityProvider {

    private final Supplier<ItemPort> portSupplier;
    private final LazyOptional<IItemHandler> holder = LazyOptional.of(() -> this);
    private ItemPort port;

    public ItemPortHandler(ItemPort port) {
        this(() -> port);
    }

    private ItemPortHandler(Supplier<ItemPort> portSupplier) {
        this.portSupplier = portSupplier;
    }

    public static ItemPortHandler provider(ItemPort port) {
        return new ItemPortHandler(port);
    }

    public static ItemPortHandler lazy(Supplier<ItemPort> portSupplier) {
        return new ItemPortHandler(portSupplier);
    }

    private ItemPort port() {
        if (this.port == null) {
            this.port = this.portSupplier.get();
        }
        return this.port;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.ITEM_HANDLER ? this.holder.cast() : LazyOptional.empty();
    }

    /** BE の invalidateCaps から呼ぶ。Forge 47 では LazyOptional を保持する側が無効化する。 */
    public void invalidate() {
        this.holder.invalidate();
    }

    @Override
    public int getSlots() {
        return this.port().getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.port().getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return this.port().insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return this.port().extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return this.port().getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return this.port().isItemValid(slot, stack);
    }
}
//?}
