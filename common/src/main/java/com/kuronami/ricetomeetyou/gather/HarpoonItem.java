package com.kuronami.ricetomeetyou.gather;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
//? if >=1.21.11 {
/*import net.minecraft.world.InteractionResult;
*///?} else {
import net.minecraft.world.InteractionResultHolder;
//?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
*///?} else {
import net.minecraft.world.entity.projectile.AbstractArrow;
//?}
import net.minecraft.world.item.Item;
//? if >=1.21.11 {
/*import net.minecraft.world.item.ItemUseAnimation;
*///?} else {
import net.minecraft.world.item.UseAnim;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;

/**
 * 銛（DESIGN 2026-11-19「漁の細部」、2026-12-17 に投擲式へ刷新）。溜めて投げると
 * {@link ThrownHarpoonEntity} が飛び、水中では水棲の相手に圧倒的な火力を出す。
 * 水中ではロープで手元へ戻る。陸上では低い初速で数ブロック先へ落ち、地面に刺さって拾うまで戻らない。威力もわずか。
 */
public final class HarpoonItem extends Item {

    public HarpoonItem(Item.Properties properties) {
        super(properties);
    }

    //? if >=1.21 {
    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }
    //?} else {
    /*@Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }
    *///?}

    //? if >=1.21.11 {
    /*@Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.SPEAR;
    }
    *///?} else {
    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }
    //?}

    //? if >=1.21.11 {
    /*@Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
    *///?} else {
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    //?}
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        //? if >=1.21.11 {
        /*return InteractionResult.CONSUME;
        *///?} else {
        return InteractionResultHolder.consume(stack);
        //?}
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        releaseHarpoon(stack, level, entity, timeLeft);
        return false;
    }
    *///?} else {
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        releaseHarpoon(stack, level, entity, timeLeft);
    }
    //?}

    private void releaseHarpoon(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) {
            return;
        }
        int held = 72000 - timeLeft;
        if (held < GatherRules.HARPOON_CHARGE_TICKS) {
            return;
        }
        if (level.isClientSide()) {
            return;
        }

        boolean underwater = player.isInWater()
                || level.getFluidState(BlockPos.containing(player.getEyePosition())).is(FluidTags.WATER);
        boolean creative = player.getAbilities().instabuild;
        int returnSlot = resolveReturnSlot(player, stack);

        ItemStack ammo = stack.copy();
        ammo.setCount(1);
        if (!creative) {
            if (stack.isDamageableItem()) {
            //? if >=1.21.11 {
            /*ammo.hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
            *///?} else if >=1.21 {
            ammo.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            //?} else {
            /*ammo.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
            *///?}
            }
            stack.shrink(1);
        }
        if (ammo.isEmpty()) {
            return;
        }

        ThrownHarpoonEntity thrown = new ThrownHarpoonEntity(level, player, ammo);
        thrown.setReturnSlot(returnSlot);
        thrown.setThrownUnderwater(underwater);
        if (underwater) {
            thrown.setNoGravity(true);
        }
        if (creative) {
            thrown.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        } else {
            // 陸で刺さった銛・命中して落ちた銛を拾えるようにする（ロープで戻らない時の取りこぼし防止）。
            thrown.pickup = AbstractArrow.Pickup.ALLOWED;
        }
        float velocity = GatherRules.harpoonVelocity(underwater);
        thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, 0.5F);
        level.addFreshEntity(thrown);
        //? if >=1.21 {
        player.playSound(SoundEvents.TRIDENT_THROW.value(), 0.5F, underwater ? 1.25F : 0.95F);
        //?} else {
        /*player.playSound(SoundEvents.TRIDENT_THROW, 0.5F, underwater ? 1.25F : 0.95F);
        *///?}
    }

    private static int resolveReturnSlot(Player player, ItemStack stack) {
        if (player.getUsedItemHand() == InteractionHand.OFF_HAND || player.getOffhandItem() == stack) {
            return ThrownHarpoonEntity.OFFHAND_SLOT;
        }
        //? if >=1.21.11 {
        /*return player.getInventory().getSelectedSlot();
        *///?} else {
        return player.getInventory().selected;
        //?}
    }

    //? if >=1.21.11 {
    /*@Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        waterBonus(target, attacker);
        super.hurtEnemy(stack, target, attacker);
    }
    *///?} else {
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        waterBonus(target, attacker);
        return super.hurtEnemy(stack, target, attacker);
    }
    //?}

    private static void waterBonus(LivingEntity target, LivingEntity attacker) {
        if (!(attacker.isInWater() || target.isInWater())) {
            return;
        }
        Level level = attacker.level();
        if (level.isClientSide()) {
            return;
        }
        if (!target.isAlive()) {
            return;
        }
        //? if >=1.21.11 {
        /*target.setInvulnerableTime(0);
        *///?} else {
        target.invulnerableTime = 0;
        //?}
        var source = attacker.damageSources().mobAttack(attacker);
        //? if >=1.21.11 {
        /*if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            target.hurtServer(serverLevel, source, GatherRules.HARPOON_WATER_MELEE_BONUS);
        }
        *///?} else {
        target.hurt(source, GatherRules.HARPOON_WATER_MELEE_BONUS);
        //?}
        attacker.playSound(SoundEvents.PLAYER_SPLASH, 0.5F, 1.3F);
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 0.5, target.getZ(),
                    8, 0.3, 0.3, 0.3, 0.15);
        }
    }

    /** 向いている方向の届く範囲にいる一番近い生き物を突く。溜め・水中の判定は呼び出し側が行う。 */
    public static boolean strike(Player player, float damage) {
        Level level = player.level();
        Vec3 center = player.position().add(0.0D, 0.5D, 0.0D);
        Vec3 look = player.getLookAngle();
        AABB area = new AABB(BlockPos.containing(center))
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
        //? if >=1.21.11 {
        /*if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            living.hurtServer(serverLevel, player.damageSources().playerAttack(player), damage);
        }
        *///?} else {
        living.hurt(player.damageSources().playerAttack(player), damage);
        //?}
        return true;
    }
}
