package com.kuronami.ricetomeetyou.work;

import java.util.List;

import com.kuronami.ricetomeetyou.quality.Quality;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public interface WorkSite {

    List<ItemStack> currentMaterials();

    boolean isWithinReach(Vec3 workerPosition, BlockPos pos);

    void finish(Quality quality);
}
