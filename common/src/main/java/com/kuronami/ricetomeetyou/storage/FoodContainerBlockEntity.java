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
                stack -> StorageRules.acceptsFood(kind, StackView.tags(stack)));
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

    /**
     * 5種の食品容器が同じブロックエンティティ型を共有するため、別の容器に入れ替わった残骸を
     * そのまま使わない。false を返すと LevelChunk がブロックエンティティを作り直す。
     */
    public boolean isValidBlockState(BlockState state) {
        //? if >=1.21 {
        if (!super.isValidBlockState(state)) {
            return false;
        }
        //?} else {
        /*// 1.20.1 はスーパーに相当メソッドが無い。
        *///?}
        if (this.kind == null) {
            // 親のコンストラクタから呼ばれる段階では、まだ kind が入っていない。
            return true;
        }
        return state.getBlock() instanceof FoodContainerBlock container && container.kind() == this.kind;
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

    public void dropContents() {
        while (!this.storedStack().isEmpty()) {
            ItemStack taken = this.extract(this.storedStack().getCount());
            if (taken.isEmpty()) {
                break;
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
