package com.kuronami.ricetomeetyou.effect;

/** Pure rules for the 0.1.0 dish effects. No Minecraft world state is stored here. */
public final class EffectRules {

    public static final double STOUT_ARMOR = 6.0D;
    public static final double TIPSY_ATTACK_DAMAGE = 3.5D;
    public static final float TIPSY_SHAKE_AMPLITUDE = 0.012F;

    public static final int MIGRATION_MAX_STAGE = 4;
    public static final int MIGRATION_TICKS_PER_STAGE = 40;
    public static final double MIGRATION_BONUS_PER_STAGE = 0.25D;

    public static final int DAIFUKU_BONUS_PER_LEVEL = 2;

    public static final int INK_RADIUS = 8;
    public static final int INK_BLINDNESS_TICKS = 200;

    public static final double CLEANSING_MULTIPLIER = 1.5D;

    public static final int HANAMI_SCAN_INTERVAL = 40;
    public static final int HANAMI_RADIUS = 8;
    public static final int HANAMI_REGENERATION_TICKS = 60;

    public static final float SNOWLAND_GROUND_FRICTION = 0.6F;
    public static final float SNOWLAND_SPEED_MULTIPLIER = 1.35F;

    public static final double TEKKABA_DOUBLE_CHANCE = 0.25D;
    public static final double TEKKABA_NOTHING_CHANCE = 0.25D;
    public static final int PARTY_RADIUS = 8;
    public static final int PARTY_REGENERATION_TICKS = 400;
    public static final int INARI_RADIUS = 8;
    public static final int INARI_SCAN_INTERVAL = 40;
    public static final double RATION_HEALTH_THRESHOLD = 6.0D;
    public static final int RATION_INTERVAL_TICKS = 40;
    public static final double FLUFFY_FALL_MULTIPLIER = -0.5D;
    public static final double STEADY_LIVER_KNOCKBACK_RESISTANCE = 1.0D;
    public static final int STEADY_LIVER_RESISTANCE_TICKS = 400;
    public static final int GUARD_BLINDNESS_TICKS = 200;
    public static final int SHIMATSU_LAST_DURABILITY = 1;
    public static final int MEDETAI_BREED_COOLDOWN_TICKS = 600;
    public static final double HOTATE_SPEED_MULTIPLIER = 1.6D;
    public static final double SHUSSE_XP_MULTIPLIER = 2.0D;
    public static final float ABURI_DAMAGE_MULTIPLIER = 1.30F;
    public static final double SHIMOFURI_MAX_HEALTH = 6.0D;

    public static final double WAKAME_OXYGEN_BONUS = 4.0D;
    public static final double USHI_KNOCKBACK = 1.5D;
    public static final int TACHIGUI_USE_DIVISOR = 2;
    public static final int MASHIMASHI_FOOD_CAP = 30;
    public static final int BAKASU_HIDE_DISTANCE = 12;
    public static final int AJISHUCHU_HIDE_DISTANCE = 8;
    public static final int NIGHT_START = 13000;
    public static final int NIGHT_END = 23000;
    public static final int CHIKUWA_SURFACE_DEPTH = 2;

    // P4-F: 0.4 の料理の効果
    public static final int KARAKUCHI_FIRE_SECONDS = 4;
    public static final double TSUKUNE_RADIUS = 16.0D;
    public static final double TORIKAWA_ARMOR = 4.0D;
    public static final float SUNAGIMO_SPEED_MULTIPLIER = 4.0F;
    public static final double DOKYOU_ATTACK_BONUS = 4.5D;
    public static final double SABA_YOMU_DODGE_CHANCE = 0.20D;
    public static final float TEPPAN_DAMAGE_THRESHOLD = 6.0F;
    public static final float TEPPAN_DAMAGE_MULTIPLIER = 0.5F;
    public static final double KAKIATSUMERU_RADIUS = 8.0D;
    public static final int GENDAN_EXTEND_TICKS = 200;
    public static final double KOROMO_ARMOR = 3.0D;
    public static final double KATSUO_BUSHI_ATTACK_DAMAGE = 3.0D;
    public static final int MAKU_RADIUS = 2;
    public static final double UMAMI_DURATION_MULTIPLIER = 1.5D;
    public static final double KOUBASHII_RADIUS = 12.0D;
    public static final int KOUBASHII_SCAN_INTERVAL = 40;
    public static final double TOUFU_KENCHIKU_RANGE_BONUS = 3.0D;
    public static final double OYAKO_RADIUS = 8.0D;
    public static final int OYAKO_REGENERATION_TICKS = 100;
    public static final float ISHAIRAZU_HEAL = 6.0F;
    public static final double BUBUZUKE_RADIUS = 6.0D;
    public static final double BUBUZUKE_PUSH = 0.6D;
    public static final int GUDAKUSAN_FOOD = 20;
    public static final float GUDAKUSAN_SATURATION_MODIFIER = 0.5F;

    // P5-6: 0.5 の甘味と茶の効果
    public static final double NIGORIKOSHI_KNOCKBACK_RESISTANCE = 1.0D;
    /** 水中の採掘速度の属性（既定 0.2、掘る速さに掛かる）に足す値。0.2+0.8=1.0 で地上と同じ速さ。 */
    public static final double ISOBE_MINING_SPEED = 0.8D;
    public static final double PURUPUU_FALL_MULTIPLIER = -1.0D;
    public static final double GUARD_RADIUS = 8.0D;
    public static final int GUARD_SCAN_INTERVAL = 40;
    public static final int GUARD_STRENGTH_TICKS = 200;
    public static final int TANABOTA_INTERVAL = 200;
    public static final double MAYOKEN_RADIUS = 16.0D;
    public static final float MITARASHI_HEAL = 0.2F;
    public static final int MITARASHI_INTERVAL = 20;
    public static final double NEKO_RADIUS = 8.0D;
    public static final int NEKO_SCAN_INTERVAL = 40;
    public static final int DORA_GLOW_TICKS = 100;
    public static final double DORA_RADIUS = 16.0D;
    public static final int DORA_SCAN_INTERVAL = 40;
    public static final float KIIN_LAVA_MULTIPLIER = 0.5F;
    /** 写し先のバニラ効果を、元の効果と一緒に消してよい残り時間の差（tick）。 */
    public static final int MIRROR_REMOVE_SLACK_TICKS = 20;
    /** ぷるぷる: 着地の下向きの速さに掛けて上向きに返す割合（スライムブロックは生き物で 1.0）。 */
    public static final double PURUPUU_BOUNCE = 0.8D;
    /** これより遅い着地（歩いて段差を降りる程度）では跳ねない。 */
    public static final double PURUPUU_MIN_FALL_SPEED = 0.3D;
    public static final float HITOYASUMI_HEAL = 0.2F;
    public static final int HITOYASUMI_INTERVAL = 20;
    /** 朝顔: はしご・ツタを登る上向きの速さ（バニラは 0.2）に掛ける倍率。 */
    public static final double ASAGAO_CLIMB_MULTIPLIER = 1.6D;
    public static final float HARAMOCHI_EXHAUSTION_MULTIPLIER = 0.5F;
    public static final int HARAMOCHI_INTERVAL = 20;

    private EffectRules() {
    }

    public static int migrationNextStage(int stage, int ticksInWater, boolean inWater) {
        if (!inWater) {
            return 0;
        }
        int earned = ticksInWater / MIGRATION_TICKS_PER_STAGE;
        return Math.min(MIGRATION_MAX_STAGE, Math.max(stage, earned));
    }

    public static double migrationSpeedBonus(int stage) {
        return Math.min(MIGRATION_MAX_STAGE, Math.max(0, stage)) * MIGRATION_BONUS_PER_STAGE;
    }

    public static float snowlandSpeed(float baseSpeed) {
        float f = SNOWLAND_GROUND_FRICTION;
        return (float) (baseSpeed * (0.216D / (f * f * f))) * SNOWLAND_SPEED_MULTIPLIER;
    }

    public static int daifukuBonusLevel(int amplifier) {
        return DAIFUKU_BONUS_PER_LEVEL + Math.max(0, amplifier);
    }
}
