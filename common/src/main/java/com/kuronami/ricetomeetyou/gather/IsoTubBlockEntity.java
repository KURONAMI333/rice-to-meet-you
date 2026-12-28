package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.storage.ItemPort;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
//? if >=1.21.11 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 磯桶の中身。9スロット。 */
public final class IsoTubBlockEntity extends BlockEntity {

    public static final int SLOTS = 9;

    private final SimpleContainer contents = new SimpleContainer(SLOTS);
    private final ItemPort port;

    public IsoTubBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ISO_TUB.get(), pos, state);
        this.port = new ItemPort(SLOTS, 64, stack -> true,
                slot -> this.contents.getItem(slot),
                this::insertThroughPort,
                this::extractThroughPort);
    }

    public ItemPort itemPort() {
        return this.port;
    }

    private ItemStack insertThroughPort(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || slot < 0 || slot >= SLOTS || !this.contents.canPlaceItem(slot, stack)) {
            return stack;
        }
        ItemStack current = this.contents.getItem(slot);
        if (!current.isEmpty() && !com.kuronami.ricetomeetyou.compat.ItemStacks.same(current, stack)) {
            return stack;
        }
        int limit = Math.min(64, stack.getMaxStackSize()) - current.getCount();
        if (limit <= 0) {
            return stack;
        }
        int moved = Math.min(limit, stack.getCount());
        if (!simulate) {
            if (current.isEmpty()) {
                this.contents.setItem(slot, stack.copyWithCount(moved));
            } else {
                current.grow(moved);
            }
            this.markContentsChanged();
        }
        return moved == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
    }

    private ItemStack extractThroughPort(int slot, int amount, boolean simulate) {
        if (amount <= 0 || slot < 0 || slot >= SLOTS) {
            return ItemStack.EMPTY;
        }
        ItemStack current = this.contents.getItem(slot);
        if (current.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int toTake = Math.min(Math.min(amount, current.getMaxStackSize()), current.getCount());
        // 減らす前に写す（全部取ると current が空になり、空の写しが返って中身が消える）。
        ItemStack taken = current.copyWithCount(toTake);
        if (!simulate) {
            current.shrink(toTake);
            this.markContentsChanged();
        }
        return taken;
    }

    public Container contents() {
        return this.contents;
    }

    public void dropContents() {
        if (this.level != null && !this.level.isClientSide()) {
            for (int i = 0; i < this.contents.getContainerSize(); i++) {
                ItemStack stack = this.contents.getItem(i);
                if (!stack.isEmpty()) {
                    net.minecraft.world.Containers.dropItemStack(this.level, this.worldPosition.getX() + 0.5D,
                            this.worldPosition.getY() + 0.5D, this.worldPosition.getZ() + 0.5D, stack.copy());
                }
            }
        }
        this.contents.clearContent();
        this.markContentsChanged();
    }

    //? if >=1.21.11 {
    /*@Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropContents();
    }
    *///?}

    public void markContentsChanged() {
        this.setChanged();
    }

    //? if >=1.21.11 {
    /*protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.contents.getItems());
    }
    *///?} else if >=1.21 {
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.contents.getItems(), registries);
    }

    //?} else if <1.21 {
    /*    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, com.kuronami.ricetomeetyou.compat.Containers1201.itemsOf(this.contents));
    }
    *///?}
    //? if >=1.21.11 {
    /*protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.contents.getItems());
    }
    *///?} else if >=1.21 {
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, this.contents.getItems(), registries);
    }

    //?} else if <1.21 {
    /*    public void load(CompoundTag tag) {
        super.load(tag);
        com.kuronami.ricetomeetyou.compat.Containers1201.loadAll(tag, this.contents);
    }
    *///?}
}
