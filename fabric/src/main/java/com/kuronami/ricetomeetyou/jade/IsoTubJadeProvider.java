package com.kuronami.ricetomeetyou.jade;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.gather.IsoTubBlockEntity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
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

    //? if >=1.21.11 {
    /* private static final Identifier UID = Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "iso_tub");
    *///?} else if >=1.21 {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "iso_tub");
    //?} else {
    /*private static final ResourceLocation UID = com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "iso_tub");
    *///?}
    private static final String SLOT_PREFIX = "washokuSlot";
    private static final String HAS_CONTENTS = "washokuHasContents";

    private IsoTubJadeProvider() {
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
        if (!(accessor.getBlockEntity() instanceof IsoTubBlockEntity tub)) {
            return;
        }
        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        Container contents = tub.contents();
        boolean any = false;
        for (int slot = 0; slot < contents.getContainerSize(); slot++) {
            ItemStack stack = contents.getItem(slot);
            any |= !stack.isEmpty();
            JadeStacks.put(data, SLOT_PREFIX + slot, stack, registries);
        }
        data.putBoolean(HAS_CONTENTS, any);
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        // サーバーのデータが届く前（キーが無い）は何も出さない。届いて中身が無い時だけ「空」を出す。
        if (!data.contains(HAS_CONTENTS)) {
            return;
        }
        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        for (int slot = 0; slot < IsoTubBlockEntity.SLOTS; slot++) {
            ItemStack stack = JadeStacks.get(data, SLOT_PREFIX + slot, registries);
            if (stack.isEmpty()) {
                continue;
            }
            tooltip.add(JadeStacks.withCount(JadeStacks.name(stack), stack.getCount()));
        }
        //? if >=26.1 {
        /* if (!data.getBooleanOr(HAS_CONTENTS, false)) {
        *///?} else {
        if (!data.getBoolean(HAS_CONTENTS)) {
        //?}
            tooltip.add(Component.translatable("jade.rice_to_meet_you.empty"));
        }
    }
}
