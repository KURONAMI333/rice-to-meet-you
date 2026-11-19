package com.kuronami.ricetomeetyou.storage;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

public final class ToolRackBlockEntity extends BlockEntity {

    private final ToolRackItemHandler handler;

    public ToolRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TOOL_RACK.get(), pos, state);
        this.handler = new ToolRackItemHandler(this);
    }

    public IItemHandler itemHandler() {
        return this.handler;
    }

    public ItemStack hang(ItemStack stack) {
        return hang(stack, 0);
    }

    public ItemStack hang(ItemStack stack, int preferredSlot) {
        if (this.handler.getStackInSlot(preferredSlot).isEmpty()) {
            ItemStack remainder = this.handler.insertItem(preferredSlot, stack, false);
            if (remainder.getCount() != stack.getCount()) {
                return remainder;
            }
        }
        for (int slot = 0; slot < this.handler.getSlots(); slot++) {
            ItemStack remainder = this.handler.insertItem(slot, stack, false);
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
        ItemStack taken = this.handler.extractItem(preferredSlot, 1, false);
        if (!taken.isEmpty()) {
            return taken;
        }
        for (int slot = 0; slot < this.handler.getSlots(); slot++) {
            taken = this.handler.extractItem(slot, 1, false);
            if (!taken.isEmpty()) {
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    public int hangingCount() {
        int count = 0;
        for (int slot = 0; slot < this.handler.getSlots(); slot++) {
            count += this.handler.getStackInSlot(slot).getCount();
        }
        return count;
    }

    public void syncToClients() {
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("contents", this.handler.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.handler.deserializeNBT(registries, tag.getCompound("contents"));
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        this.saveAdditional(tag, registries);
        return tag;
    }
}
