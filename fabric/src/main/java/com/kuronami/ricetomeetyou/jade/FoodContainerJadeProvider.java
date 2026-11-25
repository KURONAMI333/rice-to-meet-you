package com.kuronami.ricetomeetyou.jade;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;

import net.minecraft.ChatFormatting;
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

/** 食品容器5種。入っている物の名前・個数と容量を出す。空の時は描画で分かるので出さない。 */
public final class FoodContainerJadeProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {

    public static final FoodContainerJadeProvider INSTANCE = new FoodContainerJadeProvider();

    //? if >=1.21.11 {
    /* private static final Identifier UID = Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "food_container");
    *///?} else if >=1.21 {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "food_container");
    //?} else {
    /*private static final ResourceLocation UID = com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "food_container");
    *///?}
    private static final String STORED = "washokuStored";
    private static final String CAPACITY = "washokuStorageCapacity";

    private FoodContainerJadeProvider() {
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
        if (!(accessor.getBlockEntity() instanceof FoodContainerBlockEntity container)) {
            return;
        }
        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        JadeStacks.put(data, STORED, container.storedStack(), registries);
        data.putInt(CAPACITY, container.kind().capacity());
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        ItemStack stored = JadeStacks.get(data, STORED, registries);
        if (stored.isEmpty()) {
            return;
        }
        tooltip.add(Component.empty().append(JadeStacks.name(stored))
                .append(Component.literal(" ×" + stored.getCount() + " / " + data.getInt(CAPACITY))
                        .withStyle(ChatFormatting.GRAY)));
    }
}
