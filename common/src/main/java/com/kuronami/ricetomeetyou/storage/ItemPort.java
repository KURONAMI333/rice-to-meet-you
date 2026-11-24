package com.kuronami.ricetomeetyou.storage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.11 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}

public final class ItemPort {

    @FunctionalInterface
    public interface Inserter {
        ItemStack insert(int slot, ItemStack stack, boolean simulate);
    }

    @FunctionalInterface
    public interface Extractor {
        ItemStack extract(int slot, int amount, boolean simulate);
    }

    private final int slotLimit;
    private final Predicate<ItemStack> filter;
    private final List<ItemStack> stacks;
    private Runnable onChange = () -> {
    };

    @Nullable
    private Function<Integer, ItemStack> stackReader;
    @Nullable
    private Inserter inserter;
    @Nullable
    private Extractor extractor;

    public ItemPort(int slots, int slotLimit, Predicate<ItemStack> filter) {
        this.slotLimit = slotLimit;
        this.filter = filter;
        this.stacks = new ArrayList<>(slots);
        for (int slot = 0; slot < slots; slot++) {
            this.stacks.add(ItemStack.EMPTY);
        }
    }

    public ItemPort(int slots, int slotLimit, Predicate<ItemStack> filter,
            Function<Integer, ItemStack> stackReader, Inserter inserter, Extractor extractor) {
        this(slots, slotLimit, filter);
        this.stackReader = stackReader;
        this.inserter = inserter;
        this.extractor = extractor;
    }

    public void setOnChange(Runnable onChange) {
        this.onChange = onChange;
    }

    public int getSlots() {
        return this.stacks.size();
    }

    public ItemStack getStackInSlot(int slot) {
        return this.stackReader != null ? this.stackReader.apply(slot) : this.stacks.get(slot);
    }

    public int getSlotLimit(int slot) {
        return this.slotLimit;
    }

    private int getStackLimit(int slot, ItemStack stack) {
        return Math.min(this.slotLimit, stack.getMaxStackSize());
    }

    public boolean isItemValid(int slot, ItemStack stack) {
        if (this.inserter != null) {
            return !stack.isEmpty() && this.inserter.insert(slot, stack, true).getCount() < stack.getCount();
        }
        if (stack.isEmpty() || !this.filter.test(stack)) {
            return false;
        }
        ItemStack current = this.stacks.get(slot);
        // Stack only identical items: quality, size and poison marks live in data components,
        // so matching the id alone would let a poor dish join a superb stack and become superb.
        if (!current.isEmpty() && !com.kuronami.ricetomeetyou.compat.ItemStacks.same(current, stack)) {
            return false;
        }
        @Nullable
        String currentId = current.isEmpty() ? null : StackView.id(current);
        return StorageRules.canInsert(currentId, StackView.id(stack), current.getCount(), this.slotLimit);
    }

    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (this.inserter != null) {
            return this.inserter.insert(slot, stack, simulate);
        }
        if (stack.isEmpty() || !this.isItemValid(slot, stack)) {
            return stack;
        }
        ItemStack current = this.stacks.get(slot);
        int limit = this.getStackLimit(slot, stack) - current.getCount();
        if (limit <= 0) {
            return stack;
        }
        boolean reachedLimit = stack.getCount() > limit;
        if (!simulate) {
            if (current.isEmpty()) {
                this.stacks.set(slot, reachedLimit ? stack.copyWithCount(limit) : stack.copy());
            } else {
                current.grow(reachedLimit ? limit : stack.getCount());
            }
            this.onChange.run();
        }
        return reachedLimit ? stack.copyWithCount(stack.getCount() - limit) : ItemStack.EMPTY;
    }

    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (this.extractor != null) {
            return this.extractor.extract(slot, amount, simulate);
        }
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack current = this.stacks.get(slot);
        if (current.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int toExtract = Math.min(amount, current.getMaxStackSize());
        if (current.getCount() <= toExtract) {
            if (!simulate) {
                this.stacks.set(slot, ItemStack.EMPTY);
                this.onChange.run();
                return current;
            }
            return current.copy();
        }
        if (!simulate) {
            this.stacks.set(slot, current.copyWithCount(current.getCount() - toExtract));
            this.onChange.run();
        }
        return current.copyWithCount(toExtract);
    }

    //? if <1.21 {
    /*public CompoundTag serialize() {
        ListTag items = new ListTag();
        for (int slot = 0; slot < this.stacks.size(); slot++) {
            ItemStack stack = this.stacks.get(slot);
            if (!stack.isEmpty()) {
                CompoundTag tag = new CompoundTag();
                tag.putInt("Slot", slot);
                items.add(stack.save(tag));
            }
        }
        CompoundTag tag = new CompoundTag();
        tag.put("Items", items);
        tag.putInt("Size", this.stacks.size());
        return tag;
    }

    public void deserialize(CompoundTag tag) {
        ListTag items = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < this.stacks.size(); i++) {
            this.stacks.set(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < items.size(); i++) {
            CompoundTag itemTag = items.getCompound(i);
            int slot = itemTag.getInt("Slot");
            if (slot >= 0 && slot < this.stacks.size()) {
                this.stacks.set(slot, ItemStack.of(itemTag));
            }
        }
    }
    *///?} else if <1.21.11 {
    public CompoundTag serialize(HolderLookup.Provider registries) {
        ListTag items = new ListTag();
        for (int slot = 0; slot < this.stacks.size(); slot++) {
            ItemStack stack = this.stacks.get(slot);
            if (!stack.isEmpty()) {
                CompoundTag tag = new CompoundTag();
                tag.putInt("Slot", slot);
                items.add(stack.save(registries, tag));
            }
        }
        CompoundTag tag = new CompoundTag();
        tag.put("Items", items);
        tag.putInt("Size", this.stacks.size());
        return tag;
    }

    public void deserialize(HolderLookup.Provider registries, CompoundTag tag) {
        ListTag items = tag.getList("Items", Tag.TAG_COMPOUND);
        // 空の枠は保存されないので、読む前に全部空へ戻す（読み直しで消えた物が残らないように）。
        for (int i = 0; i < this.stacks.size(); i++) {
            this.stacks.set(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < items.size(); i++) {
            CompoundTag itemTag = items.getCompound(i);
            int slot = itemTag.getInt("Slot");
            if (slot >= 0 && slot < this.stacks.size()) {
                ItemStack.parse(registries, itemTag).ifPresent(stack -> this.stacks.set(slot, stack));
            }
        }
    }
    //?}

    //? if >=1.21.11 {
    /*private record SavedStack(int slot, ItemStack stack) {
    }

    private static final Codec<SavedStack> SAVED_STACK_CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.INT.fieldOf("Slot").forGetter(SavedStack::slot),
            ItemStack.MAP_CODEC.forGetter(SavedStack::stack)
    ).apply(inst, SavedStack::new));

    public void serialize(ValueOutput output) {
        ValueOutput.TypedOutputList<SavedStack> items = output.list("Items", SAVED_STACK_CODEC);
        for (int slot = 0; slot < this.stacks.size(); slot++) {
            ItemStack stack = this.stacks.get(slot);
            if (!stack.isEmpty()) {
                items.add(new SavedStack(slot, stack));
            }
        }
        output.putInt("Size", this.stacks.size());
    }

    public void deserialize(ValueInput input) {
        for (int i = 0; i < this.stacks.size(); i++) {
            this.stacks.set(i, ItemStack.EMPTY);
        }
        for (SavedStack saved : input.listOrEmpty("Items", SAVED_STACK_CODEC)) {
            if (saved.slot() >= 0 && saved.slot() < this.stacks.size()) {
                this.stacks.set(saved.slot(), saved.stack());
            }
        }
    }
    *///?}
}
