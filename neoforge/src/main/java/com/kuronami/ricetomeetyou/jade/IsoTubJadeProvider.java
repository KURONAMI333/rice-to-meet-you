package com.kuronami.ricetomeetyou.jade;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.gather.IsoTubBlockEntity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;

/** 磯桶。中身は描画されないので、スロットごとのアイテム名と個数を出す。 */
public final class IsoTubJadeProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {

    public static final IsoTubJadeProvider INSTANCE = new IsoTubJadeProvider();

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "iso_tub");
    private static final String SLOT_PREFIX = "washokuSlot";

    private IsoTubJadeProvider() {
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof IsoTubBlockEntity tub)) {
            return;
        }
        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        Container contents = tub.contents();
        for (int slot = 0; slot < contents.getContainerSize(); slot++) {
            JadeStacks.put(data, SLOT_PREFIX + slot, contents.getItem(slot), registries);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        boolean any = false;
        for (int slot = 0; slot < IsoTubBlockEntity.SLOTS; slot++) {
            ItemStack stack = JadeStacks.get(data, SLOT_PREFIX + slot, registries);
            if (stack.isEmpty()) {
                continue;
            }
            any = true;
            tooltip.add(JadeStacks.withCount(JadeStacks.name(stack), stack.getCount()));
        }
        if (!any) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.empty"));
        }
    }
}
