package com.kuronami.ricetomeetyou.storage;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
//? if >=1.21.11 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ToolRackBlockEntity extends BlockEntity {

    private final ItemPort port;

    public ToolRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TOOL_RACK.get(), pos, state);
        this.port = new ItemPort(StorageRules.TOOL_RACK_CAPACITY, 1,
                stack -> StorageRules.acceptsTool(StackView.tags(stack)));
        this.port.setOnChange(() -> {
            this.setChanged();
            this.syncToClients();
        });
    }

    public ItemPort itemPort() {
        return this.port;
    }

    public ItemStack hang(ItemStack stack) {
        return hang(stack, 0);
    }

    public ItemStack hang(ItemStack stack, int preferredSlot) {
        if (this.port.getStackInSlot(preferredSlot).isEmpty()) {
            ItemStack remainder = this.port.insertItem(preferredSlot, stack, false);
            if (remainder.getCount() != stack.getCount()) {
                return remainder;
            }
        }
        for (int slot = 0; slot < this.port.getSlots(); slot++) {
            ItemStack remainder = this.port.insertItem(slot, stack, false);
            if (remainder.getCount() != stack.getCount()) {
                return remainder;
            }
        }
        return stack;
    }

    public ItemStack take() {
        return take(0);
    }

    public ItemStack take(int preferredSlot) {
        ItemStack taken = this.port.extractItem(preferredSlot, 1, false);
        if (!taken.isEmpty()) {
            return taken;
        }
        for (int slot = 0; slot < this.port.getSlots(); slot++) {
            taken = this.port.extractItem(slot, 1, false);
            if (!taken.isEmpty()) {
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    public void dropContents() {
        for (int slot = 0; slot < this.port.getSlots(); slot++) {
            ItemStack taken = this.port.extractItem(slot, 64, false);
            if (taken.isEmpty()) {
                continue;
            }
            if (this.level != null && !this.level.isClientSide()) {
                net.minecraft.world.Containers.dropItemStack(this.level, this.worldPosition.getX() + 0.5D,
                        this.worldPosition.getY() + 0.5D, this.worldPosition.getZ() + 0.5D, taken.copy());
            }
        }
    }

    //? if >=1.21.11 {
    /*@Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropContents();
    }
    *///?}

    public int hangingCount() {
        int count = 0;
        for (int slot = 0; slot < this.port.getSlots(); slot++) {
            count += this.port.getStackInSlot(slot).getCount();
        }
        return count;
    }

    public void syncToClients() {
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    //? if >=1.21.11 {
    /*protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ValueOutput contents = output.child("contents");
        this.port.serialize(contents);
    }
    *///?} else if >=1.21 {
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("contents", this.port.serialize(registries));
    }

    //?} else if <1.21 {
    /*    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("contents", this.port.serialize());
    }
    *///?}
    //? if >=1.21.11 {
    /*protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.port.deserialize(input.childOrEmpty("contents"));
    }
    *///?} else if >=1.21 {
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.port.deserialize(registries, tag.getCompound("contents"));
    }

    //?} else if <1.21 {
    /*    public void load(CompoundTag tag) {
        super.load(tag);
        this.port.deserialize(tag.getCompound("contents"));
    }
    *///?}
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    //? if >=1.21.11 {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = this.saveCustomOnly(registries);
        tag.putBoolean("synced", true);
        return tag;
    }
    *///?} else if >=1.21 {
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        this.saveAdditional(tag, registries);
        tag.putBoolean("synced", true);
        return tag;
    }

    //?} else if <1.21 {
    /*    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        this.saveAdditional(tag);
        tag.putBoolean("synced", true);
        return tag;
    }
    *///?}
}
