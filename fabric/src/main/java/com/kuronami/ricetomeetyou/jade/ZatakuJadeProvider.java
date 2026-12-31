package com.kuronami.ricetomeetyou.jade;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.serving.ServingVesselBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselBlock;
import com.kuronami.ricetomeetyou.serving.VesselContentsAggregation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** 座卓の上に沈み込んだ器（sink > 0）が載っている時、座卓照準でも器名と中身をそのまま表示する。 */
public final class ZatakuJadeProvider implements IBlockComponentProvider {

    public static final ZatakuJadeProvider INSTANCE = new ZatakuJadeProvider();

    //? if >=1.21.11 {
    /*private static final Identifier UID = Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "zataku_vessel");
    *///?} else if >=1.21 {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "zataku_vessel");
    //?} else {
    /*private static final ResourceLocation UID = com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "zataku_vessel");
    *///?}

    private ZatakuJadeProvider() {
    }

    @Override
    //? if >=1.21.11 {
    /*public Identifier getUid() {
    *///?} else {
    public ResourceLocation getUid() {
    //?}
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockPos abovePos = accessor.getPosition().above();
        BlockState aboveState = accessor.getLevel().getBlockState(abovePos);
        if (!(aboveState.getBlock() instanceof VesselBlock) || aboveState.getValue(VesselBlock.SINK) <= 0) {
            return;
        }
        if (!(accessor.getLevel().getBlockEntity(abovePos) instanceof ServingVesselBlockEntity vessel)) {
            return;
        }
        tooltip.add(aboveState.getBlock().getName().copy().withStyle(ChatFormatting.WHITE));
        List<VesselContentsAggregation.Group> groups = VesselContentsAggregation.aggregate(vessel.contents().placedItems());
        for (VesselContentsAggregation.Group group : groups) {
            tooltip.add(JadeStacks.withCount(JadeStacks.name(group.stack()), group.count()));
        }
    }
}
