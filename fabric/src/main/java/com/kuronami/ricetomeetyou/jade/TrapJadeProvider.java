package com.kuronami.ricetomeetyou.jade;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.gather.TrapBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;

/** 蛸壺と仕掛け網。漁獲数と上限を出す。 */
public final class TrapJadeProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {

    public static final TrapJadeProvider INSTANCE = new TrapJadeProvider();

    //? if >=1.21.11 {
    /* private static final Identifier UID = Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "trap");
    *///?} else if >=1.21 {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "trap");
    //?} else {
    /*private static final ResourceLocation UID = com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "trap");
    *///?}
    private static final String CATCHES = "washokuCatches";
    private static final String CAPACITY = "washokuTrapCapacity";

    private TrapJadeProvider() {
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
        if (accessor.getBlockEntity() instanceof TrapBlockEntity trap) {
            data.putInt(CATCHES, trap.catchCount());
            data.putInt(CAPACITY, trap.capacity());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(CATCHES)) {
            return;
        }
        tooltip.add(Component.translatable("jade.rice_to_meet_you.fish")
                .append(Component.literal(": " + data.getInt(CATCHES) + " / " + data.getInt(CAPACITY))
                        .withStyle(ChatFormatting.GRAY)));
    }
}
