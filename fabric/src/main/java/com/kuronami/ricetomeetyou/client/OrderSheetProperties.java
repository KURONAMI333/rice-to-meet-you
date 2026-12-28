package com.kuronami.ricetomeetyou.client;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.OrderSheet;
import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

//? if >=1.21.11 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
*///?} else {
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
//?}
import net.minecraft.world.item.ItemStack;

public final class OrderSheetProperties {

    //? if >=26.4 {
    /*private static final class LevelProperty implements RangeSelectItemModelProperty {
        private final String form;
        private final int index;
        private final MapCodec<LevelProperty> codec;

        LevelProperty(String form, int index) {
            this.form = form;
            this.index = index;
            this.codec = MapCodec.unit(this);
        }

        @Override
        public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
            return level(stack, form, index);
        }

        @Override
        public MapCodec<LevelProperty> type() {
            return codec;
        }
    }

    public static void setup() {
        for (String form : List.of(RamenStyles.JIRO, RamenStyles.ICHIRAN)) {
            List<OrderSheet.Item> items = OrderSheet.itemsFor(form);
            for (int i = 0; i < items.size(); i++) {
                Identifier property = Identifier.fromNamespaceAndPath(
                        RiceToMeetYou.MODID,
                        "order_" + OrderSheet.formKey(form) + "_" + items.get(i).key());
                net.minecraft.core.Registry.register(
                        net.minecraft.client.core.registries.BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE,
                        property,
                        new LevelProperty(form, i).type());
            }
        }
    }
    *///?} else if >=1.21.11 {
    /*private static final class LevelProperty implements RangeSelectItemModelProperty {
        private final String form;
        private final int index;
        private final MapCodec<LevelProperty> codec;

        LevelProperty(String form, int index) {
            this.form = form;
            this.index = index;
            this.codec = MapCodec.unit(this);
        }

        @Override
        public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
            return level(stack, form, index);
        }

        @Override
        public MapCodec<LevelProperty> type() {
            return codec;
        }
    }

    public static void registerAll(
            ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends RangeSelectItemModelProperty>> mapper) {
        for (String form : List.of(RamenStyles.JIRO, RamenStyles.ICHIRAN)) {
            List<OrderSheet.Item> items = OrderSheet.itemsFor(form);
            for (int i = 0; i < items.size(); i++) {
                Identifier property = Identifier.fromNamespaceAndPath(
                        RiceToMeetYou.MODID,
                        "order_" + OrderSheet.formKey(form) + "_" + items.get(i).key());
                mapper.put(property, new LevelProperty(form, i).type());
            }
        }
    }

    public static void setup() {
    }
    *///?} else {
    public static void setup() {
        for (Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            if (!RamenStyles.IDS.contains(id)) {
                continue;
            }
            for (String form : List.of(RamenStyles.JIRO, RamenStyles.ICHIRAN)) {
                List<OrderSheet.Item> items = OrderSheet.itemsFor(form);
                for (int i = 0; i < items.size(); i++) {
                    int index = i;
                    ResourceLocation property =
                            //? if >=1.21 {
                            ResourceLocation.fromNamespaceAndPath(
                                    RiceToMeetYou.MODID,
                                    "order_" + OrderSheet.formKey(form) + "_" + items.get(i).key());
                            //?} else {
                            /*com.kuronami.ricetomeetyou.compat.RL.of(
                                    RiceToMeetYou.MODID,
                                    "order_" + OrderSheet.formKey(form) + "_" + items.get(i).key());
                            *///?}
                    ItemProperties.register(item, property,
                            (stack, level, entity, seed) -> level(stack, form, index));
                }
            }
        }
    }
    //?}

    private OrderSheetProperties() {
    }

    private static float level(ItemStack stack, String form, int index) {
        RamenOrderData order = ModDataComponents.getRamenOrder(stack);
        if (order == null || !form.equals(order.form())) {
            return OrderSheet.defaultLevel(form, index);
        }
        int[] values = order.values();
        return index < values.length ? values[index] : OrderSheet.defaultLevel(form, index);
    }
}
