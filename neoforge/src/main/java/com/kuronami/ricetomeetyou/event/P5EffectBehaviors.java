package com.kuronami.ricetomeetyou.event;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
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

    public static final ResourceLocation ASAGAO_MODIFIER =
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "asagao_climb");

    private P5EffectBehaviors() {
    }

    /** 焼きもち: 飼い慣らした狼と猫が主人を守って強くなる。 */
    public static void guardPets(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.yakimochi())
                || player.tickCount % EffectRules.GUARD_SCAN_INTERVAL != 0) {
            return;
        }
        for (TamableAnimal pet : level.getEntitiesOfClass(TamableAnimal.class, area(player, EffectRules.GUARD_RADIUS),
                a -> a.isTame() && player.getUUID().equals(a.getOwnerUUID())
                        && (a instanceof Wolf || a instanceof Cat))) {
            pet.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, EffectRules.GUARD_STRENGTH_TICKS));
        }
    }

    /** 棚ぼた: 時々、頭上に経験値の玉が降ってくる。 */
    public static void dropExperience(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.tanabota()) || player.tickCount % EffectRules.TANABOTA_INTERVAL != 0) {
            return;
        }
        ExperienceOrb orb = new ExperienceOrb(level, player.getX(), player.getY() + 2.0D, player.getZ(), 1);
        level.addFreshEntity(orb);
    }

    /** 魔除け: 近くに居る間に自然スポーンを止める（イベント側がキャンセルする）。 */
    public static boolean blocksNaturalSpawn(Player player, Vec3 pos, MobSpawnType type) {
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) {
            return false;
        }
        double r = EffectRules.MAYOKEN_RADIUS;
        return player.hasEffect(ModMobEffects.mayoken())
                && player.position().distanceToSqr(pos) <= r * r;
    }

    /** 御手洗: 水に浸かっている間、体力が回復する。 */
    public static void healInWater(Player player) {
        healInWater(player, player.isInWater());
    }

    public static void healInWater(Player player, boolean inWater) {
        if (player.hasEffect(ModMobEffects.mitarashi())
                && player.tickCount % EffectRules.MITARASHI_INTERVAL == 0 && inWater) {
            player.heal(EffectRules.MITARASHI_HEAL);
        }
    }

    /** 黄な粉: ピグリンに狙われない（金を着けているのと同じ）。 */
    public static boolean blocksPiglinTarget(LivingEntity mob, LivingEntity target) {
        return mob instanceof Piglin && target instanceof Player player
                && player.hasEffect(ModMobEffects.kinako());
    }

    /** 甘党: ミツバチに狙われない。 */
    public static boolean blocksBeeAnger(LivingEntity mob, LivingEntity target) {
        return mob instanceof Bee && target instanceof Player player
                && player.hasEffect(ModMobEffects.amatou());
    }

    /** 猫の好物: 猫が寄ってきて懐く。 */
    public static void attractCats(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.nekoNoKobutsu())
                || player.tickCount % EffectRules.NEKO_SCAN_INTERVAL != 0) {
            return;
        }
        for (Cat cat : level.getEntitiesOfClass(Cat.class, area(player, EffectRules.NEKO_RADIUS))) {
            if (cat.isTame() && !player.getUUID().equals(cat.getOwnerUUID())) {
                continue;
            }
            cat.getNavigation().moveTo(player, 1.0D);
        }
    }

    /** 春の香り: 作物が1段多く育つ（上限で止める）。 */
    public static int fasterCropAge(int age, int maxAge) {
        return Math.min(maxAge, age + 1);
    }

    public static void growCrops(ServerLevel level, Player player) {
        if (!player.hasEffect(ModMobEffects.haruNoKaori())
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
        if (!player.hasEffect(ModMobEffects.dora())
                || player.tickCount % EffectRules.DORA_SCAN_INTERVAL != 0) {
            return;
        }
        for (Monster monster : level.getEntitiesOfClass(Monster.class, area(player, EffectRules.DORA_RADIUS))) {
            monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, EffectRules.DORA_GLOW_TICKS));
        }
    }

    /** キーン: すぐ火が消え、溶岩のダメージが減る。 */
    public static void extinguishFire(Player player) {
        if (player.hasEffect(ModMobEffects.kiin()) && player.isOnFire()) {
            player.setRemainingFireTicks(0);
        }
    }

    public static float lavaDamage(float amount) {
        return amount * EffectRules.KIIN_LAVA_MULTIPLIER;
    }

    /** ぷるぷる: 着地で跳ねる（落下ダメージは属性で 0 にする）。 */
    public static Vec3 bounceMotion(Vec3 motion, boolean landing) {
        return landing ? new Vec3(motion.x, EffectRules.PURUPUU_BOUNCE, motion.z) : motion;
    }

    /** 陣中食: 空腹ダメージを受けない。 */
    public static boolean blocksStarvation(LivingEntity victim, DamageSource source) {
        return victim.hasEffect(ModMobEffects.jinjuushoku()) && source.is(DamageTypes.STARVE);
    }

    /** ひと休み: 乗り物に乗っている間、体力が回復する。 */
    public static void healWhileRiding(Player player) {
        if (player.hasEffect(ModMobEffects.hitoyasumi()) && player.getVehicle() != null
                && player.tickCount % EffectRules.HITOYASUMI_INTERVAL == 0) {
            player.heal(EffectRules.HITOYASUMI_HEAL);
        }
    }

    /** バニラ効果にそのまま写す物（お年玉・桜・飲む点滴・キーン）。 */
    public static void mirrorMapped(LivingEntity target, MobEffectInstance instance) {
        if (instance.is(ModMobEffects.otoshidama())) {
            add(target, MobEffects.HERO_OF_THE_VILLAGE, instance.getDuration(), instance.getAmplifier());
        } else if (instance.is(ModMobEffects.sakura())) {
            add(target, MobEffects.SLOW_FALLING, instance.getDuration(), instance.getAmplifier());
        } else if (instance.is(ModMobEffects.nomuTenteki())) {
            add(target, MobEffects.REGENERATION, instance.getDuration(), instance.getAmplifier());
        } else if (instance.is(ModMobEffects.kiin())) {
            add(target, MobEffects.FIRE_RESISTANCE, instance.getDuration(), instance.getAmplifier());
        }
    }

    private static void add(LivingEntity target, Holder<MobEffect> effect, int duration, int amplifier) {
        target.addEffect(new MobEffectInstance(effect, duration, amplifier));
    }

    /** 朝顔: ツタ・はしごを登っている間だけ登る速さが上がる。 */
    public static void tickClimbSpeed(Player player) {
        BlockPos feet = player.blockPosition();
        boolean climbing = player.level().getBlockState(feet).is(Blocks.LADDER)
                || player.level().getBlockState(feet).is(Blocks.VINE)
                || player.level().getBlockState(feet.above()).is(Blocks.LADDER)
                || player.level().getBlockState(feet.above()).is(Blocks.VINE);
        var attribute = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (attribute == null) {
            return;
        }
        boolean active = player.hasEffect(ModMobEffects.asagao()) && climbing;
        var current = attribute.getModifier(ASAGAO_MODIFIER);
        if (active && current == null) {
            attribute.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    ASAGAO_MODIFIER, EffectRules.ASAGAO_SPEED_BONUS,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        } else if (!active && current != null) {
            attribute.removeModifier(ASAGAO_MODIFIER);
        }
    }

    /** 紅葉狩り: 動物を倒した時のドロップが増える。 */
    public static void duplicateAnimalDrops(ServerLevel level, Player killer, LivingEntity dead,
                                            java.util.Collection<ItemEntity> drops) {
        if (!killer.hasEffect(ModMobEffects.momijigari()) || !(dead instanceof Animal)) {
            return;
        }
        List<ItemEntity> original = new ArrayList<>(drops);
        for (ItemEntity drop : original) {
            ItemStack copy = drop.getItem().copy();
            ItemEntity extra = new ItemEntity(level, drop.getX(), drop.getY(), drop.getZ(), copy);
            extra.setDeltaMovement(drop.getDeltaMovement());
            drops.add(extra);
            level.addFreshEntity(extra);
        }
    }

    /** 椿: 粉雪の上を沈まずに歩ける（沈む速度を止める）。 */
    public static Vec3 powderSnowMotion(Vec3 motion) {
        return new Vec3(motion.x, Math.max(0.0D, motion.y), motion.z);
    }

    public static void floatOnPowderSnow(Player player) {
        if (!player.hasEffect(ModMobEffects.tsubaki())
                || !player.level().getBlockState(player.blockPosition().below()).is(Blocks.POWDER_SNOW)) {
            return;
        }
        player.setDeltaMovement(powderSnowMotion(player.getDeltaMovement()));
        player.hurtMarked = true;
    }

    /** ほっとする: 悪い効果の残り時間が半分になる。 */
    public static void halveBadEffects(LivingEntity target) {
        List<MobEffectInstance> harmful = new ArrayList<>();
        for (MobEffectInstance instance : target.getActiveEffects()) {
            if (instance.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) {
                harmful.add(instance);
            }
        }
        for (MobEffectInstance instance : harmful) {
            int duration = Math.max(1, instance.getDuration() / 2);
            target.removeEffect(instance.getEffect());
            target.addEffect(new MobEffectInstance(instance.getEffect(), duration, instance.getAmplifier()));
        }
    }

    /** 腹持ち: 満腹度の減りが遅くなる。 */
    public static float foodExhaustion(float current) {
        return current * EffectRules.HARAMOCHI_EXHAUSTION_MULTIPLIER;
    }

    public static void slowFood(Player player) {
        if (player.hasEffect(ModMobEffects.haramochi())
                && player.tickCount % EffectRules.HARAMOCHI_INTERVAL == 0) {
            player.getFoodData().setExhaustion(foodExhaustion(player.getFoodData().getExhaustionLevel()));
        }
    }

    /** 目が冴える: 眠らなくてもファントムが来ない。 */
    public static boolean allowsPhantoms(Player player) {
        return !player.hasEffect(ModMobEffects.meGaSaeru());
    }

    private static AABB area(Player player, double radius) {
        return new AABB(player.getX() - radius, player.getY() - radius, player.getZ() - radius,
                player.getX() + radius, player.getY() + radius, player.getZ() + radius);
    }
}
