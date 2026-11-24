package com.kuronami.ricetomeetyou.event;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraftforge.common.ForgeMod;
import net.minecraft.world.entity.ai.attributes.Attribute;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** P4-F: 0.4 の料理の効果の判定（イベントと GameTest が同じ関数を通る）。 */
public final class P4fEffectBehaviors {

    //? if >=1.21.11 {
    /* private static final Identifier DOKYOU_MODIFIER =
    *///?} else {
    private static final UUID DOKYOU_MODIFIER =
    //?}
            //? if >=1.21.11 {
            /* Identifier.fromNamespaceAndPath("rice_to_meet_you", "dokyou_attack");
            *///?} else {
            UUID.nameUUIDFromBytes("rice_to_meet_you:dokyou_attack".getBytes(StandardCharsets.UTF_8));
            //?}
    //? if >=1.21.11 {
    /* private static final Identifier TOUFU_BLOCK_MODIFIER =
    *///?} else {
    private static final UUID TOUFU_BLOCK_MODIFIER =
    //?}
            //? if >=1.21.11 {
            /* Identifier.fromNamespaceAndPath("rice_to_meet_you", "toufu_block_range");
            *///?} else {
            UUID.nameUUIDFromBytes("rice_to_meet_you:toufu_block_range".getBytes(StandardCharsets.UTF_8));
            //?}
    //? if >=1.21.11 {
    /* private static final Identifier TOUFU_ENTITY_MODIFIER =
    *///?} else {
    private static final UUID TOUFU_ENTITY_MODIFIER =
    //?}
            //? if >=1.21.11 {
            /* Identifier.fromNamespaceAndPath("rice_to_meet_you", "toufu_entity_range");
            *///?} else {
            UUID.nameUUIDFromBytes("rice_to_meet_you:toufu_entity_range".getBytes(StandardCharsets.UTF_8));
            //?}
    private static final int BUBUZUKE_INTERVAL = 20;
    private static final String DEATH_DROP_OWNER = "rice_to_meet_you:death_drop_owner";
    private static final int GAKIYASUMERU_INTERVAL = 10;
    private static final double GAKIYASUMERU_PULL = 0.35D;

    private P4fEffectBehaviors() {
    }

    public static void mirrorMapped(LivingEntity target, MobEffectInstance instance) {
        if (instance.getEffect() == ModMobEffects.haneru().get()) {
            //? if >=26.1 {
            /* add(target, MobEffects.JUMP_BOOST, instance.getDuration(), 1);
            *///?} else {
            add(target, MobEffects.JUMP, instance.getDuration(), 1);
            //?}
        } else if (instance.getEffect() == ModMobEffects.shitagakawaru().get()) {
            add(target, MobEffects.HERO_OF_THE_VILLAGE, instance.getDuration(), instance.getAmplifier());
        } else if (instance.getEffect() == ModMobEffects.ehou().get()) {
            add(target, MobEffects.LUCK, instance.getDuration(), instance.getAmplifier());
        }
    }

    private static void add(LivingEntity target, MobEffect effect, int duration, int amplifier) {
        target.addEffect(new MobEffectInstance(effect, duration, amplifier));
    }

    public static void clearWeakness(LivingEntity target) {
        target.removeEffect(MobEffects.WEAKNESS);
    }

    public static boolean blocksWeakness(LivingEntity target, MobEffect effect) {
        return target.hasEffect(ModMobEffects.reba().get()) && effect == MobEffects.WEAKNESS;
    }

    public static void setAttackerOnFire(Player attacker, LivingEntity victim) {
        if (attacker.level().isClientSide() || !attacker.hasEffect(ModMobEffects.karakuchi().get())) {
            return;
        }
        victim.setRemainingFireTicks(EffectRules.KARAKUCHI_FIRE_SECONDS * 20);
    }

    public static void pullExperience(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.tsukune().get())) {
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
        if (!player.hasEffect(ModMobEffects.sunagimo().get())) {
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
            double bonus = player.hasEffect(ModMobEffects.dokyou().get())
                    ? dokyouBonus(player.getHealth(), player.getMaxHealth()) : 0.0D;
            var current = attack.getModifier(DOKYOU_MODIFIER);
            if (current != null && current.getAmount() != bonus) {
                attack.removeModifier(DOKYOU_MODIFIER);
                current = null;
            }
            if (current == null && bonus > 0.0D) {
                attack.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        DOKYOU_MODIFIER, "rice_to_meet_you:dokyou_attack", bonus,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
            }
        }
        boolean reach = player.hasEffect(ModMobEffects.toufuKenchiku().get());
        applyReach(player, net.minecraftforge.common.ForgeMod.BLOCK_REACH.get(),
                TOUFU_BLOCK_MODIFIER, reach);
        applyReach(player, net.minecraftforge.common.ForgeMod.ENTITY_REACH.get(),
                TOUFU_ENTITY_MODIFIER, reach);
    }

    /** 度胸: 減った体力の割合に比例して攻撃力が上がる（0.5 刻み、満タンで 0、0 に近いほど DOKYOU_ATTACK_BONUS）。 */
    public static double dokyouBonus(float health, float maxHealth) {
        if (maxHealth <= 0.0F) {
            return 0.0D;
        }
        double missing = Math.max(0.0D, Math.min(1.0D, 1.0D - health / maxHealth));
        return Math.round(EffectRules.DOKYOU_ATTACK_BONUS * missing * 2.0D) / 2.0D;
    }

    private static void applyReach(Player player, Attribute attribute,
            //? if >=1.21.11 {
            /* Identifier id, boolean active) {
            *///?} else {
            UUID id, boolean active) {
            //?}
        var instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        if (active) {
            if (instance.getModifier(id) == null) {
                instance.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        id, "rice_to_meet_you:toufu_range", EffectRules.TOUFU_KENCHIKU_RANGE_BONUS,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
            }
        } else if (instance.getModifier(id) != null) {
            instance.removeModifier(id);
        }
    }

    public static boolean dodges(double roll) {
        return roll < EffectRules.SABA_YOMU_DODGE_CHANCE;
    }

    /** サバを読む: この被弾を無かったことにするか（イベント側で取り消す）。 */
    public static boolean dodgesHit(LivingEntity victim, double roll) {
        return victim.hasEffect(ModMobEffects.sabaYomu().get()) && dodges(roll);
    }

    /** 鉄板: しきい値以上の被弾を1回だけ半分にして効果を使い切る。 */
    public static float softenHit(LivingEntity victim, float amount) {
        if (amount >= EffectRules.TEPPAN_DAMAGE_THRESHOLD && victim.hasEffect(ModMobEffects.teppan().get())) {
            victim.removeEffect(ModMobEffects.teppan().get());
            return amount * EffectRules.TEPPAN_DAMAGE_MULTIPLIER;
        }
        return amount;
    }

    public static void extendStrength(ServerPlayer killer) {
        if (!killer.hasEffect(ModMobEffects.gendan().get())) {
            return;
        }
        //? if >=26.1 {
        /* MobEffectInstance current = killer.getEffect(MobEffects.STRENGTH);
        int amplifier = current != null ? current.getAmplifier() : 0;
        int duration = (current != null ? current.getDuration() : 0) + EffectRules.GENDAN_EXTEND_TICKS;
        killer.addEffect(new MobEffectInstance(MobEffects.STRENGTH, duration, amplifier));
        *///?} else {
        MobEffectInstance current = killer.getEffect(MobEffects.DAMAGE_BOOST);
        int amplifier = current != null ? current.getAmplifier() : 0;
        int duration = (current != null ? current.getDuration() : 0) + EffectRules.GENDAN_EXTEND_TICKS;
        killer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, duration, amplifier));
        //?}
    }

    public static void pullItems(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.kakiatsumeru().get())) {
            return;
        }
        double r = EffectRules.KAKIATSUMERU_RADIUS;
        AABB area = new AABB(player.getX() - r, player.getY() - r, player.getZ() - r,
                player.getX() + r, player.getY() + r, player.getZ() + r);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area)) {
            // 他の人が投げた物・落とした物と、他の人が死んで落とした持ち物は引かない
            Entity thrower = item.getOwner();
            if (thrower != null && thrower != player) {
                continue;
            }
            java.util.UUID deadOwner = deathDropOwner(item);
            if (deadOwner != null && !deadOwner.equals(player.getUUID())) {
                continue;
            }
            Vec3 toward = player.position().add(0.0D, 0.5D, 0.0D).subtract(item.position());
            if (toward.lengthSqr() > 1.0E-4D) {
                item.setDeltaMovement(toward.normalize().scale(0.3D));
            }
        }
    }

    /** 膜: バニラの氷渡りと同じく、地面に立っている間、足元の水源（水だけのブロック）を毎 tick 薄氷にする。 */
    //? if >=26.1 {
    /* private static void putUuid(net.minecraft.nbt.CompoundTag tag, String key, java.util.UUID value) {
        tag.putIntArray(key, new int[] {
                (int) (value.getMostSignificantBits() >> 32), (int) value.getMostSignificantBits(),
                (int) (value.getLeastSignificantBits() >> 32), (int) value.getLeastSignificantBits() });
    }

    private static java.util.UUID getUuid(net.minecraft.nbt.CompoundTag tag, String key) {
        java.util.Optional<int[]> saved = tag.getIntArray(key);
        if (saved.isEmpty() || saved.get().length != 4) {
            return null;
        }
        int[] a = saved.get();
        return new java.util.UUID(((long) a[0] << 32) | (a[1] & 0xFFFFFFFFL),
                ((long) a[2] << 32) | (a[3] & 0xFFFFFFFFL));
    }
    *///?}

    /** プレイヤーが死んで落とした持ち物に印を付ける（バニラは死亡時の持ち物に投げた人を付けない）。 */
    public static void markDeathDrop(ItemEntity item, Player dead) {
        //? if >=26.1 {
        /* putUuid(item.getPersistentData(), DEATH_DROP_OWNER, dead.getUUID());
        *///?} else {
        item.getPersistentData().putUUID(DEATH_DROP_OWNER, dead.getUUID());
        //?}
    }

    static java.util.UUID deathDropOwner(ItemEntity item) {
        var data = item.getPersistentData();
        //? if >=26.1 {
        /* return getUuid(data, DEATH_DROP_OWNER);
        *///?} else {
        return data.hasUUID(DEATH_DROP_OWNER) ? data.getUUID(DEATH_DROP_OWNER) : null;
        //?}
    }

    public static void freezeSurface(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.maku().get()) || player.isShiftKeyDown() || !player.onGround()) {
            return;
        }
        BlockState ice = Blocks.FROSTED_ICE.defaultBlockState();
        BlockPos below = player.blockPosition().below();
        int r = EffectRules.MAKU_RADIUS;
        for (BlockPos pos : BlockPos.betweenClosed(below.offset(-r, 0, -r), below.offset(r, 0, r))) {
            if (!level.getBlockState(pos.above()).isAir()) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.is(Blocks.WATER) || state.getValue(LiquidBlock.LEVEL) != 0) {
                continue;
            }
            if (ice.canSurvive(level, pos) && level.isUnobstructed(ice, pos, CollisionContext.empty())) {
                level.setBlockAndUpdate(pos, ice);
                level.scheduleTick(pos, Blocks.FROSTED_ICE, Mth.nextInt(player.getRandom(), 60, 120));
            }
        }
    }

    public static void attractAnimals(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.koubashii().get())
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
            // 他の人の飼っている動物（犬猫・馬など）は連れて行かない
            //? if >=26.1 {
            /* if (animal instanceof OwnableEntity owned && owned.getOwnerReference() != null
                    && !owned.getOwnerReference().getUUID().equals(player.getUUID())) {
                continue;
            }
            *///?} else {
            if (animal instanceof OwnableEntity owned && owned.getOwnerUUID() != null
                    && !owned.getOwnerUUID().equals(player.getUUID())) {
                continue;
            }
            //?}
            animal.getNavigation().moveTo(player, 1.0D);
        }
    }

    public static void pushMonsters(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.bubuzuke().get()) || player.tickCount % BUBUZUKE_INTERVAL != 0) {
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
            //? if >=26.1 {
            /* monster.animateHurt(1.0F);
            *///?} else {
            monster.hurtMarked = true;
            //?}
        }
    }
}
