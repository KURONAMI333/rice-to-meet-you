package com.kuronami.ricetomeetyou.work;

import java.util.HashMap;
import java.util.Map;

/**
 * Pure constant table that binds each of the seven hand-work types to its sound ids and to the shape
 * its poor result takes in DESIGN 2.10. No Minecraft types live here, so JUnit can assert that all
 * seven types are present and complete.
 */
public enum HandWorkStyle {
    GRIP(HandWorkType.GRIP, "handwork_grip", "崩れる", false),
    CUT(HandWorkType.CUT, "handwork_cut", "切り口が不揃い", false),
    TURN(HandWorkType.TURN, "handwork_turn", "焦げる", false),
    LIFT(HandWorkType.LIFT, "handwork_lift", "焦げ・のびる", false),
    MIX(HandWorkType.MIX, "handwork_mix", "ダマ", false),
    SPIN(HandWorkType.SPIN, "handwork_spin", "氷が粗い", true),
    POUND(HandWorkType.POUND, "handwork_pound", "米粒が残る", false);

    private static final Map<HandWorkType, HandWorkStyle> BY_TYPE = new HashMap<>();

    static {
        for (HandWorkStyle style : values()) {
            BY_TYPE.put(style.type, style);
        }
    }

    private final HandWorkType type;
    private final String soundPrefix;
    private final String poorForm;
    private final boolean poorFormDeferred;

    HandWorkStyle(HandWorkType type, String soundPrefix, String poorForm, boolean poorFormDeferred) {
        this.type = type;
        this.soundPrefix = soundPrefix;
        this.poorForm = poorForm;
        this.poorFormDeferred = poorFormDeferred;
    }

    public static HandWorkStyle of(HandWorkType type) {
        HandWorkStyle style = BY_TYPE.get(type);
        if (style == null) {
            throw new IllegalArgumentException("No hand-work style for " + type);
        }
        return style;
    }

    public HandWorkType type() {
        return this.type;
    }

    public String soundId(HandWorkSoundPhase phase) {
        return this.soundPrefix + "_" + phase.name().toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * The Tier 1 accent event that doubles {@link #soundId} in this phase, named after it. Only the
     * phases listed in sound_direction.yaml have one.
     */
    public String layerSoundId(HandWorkSoundPhase phase) {
        return soundId(phase) + "_layer";
    }

    /**
     * Delay of the accent layer in whole ticks (sound_direction.yaml {@code delay_ticks}), or -1
     * when the phase has no accent layer and the main cue plays alone (Tier 2 types like cut,
     * spin and pound).
     */
    public int extraLayerDelay(HandWorkSoundPhase phase) {
        return switch (this.type) {
            case GRIP -> switch (phase) {
                case START, NEEDLE -> 0;
                case COMPLETE -> 1;
            };
            case CUT -> phase == HandWorkSoundPhase.START ? 0 : -1;
            case TURN -> switch (phase) {
                case START -> 0;
                case NEEDLE -> 1;
                case COMPLETE -> -1;
            };
            case LIFT, MIX -> switch (phase) {
                case START -> 0;
                case NEEDLE, COMPLETE -> 1;
            };
            case SPIN, POUND -> -1;
        };
    }

    public String poorForm() {
        return this.poorForm;
    }

    public boolean poorFormDeferred() {
        return this.poorFormDeferred;
    }
}
