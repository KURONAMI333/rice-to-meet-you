package com.kuronami.ricetomeetyou.jade;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.serving.ServingVesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselContentsAggregation;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.TooltipPosition;

/** 器と土鍋。土鍋・大皿主菜・丼・麺・茶碗は {@code (残り M/N)}、小品複数載せは {@code ×N} で出す。空の時は何も出さない。 */
public final class VesselJadeProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {

    public static final VesselJadeProvider INSTANCE = new VesselJadeProvider();

    //? if >=1.21.11 {
    /* private static final Identifier UID = Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "vessel");
    *///?} else if >=1.21 {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "vessel");
    //?} else {
    /*private static final ResourceLocation UID = com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "vessel");
    *///?}
    private static final String GROUP_COUNT = "washokuVesselGroupCount";
    private static final String GROUP_PREFIX = "washokuVesselGroup";
    private static final String REMAINING_SUFFIX = "Rem";
    private static final String MAX_SUFFIX = "Max";

    private record Entry(ItemStack stack, int count, int remaining, int max) {
    }

    private VesselJadeProvider() {
    }

    /**
     * Jade 標準の minecraft:item_storage（priority = BODY + 1000）より後に実行させる。
     * 先に item_storage 行が追加された後で tooltip.remove するため、1× の重複行が残らない。
     */
    @Override
    public int getDefaultPriority() {
        return TooltipPosition.BODY + 1001;
    }

    @Override
    //? if >=1.21.11 {
    /* public Identifier getUid() {
    *///?} else {
    public ResourceLocation getUid() {
    //?}
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof ServingVesselBlockEntity vessel)) {
            return;
        }
        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        List<Entry> entries = collectEntries(vessel);
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            JadeStacks.put(data, GROUP_PREFIX + i, entry.stack().copyWithCount(entry.count()), registries);
            if (entry.max() > 1) {
                data.putInt(GROUP_PREFIX + i + REMAINING_SUFFIX, entry.remaining());
                data.putInt(GROUP_PREFIX + i + MAX_SUFFIX, entry.max());
            }
        }
        data.putInt(GROUP_COUNT, entries.size());
        data.remove("minecraft:item_storage");
        data.remove("JadeItemStorage");
    }

    private static List<Entry> collectEntries(ServingVesselBlockEntity vessel) {
        List<Entry> result = new ArrayList<>();
        Map<Integer, ItemStack> cells = new TreeMap<>(vessel.contents().cellsForPersistence());
        if ("donabe".equals(vessel.definition().id()) && !cells.isEmpty()) {
            int totalBites = 0;
            int firstKey = -1;
            ItemStack firstStack = ItemStack.EMPTY;
            for (Map.Entry<Integer, ItemStack> cell : cells.entrySet()) {
                ItemStack stack = cell.getValue();
                if (stack == null || stack.isEmpty()) {
                    continue;
                }
                if (firstKey < 0) {
                    firstKey = cell.getKey();
                    firstStack = stack;
                }
                totalBites += vessel.contents().bitesRemaining(cell.getKey());
            }
            if (!firstStack.isEmpty()) {
                int max = Math.max(4, vessel.contents().maxPortions(firstKey));
                int rem = Math.max(1, Math.min(max, Math.max(cells.size(), totalBites)));
                result.add(new Entry(firstStack.copyWithCount(1), 1, rem, max));
                return result;
            }
        }
        List<ItemStack> singlePortions = new ArrayList<>();
        for (Map.Entry<Integer, ItemStack> cell : cells.entrySet()) {
            ItemStack stack = cell.getValue();
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            int max = vessel.contents().maxPortions(cell.getKey());
            if (max > 1) {
                int rem = vessel.contents().bitesRemaining(cell.getKey());
                result.add(new Entry(stack.copyWithCount(1), 1, rem, max));
            } else {
                singlePortions.add(stack);
            }
        }
        for (VesselContentsAggregation.Group group : VesselContentsAggregation.aggregate(singlePortions)) {
            result.add(new Entry(group.stack(), group.count(), 1, 1));
        }
        return result;
    }

    static boolean appendVesselLines(ITooltip tooltip, ServingVesselBlockEntity vessel) {
        List<Entry> entries = collectEntries(vessel);
        if (entries.isEmpty()) {
            return false;
        }
        for (Entry entry : entries) {
            if (entry.max() > 1) {
                tooltip.add(Component.translatable("jade.rice_to_meet_you.portions",
                        JadeStacks.name(entry.stack()), entry.remaining(), entry.max()));
            } else {
                tooltip.add(JadeStacks.withCount(JadeStacks.name(entry.stack()), entry.count()));
            }
        }
        return true;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        //? if >=26.1 {
        /* int groupCount = data.getIntOr(GROUP_COUNT, 0);
        *///?} else {
        int groupCount = data.getInt(GROUP_COUNT);
        //?}
        if (groupCount <= 0) {
            if (accessor.getBlockEntity() instanceof ServingVesselBlockEntity vessel) {
                if (appendVesselLines(tooltip, vessel)) {
                    //? if >=1.21.11 {
                    /* tooltip.remove(Identifier.fromNamespaceAndPath("minecraft", "item_storage"));
                    *///?} else {
                    tooltip.remove(com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "item_storage"));
                    //?}
                }
            }
            return;
        }
        data.remove("minecraft:item_storage");
        data.remove("JadeItemStorage");
        //? if >=1.21.11 {
        /* tooltip.remove(Identifier.fromNamespaceAndPath("minecraft", "item_storage"));
        *///?} else if >=1.21 {
        tooltip.remove(ResourceLocation.fromNamespaceAndPath("minecraft", "item_storage"));
        //?} else {
        /* tooltip.remove(new ResourceLocation("minecraft", "item_storage"));
        *///?}
        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        for (int i = 0; i < groupCount; i++) {
            ItemStack stack = JadeStacks.get(data, GROUP_PREFIX + i, registries);
            if (stack.isEmpty()) {
                continue;
            }
            //? if >=26.1 {
            /* int rem = data.getIntOr(GROUP_PREFIX + i + REMAINING_SUFFIX, 0);
            int max = data.getIntOr(GROUP_PREFIX + i + MAX_SUFFIX, 0);
            *///?} else {
            int rem = data.getInt(GROUP_PREFIX + i + REMAINING_SUFFIX);
            int max = data.getInt(GROUP_PREFIX + i + MAX_SUFFIX);
            //?}
            if (max > 1) {
                tooltip.add(Component.translatable("jade.rice_to_meet_you.portions",
                        JadeStacks.name(stack), rem, max));
            } else {
                tooltip.add(JadeStacks.withCount(JadeStacks.name(stack), stack.getCount()));
            }
        }
    }
}
