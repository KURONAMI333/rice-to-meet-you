package com.kuronami.ricetomeetyou.serving;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ServingVesselBlockEntity extends BlockEntity {

    private final VesselDefinition definition;
    private VesselContents contents;

    protected ServingVesselBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                       VesselDefinition definition) {
        super(type, pos, state);
        this.definition = definition;
        this.contents = new VesselContents(definition);
    }

    public VesselContents contents() {
        return this.contents;
    }

    public VesselDefinition definition() {
        return this.definition;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CompoundTag slots = new CompoundTag();
        for (Map.Entry<Integer, ItemStack> entry : this.contents.cellsForPersistence().entrySet()) {
            slots.put("cell" + entry.getKey(), entry.getValue().save(registries));
        }
        tag.put("cells", slots);
    }

    @Override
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
    }
}
