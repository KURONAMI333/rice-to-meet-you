package com.kuronami.ricetomeetyou.serving;

import java.util.List;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.work.WorkSite;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class VesselBlockEntity extends ServingVesselBlockEntity implements WorkSite {

    public VesselBlockEntity(BlockPos pos, BlockState state, VesselDefinition definition) {
        super(ModBlockEntities.VESSEL_TYPE.get(), pos, state, definition);
    }

    @Override
    public List<ItemStack> currentMaterials() {
        return this.contents().placedItems();
    }

    @Override
    public boolean isWithinReach(Vec3 workerPosition, BlockPos pos) {
        return workerPosition.distanceTo(Vec3.atCenterOf(this.worldPosition)) <= 4.0D;
    }

    @Override
    public void finish(Quality quality) {
        if (MatchaMixing.hasIngredients(this)) {
            MatchaMixing.finish(this, quality);
        }
    }
}
