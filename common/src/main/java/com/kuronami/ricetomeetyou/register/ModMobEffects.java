package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.effect.AttributeMobEffect;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ModMobEffects {

    //? if >=1.21 {
    private static final AttributeModifier.Operation ADD = AttributeModifier.Operation.ADD_VALUE;
    //?} else {
    /*private static final AttributeModifier.Operation ADD = AttributeModifier.Operation.ADDITION;
    *///?}

    public static final RegistrationProvider<MobEffect> MOB_EFFECTS =
            RegistrationProvider.get(Registries.MOB_EFFECT, RiceToMeetYou.MODID);

    public static final RegistryHolder<MobEffect> UPSTREAM =
            MOB_EFFECTS.register("upstream", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x4A90D9));

    public static final RegistryHolder<MobEffect> MIGRATION =
            MOB_EFFECTS.register("migration", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x2E8B57));
    public static final RegistryHolder<MobEffect> MARBLED =
            MOB_EFFECTS.register("marbled", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xE8C8A0));
    public static final RegistryHolder<MobEffect> STOUT =
            MOB_EFFECTS.register("stout", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0x8B7D6B,
                    //? if >=1.21.11 {
                    /*com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.ARMOR), Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "stout_armor"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.ARMOR), com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "stout_armor"),
                    //?}
                    EffectRules.STOUT_ARMOR, ADD));
    public static final RegistryHolder<MobEffect> BOUNTIFUL =
            MOB_EFFECTS.register("bountiful", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFFD700));
    public static final RegistryHolder<MobEffect> AVIAN =
            MOB_EFFECTS.register("avian", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x87CEEB));
    public static final RegistryHolder<MobEffect> DAIFUKU =
            MOB_EFFECTS.register("daifuku", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFFB6C1));
    public static final RegistryHolder<MobEffect> TIPSY =
            MOB_EFFECTS.register("tipsy", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0xCD5C5C,
                    //? if >=1.21.11 {
                    /*com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.ATTACK_DAMAGE), Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "tipsy_attack"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.ATTACK_DAMAGE), com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "tipsy_attack"),
                    //?}
                    EffectRules.TIPSY_ATTACK_DAMAGE, ADD));
    public static final RegistryHolder<MobEffect> INK =
            MOB_EFFECTS.register("ink", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x2F4F4F));
    public static final RegistryHolder<MobEffect> CLEANSING =
            MOB_EFFECTS.register("cleansing", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xF5F5DC));
    public static final RegistryHolder<MobEffect> HANAMI =
            MOB_EFFECTS.register("hanami", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFF69B4));
    public static final RegistryHolder<MobEffect> SNOWLAND =
            MOB_EFFECTS.register("snowland", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xADD8E6));
    public static final RegistryHolder<MobEffect> SOLSTICE =
            MOB_EFFECTS.register("solstice", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x4682B4));
    public static final RegistryHolder<MobEffect> TEAHOUSE =
            MOB_EFFECTS.register("teahouse", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x6B8E23));
    public static final RegistryHolder<MobEffect> POISON_BINDER =
            MOB_EFFECTS.register("poison_binder",
                    () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x7BC86C));

    public static final RegistryHolder<MobEffect> TEKKABA =
            MOB_EFFECTS.register("tekkaba", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xB22222));
    public static final RegistryHolder<MobEffect> TEMAKI_PARTY =
            MOB_EFFECTS.register("temaki_party", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFFA07A));
    public static final RegistryHolder<MobEffect> INARI =
            MOB_EFFECTS.register("inari", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFF8C00));
    public static final RegistryHolder<MobEffect> KODAKARA =
            MOB_EFFECTS.register("kodakara", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFF69B4));
    public static final RegistryHolder<MobEffect> TOGE =
            MOB_EFFECTS.register("toge", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x483D8B));
    public static final RegistryHolder<MobEffect> TARAFUKU =
            MOB_EFFECTS.register("tarafuku", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xDEB887));
    public static final RegistryHolder<MobEffect> EMERGENCY_RATION =
            MOB_EFFECTS.register("emergency_ration", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x6B8E23));
    public static final RegistryHolder<MobEffect> FLUFFY =
            MOB_EFFECTS.register("fluffy", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0xFFF8DC,
                    com.kuronami.ricetomeetyou.compat.Effects.attr(com.kuronami.ricetomeetyou.compat.AttrIds.FALL_DAMAGE_MULTIPLIER),
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "fluffy_fall"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "fluffy_fall"),
                    //?}
                    EffectRules.FLUFFY_FALL_MULTIPLIER, ADD));
    public static final RegistryHolder<MobEffect> DOYO_NO_USHI =
            MOB_EFFECTS.register("doyo_no_ushi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x8B4513));
    public static final RegistryHolder<MobEffect> SHIMATSU =
            MOB_EFFECTS.register("shimatsu", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x708090));
    public static final RegistryHolder<MobEffect> SAKIZUKE =
            MOB_EFFECTS.register("sakizuke", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFFDAB9));
    public static final RegistryHolder<MobEffect> SOBER_UP =
            MOB_EFFECTS.register("sober_up", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x87CEFA));
    public static final RegistryHolder<MobEffect> WASABI =
            MOB_EFFECTS.register("wasabi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x7CFC00));
    public static final RegistryHolder<MobEffect> STEADY_LIVER =
            MOB_EFFECTS.register("steady_liver", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0xA0522D,
                    com.kuronami.ricetomeetyou.compat.Effects.attr(com.kuronami.ricetomeetyou.compat.AttrIds.EXPLOSION_KNOCKBACK_RESISTANCE),
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "steady_liver_knockback"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "steady_liver_knockback"),
                    //?}
                    EffectRules.STEADY_LIVER_KNOCKBACK_RESISTANCE, ADD));
    public static final RegistryHolder<MobEffect> MEDETAI =
            MOB_EFFECTS.register("medetai", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFF8E8A));
    public static final RegistryHolder<MobEffect> KYUBAN =
            MOB_EFFECTS.register("kyuban", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x7A2A78));
    public static final RegistryHolder<MobEffect> HOTATE =
            MOB_EFFECTS.register("hotate", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xE8E0C0));

    public static final RegistryHolder<MobEffect> ZUKE =
            MOB_EFFECTS.register("zuke", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x8A1C24));
    public static final RegistryHolder<MobEffect> SHUSSE =
            MOB_EFFECTS.register("shusse", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xC8B0E8));
    public static final RegistryHolder<MobEffect> SUJIME =
            MOB_EFFECTS.register("sujime", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xA0C4DC));
    public static final RegistryHolder<MobEffect> HATSUMONO =
            MOB_EFFECTS.register("hatsumono", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x40B080));
    public static final RegistryHolder<MobEffect> ABURI =
            MOB_EFFECTS.register("aburi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xF09048));
    public static final RegistryHolder<MobEffect> SHIMOFURI =
            MOB_EFFECTS.register("shimofuri", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0xE8AAA8,
                    //? if >=1.21.11 {
                    /*com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.MAX_HEALTH), Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "shimofuri_health"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.MAX_HEALTH), com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "shimofuri_health"),
                    //?}
                    EffectRules.SHIMOFURI_MAX_HEALTH, ADD));
    public static final RegistryHolder<MobEffect> YAKUMI =
            MOB_EFFECTS.register("yakumi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x5A9A3A));

    // P3-C: 0.3 の麺の効果
    public static final RegistryHolder<MobEffect> YONAKI_SOBA =
            MOB_EFFECTS.register("yonaki_soba", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x191970));
    public static final RegistryHolder<MobEffect> OMORI =
            MOB_EFFECTS.register("omori", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xDAA520));
    public static final RegistryHolder<MobEffect> AJISHUCHU =
            MOB_EFFECTS.register("ajishuchu", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x2F4F4F));
    public static final RegistryHolder<MobEffect> MASHIMASHI =
            MOB_EFFECTS.register("mashimashi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x8FBC8F));
    public static final RegistryHolder<MobEffect> TACHIGUI =
            MOB_EFFECTS.register("tachigui", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFFA07A));
    public static final RegistryHolder<MobEffect> BAKASU =
            MOB_EFFECTS.register("bakasu", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x9370DB));
    public static final RegistryHolder<MobEffect> TSUKIMI =
            MOB_EFFECTS.register("tsukimi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFFD700));
    public static final RegistryHolder<MobEffect> WAKAME =
            MOB_EFFECTS.register("wakame", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0x2E8B57,
                    com.kuronami.ricetomeetyou.compat.Effects.attr(com.kuronami.ricetomeetyou.compat.AttrIds.OXYGEN_BONUS),
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "wakame_oxygen"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "wakame_oxygen"),
                    //?}
                    EffectRules.WAKAME_OXYGEN_BONUS, ADD));
    public static final RegistryHolder<MobEffect> IKI =
            MOB_EFFECTS.register("iki", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x00CED1));
    public static final RegistryHolder<MobEffect> YUAGARI =
            MOB_EFFECTS.register("yuagari", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFFE4E1));
    public static final RegistryHolder<MobEffect> BUKKAKE =
            MOB_EFFECTS.register("bukkake", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xADD8E6));
    public static final RegistryHolder<MobEffect> USHI_NO_CHIKARA =
            MOB_EFFECTS.register("ushi_no_chikara", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0x8B4513,
                    com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.ATTACK_KNOCKBACK),
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "ushi_knockback"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "ushi_knockback"),
                    //?}
                    EffectRules.USHI_KNOCKBACK, ADD));
    public static final RegistryHolder<MobEffect> CHIKUWA =
            MOB_EFFECTS.register("chikuwa", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xF5DEB3));

    // P4-F: 0.4 の揚げる・焼く・握るの料理の効果
    public static final RegistryHolder<MobEffect> KUIDAORE =
            MOB_EFFECTS.register("kuidaore", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xD8742A));
    public static final RegistryHolder<MobEffect> KARAKUCHI =
            MOB_EFFECTS.register("karakuchi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xEE5A48));
    public static final RegistryHolder<MobEffect> TSUKUNE =
            MOB_EFFECTS.register("tsukune", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x7A3A28));
    public static final RegistryHolder<MobEffect> TORIKAWA =
            MOB_EFFECTS.register("torikawa", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0xF0C878,
                    com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.ARMOR),
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "torikawa_armor"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "torikawa_armor"),
                    //?}
                    EffectRules.TORIKAWA_ARMOR, ADD));
    public static final RegistryHolder<MobEffect> REBA =
            MOB_EFFECTS.register("reba", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x5A1E34));
    public static final RegistryHolder<MobEffect> HANERU =
            MOB_EFFECTS.register("haneru", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x6EE0C8));
    public static final RegistryHolder<MobEffect> SUNAGIMO =
            MOB_EFFECTS.register("sunagimo", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xC89AA0));
    public static final RegistryHolder<MobEffect> DOKYOU =
            MOB_EFFECTS.register("dokyou", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFF3C14));
    public static final RegistryHolder<MobEffect> SABA_YOMU =
            MOB_EFFECTS.register("saba_yomu", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x2E5878));
    public static final RegistryHolder<MobEffect> SHITAGAKAWARU =
            MOB_EFFECTS.register("shitagakawaru", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xE88A9A));
    public static final RegistryHolder<MobEffect> TEPPAN =
            MOB_EFFECTS.register("teppan", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x4A4A54));
    public static final RegistryHolder<MobEffect> KAKIATSUMERU =
            MOB_EFFECTS.register("kakiatsumeru", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xBCA02A));
    public static final RegistryHolder<MobEffect> GENDAN =
            MOB_EFFECTS.register("gendan", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xB84820));
    public static final RegistryHolder<MobEffect> KOROMO =
            MOB_EFFECTS.register("koromo", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0xF0D8A0,
                    com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.ARMOR),
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "koromo_armor"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "koromo_armor"),
                    //?}
                    EffectRules.KOROMO_ARMOR, ADD));
    public static final RegistryHolder<MobEffect> MAKU =
            MOB_EFFECTS.register("maku", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xF8F0C0));
    public static final RegistryHolder<MobEffect> UMAMI =
            MOB_EFFECTS.register("umami", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xA07A3A));
    public static final RegistryHolder<MobEffect> KATSUO_BUSHI =
            MOB_EFFECTS.register("katsuo_bushi", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0x9E5450,
                    com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.ATTACK_DAMAGE),
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "katsuo_bushi_attack"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "katsuo_bushi_attack"),
                    //?}
                    EffectRules.KATSUO_BUSHI_ATTACK_DAMAGE, ADD));
    public static final RegistryHolder<MobEffect> KOUBASHII =
            MOB_EFFECTS.register("koubashii", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x6A3A18));
    public static final RegistryHolder<MobEffect> EHOU =
            MOB_EFFECTS.register("ehou", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x2A4A30));
    public static final RegistryHolder<MobEffect> TOUFU_KENCHIKU =
            MOB_EFFECTS.register("toufu_kenchiku", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xE4E6EC));
    public static final RegistryHolder<MobEffect> OYAKO =
            MOB_EFFECTS.register("oyako", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xF4C230));
    public static final RegistryHolder<MobEffect> ISHAIRAZU =
            MOB_EFFECTS.register("ishairazu", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xC08A50));
    public static final RegistryHolder<MobEffect> GUDAKUSAN =
            MOB_EFFECTS.register("gudakusan", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x7A6A50));
    public static final RegistryHolder<MobEffect> BUBUZUKE =
            MOB_EFFECTS.register("bubuzuke", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xA8C070));

    // P5-6: 0.5 の甘味と茶の効果
    public static final RegistryHolder<MobEffect> NIGORIKOSHI =
            MOB_EFFECTS.register("nigorikoshi", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0xD8D4CC,
                    com.kuronami.ricetomeetyou.compat.Effects.attr(Attributes.KNOCKBACK_RESISTANCE),
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "nigorikoshi_knockback"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "nigorikoshi_knockback"),
                    //?}
                    EffectRules.NIGORIKOSHI_KNOCKBACK_RESISTANCE, ADD));
    public static final RegistryHolder<MobEffect> YAKIMOCHI =
            MOB_EFFECTS.register("yakimochi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xD07A48));
    public static final RegistryHolder<MobEffect> OTOSHIDAMA =
            MOB_EFFECTS.register("otoshidama", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xD02838));
    public static final RegistryHolder<MobEffect> TANABOTA =
            MOB_EFFECTS.register("tanabota", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x5A3339));
    public static final RegistryHolder<MobEffect> MAYOKEN =
            MOB_EFFECTS.register("mayoken", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x8A0C13));
    public static final RegistryHolder<MobEffect> MITARASHI =
            MOB_EFFECTS.register("mitarashi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xB0670E));
    public static final RegistryHolder<MobEffect> KINAKO =
            MOB_EFFECTS.register("kinako", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xE0B22A));
    public static final RegistryHolder<MobEffect> AMATOU =
            MOB_EFFECTS.register("amatou", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x3A1F16));
    public static final RegistryHolder<MobEffect> NEKO_NO_KOBUTSU =
            MOB_EFFECTS.register("neko_no_kobutsu", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xC08030));
    public static final RegistryHolder<MobEffect> HARU_NO_KAORI =
            MOB_EFFECTS.register("haru_no_kaori", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xF0A0C0));
    public static final RegistryHolder<MobEffect> DORA =
            MOB_EFFECTS.register("dora", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x8A5A28));
    public static final RegistryHolder<MobEffect> KIIN =
            MOB_EFFECTS.register("kiin", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xA5DAFF));
    public static final RegistryHolder<MobEffect> PURUPUU =
            MOB_EFFECTS.register("purupuu", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0xC8B090,
                    com.kuronami.ricetomeetyou.compat.Effects.attr(com.kuronami.ricetomeetyou.compat.AttrIds.FALL_DAMAGE_MULTIPLIER),
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "purupuu_fall"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "purupuu_fall"),
                    //?}
                    EffectRules.PURUPUU_FALL_MULTIPLIER, ADD));
    public static final RegistryHolder<MobEffect> JINJUUSHOKU =
            MOB_EFFECTS.register("jinjuushoku", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x4A1126));
    public static final RegistryHolder<MobEffect> HITOYASUMI =
            MOB_EFFECTS.register("hitoyasumi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x88C0B0));
    public static final RegistryHolder<MobEffect> SAKURA =
            MOB_EFFECTS.register("sakura", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xFFD0E0));
    public static final RegistryHolder<MobEffect> ASAGAO =
            MOB_EFFECTS.register("asagao", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x6858C8));
    public static final RegistryHolder<MobEffect> MOMIJIGARI =
            MOB_EFFECTS.register("momijigari", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xE05820));
    public static final RegistryHolder<MobEffect> TSUBAKI =
            MOB_EFFECTS.register("tsubaki", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xC81849));
    public static final RegistryHolder<MobEffect> NOMU_TENTEKI =
            MOB_EFFECTS.register("nomu_tenteki", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xF8F8F8));
    public static final RegistryHolder<MobEffect> HOTTO_SURU =
            MOB_EFFECTS.register("hotto_suru", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x9A5C11));
    public static final RegistryHolder<MobEffect> HARAMOCHI =
            MOB_EFFECTS.register("haramochi", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xB8A050));
    public static final RegistryHolder<MobEffect> ME_GA_SAERU =
            MOB_EFFECTS.register("me_ga_saeru", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x78B040));
    public static final RegistryHolder<MobEffect> ISOBE =
            MOB_EFFECTS.register("isobe", () -> new AttributeMobEffect(MobEffectCategory.BENEFICIAL, 0x273A22,
                    com.kuronami.ricetomeetyou.compat.Effects.attr(com.kuronami.ricetomeetyou.compat.AttrIds.SUBMERGED_MINING_SPEED),
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "isobe_mining"),
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "isobe_mining"),
                    //?}
                    EffectRules.ISOBE_MINING_SPEED, ADD));

    private static Holder<MobEffect> upstreamHolder;

    private ModMobEffects() {
    }

    public static void init() {
    }

    public static Holder<MobEffect> upstream() {
        if (upstreamHolder == null) {
            //? if >=1.21.11 {
            /*upstreamHolder = BuiltInRegistries.MOB_EFFECT.get(UPSTREAM.getId()).orElseThrow();
            *///?} else if >=1.21 {
            upstreamHolder = BuiltInRegistries.MOB_EFFECT.getHolder(UPSTREAM.getId()).orElseThrow();
            //?} else {
            /*upstreamHolder = net.minecraft.core.Holder.direct(
                    BuiltInRegistries.MOB_EFFECT.get(UPSTREAM.getId()));
            *///?}
        }
        return upstreamHolder;
    }

    public static Holder<MobEffect> holder(RegistryHolder<MobEffect> registered) {
        //? if >=1.21.11 {
        /*return BuiltInRegistries.MOB_EFFECT.get(registered.getId()).orElseThrow();
        *///?} else if >=1.21 {
        return BuiltInRegistries.MOB_EFFECT.getHolder(registered.getId()).orElseThrow();
        //?} else {
        /*return net.minecraft.core.Holder.direct(BuiltInRegistries.MOB_EFFECT.get(registered.getId()));
        *///?}
    }

    public static Holder<MobEffect> kuidaore() {
        return holder(KUIDAORE);
    }

    public static Holder<MobEffect> karakuchi() {
        return holder(KARAKUCHI);
    }

    public static Holder<MobEffect> torikawa() {
        return holder(TORIKAWA);
    }

    public static Holder<MobEffect> reba() {
        return holder(REBA);
    }

    public static Holder<MobEffect> haneru() {
        return holder(HANERU);
    }

    public static Holder<MobEffect> tsukune() {
        return holder(TSUKUNE);
    }

    public static Holder<MobEffect> sunagimo() {
        return holder(SUNAGIMO);
    }

    public static Holder<MobEffect> dokyou() {
        return holder(DOKYOU);
    }

    public static Holder<MobEffect> sabaYomu() {
        return holder(SABA_YOMU);
    }

    public static Holder<MobEffect> shitagakawaru() {
        return holder(SHITAGAKAWARU);
    }

    public static Holder<MobEffect> teppan() {
        return holder(TEPPAN);
    }

    public static Holder<MobEffect> kakiatsumeru() {
        return holder(KAKIATSUMERU);
    }

    public static Holder<MobEffect> gendan() {
        return holder(GENDAN);
    }

    public static Holder<MobEffect> koromo() {
        return holder(KOROMO);
    }

    public static Holder<MobEffect> maku() {
        return holder(MAKU);
    }

    public static Holder<MobEffect> umami() {
        return holder(UMAMI);
    }

    public static Holder<MobEffect> katsuoBushi() {
        return holder(KATSUO_BUSHI);
    }

    public static Holder<MobEffect> koubashii() {
        return holder(KOUBASHII);
    }

    public static Holder<MobEffect> ehou() {
        return holder(EHOU);
    }

    public static Holder<MobEffect> toufuKenchiku() {
        return holder(TOUFU_KENCHIKU);
    }

    public static Holder<MobEffect> oyako() {
        return holder(OYAKO);
    }

    public static Holder<MobEffect> ishairazu() {
        return holder(ISHAIRAZU);
    }

    public static Holder<MobEffect> gudakusan() {
        return holder(GUDAKUSAN);
    }

    public static Holder<MobEffect> bubuzuke() {
        return holder(BUBUZUKE);
    }

    public static Holder<MobEffect> migration() {
        return holder(MIGRATION);
    }

    public static Holder<MobEffect> marbled() {
        return holder(MARBLED);
    }

    public static Holder<MobEffect> stout() {
        return holder(STOUT);
    }

    public static Holder<MobEffect> bountiful() {
        return holder(BOUNTIFUL);
    }

    public static Holder<MobEffect> avian() {
        return holder(AVIAN);
    }

    public static Holder<MobEffect> daifuku() {
        return holder(DAIFUKU);
    }

    public static Holder<MobEffect> tipsy() {
        return holder(TIPSY);
    }

    public static Holder<MobEffect> ink() {
        return holder(INK);
    }

    public static Holder<MobEffect> cleansing() {
        return holder(CLEANSING);
    }

    public static Holder<MobEffect> hanami() {
        return holder(HANAMI);
    }

    public static Holder<MobEffect> snowland() {
        return holder(SNOWLAND);
    }

    public static Holder<MobEffect> solstice() {
        return holder(SOLSTICE);
    }

    public static Holder<MobEffect> teahouse() {
        return holder(TEAHOUSE);
    }

    public static Holder<MobEffect> poisonBinder() {
        return holder(POISON_BINDER);
    }

    public static Holder<MobEffect> tekkaba() {
        return holder(TEKKABA);
    }

    public static Holder<MobEffect> temakiParty() {
        return holder(TEMAKI_PARTY);
    }

    public static Holder<MobEffect> inari() {
        return holder(INARI);
    }

    public static Holder<MobEffect> kodakara() {
        return holder(KODAKARA);
    }

    public static Holder<MobEffect> toge() {
        return holder(TOGE);
    }

    public static Holder<MobEffect> tarafuku() {
        return holder(TARAFUKU);
    }

    public static Holder<MobEffect> emergencyRation() {
        return holder(EMERGENCY_RATION);
    }

    public static Holder<MobEffect> fluffy() {
        return holder(FLUFFY);
    }

    public static Holder<MobEffect> doyoNoUshi() {
        return holder(DOYO_NO_USHI);
    }

    public static Holder<MobEffect> shimatsu() {
        return holder(SHIMATSU);
    }

    public static Holder<MobEffect> sakizuke() {
        return holder(SAKIZUKE);
    }

    public static Holder<MobEffect> soberUp() {
        return holder(SOBER_UP);
    }

    public static Holder<MobEffect> wasabi() {
        return holder(WASABI);
    }

    public static Holder<MobEffect> steadyLiver() {
        return holder(STEADY_LIVER);
    }

    public static Holder<MobEffect> medetai() {
        return holder(MEDETAI);
    }

    public static Holder<MobEffect> kyuban() {
        return holder(KYUBAN);
    }

    public static Holder<MobEffect> hotate() {
        return holder(HOTATE);
    }

    public static Holder<MobEffect> zuke() {
        return holder(ZUKE);
    }

    public static Holder<MobEffect> shusse() {
        return holder(SHUSSE);
    }

    public static Holder<MobEffect> sujime() {
        return holder(SUJIME);
    }

    public static Holder<MobEffect> hatsumono() {
        return holder(HATSUMONO);
    }

    public static Holder<MobEffect> aburi() {
        return holder(ABURI);
    }

    public static Holder<MobEffect> shimofuri() {
        return holder(SHIMOFURI);
    }

    public static Holder<MobEffect> yakumi() {
        return holder(YAKUMI);
    }

    public static Holder<MobEffect> yonakiSoba() {
        return holder(YONAKI_SOBA);
    }

    public static Holder<MobEffect> omori() {
        return holder(OMORI);
    }

    public static Holder<MobEffect> ajishuchu() {
        return holder(AJISHUCHU);
    }

    public static Holder<MobEffect> mashimashi() {
        return holder(MASHIMASHI);
    }

    public static Holder<MobEffect> tachigui() {
        return holder(TACHIGUI);
    }

    public static Holder<MobEffect> bakasu() {
        return holder(BAKASU);
    }

    public static Holder<MobEffect> tsukimi() {
        return holder(TSUKIMI);
    }

    public static Holder<MobEffect> wakame() {
        return holder(WAKAME);
    }

    public static Holder<MobEffect> iki() {
        return holder(IKI);
    }

    public static Holder<MobEffect> yuagari() {
        return holder(YUAGARI);
    }

    public static Holder<MobEffect> bukkake() {
        return holder(BUKKAKE);
    }

    public static Holder<MobEffect> ushiNoChikara() {
        return holder(USHI_NO_CHIKARA);
    }

    public static Holder<MobEffect> chikuwa() {
        return holder(CHIKUWA);
    }

    public static Holder<MobEffect> nigorikoshi() {
        return holder(NIGORIKOSHI);
    }

    public static Holder<MobEffect> yakimochi() {
        return holder(YAKIMOCHI);
    }

    public static Holder<MobEffect> otoshidama() {
        return holder(OTOSHIDAMA);
    }

    public static Holder<MobEffect> tanabota() {
        return holder(TANABOTA);
    }

    public static Holder<MobEffect> mayoken() {
        return holder(MAYOKEN);
    }

    public static Holder<MobEffect> mitarashi() {
        return holder(MITARASHI);
    }

    public static Holder<MobEffect> kinako() {
        return holder(KINAKO);
    }

    public static Holder<MobEffect> amatou() {
        return holder(AMATOU);
    }

    public static Holder<MobEffect> nekoNoKobutsu() {
        return holder(NEKO_NO_KOBUTSU);
    }

    public static Holder<MobEffect> haruNoKaori() {
        return holder(HARU_NO_KAORI);
    }

    public static Holder<MobEffect> dora() {
        return holder(DORA);
    }

    public static Holder<MobEffect> kiin() {
        return holder(KIIN);
    }

    public static Holder<MobEffect> purupuu() {
        return holder(PURUPUU);
    }

    public static Holder<MobEffect> jinjuushoku() {
        return holder(JINJUUSHOKU);
    }

    public static Holder<MobEffect> hitoyasumi() {
        return holder(HITOYASUMI);
    }

    public static Holder<MobEffect> sakura() {
        return holder(SAKURA);
    }

    public static Holder<MobEffect> asagao() {
        return holder(ASAGAO);
    }

    public static Holder<MobEffect> momijigari() {
        return holder(MOMIJIGARI);
    }

    public static Holder<MobEffect> tsubaki() {
        return holder(TSUBAKI);
    }

    public static Holder<MobEffect> nomuTenteki() {
        return holder(NOMU_TENTEKI);
    }

    public static Holder<MobEffect> hottoSuru() {
        return holder(HOTTO_SURU);
    }

    public static Holder<MobEffect> haramochi() {
        return holder(HARAMOCHI);
    }

    public static Holder<MobEffect> meGaSaeru() {
        return holder(ME_GA_SAERU);
    }

    public static Holder<MobEffect> isobe() {
        return holder(ISOBE);
    }
}
