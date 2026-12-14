package com.kuronami.ricetomeetyou.fish;

public final class FishSizeRules {

    public record Params(float smallMax, float largeMin,
                         int smallFillets, int mediumFillets, int largeFillets,
                         int smallBoard, int mediumBoard, int largeBoard) {
    }

    public static final Params DEFAULT = new Params(0.5f, 1.5f, 1, 2, 3, 1, 1, 2);

    private FishSizeRules() {
    }

    public static FishTier tierFor(float size, Params params) {
        if (size < params.smallMax()) {
            return FishTier.SMALL;
        }
        if (size >= params.largeMin()) {
            return FishTier.LARGE;
        }
        return FishTier.MEDIUM;
    }

    public static FishTier tierFromRoll(float roll, Params params) {
        if (roll < 1.0f / 3.0f) {
            return FishTier.SMALL;
        }
        if (roll < 2.0f / 3.0f) {
            return FishTier.MEDIUM;
        }
        return FishTier.LARGE;
    }

    public static FishTier effective(FishTier tier) {
        return tier == null || tier == FishTier.NONE ? FishTier.MEDIUM : tier;
    }

    public static int filletCount(FishTier tier, Params params) {
        return switch (effective(tier)) {
            case SMALL -> params.smallFillets();
            case LARGE -> params.largeFillets();
            default -> params.mediumFillets();
        };
    }

    public static int boardLength(FishTier tier, Params params) {
        return switch (effective(tier)) {
            case SMALL -> params.smallBoard();
            case LARGE -> params.largeBoard();
            default -> params.mediumBoard();
        };
    }

    public static FishTier snap(float size, Params params) {
        return tierFor(size, params);
    }
}
