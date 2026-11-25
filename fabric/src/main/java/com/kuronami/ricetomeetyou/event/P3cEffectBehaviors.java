package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
//? if >=26.1 {
/* import net.minecraft.world.item.ItemUseAnimation;
*///?} else {
//? if >=26.1 {
/*import net.minecraft.world.item.ItemUseAnimation;
*///?} else {
import net.minecraft.world.item.UseAnim;
//?}
//?}
import net.minecraft.world.level.Level;

/** 0.3 の麺の効果の効き目。イベントと GameTest から同じ判定を呼ぶ。 */
public final class P3cEffectBehaviors {

    private P3cEffectBehaviors() {
    }

    public static boolean isNight(Level level) {
        //? if >=26.1 {
        /* long time = Math.floorMod(level.getOverworldClockTime(), 24000L);
        *///?} else {
        long time = Math.floorMod(level.getDayTime(), 24000L);
        //?}
        return time >= EffectRules.NIGHT_START && time < EffectRules.NIGHT_END;
    }

    public static void tickYonakiSoba(Player player) {
        if (!player.hasEffect(Fx.yonakiSoba()) || player.level().isClientSide() || !isNight(player.level())) {
            return;
        }
        refresh(player, MobEffects.NIGHT_VISION, 0);
        //? if >=26.1 {
        /* refresh(player, MobEffects.SPEED, 0);
        *///?} else {
        //? if >=26.1 {
        /*refresh(player, MobEffects.SPEED, 0);
        *///?} else {
        refresh(player, MobEffects.MOVEMENT_SPEED, 0);
        //?}
        //?}
    }

    /** 付け直す長さ。暗視は残り 200 tick 以下で明滅するので、それより長く保つ。 */
    static final int REFRESH_DURATION = 300;
    /** 残りがこれを切った時だけ付け直す（毎 tick の付け直しと同期の通信を避ける）。 */
    static final int REFRESH_BELOW = 220;

//? if >=1.21 {
    private static void refresh(Player player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                                int amplifier) {
//?} else {
/*
    private static void refresh(Player player, net.minecraft.world.effect.MobEffect effect, int amplifier) {
*///?}
        MobEffectInstance current = player.getEffect(effect);
        if (current != null && current.getAmplifier() == amplifier && current.getDuration() >= REFRESH_BELOW) {
            return;
        }
        player.addEffect(new MobEffectInstance(effect, REFRESH_DURATION, amplifier));
    }

    public static int tsukimiAmplifier(Level level) {
        //? if >=26.1 {
        /* return Math.floorMod(level.getOverworldClockTime(), 24000L * 8L) / 24000L == 0 ? 1 : 0;
        *///?} else {
        return level.getMoonPhase() == 0 ? 1 : 0;
        //?}
    }

    public static void tickTsukimi(Player player) {
        if (!player.hasEffect(Fx.tsukimi()) || player.level().isClientSide() || !isNight(player.level())) {
            return;
        }
        refresh(player, MobEffects.NIGHT_VISION, tsukimiAmplifier(player.level()));
    }

    public static int tachiguiUseDuration(Player player, ItemStack stack, int base) {
        //? if >=26.1 {
        /* var anim = stack.getUseAnimation();
        if (base <= 0 || (anim != ItemUseAnimation.EAT && anim != ItemUseAnimation.DRINK) || !player.hasEffect(Fx.tachigui())) {
        *///?} else {
        var anim = stack.getUseAnimation();
        if (base <= 0 || (anim != UseAnim.EAT && anim != UseAnim.DRINK) || !player.hasEffect(Fx.tachigui())) {
        //?}
            return base;
        }
        return Math.max(1, base / EffectRules.TACHIGUI_USE_DIVISOR);
    }

    public static int mashimashiFoodCap(Player player) {
        return player.hasEffect(Fx.mashimashi()) ? EffectRules.MASHIMASHI_FOOD_CAP : 20;
    }

    public static boolean ajishuchuHides(Player player, LivingEntity observer) {
        return player.hasEffect(Fx.ajishuchu()) && player.isCrouching()
                && observer.distanceTo(player) <= EffectRules.AJISHUCHU_HIDE_DISTANCE;
    }

    public static boolean bakasuHides(Player player, LivingEntity observer) {
        return player.hasEffect(Fx.bakasu())
                && observer.distanceTo(player) > EffectRules.BAKASU_HIDE_DISTANCE;
    }

    public static void clearHiddenTargets(ServerLevel level, Player player) {
        if (!player.hasEffect(Fx.ajishuchu()) && !player.hasEffect(Fx.bakasu())) {
            return;
        }
        double range = EffectRules.BAKASU_HIDE_DISTANCE + 4;
        for (Monster monster : level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(range))) {
            if (monster.getTarget() == player
                    && (ajishuchuHides(player, monster) || bakasuHides(player, monster))) {
                monster.setTarget(null);
            }
        }
    }

    public static boolean bukkakeExtinguish(Player player) {
        boolean active = player.hasEffect(Fx.bukkake()) && player.isOnFire();
        if (active) {
            player.clearFire();
        }
        return active;
    }

    public static boolean chikuwaBreathes(Player player) {
        if (!player.hasEffect(Fx.chikuwa())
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

}
