package com.kuronami.ricetomeetyou.client;

import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 道具・装備の短い機能ツールチップ（tooltip.rice_to_meet_you.&lt;item&gt;[.2]）を出す。 */
public final class WashokuItemTooltips {

    private static final String PREFIX = "tooltip." + RiceToMeetYou.MODID + ".";

    private record Entry(ChatFormatting color, boolean secondLine) {
    }

    private static final Map<String, Entry> ENTRIES = Map.ofEntries(
            Map.entry("washoku_guide", new Entry(ChatFormatting.GRAY, false)),
            Map.entry("harpoon", new Entry(ChatFormatting.AQUA, false)),
            Map.entry("iso_chisel", new Entry(ChatFormatting.AQUA, true)),
            Map.entry("iso_goggles", new Entry(ChatFormatting.AQUA, true)),
            Map.entry("iso_wetsuit", new Entry(ChatFormatting.AQUA, true)),
            Map.entry("knife", new Entry(ChatFormatting.GRAY, false)),
            Map.entry("noodle_strainer", new Entry(ChatFormatting.GRAY, false)),
            Map.entry("chasen", new Entry(ChatFormatting.GRAY, false)),
            Map.entry("kakigori_shaver", new Entry(ChatFormatting.GRAY, false)),
            Map.entry("taiyaki_mold", new Entry(ChatFormatting.GRAY, false)),
            Map.entry("donabe", new Entry(ChatFormatting.GRAY, false)));

    private WashokuItemTooltips() {
    }

    /** 対象のアイテムなら機能の短い行を tooltip の末尾へ足す。 */
    public static void append(ItemStack stack, List<Component> tooltip) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        String namespace = RiceToMeetYou.MODID + ":";
        if (!id.startsWith(namespace)) {
            return;
        }
        String path = id.substring(namespace.length());
        Entry entry = ENTRIES.get(path);
        if (entry == null) {
            return;
        }
        String key = PREFIX + path;
        tooltip.add(Component.translatable(key).withStyle(entry.color()));
        if (entry.secondLine()) {
            tooltip.add(Component.translatable(key + ".2").withStyle(entry.color()));
        }
    }
}
