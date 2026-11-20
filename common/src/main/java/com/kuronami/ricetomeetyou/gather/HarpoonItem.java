package com.kuronami.ricetomeetyou.gather;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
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

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return GatherRules.HARPOON_CHARGE_TICKS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }
        int charged = getUseDuration(stack, entity) - timeLeft;
        boolean ready = charged >= GatherRules.HARPOON_CHARGE_TICKS && player.isInWater();
        float damage = ready ? GatherRules.HARPOON_WATER_DAMAGE : GatherRules.HARPOON_LAND_DAMAGE;
        strike(player, damage);
    }

    /** 視線の先にいる一番近い生き物を突く。溜め・水中の判定は呼び出し側が行う。 */
    public static boolean strike(Player player, float damage) {
        Level level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 tip = eye.add(player.getLookAngle().scale(GatherRules.HARPOON_REACH));
        AABB area = new AABB(eye, tip).inflate(0.75D);
        Entity target = null;
        double nearest = Double.MAX_VALUE;
        for (Entity candidate : level.getEntities(player, area, entity -> entity instanceof LivingEntity)) {
            double distance = candidate.distanceToSqr(eye);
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
