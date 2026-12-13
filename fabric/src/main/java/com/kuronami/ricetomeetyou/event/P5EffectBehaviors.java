package com.kuronami.ricetomeetyou.event;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///?} else {
import net.minecraft.world.entity.MobSpawnType;
//?}
//?}
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.bee.Bee;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.bee.Bee;
*///?} else {
import net.minecraft.world.entity.animal.Bee;
//?}
//?}
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.feline.Cat;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.feline.Cat;
*///?} else {
import net.minecraft.world.entity.animal.Cat;
//?}
//?}
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.wolf.Wolf;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.wolf.Wolf;
*///?} else {
import net.minecraft.world.entity.animal.Wolf;
//?}
//?}
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** P5-6: 0.5 の甘味と茶の効果の判定（イベントと GameTest が同じ関数を通る）。 */
public final class P5EffectBehaviors {

    private P5EffectBehaviors() {
    }

    /** 焼きもち: 飼い慣らした狼と猫が主人を守って強くなる。 */
    public static void guardPets(ServerLevel level, Player player) {
        if (!player.hasEffect(Fx.yakimochi())
                || player.tickCount % EffectRules.GUARD_SCAN_INTERVAL != 0) {
            return;
        }
        //? if >=26.1 {
        /* for (TamableAnimal pet : level.getEntitiesOfClass(TamableAnimal.class, area(player, EffectRules.GUARD_RADIUS),
                a -> a.isTame() && player.getUUID().equals(a.getOwnerReference().getUUID())
                        && (a instanceof Wolf || a instanceof Cat))) {
            pet.addEffect(new MobEffectInstance(MobEffects.STRENGTH, EffectRules.GUARD_STRENGTH_TICKS));
        *///?} else {
        for (TamableAnimal pet : level.getEntitiesOfClass(TamableAnimal.class, area(player, EffectRules.GUARD_RADIUS),
                a -> a.isTame() && player.getUUID().equals(a.getOwnerUUID())
                        && (a instanceof Wolf || a instanceof Cat))) {
            //? if >=26.1 {
            /*pet.addEffect(new MobEffectInstance(MobEffects.STRENGTH, EffectRules.GUARD_STRENGTH_TICKS));
            *///?} else {
            pet.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, EffectRules.GUARD_STRENGTH_TICKS));
            //?}
        //?}
        }
    }

    /** 棚ぼた: 時々、頭上に経験値の玉が降ってくる。 */
    public static void dropExperience(ServerLevel level, Player player) {
        if (!player.hasEffect(Fx.tanabota()) || player.tickCount % EffectRules.TANABOTA_INTERVAL != 0) {
            return;
        }
        ExperienceOrb orb = new ExperienceOrb(level, player.getX(), player.getY() + 2.0D, player.getZ(), 1);
        level.addFreshEntity(orb);
    }

    /** 魔除け: 近くに居る間に自然スポーンを止める（イベント側がキャンセルする）。 */
    public static boolean blocksNaturalSpawn(Player player, Vec3 pos,
            //? if >=1.21.11 {
            /*EntitySpawnReason
            *///?} else {
            //? if >=1.21.11 {
            /*EntitySpawnReason
            *///?} else {
            MobSpawnType
            //?}
            //?}
            type) {
        //? if >=1.21.11 {
        /*if (type != EntitySpawnReason.NATURAL && type != EntitySpawnReason.CHUNK_GENERATION) {
        *///?} else {
        //? if >=1.21.11 {
        /*if (type != EntitySpawnReason.NATURAL && type != EntitySpawnReason.CHUNK_GENERATION) {
        *///?} else {
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) {
        //?}
        //?}
            return false;
        }
        double r = EffectRules.MAYOKEN_RADIUS;
        return player.hasEffect(Fx.mayoken())
                && player.position().distanceToSqr(pos) <= r * r;
    }

    /** 御手洗: 水に浸かっている間、体力が回復する。 */
    public static void healInWater(Player player) {
        healInWater(player, player.isInWater());
    }

    public static void healInWater(Player player, boolean inWater) {
        if (player.hasEffect(Fx.mitarashi())
                && player.tickCount % EffectRules.MITARASHI_INTERVAL == 0 && inWater) {
            player.heal(EffectRules.MITARASHI_HEAL);
        }
    }

    /** 黄な粉: ピグリンに狙われない（金を着けているのと同じ）。 */
    public static boolean blocksPiglinTarget(LivingEntity mob, LivingEntity target) {
        return mob instanceof Piglin && target instanceof Player player
                && player.hasEffect(Fx.kinako());
    }

    /** 甘党: ミツバチに狙われない。 */
    public static boolean blocksBeeAnger(LivingEntity mob, LivingEntity target) {
        return mob instanceof Bee && target instanceof Player player
                && player.hasEffect(Fx.amatou());
    }

    /** 猫の好物: 猫が寄ってきて懐く。 */
    public static void attractCats(ServerLevel level, Player player) {
        if (!player.hasEffect(Fx.nekoNoKobutsu())
                || player.tickCount % EffectRules.NEKO_SCAN_INTERVAL != 0) {
            return;
        }
        for (Cat cat : level.getEntitiesOfClass(Cat.class, area(player, EffectRules.NEKO_RADIUS))) {
            //? if >=26.1 {
            /* if (cat.isTame() && !player.getUUID().equals(cat.getOwnerReference().getUUID())) {
                continue;
            }
            *///?} else {
            if (cat.isTame() && !player.getUUID().equals(cat.getOwnerUUID())) {
                continue;
            }
            //?}
            cat.getNavigation().moveTo(player, 1.0D);
        }
    }

    /** 春の香り: 作物が1段多く育つ（上限で止める）。 */
    public static int fasterCropAge(int age, int maxAge) {
        return Math.min(maxAge, age + 1);
    }

    public static void growCrops(ServerLevel level, Player player) {
        if (!player.hasEffect(Fx.haruNoKaori())
                || player.tickCount % EffectRules.GUARD_SCAN_INTERVAL != 0) {
            return;
        }
        BlockPos center = player.blockPosition();
        int r = 6;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, 0, -r), center.offset(r, 1, r))) {
            var state = level.getBlockState(pos);
            if (state.getBlock() instanceof net.minecraft.world.level.block.CropBlock crop
                    && !crop.isMaxAge(state)) {
                int age = crop.getAge(state);
                int next = fasterCropAge(age, crop.getMaxAge());
                if (next != age) {
                    level.setBlockAndUpdate(pos, crop.getStateForAge(next));
                }
            }
        }
    }

    /** 銅鑼: 近くの敵が光り、壁越しに見える。 */
    public static void glowNearbyMobs(ServerLevel level, Player player) {
        if (!player.hasEffect(Fx.dora())
                || player.tickCount % EffectRules.DORA_SCAN_INTERVAL != 0) {
            return;
        }
        for (Monster monster : level.getEntitiesOfClass(Monster.class, area(player, EffectRules.DORA_RADIUS))) {
            monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, EffectRules.DORA_GLOW_TICKS));
        }
    }

    /** キーン: すぐ火が消え、溶岩のダメージが減る。 */
    public static void extinguishFire(Player player) {
        if (player.hasEffect(Fx.kiin()) && player.isOnFire()) {
            player.setRemainingFireTicks(0);
        }
    }

    public static float lavaDamage(float amount) {
        return amount * EffectRules.KIIN_LAVA_MULTIPLIER;
    }

    /**
     * ぷるぷる: 着地で跳ねる（落下ダメージは属性で 0 にする）。{@code falling} は着地直前の速さ、
     * {@code after} はブロックが着地を処理した後の速さ。スライムブロックと同じく、しゃがんでいると跳ねない。
     */
    public static Vec3 bounceMotion(Vec3 falling, Vec3 after, boolean bounces) {
        if (!bounces || falling.y > -EffectRules.PURUPUU_MIN_FALL_SPEED) {
            return after;
        }
        return new Vec3(after.x, -falling.y * EffectRules.PURUPUU_BOUNCE, after.z);
    }

    public static boolean purupuuBounces(net.minecraft.world.entity.Entity entity) {
        return entity instanceof LivingEntity living && living.hasEffect(Fx.purupuu())
                && !entity.isSuppressingBounce();
    }

    /** 陣中食: 空腹ダメージを受けない。 */
    public static boolean blocksStarvation(LivingEntity victim, DamageSource source) {
        return victim.hasEffect(Fx.jinjuushoku()) && source.is(DamageTypes.STARVE);
    }

    /** ひと休み: 乗り物に乗っている間、体力が回復する。 */
    public static void healWhileRiding(Player player) {
        if (player.hasEffect(Fx.hitoyasumi()) && player.getVehicle() != null
                && player.tickCount % EffectRules.HITOYASUMI_INTERVAL == 0) {
            player.heal(EffectRules.HITOYASUMI_HEAL);
        }
    }

    /** バニラ効果にそのまま写す物（お年玉・桜・飲む点滴・キーン）。 */
    public static void mirrorMapped(LivingEntity target, MobEffectInstance instance) {
        var mapped = mappedVanilla(instance.getEffect());
        if (mapped != null) {
            target.addEffect(new MobEffectInstance(mapped, instance.getDuration(), instance.getAmplifier()));
        }
    }

    /**
     * 写した元の効果だけが消された時（コマンド・他 MOD の除去）に、写し先も消す。写し先の残りが元より
     * 長い物は、薬など別の出どころの効果なので残す。
     */
    public static void removeMirrored(LivingEntity target, MobEffectInstance removed) {
        var mapped = mappedVanilla(removed.getEffect());
        if (mapped == null) {
            return;
        }
        MobEffectInstance mirror = target.getEffect(mapped);
        if (mirror != null && !mirror.isInfiniteDuration()
                && mirror.getDuration() <= removed.getDuration() + EffectRules.MIRROR_REMOVE_SLACK_TICKS) {
            if (target.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                var source = removed.getEffect();
                int removedDuration = removed.getDuration();
                net.minecraft.server.MinecraftServer server = serverLevel.getServer();
                var task = new net.minecraft.server.TickTask(server.getTickCount() + 1, () -> {
                    if (!target.isAlive() || target.hasEffect(source)) {
                        return;
                    }
                    MobEffectInstance current = target.getEffect(mapped);
                    if (current != null && !current.isInfiniteDuration()
                            && current.getDuration() <= removedDuration + EffectRules.MIRROR_REMOVE_SLACK_TICKS) {
                        target.removeEffect(mapped);
                    }
                });
                //? if >=1.21.11 {
                /* server.schedule(task);
                *///?} else {
                server.tell(task);
                //?}
            } else {
                target.removeEffect(mapped);
            }
        }
    }

//? if >=1.21 {
    private static Holder<MobEffect> mappedVanilla(Holder<MobEffect> effect) {
        if (Fx.isEffect(effect, Fx.otoshidama())) {
            return MobEffects.HERO_OF_THE_VILLAGE;
        } else if (Fx.isEffect(effect, Fx.sakura())) {
            return MobEffects.SLOW_FALLING;
        } else if (Fx.isEffect(effect, Fx.nomuTenteki())) {
            return MobEffects.REGENERATION;
        } else if (Fx.isEffect(effect, Fx.kiin())) {
            return MobEffects.FIRE_RESISTANCE;
        }
        return null;
    }
//?} else {
/*
    private static MobEffect mappedVanilla(MobEffect effect) {
        if (Fx.isEffect(effect, Fx.otoshidama())) {
            return MobEffects.HERO_OF_THE_VILLAGE;
        } else if (Fx.isEffect(effect, Fx.sakura())) {
            return MobEffects.SLOW_FALLING;
        } else if (Fx.isEffect(effect, Fx.nomuTenteki())) {
            return MobEffects.REGENERATION;
        } else if (Fx.isEffect(effect, Fx.kiin())) {
            return MobEffects.FIRE_RESISTANCE;
        }
        return null;
    }
*///?}

    /** 朝顔: はしご・ツタを登っている間、上向きの速さを {@link EffectRules#ASAGAO_CLIMB_MULTIPLIER} 倍にする。 */
    public static Vec3 asagaoClimb(LivingEntity entity, Vec3 motion) {
        if (motion.y <= 0.0D || !entity.onClimbable() || !entity.hasEffect(Fx.asagao())) {
            return motion;
        }
        return new Vec3(motion.x, motion.y * EffectRules.ASAGAO_CLIMB_MULTIPLIER, motion.z);
    }

    /** 紅葉狩り: 動物を倒した時のドロップが増える。 */
    public static void duplicateAnimalDrops(ServerLevel level, Player killer, LivingEntity dead,
                                            java.util.Collection<ItemEntity> drops) {
        if (!killer.hasEffect(Fx.momijigari()) || !(dead instanceof Animal)) {
            return;
        }
        List<ItemEntity> original = new ArrayList<>(drops);
        for (ItemEntity drop : original) {
            ItemStack copy = drop.getItem().copy();
            ItemEntity extra = new ItemEntity(level, drop.getX(), drop.getY(), drop.getZ(), copy);
            extra.setDeltaMovement(drop.getDeltaMovement());
            drops.add(extra); // 世界へ出すのはゲームが drops を処理する時（ここで足すと二重になる）
        }
    }

    /** 椿: 粉雪の上を沈まずに歩ける（バニラの革のブーツと同じ判定に乗せる）。 */
    public static boolean tsubakiWalksOnPowderSnow(net.minecraft.world.entity.Entity entity) {
        return entity instanceof LivingEntity living && living.hasEffect(Fx.tsubaki());
    }

    /** ほっとする: 悪い効果の残り時間が半分になる。 */
    public static void halveBadEffects(LivingEntity target) {
        List<MobEffectInstance> harmful = new ArrayList<>();
        for (MobEffectInstance instance : target.getActiveEffects()) {
            if (Fx.category(instance) == net.minecraft.world.effect.MobEffectCategory.HARMFUL) {
                harmful.add(instance);
            }
        }
        for (MobEffectInstance instance : harmful) {
            int duration = Math.max(1, instance.getDuration() / 2);
            target.removeEffect(instance.getEffect());
            target.addEffect(new MobEffectInstance(instance.getEffect(), duration, instance.getAmplifier(),
                    instance.isAmbient(), instance.isVisible(), instance.showIcon()));
        }
    }

    /** 腹持ち: 満腹度の減りが遅くなる。 */
    public static float foodExhaustion(float current) {
        return current * EffectRules.HARAMOCHI_EXHAUSTION_MULTIPLIER;
    }

    public static void slowFood(Player player) {
        if (player.hasEffect(Fx.haramochi())
                && player.tickCount % EffectRules.HARAMOCHI_INTERVAL == 0) {
            //? if >=26.1 {
            /* var food = (com.kuronami.ricetomeetyou.mixin.FoodDataAccessor) player.getFoodData();
            food.riceToMeetYou$setExhaustionLevel(foodExhaustion(food.riceToMeetYou$exhaustionLevel()));
            *///?} else {
            player.getFoodData().setExhaustion(foodExhaustion(player.getFoodData().getExhaustionLevel()));
            //?}
        }
    }

    /** 目が冴える: 眠らなくてもファントムが来ない。 */
    public static boolean allowsPhantoms(Player player) {
        return !player.hasEffect(Fx.meGaSaeru());
    }

    private static AABB area(Player player, double radius) {
        return new AABB(player.getX() - radius, player.getY() - radius, player.getZ() - radius,
                player.getX() + radius, player.getY() + radius, player.getZ() + radius);
    }
}
