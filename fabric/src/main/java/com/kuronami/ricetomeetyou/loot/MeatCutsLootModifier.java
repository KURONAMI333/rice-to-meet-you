package com.kuronami.ricetomeetyou.loot;

import java.util.function.DoubleSupplier;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.chicken.Chicken;
*///?} else {
import net.minecraft.world.entity.animal.Chicken;
//?}
//? if >=26.1 {
/*import net.minecraft.world.entity.animal.cow.AbstractCow;
*///?} else {
import net.minecraft.world.entity.animal.Cow;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** 鶏の部位と牛タンを、倒した mob のドロップへ足す（DESIGN l.725、l.781、l.886）。 */
public class MeatCutsLootModifier {

    public static final float BEEF_TONGUE_CHANCE = 0.10F;
    public static final float LOOTING_BONUS_PER_LEVEL = 0.05F;
    public static final float RARE_CHICKEN_CHANCE = 0.15F;


    public static ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        //? if >=26.1 {
        /*Entity attacker = param(context, LootContextParams.ATTACKING_ENTITY);
        *///?} else if >=1.21 {
        Entity attacker = context.getParamOrNull(LootContextParams.ATTACKING_ENTITY);
        //?} else {
        /*Entity attacker = context.getParamOrNull(LootContextParams.KILLER_ENTITY);
        *///?}

        int looting = 0;
        if (attacker instanceof LivingEntity living && context.getLevel() != null) {
            //? if >=26.1 {
            /*var enchantments = context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            looting = EnchantmentHelper.getEnchantmentLevel(
                    enchantments.getOrThrow(Enchantments.LOOTING), living);
            *///?} else if >=1.21 {
            var enchantments = context.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            looting = EnchantmentHelper.getEnchantmentLevel(
                    enchantments.getHolderOrThrow(Enchantments.LOOTING), living);
            //?} else {
            /*looting = EnchantmentHelper.getMobLooting(living);
            *///?}
        }
        //? if >=26.1 {
        /*addParts(generatedLoot, param(context, LootContextParams.THIS_ENTITY),
        *///?} else {
        addParts(generatedLoot, context.getParamOrNull(LootContextParams.THIS_ENTITY),        //?}

                context.getRandom()::nextFloat, looting);
        return generatedLoot;
    }

    public static void addParts(ObjectArrayList<ItemStack> loot, Entity entity, DoubleSupplier roll, int looting) {
        if (entity instanceof Chicken) {
            loot.add(new ItemStack(ModItems.CHICKEN_SKIN.get()));
            loot.add(new ItemStack(ModItems.CHICKEN_LIVER.get()));
            if (roll.getAsDouble() < RARE_CHICKEN_CHANCE) {
                loot.add(new ItemStack(ModItems.CHICKEN_BONJIRI.get()));
            }
            if (roll.getAsDouble() < RARE_CHICKEN_CHANCE) {
                loot.add(new ItemStack(ModItems.CHICKEN_GIZZARD.get()));
            }
            if (roll.getAsDouble() < RARE_CHICKEN_CHANCE) {
                loot.add(new ItemStack(ModItems.CHICKEN_HEART.get()));
            }
        } else if (entity instanceof
                //? if >=26.1 {
                /* AbstractCow
                *///?} else {
                Cow
                //?}
                ) {
            addBeefTongue(loot, roll, looting);
        }
    }

    public static void addBeefTongue(ObjectArrayList<ItemStack> loot, DoubleSupplier roll, int looting) {
        float chance = BEEF_TONGUE_CHANCE + Math.max(0, looting) * LOOTING_BONUS_PER_LEVEL;
        if (roll.getAsDouble() < chance) {
            loot.add(new ItemStack(ModItems.BEEF_TONGUE.get()));
        }
    }

    //? if >=1.21.11 {
    /* private static <T> T param(LootContext ctx, net.minecraft.util.context.ContextKey<T> key) {
        return ctx.getOptional(key);
    }
    *///?} else {
    private static <T> T param(LootContext ctx,
            net.minecraft.world.level.storage.loot.parameters.LootContextParam<T> key) {
        return ctx.getParamOrNull(key);
    }
    //?}

}
