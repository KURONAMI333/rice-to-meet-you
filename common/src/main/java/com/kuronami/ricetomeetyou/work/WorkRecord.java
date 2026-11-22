package com.kuronami.ricetomeetyou.work;

import java.util.List;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** One worker's started work. The id tells a cancel packet which start it belongs to. */
public record WorkRecord(UUID worker, BlockPos pos, ResourceLocation recipe, List<ItemStack> materials,
                         HandWorkType type, long startedMillis, long id) {
}
