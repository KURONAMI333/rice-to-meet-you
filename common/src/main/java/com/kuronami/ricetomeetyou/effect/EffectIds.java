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

    public static final String TEKKABA = "rice_to_meet_you:tekkaba";
    public static final String TEMAKI_PARTY = "rice_to_meet_you:temaki_party";
    public static final String INARI = "rice_to_meet_you:inari";
    public static final String KODAKARA = "rice_to_meet_you:kodakara";
    public static final String TOGE = "rice_to_meet_you:toge";
    public static final String TARAFUKU = "rice_to_meet_you:tarafuku";
    public static final String EMERGENCY_RATION = "rice_to_meet_you:emergency_ration";
    public static final String FLUFFY = "rice_to_meet_you:fluffy";
    public static final String DOYO_NO_USHI = "rice_to_meet_you:doyo_no_ushi";
    public static final String SHIMATSU = "rice_to_meet_you:shimatsu";
    public static final String SAKIZUKE = "rice_to_meet_you:sakizuke";
    public static final String SOBER_UP = "rice_to_meet_you:sober_up";
    public static final String WASABI = "rice_to_meet_you:wasabi";
    public static final String STEADY_LIVER = "rice_to_meet_you:steady_liver";

    public static final String MEDETAI = "rice_to_meet_you:medetai";
    public static final String KYUBAN = "rice_to_meet_you:kyuban";
    public static final String HOTATE = "rice_to_meet_you:hotate";
    public static final String ZUKE = "rice_to_meet_you:zuke";
    public static final String SHUSSE = "rice_to_meet_you:shusse";
    public static final String SUJIME = "rice_to_meet_you:sujime";
    public static final String HATSUMONO = "rice_to_meet_you:hatsumono";
    public static final String ABURI = "rice_to_meet_you:aburi";
    public static final String SHIMOFURI = "rice_to_meet_you:shimofuri";
    public static final String YAKUMI = "rice_to_meet_you:yakumi";

    public static final String YONAKI_SOBA = "rice_to_meet_you:yonaki_soba";
    public static final String OMORI = "rice_to_meet_you:omori";
    public static final String AJISHUCHU = "rice_to_meet_you:ajishuchu";
    public static final String MASHIMASHI = "rice_to_meet_you:mashimashi";
    public static final String TACHIGUI = "rice_to_meet_you:tachigui";
    public static final String BAKASU = "rice_to_meet_you:bakasu";
    public static final String TSUKIMI = "rice_to_meet_you:tsukimi";
    public static final String WAKAME = "rice_to_meet_you:wakame";
    public static final String IKI = "rice_to_meet_you:iki";
    public static final String YUAGARI = "rice_to_meet_you:yuagari";
    public static final String BUKKAKE = "rice_to_meet_you:bukkake";
    public static final String USHI_NO_CHIKARA = "rice_to_meet_you:ushi_no_chikara";
    public static final String CHIKUWA = "rice_to_meet_you:chikuwa";

    // P4-F: 0.4 の揚げる・焼く・握るの料理の効果
    public static final String KUIDAORE = "rice_to_meet_you:kuidaore";
    public static final String KARAKUCHI = "rice_to_meet_you:karakuchi";
    public static final String TSUKUNE = "rice_to_meet_you:tsukune";
    public static final String TORIKAWA = "rice_to_meet_you:torikawa";
    public static final String REBA = "rice_to_meet_you:reba";
    public static final String HANERU = "rice_to_meet_you:haneru";
    public static final String SUNAGIMO = "rice_to_meet_you:sunagimo";
    public static final String DOKYOU = "rice_to_meet_you:dokyou";
    public static final String SABA_YOMU = "rice_to_meet_you:saba_yomu";
    public static final String SHITAGAKAWARU = "rice_to_meet_you:shitagakawaru";
    public static final String TEPPAN = "rice_to_meet_you:teppan";
    public static final String KAKIATSUMERU = "rice_to_meet_you:kakiatsumeru";
    public static final String GENDAN = "rice_to_meet_you:gendan";
    public static final String KOROMO = "rice_to_meet_you:koromo";
    public static final String MAKU = "rice_to_meet_you:maku";
    public static final String UMAMI = "rice_to_meet_you:umami";
    public static final String KATSUO_BUSHI = "rice_to_meet_you:katsuo_bushi";
    public static final String KOUBASHII = "rice_to_meet_you:koubashii";
    public static final String EHOU = "rice_to_meet_you:ehou";
    public static final String TOUFU_KENCHIKU = "rice_to_meet_you:toufu_kenchiku";
    public static final String OYAKO = "rice_to_meet_you:oyako";
    public static final String ISHAIRAZU = "rice_to_meet_you:ishairazu";
    public static final String GUDAKUSAN = "rice_to_meet_you:gudakusan";
    public static final String BUBUZUKE = "rice_to_meet_you:bubuzuke";

    public static String translationKey(String effectId) {
        int colon = effectId.indexOf(':');
        return "effect." + effectId.substring(0, colon) + "." + effectId.substring(colon + 1);
    }

    private EffectIds() {
    }
}
