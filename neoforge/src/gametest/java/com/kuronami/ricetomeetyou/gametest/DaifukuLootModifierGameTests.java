package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.loot.DaifukuLootModifier;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 大福の引き直しが他MODの修飾子の成果を捨てないこと（review2 #7）。 */
@GameTestHolder("rice_to_meet_you")
public class DaifukuLootModifierGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void daifukuKeepsLootThatAnotherModifierAdded(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, Blocks.DIAMOND_ORE.defaultBlockState());
        var state = level.getBlockState(helper.absolutePos(pos));
        LootTable table = level.getServer().reloadableRegistries().getLootTable(state.getBlock().getLootTable());
        ResourceLocation tableId = state.getBlock().getLootTable().location();

        LootContext context = context(helper, level, pos, state, true);
        context.setQueriedLootTableId(tableId);
        expect(helper, table != LootTable.EMPTY, "no diamond ore loot table was loaded");

        Component name = Component.literal("OTHER-MOD-LOOT");
        ItemStack sentinel = new ItemStack(Items.EMERALD);
        sentinel.set(DataComponents.CUSTOM_NAME, name);
        ObjectArrayList<ItemStack> generatedLoot = new ObjectArrayList<>();
        generatedLoot.add(sentinel.copy());

        ObjectArrayList<ItemStack> result = new DaifukuLootModifier(new LootItemCondition[0])
                .apply(generatedLoot, context);

        boolean kept = result.stream().anyMatch(stack -> name.equals(stack.get(DataComponents.CUSTOM_NAME)));
        expect(helper, kept, "the daifuku reroll discarded loot that another modifier had added");
        helper.succeed();
    }

    /** 捨てないようにしただけで大福の幸運ボーナスが消えていないこと。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void daifukuStillAddsItsFortuneBonus(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, Blocks.DIAMOND_ORE.defaultBlockState());
        var state = level.getBlockState(helper.absolutePos(pos));
        LootTable table = level.getServer().reloadableRegistries().getLootTable(state.getBlock().getLootTable());

        DaifukuLootModifier modifier = new DaifukuLootModifier(new LootItemCondition[0]);
        int bonus = 0;
        for (int i = 0; i < 120; i++) {
            LootContext context = context(helper, level, pos, state, true);
            context.setQueriedLootTableId(state.getBlock().getLootTable().location());
            ObjectArrayList<ItemStack> result = modifier.apply(new ObjectArrayList<>(), context);
            int diamonds = 0;
            for (ItemStack stack : result) {
                if (stack.is(Items.DIAMOND)) {
                    diamonds += stack.getCount();
                }
            }
            bonus += diamonds;
        }
        expect(helper, bonus > 0, "the daifuku reroll no longer produced any diamonds");
        helper.succeed();
    }

    private static LootContext context(GameTestHelper helper, ServerLevel level, BlockPos pos,
                                       net.minecraft.world.level.block.state.BlockState state, boolean withEffect) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        if (withEffect) {
            player.addEffect(new MobEffectInstance(ModMobEffects.daifuku(), 200, 0));
        }
        ItemStack tool = new ItemStack(Items.IRON_PICKAXE);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(pos)))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, tool)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.BLOCK);
        return new LootContext.Builder(params).create(java.util.Optional.empty());
    }

    private static void expect(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
