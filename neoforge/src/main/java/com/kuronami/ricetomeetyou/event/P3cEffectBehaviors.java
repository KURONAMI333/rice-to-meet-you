package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** 0.3 の麺の効果の効き目。イベントと GameTest から同じ判定を呼ぶ。 */
public final class P3cEffectBehaviors {

    private P3cEffectBehaviors() {
    }

    public static boolean isNight(Level level) {
        long time = Math.floorMod(level.getDayTime(), 24000L);
        return time >= EffectRules.NIGHT_START && time < EffectRules.NIGHT_END;
    }

    public static void tickYonakiSoba(Player player) {
        if (!player.hasEffect(ModMobEffects.yonakiSoba()) || player.level().isClientSide() || !isNight(player.level())) {
            return;
        }
        int duration = 40;
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, duration));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration));
    }

    public static int tsukimiAmplifier(Level level) {
        return level.getMoonPhase() == 0 ? 1 : 0;
    }

    public static void tickTsukimi(Player player) {
        if (!player.hasEffect(ModMobEffects.tsukimi()) || player.level().isClientSide() || !isNight(player.level())) {
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 40, tsukimiAmplifier(player.level())));
    }

    public static int tachiguiUseDuration(Player player, int base) {
        if (!player.hasEffect(ModMobEffects.tachigui())) {
            return base;
        }
        return Math.max(1, base / EffectRules.TACHIGUI_USE_DIVISOR);
    }

    public static int mashimashiFoodCap(Player player) {
        return player.hasEffect(ModMobEffects.mashimashi()) ? EffectRules.MASHIMASHI_FOOD_CAP : 20;
    }

    public static boolean ajishuchuHides(Player player, LivingEntity observer) {
        return player.hasEffect(ModMobEffects.ajishuchu()) && player.isCrouching()
                && observer.distanceTo(player) <= EffectRules.AJISHUCHU_HIDE_DISTANCE;
    }

    public static boolean bakasuHides(Player player, LivingEntity observer) {
        return player.hasEffect(ModMobEffects.bakasu())
                && observer.distanceTo(player) > EffectRules.BAKASU_HIDE_DISTANCE;
    }

    public static void clearHiddenTargets(ServerLevel level, Player player) {
        double range = EffectRules.BAKASU_HIDE_DISTANCE + 4;
        for (Monster monster : level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(range))) {
            if (monster.getTarget() == player
                    && (ajishuchuHides(player, monster) || bakasuHides(player, monster))) {
                monster.setTarget(null);
            }
        }
    }

    public static boolean bukkakeExtinguish(Player player) {
        boolean active = player.hasEffect(ModMobEffects.bukkake()) && player.isOnFire();
        if (active) {
            player.clearFire();
        }
        return active;
    }

    public static boolean chikuwaBreathes(Player player) {
        if (!player.hasEffect(ModMobEffects.chikuwa())
                || !player.level().getFluidState(player.blockPosition()).is(FluidTags.WATER)) {
            return false;
        }
        var pos = player.blockPosition();
        var level = player.level();
        int surface = pos.getY();
        for (int y = pos.getY() + 1; y <= pos.getY() + 4; y++) {
            if (!level.getFluidState(pos.atY(y)).is(FluidTags.WATER)) {
                break;
            }
            surface = y;
        }
        return pos.getY() >= surface - EffectRules.CHIKUWA_SURFACE_DEPTH;
    }

    public static void tickChikuwa(Player player) {
        if (chikuwaBreathes(player)) {
            player.setAirSupply(player.getMaxAirSupply());
        }
    }

    public static void tickMashimashi(Player player) {
        if (!player.hasEffect(ModMobEffects.mashimashi())) {
            return;
        }
        int cap = mashimashiFoodCap(player);
        if (player.getFoodData().getFoodLevel() < cap) {
            player.getFoodData().setFoodLevel(cap);
        }
    }
}
