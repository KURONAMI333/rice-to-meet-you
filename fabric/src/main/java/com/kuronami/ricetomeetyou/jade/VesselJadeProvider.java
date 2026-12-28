package com.kuronami.ricetomeetyou.jade;

import java.util.List;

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

/** 器と土鍋。盛り付いた料理を同一 dish ごとに合算して N× で出す。空の時は何も出さない。 */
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
        List<VesselContentsAggregation.Group> groups = VesselContentsAggregation.aggregate(vessel.contents().placedItems());
        for (int i = 0; i < groups.size(); i++) {
            VesselContentsAggregation.Group group = groups.get(i);
            JadeStacks.put(data, GROUP_PREFIX + i, group.stack().copyWithCount(group.count()), registries);
        }
        data.putInt(GROUP_COUNT, groups.size());
        data.remove("minecraft:item_storage");
        data.remove("JadeItemStorage");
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
            tooltip.add(JadeStacks.withCount(JadeStacks.name(stack), stack.getCount()));
        }
    }
}
