package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** P4-F: 0.4 の料理の効果の判定（イベントと GameTest が同じ関数を通る）。 */
public final class P4fEffectBehaviors {

    private static final ResourceLocation DOKYOU_MODIFIER =
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "dokyou_attack");
    private static final ResourceLocation TOUFU_BLOCK_MODIFIER =
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "toufu_block_range");
    private static final ResourceLocation TOUFU_ENTITY_MODIFIER =
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "toufu_entity_range");
    private static final int MAKU_INTERVAL = 20;
    private static final int BUBUZUKE_INTERVAL = 20;
    private static final int GAKIYASUMERU_INTERVAL = 10;
    private static final double GAKIYASUMERU_PULL = 0.35D;

    private P4fEffectBehaviors() {
    }

    public static void mirrorMapped(LivingEntity target, MobEffectInstance instance) {
        if (instance.is(ModMobEffects.haneru())) {
            add(target, MobEffects.JUMP, instance.getDuration(), 1);
        } else if (instance.is(ModMobEffects.shitagakawaru())) {
            add(target, MobEffects.HERO_OF_THE_VILLAGE, instance.getDuration(), instance.getAmplifier());
        } else if (instance.is(ModMobEffects.ehou())) {
            add(target, MobEffects.LUCK, instance.getDuration(), instance.getAmplifier());
        } else if (instance.is(ModMobEffects.gudakusan())) {
            add(target, MobEffects.SATURATION, instance.getDuration(), instance.getAmplifier());
        }
    }

    private static void add(LivingEntity target, Holder<MobEffect> effect, int duration, int amplifier) {
        target.addEffect(new MobEffectInstance(effect, duration, amplifier));
    }

    public static void clearWeakness(LivingEntity target) {
        target.removeEffect(MobEffects.WEAKNESS);
    }

    public static boolean blocksWeakness(LivingEntity target, Holder<MobEffect> effect) {
        return target.hasEffect(ModMobEffects.reba()) && effect.is(MobEffects.WEAKNESS);
    }

    public static void setAttackerOnFire(Player attacker, LivingEntity victim) {
        if (attacker.level().isClientSide() || !attacker.hasEffect(ModMobEffects.karakuchi())) {
            return;
        }
        victim.setRemainingFireTicks(EffectRules.KARAKUCHI_FIRE_SECONDS * 20);
    }

    public static void pullExperience(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.tsukune())) {
            return;
        }
        if (player.tickCount % GAKIYASUMERU_INTERVAL != 0) {
            return;
        }
        double r = EffectRules.TSUKUNE_RADIUS;
        AABB area = new AABB(player.getX() - r, player.getY() - r, player.getZ() - r,
                player.getX() + r, player.getY() + r, player.getZ() + r);
        for (net.minecraft.world.entity.ExperienceOrb orb
                : level.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, area)) {
            Vec3 toward = player.position().add(0.0D, 0.5D, 0.0D).subtract(orb.position());
            if (toward.lengthSqr() > 1.0E-4D) {
                orb.setDeltaMovement(toward.normalize().scale(GAKIYASUMERU_PULL));
            }
        }
    }

    public static float miningSpeed(Player player, BlockState state, float original) {
        if (!player.hasEffect(ModMobEffects.sunagimo())) {
            return original;
        }
        boolean soft = state.is(net.minecraft.tags.BlockTags.SAND)
                || state.is(net.minecraft.tags.BlockTags.DIRT)
                || state.is(Blocks.GRAVEL);
        return soft ? original * EffectRules.SUNAGIMO_SPEED_MULTIPLIER : original;
    }

    public static void tickAttributes(Player player) {
        var attack = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            boolean active = player.hasEffect(ModMobEffects.dokyou())
                    && player.getHealth() < EffectRules.DOKYOU_HEALTH_THRESHOLD;
            if (active) {
                if (attack.getModifier(DOKYOU_MODIFIER) == null) {
                    attack.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                            DOKYOU_MODIFIER, EffectRules.DOKYOU_ATTACK_BONUS,
                            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
                }
            } else if (attack.getModifier(DOKYOU_MODIFIER) != null) {
                attack.removeModifier(DOKYOU_MODIFIER);
            }
        }
        boolean reach = player.hasEffect(ModMobEffects.toufuKenchiku());
        applyReach(player, net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE,
                TOUFU_BLOCK_MODIFIER, reach);
        applyReach(player, net.minecraft.world.entity.ai.attributes.Attributes.ENTITY_INTERACTION_RANGE,
                TOUFU_ENTITY_MODIFIER, reach);
    }

    private static void applyReach(Player player, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
            ResourceLocation id, boolean active) {
        var instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        if (active) {
            if (instance.getModifier(id) == null) {
                instance.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        id, EffectRules.TOUFU_KENCHIKU_RANGE_BONUS,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
            }
        } else if (instance.getModifier(id) != null) {
            instance.removeModifier(id);
        }
    }

    public static boolean dodges(double roll) {
        return roll < EffectRules.SABA_YOMU_DODGE_CHANCE;
    }

    public static float softenHit(LivingEntity victim, float amount, double roll) {
        float remaining = amount;
        if (remaining >= EffectRules.TEPPAN_DAMAGE_THRESHOLD && victim.hasEffect(ModMobEffects.teppan())) {
            remaining *= EffectRules.TEPPAN_DAMAGE_MULTIPLIER;
            victim.removeEffect(ModMobEffects.teppan());
        }
        if (remaining > 0.0F && victim.hasEffect(ModMobEffects.sabaYomu()) && dodges(roll)) {
            return 0.0F;
        }
        return remaining;
    }

    public static void extendStrength(ServerPlayer killer) {
        if (!killer.hasEffect(ModMobEffects.gendan())) {
            return;
        }
        MobEffectInstance current = killer.getEffect(MobEffects.DAMAGE_BOOST);
        int amplifier = current != null ? current.getAmplifier() : 0;
        int duration = (current != null ? current.getDuration() : 0) + EffectRules.GENDAN_EXTEND_TICKS;
        killer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, duration, amplifier));
    }

    public static void pullItems(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.kakiatsumeru())) {
            return;
        }
        double r = EffectRules.KAKIATSUMERU_RADIUS;
        AABB area = new AABB(player.getX() - r, player.getY() - r, player.getZ() - r,
                player.getX() + r, player.getY() + r, player.getZ() + r);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area)) {
            Vec3 toward = player.position().add(0.0D, 0.5D, 0.0D).subtract(item.position());
            if (toward.lengthSqr() > 1.0E-4D) {
                item.setDeltaMovement(toward.normalize().scale(0.3D));
            }
        }
    }

    public static void freezeSurface(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.maku()) || player.isShiftKeyDown()) {
            return;
        }
        if (player.tickCount % MAKU_INTERVAL != 0) {
            return;
        }
        BlockPos center = player.blockPosition();
        int r = EffectRules.MAKU_RADIUS;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = 0; dy >= -1; dy--) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    FluidState fluid = level.getFluidState(pos);
                    if (!fluid.is(FluidTags.WATER) || !fluid.isSource()) {
                        continue;
                    }
                    if (!level.getBlockState(pos.above()).isAir()) {
                        continue;
                    }
                    if (level.getBlockState(pos).is(Blocks.FROSTED_ICE)) {
                        continue;
                    }
                    level.setBlockAndUpdate(pos, Blocks.FROSTED_ICE.defaultBlockState());
                }
            }
        }
    }

    public static void attractAnimals(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.koubashii())
                || player.tickCount % EffectRules.KOUBASHII_SCAN_INTERVAL != 0) {
            return;
        }
        double r = EffectRules.KOUBASHII_RADIUS;
        AABB area = new AABB(player.getX() - r, player.getY() - r, player.getZ() - r,
                player.getX() + r, player.getY() + r, player.getZ() + r);
        for (Animal animal : level.getEntitiesOfClass(Animal.class, area)) {
            if (animal.is(player) || animal.isBaby()) {
                continue;
            }
            if (animal instanceof TamableAnimal tame && tame.isTame() && !tame.isOwnedBy(player)) {
                continue;
            }
            animal.getNavigation().moveTo(player, 1.0D);
        }
    }

    public static void pushMonsters(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.bubuzuke()) || player.tickCount % BUBUZUKE_INTERVAL != 0) {
            return;
        }
        double r = EffectRules.BUBUZUKE_RADIUS;
        AABB area = new AABB(player.getX() - r, player.getY() - r, player.getZ() - r,
                player.getX() + r, player.getY() + r, player.getZ() + r);
        for (Monster monster : level.getEntitiesOfClass(Monster.class, area)) {
            Vec3 away = monster.position().subtract(player.position());
            if (away.lengthSqr() < 1.0E-4D) {
                continue;
            }
            Vec3 push = away.normalize().scale(EffectRules.BUBUZUKE_PUSH);
            monster.setDeltaMovement(monster.getDeltaMovement().add(push.x, 0.0D, push.z));
            monster.hurtMarked = true;
        }
    }
}
