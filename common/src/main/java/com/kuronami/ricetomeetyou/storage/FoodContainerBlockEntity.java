package com.kuronami.ricetomeetyou.storage;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FoodContainerBlockEntity extends BlockEntity {

    private final StorageKind kind;
    private final ItemPort port;

    public FoodContainerBlockEntity(BlockPos pos, BlockState state, StorageKind kind) {
        super(ModBlockEntities.FOOD_STORAGE.get(), pos, state);
        this.kind = kind;
        this.port = new ItemPort(1, kind.capacity(),
                stack -> StorageRules.acceptsFood(kind, StackView.id(stack), StackView.tags(stack)));
        this.port.setOnChange(() -> {
            this.setChanged();
            this.syncToClients();
        });
    }

    public static FoodContainerBlockEntity create(BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        StorageKind kind = block instanceof FoodContainerBlock container
                ? container.kind() : StorageKind.BASKET;
        return new FoodContainerBlockEntity(pos, state, kind);
    }

    public StorageKind kind() {
        return this.kind;
    }

    public ItemPort itemPort() {
        return this.port;
    }

    public ItemStack storedStack() {
        return this.port.getStackInSlot(0);
    }

    public int storedCount() {
        return this.storedStack().getCount();
    }

    public int visualStage() {
        return StorageRules.visualStage(this.storedCount(), this.kind);
    }

    public ItemStack insert(ItemStack stack) {
        return this.port.insertItem(0, stack, false);
    }

    public ItemStack extract(int amount) {
        return this.port.extractItem(0, amount, false);
    }

    public void syncToClients() {
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("contents", this.port.serialize(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.port.deserialize(registries, tag.getCompound("contents"));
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
