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
        return plan(worker, id, pos, type, totalMillis, random, spec, false);
    }

    /**
     * {@code withCheck} を付けると、回すの型でも針を出す（かき氷を削る時だけ。石臼で挽く時は出さない）。
     * 型そのものは変えず、作業の呼び出し側がチェックの有無を決める（DESIGN 2.10 の「回す＝かき氷はスキルチェックあり、石臼はなし」）。
     */
    public static WorkStartInfo plan(UUID worker, long id, BlockPos pos, HandWorkType type,
                                     long totalMillis, Random random, SkillCheckSpec spec, boolean withCheck) {
        WorkProgress progress = WorkProgress.of(totalMillis);
        List<Float> fractions = new ArrayList<>();
        List<Double> centers = new ArrayList<>();
        int needles = needleCount(type, totalMillis, withCheck);
        if (needles > 0) {
            fractions.addAll(randomFractions(needles, random));
            for (int i = 0; i < needles; i++) {
                centers.add(SkillCheckJudge.randomBandCenter(random, spec));
            }
        }
        return new WorkStartInfo(worker, id, pos.immutable(), type, totalMillis, fractions, centers);
    }

    /**
     * 針が出る時刻（作業時間に対する割合）を毎回ランダムに決める。
     * count == 1 は [0.25, 0.85]、count >= 2 は [0.16, 0.94] を count 分割し各帯の内側で抽出する。
     */
    public static List<Float> randomFractions(int count, Random random) {
        if (count <= 0) {
            return List.of();
        }
        List<Float> fractions = new ArrayList<>(count);
        if (count == 1) {
            fractions.add(0.25F + random.nextFloat() * (0.85F - 0.25F));
            return List.copyOf(fractions);
        }
        float low = 0.16F;
        float high = 0.94F;
        float band = (high - low) / count;
        for (int i = 0; i < count; i++) {
            float bandStart = low + band * i;
            fractions.add(bandStart + band * (0.15F + random.nextFloat() * 0.70F));
        }
        return List.copyOf(fractions);
    }

    /** この作業で出す針の数。サーバーが完了申告を検査する時にも同じ数を使う。 */
    public static int needleCount(HandWorkType type, long totalMillis, boolean withCheck) {
        return type != HandWorkType.SPIN || withCheck ? WorkProgress.of(totalMillis).needleCount() : 0;
    }
}
