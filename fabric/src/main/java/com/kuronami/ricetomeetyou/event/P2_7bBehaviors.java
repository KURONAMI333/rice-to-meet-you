package com.kuronami.ricetomeetyou.event;

import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.CompoundTag;
import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** P2-7b: 握り8品とネギトロ軍艦の効果の中身。イベントと GameTest の両方から同じ判定を呼ぶ。 */
public final class P2_7bBehaviors {

    private P2_7bBehaviors() {
    }

    /** 死亡時に控えた料理の効果を置く場所（死んだ側のプレイヤーのデータ。死んだまま抜けても残る）。 */
    public static final String ZUKE_SNAPSHOT = RiceToMeetYou.MODID + ":zuke_effects";

    /**
     * 漬け: 死んだ瞬間に、付いていた本MODの効果だけを残り時間ごと控える。
     * リスポーン時は古いプレイヤーが remove(KILLED) された後に Clone が来て、その時には効果が消えているため、ここで控える。
     */
    public static void snapshotDishEffects(Player dying) {
        if (!dying.hasEffect(Fx.zuke())) {
            return;
        }
        ListTag saved = new ListTag();
        for (MobEffectInstance instance : dying.getActiveEffects()) {
            //? if >=1.21.11 {
            /*Identifier id = Fx.effectId(instance);
            *///?} else {
            ResourceLocation id = Fx.effectId(instance);
            //?}
            if (id != null && RiceToMeetYou.MODID.equals(id.getNamespace())) {
                //? if >=26.1 {
                /*saved.add(saveEffect(instance));
                *///?} else {
                //? if >=1.21 {
                saved.add(instance.save());
                //?} else {
                /*saved.add(instance.save(new CompoundTag()));
                *///?}
                //?}

            }
        }
        com.kuronami.ricetomeetyou.platform.fabric.PersistentData.get(dying).put(ZUKE_SNAPSHOT, saved);
    }

    /** 漬け: 控えた効果を生き返った側へ戻し、控えを消す。 */
    public static void restoreDishEffects(Player original, Player revived) {
        CompoundTag data = com.kuronami.ricetomeetyou.platform.fabric.PersistentData.get(original);
        //? if >=26.1 {
        /* if (!data.contains(ZUKE_SNAPSHOT)) {
            return;
        }
        ListTag saved = data.getListOrEmpty(ZUKE_SNAPSHOT);
        for (int i = 0; i < saved.size(); i++) {
            MobEffectInstance instance = loadEffect(saved.getCompound(i).orElseThrow());
        *///?} else {
        if (!data.contains(ZUKE_SNAPSHOT, Tag.TAG_LIST)) {
            return;
        }
        ListTag saved = data.getList(ZUKE_SNAPSHOT, Tag.TAG_COMPOUND);
        for (int i = 0; i < saved.size(); i++) {
            MobEffectInstance instance = MobEffectInstance.load(saved.getCompound(i));
        //?}
            if (instance != null) {
                revived.addEffect(instance);
            }
        }
        data.remove(ZUKE_SNAPSHOT);
    }

    private static CompoundTag saveEffect(MobEffectInstance instance) {
        //? if >=26.1 {
        /* CompoundTag tag = new CompoundTag();
        tag.putString("Effect", BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect().value()).toString());
        tag.putInt("Duration", instance.getDuration());
        tag.putInt("Amplifier", instance.getAmplifier());
        tag.putBoolean("Ambient", instance.isAmbient());
        tag.putBoolean("Visible", instance.isVisible());
        return tag;
        *///?} else {
        //? if <1.21 {
        /*return instance.save(new CompoundTag());
        *///?} else {
        return (CompoundTag) instance.save();
        //?}
        //?}
    }

    private static MobEffectInstance loadEffect(CompoundTag tag) {
        //? if >=26.1 {
        /* String name = tag.getString("Effect").orElse("");
        var effect = BuiltInRegistries.MOB_EFFECT.get(net.minecraft.resources.Identifier.parse(name));
        if (effect.isEmpty()) {
            return null;
        }
        return new MobEffectInstance(effect.get(), tag.getIntOr("Duration", 0), tag.getIntOr("Amplifier", 0),
                tag.getBoolean("Ambient").orElse(false), tag.getBoolean("Visible").orElse(true));
        *///?} else {
        return MobEffectInstance.load(tag);
        //?}
    }

    /** 出世: オーブ1つを拾った時に上乗せする量（倍率から元の分を引いた残り）。元の分はバニラが修繕と合わせて渡す。 */
    public static int shusseBonusXp(int value) {
        return (int) Math.round(value * (EffectRules.SHUSSE_XP_MULTIPLIER - 1.0D));
    }

    /** 酢締め: 生肉・腐った肉・クモの目由来の空腹と毒を付けない。 */
    public static boolean blocksFoodIllness(LivingEntity target, MobEffectInstance incoming) {
        return target.hasEffect(Fx.sujime())
                && (Fx.isEffect(incoming.getEffect(), MobEffects.HUNGER)
                        || Fx.isEffect(incoming.getEffect(), MobEffects.POISON));
    }

    /**
     * 初物七十五日: 防具・効果で減らした後のダメージが致死なら、体力1が残る量に減らす。
     * 衝撃吸収はこの後で引かれるので、体力と衝撃吸収の合計から1を残す。
     */
    public static float clampLethalDamage(LivingEntity victim, float amount) {
        float buffer = victim.getHealth() + victim.getAbsorptionAmount();
        if (victim.hasEffect(Fx.hatsumono()) && amount >= buffer) {
            return Math.max(0.0F, buffer - 1.0F);
        }
        return amount;
    }

    /** 炙り: 燃えている間だけ攻撃ダメージを1.5倍にする。攻撃力の属性はいじらない。 */
    public static float amplifiedAttack(LivingEntity attacker, float amount) {
        if (attacker != null && attacker.hasEffect(Fx.aburi()) && attacker.isOnFire()) {
            return amount * EffectRules.ABURI_DAMAGE_MULTIPLIER;
        }
        return amount;
    }

    /** 薬味: 次に来る悪い効果を1回だけ付けない。 */
    public static boolean blocksNextHarmful(LivingEntity target, MobEffectInstance incoming) {
        return target.hasEffect(Fx.yakumi())
                && Fx.category(incoming) == MobEffectCategory.HARMFUL;
    }
}
