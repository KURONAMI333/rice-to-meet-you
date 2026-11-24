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
    @Override
    public boolean isValidBlockState(BlockState state) {
        if (!super.isValidBlockState(state)) {
            return false;
        }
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

    public void syncToClients() {
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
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
        tag.put("contents", this.port.serialize(registries));
    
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
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    //?}
        //? if <1.21.11 {
        super.loadAdditional(tag, registries);
        //?}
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
