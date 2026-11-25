package com.kuronami.ricetomeetyou.platform.fabric;

import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * 効果参照の版差を吸収する。1.21 以降は Holder&lt;MobEffect&gt;、1.20.1 は MobEffect を返す。
 * 呼び出し側は hasEffect / new MobEffectInstance / removeEffect / getEffect にそのまま渡せる。
 */
public final class Fx {

    private Fx() {
    }

    //? if >=1.21 {
    public static Holder<MobEffect> kuidaore() {
        return ModMobEffects.kuidaore();
    }

    public static Holder<MobEffect> karakuchi() {
        return ModMobEffects.karakuchi();
    }

    public static Holder<MobEffect> torikawa() {
        return ModMobEffects.torikawa();
    }

    public static Holder<MobEffect> reba() {
        return ModMobEffects.reba();
    }

    public static Holder<MobEffect> haneru() {
        return ModMobEffects.haneru();
    }

    public static Holder<MobEffect> tsukune() {
        return ModMobEffects.tsukune();
    }

    public static Holder<MobEffect> sunagimo() {
        return ModMobEffects.sunagimo();
    }

    public static Holder<MobEffect> dokyou() {
        return ModMobEffects.dokyou();
    }

    public static Holder<MobEffect> sabaYomu() {
        return ModMobEffects.sabaYomu();
    }

    public static Holder<MobEffect> shitagakawaru() {
        return ModMobEffects.shitagakawaru();
    }

    public static Holder<MobEffect> teppan() {
        return ModMobEffects.teppan();
    }

    public static Holder<MobEffect> kakiatsumeru() {
        return ModMobEffects.kakiatsumeru();
    }

    public static Holder<MobEffect> gendan() {
        return ModMobEffects.gendan();
    }

    public static Holder<MobEffect> koromo() {
        return ModMobEffects.koromo();
    }

    public static Holder<MobEffect> maku() {
        return ModMobEffects.maku();
    }

    public static Holder<MobEffect> umami() {
        return ModMobEffects.umami();
    }

    public static Holder<MobEffect> katsuoBushi() {
        return ModMobEffects.katsuoBushi();
    }

    public static Holder<MobEffect> koubashii() {
        return ModMobEffects.koubashii();
    }

    public static Holder<MobEffect> ehou() {
        return ModMobEffects.ehou();
    }

    public static Holder<MobEffect> toufuKenchiku() {
        return ModMobEffects.toufuKenchiku();
    }

    public static Holder<MobEffect> oyako() {
        return ModMobEffects.oyako();
    }

    public static Holder<MobEffect> ishairazu() {
        return ModMobEffects.ishairazu();
    }

    public static Holder<MobEffect> gudakusan() {
        return ModMobEffects.gudakusan();
    }

    public static Holder<MobEffect> bubuzuke() {
        return ModMobEffects.bubuzuke();
    }

    public static Holder<MobEffect> migration() {
        return ModMobEffects.migration();
    }

    public static Holder<MobEffect> marbled() {
        return ModMobEffects.marbled();
    }

    public static Holder<MobEffect> stout() {
        return ModMobEffects.stout();
    }

    public static Holder<MobEffect> bountiful() {
        return ModMobEffects.bountiful();
    }

    public static Holder<MobEffect> avian() {
        return ModMobEffects.avian();
    }

    public static Holder<MobEffect> daifuku() {
        return ModMobEffects.daifuku();
    }

    public static Holder<MobEffect> tipsy() {
        return ModMobEffects.tipsy();
    }

    public static Holder<MobEffect> ink() {
        return ModMobEffects.ink();
    }

    public static Holder<MobEffect> cleansing() {
        return ModMobEffects.cleansing();
    }

    public static Holder<MobEffect> hanami() {
        return ModMobEffects.hanami();
    }

    public static Holder<MobEffect> snowland() {
        return ModMobEffects.snowland();
    }

    public static Holder<MobEffect> solstice() {
        return ModMobEffects.solstice();
    }

    public static Holder<MobEffect> teahouse() {
        return ModMobEffects.teahouse();
    }

    public static Holder<MobEffect> poisonBinder() {
        return ModMobEffects.poisonBinder();
    }

    public static Holder<MobEffect> tekkaba() {
        return ModMobEffects.tekkaba();
    }

    public static Holder<MobEffect> temakiParty() {
        return ModMobEffects.temakiParty();
    }

    public static Holder<MobEffect> inari() {
        return ModMobEffects.inari();
    }

    public static Holder<MobEffect> kodakara() {
        return ModMobEffects.kodakara();
    }

    public static Holder<MobEffect> toge() {
        return ModMobEffects.toge();
    }

    public static Holder<MobEffect> tarafuku() {
        return ModMobEffects.tarafuku();
    }

    public static Holder<MobEffect> emergencyRation() {
        return ModMobEffects.emergencyRation();
    }

    public static Holder<MobEffect> fluffy() {
        return ModMobEffects.fluffy();
    }

    public static Holder<MobEffect> doyoNoUshi() {
        return ModMobEffects.doyoNoUshi();
    }

    public static Holder<MobEffect> shimatsu() {
        return ModMobEffects.shimatsu();
    }

    public static Holder<MobEffect> sakizuke() {
        return ModMobEffects.sakizuke();
    }

    public static Holder<MobEffect> soberUp() {
        return ModMobEffects.soberUp();
    }

    public static Holder<MobEffect> wasabi() {
        return ModMobEffects.wasabi();
    }

    public static Holder<MobEffect> steadyLiver() {
        return ModMobEffects.steadyLiver();
    }

    public static Holder<MobEffect> medetai() {
        return ModMobEffects.medetai();
    }

    public static Holder<MobEffect> kyuban() {
        return ModMobEffects.kyuban();
    }

    public static Holder<MobEffect> hotate() {
        return ModMobEffects.hotate();
    }

    public static Holder<MobEffect> zuke() {
        return ModMobEffects.zuke();
    }

    public static Holder<MobEffect> shusse() {
        return ModMobEffects.shusse();
    }

    public static Holder<MobEffect> sujime() {
        return ModMobEffects.sujime();
    }

    public static Holder<MobEffect> hatsumono() {
        return ModMobEffects.hatsumono();
    }

    public static Holder<MobEffect> aburi() {
        return ModMobEffects.aburi();
    }

    public static Holder<MobEffect> shimofuri() {
        return ModMobEffects.shimofuri();
    }

    public static Holder<MobEffect> yakumi() {
        return ModMobEffects.yakumi();
    }

    public static Holder<MobEffect> yonakiSoba() {
        return ModMobEffects.yonakiSoba();
    }

    public static Holder<MobEffect> omori() {
        return ModMobEffects.omori();
    }

    public static Holder<MobEffect> ajishuchu() {
        return ModMobEffects.ajishuchu();
    }

    public static Holder<MobEffect> mashimashi() {
        return ModMobEffects.mashimashi();
    }

    public static Holder<MobEffect> tachigui() {
        return ModMobEffects.tachigui();
    }

    public static Holder<MobEffect> bakasu() {
        return ModMobEffects.bakasu();
    }

    public static Holder<MobEffect> tsukimi() {
        return ModMobEffects.tsukimi();
    }

    public static Holder<MobEffect> wakame() {
        return ModMobEffects.wakame();
    }

    public static Holder<MobEffect> iki() {
        return ModMobEffects.iki();
    }

    public static Holder<MobEffect> yuagari() {
        return ModMobEffects.yuagari();
    }

    public static Holder<MobEffect> bukkake() {
        return ModMobEffects.bukkake();
    }

    public static Holder<MobEffect> ushiNoChikara() {
        return ModMobEffects.ushiNoChikara();
    }

    public static Holder<MobEffect> chikuwa() {
        return ModMobEffects.chikuwa();
    }

    public static Holder<MobEffect> nigorikoshi() {
        return ModMobEffects.nigorikoshi();
    }

    public static Holder<MobEffect> yakimochi() {
        return ModMobEffects.yakimochi();
    }

    public static Holder<MobEffect> otoshidama() {
        return ModMobEffects.otoshidama();
    }

    public static Holder<MobEffect> tanabota() {
        return ModMobEffects.tanabota();
    }

    public static Holder<MobEffect> mayoken() {
        return ModMobEffects.mayoken();
    }

    public static Holder<MobEffect> mitarashi() {
        return ModMobEffects.mitarashi();
    }

    public static Holder<MobEffect> kinako() {
        return ModMobEffects.kinako();
    }

    public static Holder<MobEffect> amatou() {
        return ModMobEffects.amatou();
    }

    public static Holder<MobEffect> nekoNoKobutsu() {
        return ModMobEffects.nekoNoKobutsu();
    }

    public static Holder<MobEffect> haruNoKaori() {
        return ModMobEffects.haruNoKaori();
    }

    public static Holder<MobEffect> dora() {
        return ModMobEffects.dora();
    }

    public static Holder<MobEffect> kiin() {
        return ModMobEffects.kiin();
    }

    public static Holder<MobEffect> purupuu() {
        return ModMobEffects.purupuu();
    }

    public static Holder<MobEffect> jinjuushoku() {
        return ModMobEffects.jinjuushoku();
    }

    public static Holder<MobEffect> hitoyasumi() {
        return ModMobEffects.hitoyasumi();
    }

    public static Holder<MobEffect> sakura() {
        return ModMobEffects.sakura();
    }

    public static Holder<MobEffect> asagao() {
        return ModMobEffects.asagao();
    }

    public static Holder<MobEffect> momijigari() {
        return ModMobEffects.momijigari();
    }

    public static Holder<MobEffect> tsubaki() {
        return ModMobEffects.tsubaki();
    }

    public static Holder<MobEffect> nomuTenteki() {
        return ModMobEffects.nomuTenteki();
    }

    public static Holder<MobEffect> hottoSuru() {
        return ModMobEffects.hottoSuru();
    }

    public static Holder<MobEffect> haramochi() {
        return ModMobEffects.haramochi();
    }

    public static Holder<MobEffect> meGaSaeru() {
        return ModMobEffects.meGaSaeru();
    }

    public static Holder<MobEffect> isobe() {
        return ModMobEffects.isobe();
    }

    // 効果の同一性判定。1.20.1 は MobEffect 実体の ==、1.21 は Holder#is。
    public static boolean isEffect(Holder<MobEffect> a, Holder<MobEffect> b) {
        return a.is(b);
    }

    // 効果の分類。1.20.1 は MobEffect#getCategory、1.21 は Holder から value() を経由する。
    public static MobEffectCategory category(MobEffectInstance instance) {
        return instance.getEffect().value().getCategory();
    }

    // 効果の登録 ID。写した元の効果を控える時に使う。
    //? if >=1.21.11 {
    /*public static Identifier effectId(MobEffectInstance instance) {
        return BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect().value());
    }
    *///?} else {
    public static ResourceLocation effectId(MobEffectInstance instance) {
        return BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect().value());
    }
    //?}

    //?} else {
/*    public static MobEffect kuidaore() {
        return ModMobEffects.kuidaore().value();
    }

    public static MobEffect karakuchi() {
        return ModMobEffects.karakuchi().value();
    }

    public static MobEffect torikawa() {
        return ModMobEffects.torikawa().value();
    }

    public static MobEffect reba() {
        return ModMobEffects.reba().value();
    }

    public static MobEffect haneru() {
        return ModMobEffects.haneru().value();
    }

    public static MobEffect tsukune() {
        return ModMobEffects.tsukune().value();
    }

    public static MobEffect sunagimo() {
        return ModMobEffects.sunagimo().value();
    }

    public static MobEffect dokyou() {
        return ModMobEffects.dokyou().value();
    }

    public static MobEffect sabaYomu() {
        return ModMobEffects.sabaYomu().value();
    }

    public static MobEffect shitagakawaru() {
        return ModMobEffects.shitagakawaru().value();
    }

    public static MobEffect teppan() {
        return ModMobEffects.teppan().value();
    }

    public static MobEffect kakiatsumeru() {
        return ModMobEffects.kakiatsumeru().value();
    }

    public static MobEffect gendan() {
        return ModMobEffects.gendan().value();
    }

    public static MobEffect koromo() {
        return ModMobEffects.koromo().value();
    }

    public static MobEffect maku() {
        return ModMobEffects.maku().value();
    }

    public static MobEffect umami() {
        return ModMobEffects.umami().value();
    }

    public static MobEffect katsuoBushi() {
        return ModMobEffects.katsuoBushi().value();
    }

    public static MobEffect koubashii() {
        return ModMobEffects.koubashii().value();
    }

    public static MobEffect ehou() {
        return ModMobEffects.ehou().value();
    }

    public static MobEffect toufuKenchiku() {
        return ModMobEffects.toufuKenchiku().value();
    }

    public static MobEffect oyako() {
        return ModMobEffects.oyako().value();
    }

    public static MobEffect ishairazu() {
        return ModMobEffects.ishairazu().value();
    }

    public static MobEffect gudakusan() {
        return ModMobEffects.gudakusan().value();
    }

    public static MobEffect bubuzuke() {
        return ModMobEffects.bubuzuke().value();
    }

    public static MobEffect migration() {
        return ModMobEffects.migration().value();
    }

    public static MobEffect marbled() {
        return ModMobEffects.marbled().value();
    }

    public static MobEffect stout() {
        return ModMobEffects.stout().value();
    }

    public static MobEffect bountiful() {
        return ModMobEffects.bountiful().value();
    }

    public static MobEffect avian() {
        return ModMobEffects.avian().value();
    }

    public static MobEffect daifuku() {
        return ModMobEffects.daifuku().value();
    }

    public static MobEffect tipsy() {
        return ModMobEffects.tipsy().value();
    }

    public static MobEffect ink() {
        return ModMobEffects.ink().value();
    }

    public static MobEffect cleansing() {
        return ModMobEffects.cleansing().value();
    }

    public static MobEffect hanami() {
        return ModMobEffects.hanami().value();
    }

    public static MobEffect snowland() {
        return ModMobEffects.snowland().value();
    }

    public static MobEffect solstice() {
        return ModMobEffects.solstice().value();
    }

    public static MobEffect teahouse() {
        return ModMobEffects.teahouse().value();
    }

    public static MobEffect poisonBinder() {
        return ModMobEffects.poisonBinder().value();
    }

    public static MobEffect tekkaba() {
        return ModMobEffects.tekkaba().value();
    }

    public static MobEffect temakiParty() {
        return ModMobEffects.temakiParty().value();
    }

    public static MobEffect inari() {
        return ModMobEffects.inari().value();
    }

    public static MobEffect kodakara() {
        return ModMobEffects.kodakara().value();
    }

    public static MobEffect toge() {
        return ModMobEffects.toge().value();
    }

    public static MobEffect tarafuku() {
        return ModMobEffects.tarafuku().value();
    }

    public static MobEffect emergencyRation() {
        return ModMobEffects.emergencyRation().value();
    }

    public static MobEffect fluffy() {
        return ModMobEffects.fluffy().value();
    }

    public static MobEffect doyoNoUshi() {
        return ModMobEffects.doyoNoUshi().value();
    }

    public static MobEffect shimatsu() {
        return ModMobEffects.shimatsu().value();
    }

    public static MobEffect sakizuke() {
        return ModMobEffects.sakizuke().value();
    }

    public static MobEffect soberUp() {
        return ModMobEffects.soberUp().value();
    }

    public static MobEffect wasabi() {
        return ModMobEffects.wasabi().value();
    }

    public static MobEffect steadyLiver() {
        return ModMobEffects.steadyLiver().value();
    }

    public static MobEffect medetai() {
        return ModMobEffects.medetai().value();
    }

    public static MobEffect kyuban() {
        return ModMobEffects.kyuban().value();
    }

    public static MobEffect hotate() {
        return ModMobEffects.hotate().value();
    }

    public static MobEffect zuke() {
        return ModMobEffects.zuke().value();
    }

    public static MobEffect shusse() {
        return ModMobEffects.shusse().value();
    }

    public static MobEffect sujime() {
        return ModMobEffects.sujime().value();
    }

    public static MobEffect hatsumono() {
        return ModMobEffects.hatsumono().value();
    }

    public static MobEffect aburi() {
        return ModMobEffects.aburi().value();
    }

    public static MobEffect shimofuri() {
        return ModMobEffects.shimofuri().value();
    }

    public static MobEffect yakumi() {
        return ModMobEffects.yakumi().value();
    }

    public static MobEffect yonakiSoba() {
        return ModMobEffects.yonakiSoba().value();
    }

    public static MobEffect omori() {
        return ModMobEffects.omori().value();
    }

    public static MobEffect ajishuchu() {
        return ModMobEffects.ajishuchu().value();
    }

    public static MobEffect mashimashi() {
        return ModMobEffects.mashimashi().value();
    }

    public static MobEffect tachigui() {
        return ModMobEffects.tachigui().value();
    }

    public static MobEffect bakasu() {
        return ModMobEffects.bakasu().value();
    }

    public static MobEffect tsukimi() {
        return ModMobEffects.tsukimi().value();
    }

    public static MobEffect wakame() {
        return ModMobEffects.wakame().value();
    }

    public static MobEffect iki() {
        return ModMobEffects.iki().value();
    }

    public static MobEffect yuagari() {
        return ModMobEffects.yuagari().value();
    }

    public static MobEffect bukkake() {
        return ModMobEffects.bukkake().value();
    }

    public static MobEffect ushiNoChikara() {
        return ModMobEffects.ushiNoChikara().value();
    }

    public static MobEffect chikuwa() {
        return ModMobEffects.chikuwa().value();
    }

    public static MobEffect nigorikoshi() {
        return ModMobEffects.nigorikoshi().value();
    }

    public static MobEffect yakimochi() {
        return ModMobEffects.yakimochi().value();
    }

    public static MobEffect otoshidama() {
        return ModMobEffects.otoshidama().value();
    }

    public static MobEffect tanabota() {
        return ModMobEffects.tanabota().value();
    }

    public static MobEffect mayoken() {
        return ModMobEffects.mayoken().value();
    }

    public static MobEffect mitarashi() {
        return ModMobEffects.mitarashi().value();
    }

    public static MobEffect kinako() {
        return ModMobEffects.kinako().value();
    }

    public static MobEffect amatou() {
        return ModMobEffects.amatou().value();
    }

    public static MobEffect nekoNoKobutsu() {
        return ModMobEffects.nekoNoKobutsu().value();
    }

    public static MobEffect haruNoKaori() {
        return ModMobEffects.haruNoKaori().value();
    }

    public static MobEffect dora() {
        return ModMobEffects.dora().value();
    }

    public static MobEffect kiin() {
        return ModMobEffects.kiin().value();
    }

    public static MobEffect purupuu() {
        return ModMobEffects.purupuu().value();
    }

    public static MobEffect jinjuushoku() {
        return ModMobEffects.jinjuushoku().value();
    }

    public static MobEffect hitoyasumi() {
        return ModMobEffects.hitoyasumi().value();
    }

    public static MobEffect sakura() {
        return ModMobEffects.sakura().value();
    }

    public static MobEffect asagao() {
        return ModMobEffects.asagao().value();
    }

    public static MobEffect momijigari() {
        return ModMobEffects.momijigari().value();
    }

    public static MobEffect tsubaki() {
        return ModMobEffects.tsubaki().value();
    }

    public static MobEffect nomuTenteki() {
        return ModMobEffects.nomuTenteki().value();
    }

    public static MobEffect hottoSuru() {
        return ModMobEffects.hottoSuru().value();
    }

    public static MobEffect haramochi() {
        return ModMobEffects.haramochi().value();
    }

    public static MobEffect meGaSaeru() {
        return ModMobEffects.meGaSaeru().value();
    }

    public static MobEffect isobe() {
        return ModMobEffects.isobe().value();
    }

    // 効果の同一性判定。1.20.1 は MobEffect 実体の ==、1.21 は Holder#is。
    public static boolean isEffect(MobEffect a, MobEffect b) {
        return a == b;
    }

    public static MobEffectCategory category(MobEffectInstance instance) {
        return instance.getEffect().getCategory();
    }

    public static ResourceLocation effectId(MobEffectInstance instance) {
        return BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect());
    }
*///?}


    /** 効果の Holder 版（1.20.1 は Holder.direct で包む）。 */
    public static Holder<MobEffect> effectHolder(MobEffectInstance instance) {
        //? if >=1.21 {
        return instance.getEffect();
        //?} else {
        /*return Holder.direct(instance.getEffect());
        *///?}
    }
}
