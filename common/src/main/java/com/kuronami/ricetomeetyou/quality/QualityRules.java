package com.kuronami.ricetomeetyou.quality;

public final class QualityRules {

    private QualityRules() {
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
}
