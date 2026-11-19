package com.kuronami.ricetomeetyou.effect;

public final class EffectIds {

    public static final String UPSTREAM = "rice_to_meet_you:upstream";
    public static final String SHITATSUZUMI = "rice_to_meet_you:shitatsuzumi";

    public static final String MIGRATION = "rice_to_meet_you:migration";
    public static final String MARBLED = "rice_to_meet_you:marbled";
    public static final String STOUT = "rice_to_meet_you:stout";
    public static final String BOUNTIFUL = "rice_to_meet_you:bountiful";
    public static final String AVIAN = "rice_to_meet_you:avian";
    public static final String DAIFUKU = "rice_to_meet_you:daifuku";
    public static final String TIPSY = "rice_to_meet_you:tipsy";
    public static final String INK = "rice_to_meet_you:ink";
    public static final String CLEANSING = "rice_to_meet_you:cleansing";
    public static final String HANAMI = "rice_to_meet_you:hanami";
    public static final String SNOWLAND = "rice_to_meet_you:snowland";
    public static final String SOLSTICE = "rice_to_meet_you:solstice";
    public static final String TEAHOUSE = "rice_to_meet_you:teahouse";

    public static String translationKey(String effectId) {
        int colon = effectId.indexOf(':');
        return "effect." + effectId.substring(0, colon) + "." + effectId.substring(colon + 1);
    }

    private EffectIds() {
    }
}
