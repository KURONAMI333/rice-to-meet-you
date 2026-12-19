package com.kuronami.ricetomeetyou.work;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.skillcheck.SkillCheckSpec;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;

class WorkStartPlannerTest {

    private static final UUID WORKER = UUID.randomUUID();
    private static final BlockPos POS = new BlockPos(3, 3, 3);

    static {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void needleCountDependsOnDurationAndNeverZero() {
        WorkStartInfo shortWork = WorkStartPlanner.plan(WORKER, 1L, POS, HandWorkType.GRIP,
                1000L, new Random(1L), SkillCheckSpec.DEFAULT);
        assertEquals(1, shortWork.needleFractions().size());
        assertEquals(1, shortWork.bandCenters().size());

        WorkStartInfo longWork = WorkStartPlanner.plan(WORKER, 1L, POS, HandWorkType.GRIP,
                5000L, new Random(1L), SkillCheckSpec.DEFAULT);
        assertEquals(3, longWork.needleFractions().size());
        assertEquals(3, longWork.bandCenters().size());
    }

    @Test
    void needleFractionsAreRandomInsideRangeAndIncreasing() {
        for (int count = 1; count <= 5; count++) {
            for (long seed = 0L; seed < 20L; seed++) {
                java.util.List<Float> fractions = WorkStartPlanner.randomFractions(count, new Random(seed));
                assertEquals(count, fractions.size());
                float previous = -1.0F;
                for (float fraction : fractions) {
                    assertTrue(fraction > 0.10F && fraction < 0.96F);
                    assertTrue(fraction > previous);
                    previous = fraction;
                }
            }
        }
        assertTrue(WorkStartPlanner.randomFractions(0, new Random(1L)).isEmpty());
        assertTrue(WorkStartPlanner.randomFractions(-2, new Random(1L)).isEmpty());
        float single = WorkStartPlanner.randomFractions(1, new Random(1L)).get(0);
        assertTrue(single >= 0.25F && single <= 0.85F);
    }

    @Test
    void needleFractionsVaryAcrossSeeds() {
        java.util.List<Float> a = WorkStartPlanner.randomFractions(3, new Random(1L));
        java.util.List<Float> b = WorkStartPlanner.randomFractions(3, new Random(2L));
        assertTrue(!a.equals(b));
        WorkStartInfo planA = WorkStartPlanner.plan(WORKER, 1L, POS, HandWorkType.GRIP,
                5000L, new Random(1L), SkillCheckSpec.DEFAULT);
        WorkStartInfo planB = WorkStartPlanner.plan(WORKER, 1L, POS, HandWorkType.GRIP,
                5000L, new Random(2L), SkillCheckSpec.DEFAULT);
        assertTrue(!planA.needleFractions().equals(planB.needleFractions()));
    }

    @Test
    void spinWorkHasNoNeedles() {
        WorkStartInfo spin = WorkStartPlanner.plan(WORKER, 1L, POS, HandWorkType.SPIN,
                5000L, new Random(1L), SkillCheckSpec.DEFAULT);
        assertTrue(spin.needleFractions().isEmpty());
        assertTrue(spin.bandCenters().isEmpty());
    }

    @Test
    void spinWorkWithCheckHasNeedlesForKakigori() {
        WorkStartInfo spin = WorkStartPlanner.plan(WORKER, 1L, POS, HandWorkType.SPIN,
                5000L, new Random(1L), SkillCheckSpec.DEFAULT, true);
        assertTrue(spin.needleFractions().size() >= 1);
        assertTrue(spin.bandCenters().size() == spin.needleFractions().size());
    }

    @Test
    void bandCentersStayInsideAllowedRange() {
        SkillCheckSpec spec = SkillCheckSpec.DEFAULT;
        double low = spec.bandMinDegrees() + spec.goodHalfWidthDegrees();
        double high = spec.bandMaxDegrees() - spec.goodHalfWidthDegrees();
        WorkStartInfo info = WorkStartPlanner.plan(WORKER, 1L, POS, HandWorkType.CUT,
                9000L, new Random(42L), spec);
        for (double center : info.bandCenters()) {
            assertTrue(center >= low && center <= high);
        }
    }
}
