package com.kuronami.ricetomeetyou.work;

import java.util.List;
import java.util.UUID;

import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemStack;

/** One worker's started work. The id tells a cancel packet which start it belongs to. */
//? if >=1.21.11 {
/*public record WorkRecord(UUID worker, BlockPos pos, Identifier recipe, List<ItemStack> materials,
*///?} else {
public record WorkRecord(UUID worker, BlockPos pos, ResourceLocation recipe, List<ItemStack> materials,
//?}
                         HandWorkType type, long startedMillis, long id, int needleCount, long totalMillis) {
}
