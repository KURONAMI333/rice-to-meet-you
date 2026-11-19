package com.kuronami.ricetomeetyou.work;

import java.util.List;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record WorkRecord(UUID worker, BlockPos pos, ResourceLocation recipe, List<ItemStack> materials,
                         HandWorkType type, long startedMillis) {
}
