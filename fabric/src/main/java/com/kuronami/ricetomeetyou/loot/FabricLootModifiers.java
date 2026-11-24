package com.kuronami.ricetomeetyou.loot;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

/** NeoForge の global loot modifier 6 本を、同じ条件・同じ確率でバニラの生成ドロップへ当てる。 */
public final class FabricLootModifiers {

    private FabricLootModifiers() {
    }

    public static void apply(ObjectArrayList<ItemStack> loot, LootContext context, LootTable table) {
        FishSizeLootModifier.apply(loot, context);
        FishingCatchLootModifier.apply(loot, context, table);
        SquidMeatLootModifier.apply(loot, context);
        DaifukuLootModifier.apply(loot, context, table);
        TakenokoLootModifier.apply(loot, context);
        MeatCutsLootModifier.apply(loot, context);
    }
}
