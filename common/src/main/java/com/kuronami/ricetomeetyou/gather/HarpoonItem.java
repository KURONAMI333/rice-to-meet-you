package com.kuronami.ricetomeetyou.gather;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
//? if >=1.21.11 {
/* import net.minecraft.world.InteractionResult;
*///?} else {
import net.minecraft.world.InteractionResultHolder;
//?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 銛（DESIGN 2026-11-19「漁の細部」）。水中で溜めて突き、投げない。届きが長く一撃が重いので
 * マグロなど大物を仕留める。陸上・溜め不足では普通の近接程度の威力しか出ない。
 */
public final class HarpoonItem extends Item {

    public HarpoonItem(Item.Properties properties) {
        super(properties);
    }

    //? if >=1.21 {
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return GatherRules.HARPOON_CHARGE_TICKS;
    }
    //?} else {
    /*@Override
    public int getUseDuration(ItemStack stack) {
        return GatherRules.HARPOON_CHARGE_TICKS;
    }
    *///?}

    //? if >=1.21.11 {
    /* public InteractionResult use(Level level, Player player, InteractionHand hand) {
    *///?} else {
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    //?}
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        //? if >=1.21.11 {
        /* return InteractionResult.CONSUME;
        *///?} else {
        return InteractionResultHolder.consume(stack);
        //?}
    }

    //? if >=1.21.11 {
    /*public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        releaseHarpoon(stack, level, entity, timeLeft);
        return false;
    }
    *///?} else {
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        releaseHarpoon(stack, level, entity, timeLeft);
    }
    //?}

    private void releaseHarpoon(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return;
        }
        int charged = GatherRules.HARPOON_CHARGE_TICKS - timeLeft;
        boolean ready = charged >= GatherRules.HARPOON_CHARGE_TICKS
                && level.getFluidState(player.blockPosition()).is(FluidTags.WATER);
        float damage = ready ? GatherRules.HARPOON_WATER_DAMAGE : GatherRules.HARPOON_LAND_DAMAGE;
        strike(player, damage);
    }

    /** 向いている方向の届く範囲にいる一番近い生き物を突く。溜め・水中の判定は呼び出し側が行う。 */
    public static boolean strike(Player player, float damage) {
        Level level = player.level();
        Vec3 center = player.position().add(0.0D, 0.5D, 0.0D);
        Vec3 look = player.getLookAngle();
        AABB area = new AABB(net.minecraft.core.BlockPos.containing(center))
                .inflate(GatherRules.HARPOON_REACH + 1.0D);
        Entity target = null;
        double nearest = Double.MAX_VALUE;
        for (Entity candidate : level.getEntities(player, area, entity -> entity instanceof LivingEntity)) {
            Vec3 delta = candidate.position().subtract(center);
            double distance = delta.length();
            if (distance > GatherRules.HARPOON_REACH || distance < 0.001D
                    || look.dot(delta.scale(1.0D / distance)) < 0.3D) {
                continue;
            }
            if (distance < nearest) {
                nearest = distance;
                target = candidate;
            }
        }
        if (!(target instanceof LivingEntity living)) {
            return false;
        }
        living.hurt(player.damageSources().playerAttack(player), damage);
        return true;
    }
}
