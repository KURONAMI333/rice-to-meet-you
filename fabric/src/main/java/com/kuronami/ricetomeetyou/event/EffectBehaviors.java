package com.kuronami.ricetomeetyou.event;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Runtime behaviour behind the 0.1.0 marker effects. */
public final class EffectBehaviors {

    //? if >=1.21.11 {
    /* private static final Identifier MIGRATION_MODIFIER =
    *///?} else {
    private static final ResourceLocation MIGRATION_MODIFIER =
    //?}
            //? if >=1.21.11 {
            /* Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "migration_speed");
            *///?} else if >=1.21 {
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "migration_speed");
            //?} else {
            /*com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "migration_speed");
            *///?}

    private EffectBehaviors() {
    }

    public static double cleansingMultiplier(LivingEntity attacker, LivingEntity victim) {
        if (attacker instanceof Player player && player.hasEffect(Fx.cleansing())
                //? if >=26.1 {
                /* && victim.getType().builtInRegistryHolder().tags().anyMatch(EntityTypeTags.UNDEAD::equals)) {
                *///?} else {
                && isUndead(victim)) {
                //?}
            return EffectRules.CLEANSING_MULTIPLIER;
        }
        return 1.0D;
    }

    private static boolean isUndead(LivingEntity entity) {
        //? if >=26.1 {
        /*return entity.getType().builtInRegistryHolder().tags().anyMatch(EntityTypeTags.UNDEAD::equals);
        *///?} else if >=1.21 {
        return entity.getType().is(EntityTypeTags.UNDEAD);
        //?} else {
        /*return entity.getMobType() == net.minecraft.world.entity.MobType.UNDEAD;
        *///?}
    }

    public static void blindAttackers(Player victim, LivingEntity attacker) {
        Level level = victim.level();
        if (level.isClientSide() || !victim.hasEffect(Fx.ink())) {
            return;
        }
        List<LivingEntity> targets = new ArrayList<>();
        if (isEnemy(attacker)) {
            targets.add(attacker);
        }
        double r = EffectRules.INK_RADIUS;
        AABB area = new AABB(victim.getX() - r, victim.getY() - r, victim.getZ() - r,
                victim.getX() + r, victim.getY() + r, victim.getZ() + r);
        for (Monster monster : level.getEntitiesOfClass(Monster.class, area)) {
            if (monster.getTarget() == victim) {
                targets.add(monster);
            }
        }
        for (LivingEntity target : targets) {
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, EffectRules.INK_BLINDNESS_TICKS));
        }
    }

    private static boolean isEnemy(LivingEntity entity) {
        return entity instanceof Monster;
    }

    public static void tickHanami(ServerLevel level, Player player) {
        if (player.tickCount % EffectRules.HANAMI_SCAN_INTERVAL == 0) {
            scanForFlowers(level, player);
        }
    }

    public static boolean scanForFlowers(ServerLevel level, Player player) {
        int r = EffectRules.HANAMI_RADIUS;
        BlockPos center = player.blockPosition();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -3; dy <= 3; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (level.getBlockState(pos).is(BlockTags.FLOWERS)) {
                        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,
                                EffectRules.HANAMI_REGENERATION_TICKS, 0));
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static void tickMigration(ServerLevel level, Player player) {
        //? if >=1.21 {
        AttributeInstance attribute = player.getAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY);
        if (attribute == null) {
            return;
        }
        if (!player.hasEffect(Fx.migration())) {
            if (attribute.getModifier(MIGRATION_MODIFIER) != null) {
                attribute.removeModifier(MIGRATION_MODIFIER);
            }
            return;
        }
        int stage = currentStage(attribute);
        boolean swimming = player.isInWater() && !player.isSpectator()
                && (player.isSwimming() || player.getDeltaMovement().lengthSqr() > 1.0E-4D);
        int next = swimming
                ? Math.min(EffectRules.MIGRATION_MAX_STAGE,
                        stage + (player.tickCount % EffectRules.MIGRATION_TICKS_PER_STAGE == 0 ? 1 : 0))
                : 0;
        if (next != stage || attribute.getModifier(MIGRATION_MODIFIER) == null) {
            applyMigrationStage(player, next);
        }
        //?} else {
        /*// 1.20.1 に WATER_MOVEMENT_EFFICIENCY 属性は無い。移行の泳ぎ加速は 1.20.1 では効かせない。
        *///?}
    }

    //? if >=1.21 {
    private static int currentStage(AttributeInstance attribute) {
        AttributeModifier modifier = attribute.getModifier(MIGRATION_MODIFIER);
        if (modifier == null) {
            return 0;
        }
        return (int) Math.round(modifier.amount() / EffectRules.MIGRATION_BONUS_PER_STAGE);
    }

    public static void applyMigrationStage(Player player, int stage) {
        AttributeInstance attribute = player.getAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY);
        if (attribute == null) {
            return;
        }
        attribute.removeModifier(MIGRATION_MODIFIER);
        if (stage > 0) {
            attribute.addOrReplacePermanentModifier(new AttributeModifier(MIGRATION_MODIFIER,
                    EffectRules.migrationSpeedBonus(stage), AttributeModifier.Operation.ADD_VALUE));
        }
    }
    //?}

    public static boolean teahouseQuiets(Entity entity) {
        if (!(entity instanceof Player player) || !player.isCrouching()
                || !player.hasEffect(Fx.teahouse())) {
            return false;
        }
        return true;
    }

    /** 雪国の効果中に氷・雪の上に立っているか。 */
    public static boolean snowlandActive(LivingEntity entity, BlockState below) {
        return entity instanceof Player player && player.hasEffect(Fx.snowland()) && isIcy(below);
    }

    /** 雪国の効果中は、氷・雪の滑りやすさを通常の地面の値に置き換える（滑らない）。 */
    public static float snowlandFriction(LivingEntity entity, BlockState below, float friction) {
        return snowlandActive(entity, below) ? EffectRules.SNOWLAND_GROUND_FRICTION : friction;
    }

    public static boolean isIcy(BlockState state) {
        return state.is(BlockTags.ICE) || state.is(BlockTags.SNOW);
    }
}
