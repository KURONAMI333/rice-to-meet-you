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
        if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, stack)) {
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

    public void markContentsChanged() {
        this.setChanged();
    }

    @Override
    //? if >=1.21.11 {
    /*protected void saveAdditional(ValueOutput output) {
        HolderLookup.Provider registries = this.level == null ? null : this.level.registryAccess();
        CompoundTag tag = new CompoundTag();
    *///?} else {
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    //?}
        //? if <1.21.11 {
        super.saveAdditional(tag, registries);
        //?}
        ContainerHelper.saveAllItems(tag, this.contents.getItems(), registries);
    
            //? if >=1.21.11 {
            /*output.store("legacy", CompoundTag.CODEC, tag);
            *///?}
    }

    @Override
    //? if >=1.21.11 {
    /*protected void loadAdditional(ValueInput input) {
        HolderLookup.Provider registries = this.level == null ? null : this.level.registryAccess();
        CompoundTag tag = input.read("legacy", CompoundTag.CODEC).orElseGet(CompoundTag::new);
    *///?} else {
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    //?}
        //? if <1.21.11 {
        super.loadAdditional(tag, registries);
        //?}
        ContainerHelper.loadAllItems(tag, this.contents.getItems(), registries);
    
    }
}
