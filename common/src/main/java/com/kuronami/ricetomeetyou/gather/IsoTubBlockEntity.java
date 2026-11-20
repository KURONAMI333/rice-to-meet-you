package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 磯桶の中身。9スロット。 */
public final class IsoTubBlockEntity extends BlockEntity {

    public static final int SLOTS = 9;

    private final SimpleContainer contents = new SimpleContainer(SLOTS);

    public IsoTubBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ISO_TUB.get(), pos, state);
    }

    public Container contents() {
        return this.contents;
    }

    public void markContentsChanged() {
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.contents.getItems(), registries);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, this.contents.getItems(), registries);
    }
}
