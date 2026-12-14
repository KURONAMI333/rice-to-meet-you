package com.kuronami.ricetomeetyou.register;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.compat.RL;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** スポーンエッグ9種の基色と斑点色（ARGB）。 */
public final class SpawnEggColors {

    private record Entry(String id, int base, int spots) {
    }

    private static final List<Entry> ENTRIES = List.of(
            new Entry("wagyu_spawn_egg", 0xFF1E1B20, 0xFFCBBBA0),
            new Entry("tuna_spawn_egg", 0xFF284A78, 0xFFE6C23A),
            new Entry("bonito_spawn_egg", 0xFF3A5A80, 0xFFC8D4DE),
            new Entry("mackerel_spawn_egg", 0xFF2E6E74, 0xFFD0D8DC),
            new Entry("yellowtail_spawn_egg", 0xFF46738A, 0xFFDFC14A),
            new Entry("sea_bream_spawn_egg", 0xFFD66B6B, 0xFFF2DCE0),
            new Entry("eel_spawn_egg", 0xFF2E3328, 0xFFB8AE78),
            new Entry("octopus_spawn_egg", 0xFFA8423C, 0xFFE4BFA8),
            new Entry("shrimp_spawn_egg", 0xFFD86844, 0xFFF2C8B2));

    private static final Map<String, Entry> BY_PATH = new LinkedHashMap<>();

    static {
        for (Entry entry : ENTRIES) {
            BY_PATH.put(entry.id(), entry);
        }
    }

    private SpawnEggColors() {
    }

    public static List<Item> registeredItems() {
        List<Item> items = new ArrayList<>();
        for (Entry entry : ENTRIES) {
            //? if >=1.21.11 {
            /*Item item = BuiltInRegistries.ITEM.get(RL.of(RiceToMeetYou.MODID, entry.id()))
                    .map(holder -> holder.value()).orElse(Items.AIR);
            *///?} else {
            Item item = BuiltInRegistries.ITEM.get(RL.of(RiceToMeetYou.MODID, entry.id()));
            //?}
            if (item != null && item != Items.AIR) {
                items.add(item);
            }
        }
        return items;
    }

    public static int tintFor(Item item, int tintIndex) {
        var key = BuiltInRegistries.ITEM.getKey(item);
        if (key == null) {
            return -1;
        }
        Entry entry = BY_PATH.get(key.getPath());
        if (entry == null) {
            return -1;
        }
        return tintIndex == 0 ? entry.base() : tintIndex == 1 ? entry.spots() : -1;
    }
}
