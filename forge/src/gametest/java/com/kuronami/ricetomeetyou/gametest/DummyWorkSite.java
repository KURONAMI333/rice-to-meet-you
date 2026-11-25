package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.work.WorkSite;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class DummyWorkSite implements WorkSite {

    private final List<ItemStack> materials;
    private final ItemStack result;
    private ItemStack produced;
    private Quality quality;

    public DummyWorkSite(List<ItemStack> materials, ItemStack result) {
        this.materials = new ArrayList<>();
        for (ItemStack stack : materials) {
            this.materials.add(stack.copy());
        }
        this.result = result.copy();
    }

    @Override
    public List<ItemStack> currentMaterials() {
        return this.materials;
    }

    @Override
    public boolean isWithinReach(Vec3 workerPosition, BlockPos pos) {
        return workerPosition.distanceToSqr(Vec3.atCenterOf(pos)) <= 16.0;
    }

    @Override
    public void finish(Quality quality) {
        this.materials.clear();
        this.quality = quality;
        this.produced = this.result.copy();
        com.kuronami.ricetomeetyou.register.ModDataComponents.set(this.produced, com.kuronami.ricetomeetyou.register.ModDataComponents.QUALITY, new com.kuronami.ricetomeetyou.quality.QualityData(quality));
    }

    public ItemStack produced() {
        return this.produced;
    }

    public Quality quality() {
        return this.quality;
    }

    public void pullOneMaterial() {
        if (!this.materials.isEmpty()) {
            this.materials.remove(0);
        }
    }
}
