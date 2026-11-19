package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class DeviceTags {

    public static final TagKey<Block> HEAT_SOURCES = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "heat_sources"));

    public static final TagKey<Item> RICE = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "rice"));

    private DeviceTags() {
    }
}
