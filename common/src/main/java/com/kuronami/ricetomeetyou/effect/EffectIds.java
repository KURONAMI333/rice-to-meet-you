package com.kuronami.ricetomeetyou.effect;

public final class EffectIds {

    public static final String UPSTREAM = "rice_to_meet_you:upstream";
    public static final String POISON_BINDER = "rice_to_meet_you:poison_binder";
    public static final String TSUNOZUTSUMI = "rice_to_meet_you:tsunozutsumi";

    public static String translationKey(String effectId) {
        int colon = effectId.indexOf(':');
        return "effect." + effectId.substring(0, colon) + "." + effectId.substring(colon + 1);
    }

    private EffectIds() {
    }
}
