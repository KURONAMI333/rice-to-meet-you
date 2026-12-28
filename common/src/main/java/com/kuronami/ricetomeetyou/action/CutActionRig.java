package com.kuronami.ricetomeetyou.action;

import com.kuronami.ricetomeetyou.work.HandWorkType;

/** 同梱の CUT アクションリグ定義への互換入口。実体は {@link HandWorkActionRigs} が管理する。 */
public final class CutActionRig {

    private CutActionRig() {
    }

    public static ActionRigDefinition cut() {
        return HandWorkActionRigs.get(HandWorkType.CUT);
    }

    public static float clipTime(float progress) {
        return HandWorkActionRigs.clipTime(HandWorkType.CUT, progress);
    }
}
