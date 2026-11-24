package com.kuronami.ricetomeetyou.serving;

import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.storage.ItemPort;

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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ServingVesselBlockEntity extends BlockEntity {

    private final VesselDefinition definition;
    private VesselContents contents;
    private String selectedDish = "";
    private RamenOrderData ramenOrder = RamenOrderData.EMPTY;
    private final ItemPort port;

    protected ServingVesselBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                       VesselDefinition definition) {
        super(type, pos, state);
        this.definition = definition;
        this.contents = new VesselContents(definition);
        this.port = new ItemPort(1, 1, stack -> true,
                slot -> VesselBlock.portDish(this),
                (slot, stack, simulate) -> VesselBlock.insertThroughPort(this, slot, stack, simulate),
                (slot, amount, simulate) -> VesselBlock.extractThroughPort(this, slot, amount, simulate));
    }

    public ItemPort itemPort() {
        return this.port;
    }

    public VesselContents contents() {
        return this.contents;
    }

    public VesselDefinition definition() {
        return this.definition;
    }

    public String selectedDish() {
        return this.selectedDish;
    }

    public void select(String dishId) {
        this.selectedDish = dishId == null ? "" : dishId;
        if (!this.ramenOrder.form().isEmpty() && !this.ramenOrder.form().equals(this.selectedDish)) {
            this.ramenOrder = RamenOrderData.EMPTY;
        }
        markChanged();
    }

    public RamenOrderData ramenOrder() {
        return this.ramenOrder;
    }

    public void selectOrder(RamenOrderData order) {
        this.ramenOrder = order == null ? RamenOrderData.EMPTY : order;
        markChanged();
    }

    public List<String> shadowItems() {
        for (FixedDish dish : DishCatalog.FIXED) {
            if (dish.id().equals(this.selectedDish)) {
                return List.of(dish.id());
            }
        }
        return List.of();
    }

    public void markChanged() {
        setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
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
        CompoundTag slots = new CompoundTag();
        for (Map.Entry<Integer, ItemStack> entry : this.contents.cellsForPersistence().entrySet()) {
            slots.put("cell" + entry.getKey(), entry.getValue().save(registries));
        }
        tag.put("cells", slots);
        if (!this.selectedDish.isEmpty()) {
            tag.putString("selected", this.selectedDish);
        }
        if (!this.ramenOrder.form().isEmpty()) {
            CompoundTag order = new CompoundTag();
            order.putString("form", this.ramenOrder.form());
            order.putIntArray("values", this.ramenOrder.values());
            tag.put("ramen_order", order);
        }
    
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
        this.contents = new VesselContents(this.definition);
        CompoundTag slots = tag.getCompound("cells");
        //? if >=1.21.11 {
        /*for (String key : slots.keySet()) {
        *///?} else {
        for (String key : slots.getAllKeys()) {
        //?}
            if (!key.startsWith("cell")) {
                continue;
            }
            try {
                int cell = Integer.parseInt(key.substring(4));
                ItemStack.parse(registries, slots.get(key)).ifPresent(stack -> {
                    if (!stack.isEmpty()) {
                        this.contents.cellsForPersistence().put(cell, stack);
                    }
                });
            } catch (NumberFormatException ignored) {
            }
        }
        this.selectedDish = tag.getString("selected");
        if (tag.contains("ramen_order")) {
            CompoundTag order = tag.getCompound("ramen_order");
            this.ramenOrder = new RamenOrderData("", order.getString("form"), order.getIntArray("values"));
        } else {
            this.ramenOrder = RamenOrderData.EMPTY;
        }
    }

    }
