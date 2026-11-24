package com.kuronami.ricetomeetyou.loot;

import java.util.Optional;

import java.util.function.DoubleSupplier;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

/** 鶏の部位と牛タンを、倒した mob のドロップへ足す（DESIGN l.725、l.781、l.886）。 */
public class MeatCutsLootModifier extends LootModifier {

    public static final float BEEF_TONGUE_CHANCE = 0.10F;
    public static final float LOOTING_BONUS_PER_LEVEL = 0.05F;
    public static final float RARE_CHICKEN_CHANCE = 0.15F;

    public static final Codec<MeatCutsLootModifier> CODEC = RecordCodecBuilder.create(instance ->
            codecStart(instance).apply(instance, MeatCutsLootModifier::new));

    //? if >=1.21.11 {
    /* public MeatCutsLootModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }
    *///?} else {
    public MeatCutsLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }
    //?}

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        Entity attacker = param(context, LootContextParams.KILLER_ENTITY);
        int looting = 0;
        if (attacker instanceof LivingEntity living && context.getLevel() != null) {
            looting = EnchantmentHelper.getEnchantmentLevel(Enchantments.MOB_LOOTING, living);
        }
        addParts(generatedLoot, param(context, LootContextParams.THIS_ENTITY),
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
        } else if (entity instanceof Cow) {
            addBeefTongue(loot, roll, looting);
        }
    }

    public static void addBeefTongue(ObjectArrayList<ItemStack> loot, DoubleSupplier roll, int looting) {
        float chance = BEEF_TONGUE_CHANCE + Math.max(0, looting) * LOOTING_BONUS_PER_LEVEL;
        if (roll.getAsDouble() < chance) {
            loot.add(new ItemStack(ModItems.BEEF_TONGUE.get()));
        }
    }

    public static void register(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                //? if >=1.21.11 {
                /* Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "meat_cuts"),
                *///?} else {
                new ResourceLocation(RiceToMeetYou.MODID, "meat_cuts"),
                //?}
                () -> CODEC);
    }

    private static <T> T param(LootContext ctx,
            //? if >=1.21.11 {
            /* net.minecraft.util.context.ContextKey<T>
            *///?} else {
            net.minecraft.world.level.storage.loot.parameters.LootContextParam<T>
            //?}
            key) {
        //? if >=1.21.11 {
        /* return ctx.getOptional(key);
        *///?} else {
        return ctx.getParamOrNull(key);
        //?}
    }

}
