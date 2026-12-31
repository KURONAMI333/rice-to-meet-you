package com.kuronami.ricetomeetyou.jade;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** 調理台。包丁で切れる食材が載っている時に行動ヒントを金色で出す。 */
public final class PrepTableJadeProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {

    public static final PrepTableJadeProvider INSTANCE = new PrepTableJadeProvider();

    //? if >=1.21.11 {
    /*private static final Identifier UID = Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "prep_table");
    *///?} else if >=1.21 {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "prep_table");
    //?} else {
    /*private static final ResourceLocation UID = com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "prep_table");
    *///?}
    private static final String READY_TO_CUT = "washokuPrepReadyToCut";

    private PrepTableJadeProvider() {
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
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof PrepTableBlockEntity table)) {
            return;
        }
        if (PrepTableBlock.isReadyToCut(accessor.getLevel(), table)) {
            data.putBoolean(READY_TO_CUT, true);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (accessor.getBlockEntity() instanceof PrepTableBlockEntity table) {
            addIngredientLine(tooltip, table.material());
            addIngredientLine(tooltip, table.second());
        }
        CompoundTag data = accessor.getServerData();
        //? if >=26.1 {
        /*boolean ready = data.getBooleanOr(READY_TO_CUT, false);
        *///?} else {
        boolean ready = data.getBoolean(READY_TO_CUT);
        //?}
        if (ready) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.prep_table_ready")
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    private static void addIngredientLine(ITooltip tooltip, net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        Component name = JadeStacks.name(stack);
        tooltip.add(stack.getCount() > 1 ? JadeStacks.withCount(name, stack.getCount()) : name);
    }
}
