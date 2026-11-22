package com.kuronami.ricetomeetyou.work;

import java.util.List;
import java.util.UUID;

import net.minecraft.core.BlockPos;

public record WorkStartInfo(UUID worker, long id, BlockPos pos, HandWorkType type, long totalMillis,
                            List<Float> needleFractions, List<Double> bandCenters) {
}
