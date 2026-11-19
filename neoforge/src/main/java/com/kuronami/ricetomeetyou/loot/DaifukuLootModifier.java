package com.kuronami.ricetomeetyou.loot;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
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
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * 大福: 掘ったブロックのドロップを、幸運のエンチャントと同じ働きで増やす。
 *
 * <p>個数を掛け算するとブロックそのもの（ダイヤモンドブロック、中身入りのシュルカーボックス）まで増えて
 * 複製になるため、幸運を足した道具の写しでそのブロックのルートテーブルを引き直す。幸運が効かない
 * ブロックは引き直しても同じ物しか出ない。シルクタッチの道具では何もしない。
 */
public class DaifukuLootModifier extends LootModifier {

    public static final MapCodec<DaifukuLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).apply(instance, DaifukuLootModifier::new));

    /** 引き直しの中でこの修飾子がもう一度走らないようにする。 */
    private static final ThreadLocal<Boolean> REROLLING = ThreadLocal.withInitial(() -> false);

    public DaifukuLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (REROLLING.get() || context.getParamOrNull(LootContextParams.BLOCK_STATE) == null) {
            return generatedLoot;
        }
        Entity breaker = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
        if (!(breaker instanceof Player player) || tool == null) {
            return generatedLoot;
        }
        MobEffectInstance effect = player.getEffect(ModMobEffects.daifuku());
        if (effect == null) {
            return generatedLoot;
        }
        ServerLevel level = context.getLevel();
        var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        if (EnchantmentHelper.getItemEnchantmentLevel(enchantments.getHolderOrThrow(Enchantments.SILK_TOUCH), tool) > 0) {
            return generatedLoot;
        }
        ResourceLocation tableId = context.getQueriedLootTableId();
        LootTable table = level.getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, tableId));
        if (table == LootTable.EMPTY) {
            return generatedLoot;
        }
        Holder<Enchantment> fortune = enchantments.getHolderOrThrow(Enchantments.FORTUNE);
        int level0 = EnchantmentHelper.getItemEnchantmentLevel(fortune, tool);
        ItemStack blessedTool = tool.copy();
        EnchantmentHelper.updateEnchantments(blessedTool, mutable -> mutable.set(fortune,
                level0 + EffectRules.daifukuBonusLevel(effect.getAmplifier())));

        LootParams.Builder params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, context.getParam(LootContextParams.ORIGIN))
                .withParameter(LootContextParams.BLOCK_STATE, context.getParam(LootContextParams.BLOCK_STATE))
                .withParameter(LootContextParams.TOOL, blessedTool)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, breaker)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY,
                        context.getParamOrNull(LootContextParams.BLOCK_ENTITY))
                .withOptionalParameter(LootContextParams.EXPLOSION_RADIUS,
                        context.getParamOrNull(LootContextParams.EXPLOSION_RADIUS));
        REROLLING.set(true);
        try {
            return table.getRandomItems(params.create(LootContextParamSets.BLOCK));
        } finally {
            REROLLING.set(false);
        }
    }

    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "daifuku"),
                () -> CODEC);
    }
}
