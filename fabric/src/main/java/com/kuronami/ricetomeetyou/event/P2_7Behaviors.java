package com.kuronami.ricetomeetyou.event;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
//? if >=26.1 {
/* import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
*///?} else {
import net.minecraft.world.entity.FlyingMob;
//?}
import net.minecraft.world.entity.LivingEntity;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.fox.Fox;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.fox.Fox;
*///?} else {
import net.minecraft.world.entity.animal.Fox;
//?}
//?}
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 0.2 の料理の効果の中身。イベントと GameTest の両方から同じ判定を呼ぶ。 */
public final class P2_7Behaviors {

    private P2_7Behaviors() {
    }

    public static void applyTekkaba(Player killer, Collection<ItemEntity> drops, RandomSource random) {
        if (!killer.hasEffect(ModMobEffects.tekkaba())) {
            return;
        }
        List<ItemEntity> spawned = new ArrayList<>();
        for (ItemEntity drop : new ArrayList<>(drops)) {
            float roll = random.nextFloat();
            if (roll < EffectRules.TEKKABA_NOTHING_CHANCE) {
                drops.remove(drop);
            } else if (roll < EffectRules.TEKKABA_NOTHING_CHANCE + EffectRules.TEKKABA_DOUBLE_CHANCE) {
                ItemStack stack = drop.getItem();
                ItemEntity twin = new ItemEntity(killer.level(), drop.getX(), drop.getY(), drop.getZ(), stack.copy());
                twin.setDeltaMovement(drop.getDeltaMovement());
                spawned.add(twin);
            }
        }
        drops.addAll(spawned);
    }

    public static boolean temakiPartyHeals(Player source, Player target) {
        if (!source.hasEffect(ModMobEffects.temakiParty())
                || source.distanceToSqr(target) > (double) (EffectRules.PARTY_RADIUS * EffectRules.PARTY_RADIUS)) {
            return false;
        }
        target.addEffect(new MobEffectInstance(MobEffects.REGENERATION,
                EffectRules.PARTY_REGENERATION_TICKS, 1));
        return true;
    }

    public static boolean inariCharms(Player player, Fox fox) {
        if (!player.hasEffect(ModMobEffects.inari())) {
            return false;
        }
        fox.setTarget(null);
        fox.addEffect(new MobEffectInstance(ModMobEffects.inari(), EffectRules.PARTY_REGENERATION_TICKS));
        fox.getNavigation().moveTo(player, 1.2D);
        return true;
    }

    public static AgeableMob kodakaraTwin(ServerLevel level, Player parent, AgeableMob child) {
        if (parent == null || !parent.hasEffect(ModMobEffects.kodakara())) {
            return null;
        }
        //? if >=26.1 {
        /* if (child.getType().create(level, net.minecraft.world.entity.EntitySpawnReason.NATURAL) instanceof AgeableMob twin) {
            twin.setPos(child.getX() + 0.5D, child.getY(), child.getZ() + 0.5D);
            twin.setYRot(child.getYRot());
            twin.setXRot(child.getXRot());
            level.addFreshEntity(twin);
            return twin;
        }
        *///?} else {
        if (child.getType().create(level) instanceof AgeableMob twin) {
            twin.moveTo(child.getX() + 0.5D, child.getY(), child.getZ() + 0.5D,
                    child.getYRot(), child.getXRot());
            level.addFreshEntity(twin);
            return twin;
        }
        //?}
        return null;
    }

    public static boolean togeReflects(LivingEntity victim, LivingEntity attacker, float amount,
                                       DamageSource incoming) {
        if (!(victim instanceof Player player) || !player.hasEffect(ModMobEffects.toge())
                || attacker == null || incoming.is(DamageTypes.THORNS)) {
            return false;
        }
        attacker.hurt(victim.damageSources().thorns(victim), Math.max(1.0F, amount));
        return true;
    }

    public static boolean tarafukuFills(Player player) {
        if (!player.hasEffect(ModMobEffects.tarafuku())) {
            return false;
        }
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(20.0F);
        return true;
    }

    public static boolean rationRestores(Player player) {
        if (!player.hasEffect(ModMobEffects.emergencyRation())
                || player.getHealth() > EffectRules.RATION_HEALTH_THRESHOLD
                || player.getFoodData().getFoodLevel() >= 20
                || player.tickCount % EffectRules.RATION_INTERVAL_TICKS != 0) {
            return false;
        }
        player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() + 1);
        return true;
    }

    /** 土用の丑を持ち、いま走っている時だけ true。走り以外（採掘・空腹など）の減りは止めない。 */
    public static boolean doyoNoUshiBlocksExhaustion(Player player) {
        return player.isSprinting() && player.hasEffect(ModMobEffects.doyoNoUshi());
    }

    public static boolean steadyLiverWards(Player player) {
        if (!player.hasEffect(ModMobEffects.steadyLiver())) {
            return false;
        }
        //? if >=26.1 {
        /* player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,
                EffectRules.STEADY_LIVER_RESISTANCE_TICKS, 1));
        *///?} else {
        //? if >=26.1 {
        /*player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,
        *///?} else {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,
        //?}
                EffectRules.STEADY_LIVER_RESISTANCE_TICKS, 1));
        //?}
        return true;
    }

    public static boolean guardsAgainst(LivingEntity target, Holder<MobEffect> incoming) {
        if (target.hasEffect(ModMobEffects.wasabi())
                && (incoming.equals(MobEffects.DARKNESS) || incoming.equals(MobEffects.BLINDNESS))) {
            return true;
        }
        //? if >=26.1 {
        /* return target.hasEffect(ModMobEffects.soberUp()) && incoming.equals(MobEffects.NAUSEA);
        *///?} else {
        //? if >=26.1 {
        /*return target.hasEffect(ModMobEffects.soberUp()) && incoming.equals(MobEffects.NAUSEA);
        *///?} else {
        return target.hasEffect(ModMobEffects.soberUp()) && incoming.equals(MobEffects.CONFUSION);
        //?}
        //?}
    }

    public static void clearGuardedEffects(LivingEntity target) {
        if (target.hasEffect(ModMobEffects.wasabi())) {
            target.removeEffect(MobEffects.DARKNESS);
            target.removeEffect(MobEffects.BLINDNESS);
        }
        if (target.hasEffect(ModMobEffects.soberUp())) {
            //? if >=26.1 {
            /* target.removeEffect(MobEffects.NAUSEA);
            *///?} else {
            //? if >=26.1 {
            /*target.removeEffect(MobEffects.NAUSEA);
            *///?} else {
            target.removeEffect(MobEffects.CONFUSION);
            //?}
            //?}
        }
    }

    public static int shimatsuDamage(ItemStack stack, Player player, int amount) {
        if ((player == null || !player.hasEffect(ModMobEffects.shimatsu())) && player != null) {
            return amount;
        }
        if (player == null || !stack.isDamageableItem()) {
            return amount;
        }
        int current = stack.getDamageValue();
        int next = current + amount;
        if (next >= stack.getMaxDamage()) {
            return Math.max(0, stack.getMaxDamage() - EffectRules.SHIMATSU_LAST_DURABILITY - current);
        }
        return amount;
    }

    public static BlockPos nearbyCenter(LivingEntity entity) {
        return entity.blockPosition();
    }

    public static boolean isFlyer(LivingEntity entity) {
        //? if >=26.1 {
        /* return entity instanceof Mob mob && mob.getMoveControl() instanceof FlyingMoveControl;
        *///?} else {
        return entity instanceof FlyingMob;
        //?}
    }
}
