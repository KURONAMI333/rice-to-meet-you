package com.kuronami.ricetomeetyou.loot;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.platform.fabric.Fx;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * 大福: 掘ったブロックのドロップを、幸運のエンチャントと同じ働きで増やす。
 *
 * <p>個数を掛け算するとブロックそのもの（ダイヤモンドブロック、中身入りのシュルカーボックス）まで増えて
 * 複製になるため、幸運を足した道具の写しでそのブロックのルートテーブルを引き直す。幸運が効かない
 * ブロックは引き直しても同じ物しか出ない。シルクタッチの道具では何もしない。
 */
public class DaifukuLootModifier {


    public static ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context,
                                                  LootTable table) {
        //? if >=26.1 {
        /*if (param(context, LootContextParams.BLOCK_STATE) == null) {
        *///?} else {
        if (context.getParamOrNull(LootContextParams.BLOCK_STATE) == null) {        //?}

            return generatedLoot;
        }
        //? if >=26.1 {
        /*Entity breaker = param(context, LootContextParams.THIS_ENTITY);
        *///?} else {
        Entity breaker = context.getParamOrNull(LootContextParams.THIS_ENTITY);        //?}

        //? if >=26.1 {
        /*net.minecraft.world.item.ItemInstance toolInstance = param(context, LootContextParams.TOOL);
        ItemStack tool = toolInstance instanceof net.minecraft.world.item.ItemStackTemplate template
         ? template.create()
         : new ItemStack(toolInstance.typeHolder(), toolInstance.count());
        *///?} else {
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);        //?}

        if (!(breaker instanceof Player player) || tool == null) {
            return generatedLoot;
        }
        MobEffectInstance effect = player.getEffect(Fx.daifuku());
        if (effect == null) {
            return generatedLoot;
        }
        ServerLevel level = context.getLevel();
        ItemStack blessedTool = tool.copy();
        //? if >=26.1 {
        /*var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        *///?} else if >=1.21 {
        var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        //?} else {
        /*var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        *///?}

        //? if >=26.1 {
        /*if (EnchantmentHelper.getItemEnchantmentLevel(enchantments.getOrThrow(Enchantments.SILK_TOUCH), tool) > 0) {
        *///?} else if >=1.21 {
        if (EnchantmentHelper.getItemEnchantmentLevel(enchantments.getHolderOrThrow(Enchantments.SILK_TOUCH), tool) > 0) {
        //?} else {
        /*if (EnchantmentHelper.hasSilkTouch(tool)) {
        *///?}

            return generatedLoot;
        }
        if (table == LootTable.EMPTY) {
            return generatedLoot;
        }
        //? if >=26.1 {
        /*Holder<Enchantment> fortune = enchantments.getOrThrow(Enchantments.FORTUNE);
        int level0 = EnchantmentHelper.getItemEnchantmentLevel(fortune, blessedTool);
        EnchantmentHelper.updateEnchantments(blessedTool, mutable -> mutable.set(fortune,
                level0 + EffectRules.daifukuBonusLevel(effect.getAmplifier())));
        *///?} else {
            //? if >=1.21 {
            Holder<Enchantment> fortune = enchantments.getHolderOrThrow(Enchantments.FORTUNE);
            int level0 = EnchantmentHelper.getItemEnchantmentLevel(fortune, tool);
            EnchantmentHelper.updateEnchantments(blessedTool, mutable -> mutable.set(fortune,
                    level0 + EffectRules.daifukuBonusLevel(effect.getAmplifier())));
            //?} else {
            /*int level0 = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, tool);
            java.util.Map<Enchantment, Integer> enchants = new java.util.HashMap<>(
                    EnchantmentHelper.getEnchantments(blessedTool));
            enchants.put(Enchantments.BLOCK_FORTUNE, level0 + EffectRules.daifukuBonusLevel(effect.getAmplifier()));
            EnchantmentHelper.setEnchantments(enchants, blessedTool);
            *///?}
        //?}

        // getRandomItems は末尾で CommonHooks.modifyLoot を呼ぶ。ここから呼ぶと他MODの修飾子が
        // 内側でもう一度走り、外側で足されたドロップが捨てられる。素のテーブルだけを同じシードで
        // 2回引き、増えた分だけを generatedLoot に足す。
        //? if >=26.1 {
        /* long seed = level.getRandom().nextLong();
        *///?} else {
        long seed = level.random.nextLong();
        //?}
        ObjectArrayList<ItemStack> baseline = rollRaw(table, lootParams(context, tool), seed);
        ObjectArrayList<ItemStack> boosted = rollRaw(table, lootParams(context, blessedTool), seed);
        addBonus(generatedLoot, baseline, boosted);
        return generatedLoot;
    }

    private static LootParams lootParams(LootContext context, ItemStack tool) {
        return new LootParams.Builder(context.getLevel())
                //? if >=26.1 {
                /*.withParameter(LootContextParams.ORIGIN, java.util.Objects.requireNonNull(param(context, LootContextParams.ORIGIN)))
                *///?} else {
                .withParameter(LootContextParams.ORIGIN, context.getParam(LootContextParams.ORIGIN))                //?}

                //? if >=26.1 {
                /*.withParameter(LootContextParams.BLOCK_STATE, java.util.Objects.requireNonNull(param(context, LootContextParams.BLOCK_STATE)))
                *///?} else {
                .withParameter(LootContextParams.BLOCK_STATE, context.getParam(LootContextParams.BLOCK_STATE))                //?}

                //? if >=26.1 {
                /*.withParameter(LootContextParams.TOOL, net.minecraft.world.item.ItemStackTemplate.fromStack(tool))
                *///?} else {
                .withParameter(LootContextParams.TOOL, tool)                //?}

                .withOptionalParameter(LootContextParams.THIS_ENTITY,
                        //? if >=26.1 {
                        /*param(context, LootContextParams.THIS_ENTITY))
                        *///?} else {
                        context.getParamOrNull(LootContextParams.THIS_ENTITY))                        //?}

                .withOptionalParameter(LootContextParams.BLOCK_ENTITY,
                        //? if >=26.1 {
                        /*param(context, LootContextParams.BLOCK_ENTITY))
                        *///?} else {
                        context.getParamOrNull(LootContextParams.BLOCK_ENTITY))                        //?}

                .withOptionalParameter(LootContextParams.EXPLOSION_RADIUS,
                        //? if >=26.1 {
                        /*param(context, LootContextParams.EXPLOSION_RADIUS))
                        *///?} else {
                        context.getParamOrNull(LootContextParams.EXPLOSION_RADIUS))                        //?}

                .create(LootContextParamSets.BLOCK);
    }

    @SuppressWarnings("deprecation")
    private static ObjectArrayList<ItemStack> rollRaw(LootTable table, LootParams params, long seed) {
        LootContext context = new LootContext.Builder(params)
                //? if >=1.21 {
                .withOptionalRandomSeed(seed).create(java.util.Optional.empty());
                //?} else {
                /*.withOptionalRandomSeed(seed).create((net.minecraft.resources.ResourceLocation) null);
                *///?}
        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        table.getRandomItemsRaw(context, loot::add);
        return loot;
    }

    private static void addBonus(ObjectArrayList<ItemStack> generatedLoot,
                                 ObjectArrayList<ItemStack> baseline,
                                 ObjectArrayList<ItemStack> boosted) {
        List<ItemStack> base = new ArrayList<>(baseline);
        for (ItemStack extra : boosted) {
            int remaining = extra.getCount();
            for (int i = 0; i < base.size() && remaining > 0; i++) {
                ItemStack matched = base.get(i);
                //? if >=1.21 {
                boolean same = ItemStack.isSameItemSameComponents(matched, extra);
                //?} else {
                /*boolean same = ItemStack.isSameItemSameTags(matched, extra);
                *///?}
                if (matched.isEmpty() || !same) {
                    continue;
                }
                int take = Math.min(matched.getCount(), remaining);
                matched.shrink(take);
                remaining -= take;
            }
            while (remaining > 0) {
                int move = Math.min(remaining, extra.getMaxStackSize());
                generatedLoot.add(extra.copyWithCount(move));
                remaining -= move;
            }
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
