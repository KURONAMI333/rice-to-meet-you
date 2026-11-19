package com.kuronami.ricetomeetyou.serving;

import com.kuronami.ricetomeetyou.register.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class VesselBlockEntity extends ServingVesselBlockEntity {

    public VesselBlockEntity(BlockPos pos, BlockState state, VesselDefinition definition) {
        super(ModBlockEntities.VESSEL_TYPE.get(), pos, state, definition);
    }
}
