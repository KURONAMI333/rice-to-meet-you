package com.kuronami.ricetomeetyou.quality;

public final class QualityRules {

    private static final ThreadLocal<Boolean> AUTO_PATH = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private QualityRules() {
    }

    public static boolean isAutoPath() {
        return AUTO_PATH.get();
    }

    public static void runAuto(Runnable action) {
        boolean previous = AUTO_PATH.get();
        AUTO_PATH.set(true);
        try {
            action.run();
        } finally {
            AUTO_PATH.set(previous);
        }
    }

    public static Quality fromResults(int great, int good, int miss) {
        int hits = great + good;
        if (miss >= 2 && miss > hits) {
            return Quality.POOR;
        }
        if (miss >= 1) {
            return Quality.REGULAR;
        }
        if (good > 0) {
            return Quality.FINE;
        }
        if (great > 0) {
            return Quality.SUPERB;
        }
        return Quality.REGULAR;
    }

    public static Quality weakest(Quality... qualities) {
        Quality result = null;
        for (Quality quality : qualities) {
            if (quality != null && (result == null || quality.getId() < result.getId())) {
                result = quality;
            }
        }
        return result == null ? Quality.REGULAR : result;
    }

    public static Quality applyIkejime(Quality quality) {
        return quality == Quality.REGULAR ? Quality.FINE : quality;
    }

    /** 料理の出来を決める1か所。手の作業の結果と、出来を持つ部品、活け締めの補正をここで合わせる。 */
    public static Quality dishQuality(Quality workQuality, boolean ikejime, Quality... partQualities) {
        Quality[] parts = new Quality[partQualities.length + 1];
        parts[0] = workQuality;
        System.arraycopy(partQualities, 0, parts, 1, partQualities.length);
        Quality base = weakest(parts);
        return ikejime && !AUTO_PATH.get() ? applyIkejime(base) : base;
    }

    /**
     * 綺麗に捌いた切り身などの上物素材を使った時の出来ボーナス。
     * 不出来は作業側・素材側とも救済せず不出来のままにする。
     * 上以上の素材なら「並→上」、特上の素材なら「上→特上」へ1段引き上げる。
     */
    public static Quality applyIngredientBonus(Quality dishQuality, Quality... ingredientQualities) {
        if (dishQuality == null || dishQuality == Quality.POOR) {
            return dishQuality;
        }
        for (Quality q : ingredientQualities) {
            if (q == Quality.POOR) {
                return Quality.POOR;
            }
        }
        if (dishQuality == Quality.SUPERB || AUTO_PATH.get()) {
            return dishQuality;
        }
        Quality best = highest(ingredientQualities);
        if (best == null) {
            return dishQuality;
        }
        if (dishQuality == Quality.REGULAR && best.isAtLeast(Quality.FINE)) {
            return Quality.FINE;
        }
        if (dishQuality == Quality.FINE && best == Quality.SUPERB) {
            return Quality.SUPERB;
        }
        return dishQuality;
    }

    public static Quality highest(Quality... qualities) {
        Quality result = null;
        for (Quality quality : qualities) {
            if (quality != null && (result == null || quality.getId() > result.getId())) {
                result = quality;
            }
        }
        return result;
    }
}
