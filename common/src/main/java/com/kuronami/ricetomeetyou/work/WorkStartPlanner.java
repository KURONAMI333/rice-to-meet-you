package com.kuronami.ricetomeetyou.work;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import com.kuronami.ricetomeetyou.skillcheck.SkillCheckJudge;
import com.kuronami.ricetomeetyou.skillcheck.SkillCheckSpec;

import net.minecraft.core.BlockPos;

public final class WorkStartPlanner {

    private WorkStartPlanner() {
    }

    public static WorkStartInfo plan(UUID worker, long id, BlockPos pos, HandWorkType type,
                                     long totalMillis, Random random, SkillCheckSpec spec) {
        WorkProgress progress = WorkProgress.of(totalMillis);
        List<Float> fractions = new ArrayList<>();
        List<Double> centers = new ArrayList<>();
        if (type != HandWorkType.SPIN) {
            fractions.addAll(progress.needleFractions());
            for (int i = 0; i < progress.needleCount(); i++) {
                centers.add(SkillCheckJudge.randomBandCenter(random, spec));
            }
        }
        return new WorkStartInfo(worker, id, pos.immutable(), type, totalMillis, fractions, centers);
    }
}
