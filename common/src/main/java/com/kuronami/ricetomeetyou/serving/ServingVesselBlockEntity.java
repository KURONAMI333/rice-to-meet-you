package com.kuronami.ricetomeetyou.serving;

import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.dish.BowlAssembly;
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

    private VesselDefinition definition;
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

    public void dropContents() {
        if (this.level != null && !this.level.isClientSide()) {
            for (Map.Entry<Integer, ItemStack> entry : this.contents.cellsForPersistence().entrySet()) {
                if (this.contents.isPartiallyEaten(entry.getKey())) {
                    continue;
                }
                ItemStack stack = entry.getValue();
                if (MatchaMixing.isHotWater(stack) || BowlAssembly.isBroth(stack)) {
                    continue;
                }
                net.minecraft.world.Containers.dropItemStack(this.level, this.worldPosition.getX(),
                        this.worldPosition.getY(), this.worldPosition.getZ(), stack.copy());
            }
        }
        this.contents.replaceAll(ItemStack.EMPTY);
    }

    public void markChanged() {
        setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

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
        saveAdditional(tag, registries);
        tag.putBoolean("synced", true);
        return tag;
    }

    //?} else if <1.21 {
    /*    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        tag.putBoolean("synced", true);
        return tag;
    }
    *///?}
    //? if >=1.21.11 {
    /*protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ValueOutput slots = output.child("cells");
        for (Map.Entry<Integer, ItemStack> entry : this.contents.cellsForPersistence().entrySet()) {
            slots.store("cell" + entry.getKey(), ItemStack.CODEC, entry.getValue());
        }
        Map<Integer, Integer> bites = this.contents.bitesForPersistence();
        if (!bites.isEmpty()) {
            ValueOutput bitesOut = output.child("bites");
            for (Map.Entry<Integer, Integer> entry : bites.entrySet()) {
                bitesOut.putInt("cell" + entry.getKey(), entry.getValue());
            }
        }
        if (!this.selectedDish.isEmpty()) {
            output.putString("selected", this.selectedDish);
        }
        if (!this.ramenOrder.form().isEmpty()) {
            ValueOutput order = output.child("ramen_order");
            order.putString("form", this.ramenOrder.form());
            order.putIntArray("values", this.ramenOrder.values());
        }
    }
    *///?} else if >=1.21 {
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CompoundTag slots = new CompoundTag();
        for (Map.Entry<Integer, ItemStack> entry : this.contents.cellsForPersistence().entrySet()) {
            slots.put("cell" + entry.getKey(), entry.getValue().save(registries));
        }
        tag.put("cells", slots);
        Map<Integer, Integer> bites = this.contents.bitesForPersistence();
        if (!bites.isEmpty()) {
            CompoundTag bitesTag = new CompoundTag();
            for (Map.Entry<Integer, Integer> entry : bites.entrySet()) {
                bitesTag.putInt("cell" + entry.getKey(), entry.getValue());
            }
            tag.put("bites", bitesTag);
        }
        if (!this.selectedDish.isEmpty()) {
            tag.putString("selected", this.selectedDish);
        }
        if (!this.ramenOrder.form().isEmpty()) {
            CompoundTag order = new CompoundTag();
            order.putString("form", this.ramenOrder.form());
            order.putIntArray("values", this.ramenOrder.values());
            tag.put("ramen_order", order);
        }
    }

    //?} else if <1.21 {
    /*    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        CompoundTag slots = new CompoundTag();
        for (Map.Entry<Integer, ItemStack> entry : this.contents.cellsForPersistence().entrySet()) {
            slots.put("cell" + entry.getKey(), com.kuronami.ricetomeetyou.compat.ItemStacks.save1201(entry.getValue()));
        }
        tag.put("cells", slots);
        Map<Integer, Integer> bites = this.contents.bitesForPersistence();
        if (!bites.isEmpty()) {
            CompoundTag bitesTag = new CompoundTag();
            for (Map.Entry<Integer, Integer> entry : bites.entrySet()) {
                bitesTag.putInt("cell" + entry.getKey(), entry.getValue());
            }
            tag.put("bites", bitesTag);
        }
        if (!this.selectedDish.isEmpty()) {
            tag.putString("selected", this.selectedDish);
        }
        if (!this.ramenOrder.form().isEmpty()) {
            CompoundTag order = new CompoundTag();
            order.putString("form", this.ramenOrder.form());
            order.putIntArray("values", this.ramenOrder.values());
            tag.put("ramen_order", order);
        }
    }
    *///?}
    //? if >=1.21.11 {
    /*protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.contents = new VesselContents(this.definition);
        CompoundTag slots = input.read("cells", CompoundTag.CODEC).orElseGet(CompoundTag::new);
        HolderLookup.Provider registries = this.level == null ? null : this.level.registryAccess();
        com.mojang.serialization.DynamicOps<net.minecraft.nbt.Tag> ops = registries != null
                ? registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE)
                : net.minecraft.nbt.NbtOps.INSTANCE;
        for (String key : slots.keySet()) {
            if (!key.startsWith("cell")) {
                continue;
            }
            try {
                int cell = Integer.parseInt(key.substring(4));
                ItemStack.OPTIONAL_CODEC.parse(ops, slots.get(key)).result().ifPresent(stack -> {
                    if (!stack.isEmpty()) {
                        this.contents.cellsForPersistence().put(cell, stack);
                    }
                });
            } catch (NumberFormatException ignored) {
            }
        }
        CompoundTag bites = input.read("bites", CompoundTag.CODEC).orElseGet(CompoundTag::new);
        for (String key : bites.keySet()) {
            if (!key.startsWith("cell")) {
                continue;
            }
            try {
                int cell = Integer.parseInt(key.substring(4));
                bites.getInt(key).ifPresent(rem -> this.contents.setBitesRemaining(cell, rem));
            } catch (NumberFormatException ignored) {
            }
        }
        this.selectedDish = input.getStringOr("selected", "");
        java.util.Optional<ValueInput> order = input.child("ramen_order");
        if (order.isPresent()) {
            ValueInput o = order.get();
            this.ramenOrder = new RamenOrderData("", o.getStringOr("form", ""),
                    o.getIntArray("values").orElse(new int[0]));
        } else {
            this.ramenOrder = RamenOrderData.EMPTY;
        }
    }
    *///?} else if >=1.21 {
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.contents = new VesselContents(this.definition);
        CompoundTag slots = tag.getCompound("cells");
        for (String key : slots.getAllKeys()) {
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
        if (tag.contains("bites")) {
            CompoundTag bites = tag.getCompound("bites");
            for (String key : bites.getAllKeys()) {
                if (!key.startsWith("cell")) {
                    continue;
                }
                try {
                    int cell = Integer.parseInt(key.substring(4));
                    this.contents.setBitesRemaining(cell, bites.getInt(key));
                } catch (NumberFormatException ignored) {
                }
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

    //?} else if <1.21 {
    /*    public void load(CompoundTag tag) {
        super.load(tag);
        this.contents = new VesselContents(this.definition);
        CompoundTag slots = tag.getCompound("cells");
        for (String key : slots.getAllKeys()) {
            if (!key.startsWith("cell")) {
                continue;
            }
            try {
                int cell = Integer.parseInt(key.substring(4));
                com.kuronami.ricetomeetyou.compat.ItemStacks.parseOptional1201(slots.get(key)).ifPresent(stack -> {
                    if (!stack.isEmpty()) {
                        this.contents.cellsForPersistence().put(cell, stack);
                    }
                });
            } catch (NumberFormatException ignored) {
            }
        }
        if (tag.contains("bites")) {
            CompoundTag bites = tag.getCompound("bites");
            for (String key : bites.getAllKeys()) {
                if (!key.startsWith("cell")) {
                    continue;
                }
                try {
                    int cell = Integer.parseInt(key.substring(4));
                    this.contents.setBitesRemaining(cell, bites.getInt(key));
                } catch (NumberFormatException ignored) {
                }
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
    *///?}

    //? if <1.21 {
    /*@Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        if (state.getBlock() instanceof VesselBlock vessel) {
            VesselDefinition next = vessel.definition();
            if (next != null && (this.definition == null || !next.id().equals(this.definition.id()))) {
                this.definition = next;
                this.contents = new VesselContents(next);
            }
        }
    }
    *///?}
    }
