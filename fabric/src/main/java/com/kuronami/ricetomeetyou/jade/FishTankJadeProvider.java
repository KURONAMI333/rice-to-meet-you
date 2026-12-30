package com.kuronami.ricetomeetyou.jade;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.FishTankRules;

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

/** 生け簀。つながった塊全体の魚数と上限（水の入ったブロック数×4）を出す。 */
public final class FishTankJadeProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {

    public static final FishTankJadeProvider INSTANCE = new FishTankJadeProvider();

    //? if >=1.21.11 {
    /* private static final Identifier UID = Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "fish_tank");
    *///?} else if >=1.21 {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "fish_tank");
    //?} else {
    /*private static final ResourceLocation UID = com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "fish_tank");
    *///?}
    private static final String FISH = "washokuFish";
    private static final String CAPACITY = "washokuTankCapacity";
    private static final String WATER_MB = "washokuWaterMb";
    private static final String WATER_CAPACITY = "washokuWaterCapacity";

    private FishTankJadeProvider() {
    }

    /** Jade 標準の minecraft:fluid_storage（BODY + 1000）より後に実行し、空タンクバーを除去する。 */
    @Override
    public int getDefaultPriority() {
        return snownee.jade.api.TooltipPosition.BODY + 1001;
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
        if (!(accessor.getBlockEntity() instanceof FishTankBlockEntity)) {
            return;
        }
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(accessor.getLevel(), accessor.getPosition());
        data.putInt(FISH, FishTankBlockEntity.fishCount(cluster));
        data.putInt(CAPACITY, FishTankRules.capacityForWaterMb(FishTankBlockEntity.totalWaterMb(cluster)));
        data.putInt(WATER_MB, FishTankBlockEntity.totalWaterMb(cluster));
        data.putInt(WATER_CAPACITY, FishTankBlockEntity.capacityMb(cluster));
        data.remove("minecraft:fluid_storage");
        data.remove("JadeFluidStorage");
        data.remove("minecraft:item_storage");
        data.remove("JadeItemStorage");
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        //? if >=26.1 {
        /* int fish = data.getIntOr(FISH, 0);
        int capacity = data.getIntOr(CAPACITY, 0);
        int waterMb = data.getIntOr(WATER_MB, 0);
        int waterCapacity = data.getIntOr(WATER_CAPACITY, 0);
        tooltip.remove(Identifier.fromNamespaceAndPath("minecraft", "fluid_storage"));
        tooltip.remove(Identifier.fromNamespaceAndPath("minecraft", "item_storage"));
        *///?} else {
        int fish = data.getInt(FISH);
        int capacity = data.getInt(CAPACITY);
        int waterMb = data.getInt(WATER_MB);
        int waterCapacity = data.getInt(WATER_CAPACITY);
        tooltip.remove(com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "fluid_storage"));
        tooltip.remove(com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "item_storage"));
        //?}
        if (waterMb > 0 && waterCapacity > 0) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.fluid.water")
                    .append(Component.literal(": " + waterMb + " / " + waterCapacity + " mB")
                            .withStyle(ChatFormatting.GRAY)));
        }
        if (fish == 0 && capacity == 0) {
            return;
        }
        tooltip.add(Component.translatable("jade.rice_to_meet_you.fish")
                .append(Component.literal(": " + fish + " / " + capacity).withStyle(ChatFormatting.GRAY)));
    }
}
