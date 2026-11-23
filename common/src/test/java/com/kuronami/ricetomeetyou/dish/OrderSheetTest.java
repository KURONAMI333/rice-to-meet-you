package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.mojang.serialization.JsonOps;

class OrderSheetTest {

    @Test
    void formsHaveTheRealSheetItems() {
        assertEquals(4, OrderSheet.JIRO_ITEMS.size());
        assertEquals(5, OrderSheet.ICHIRAN_ITEMS.size());
        for (OrderSheet.Item item : OrderSheet.JIRO_ITEMS) {
            assertEquals(3, item.levels());
        }
        assertEquals(List.of(3, 5, 5, 3, 5),
                OrderSheet.ICHIRAN_ITEMS.stream().map(OrderSheet.Item::levels).toList());
    }

    @Test
    void outOfRangeValuesAreClamped() {
        assertArrayEquals(new int[]{2, 0, 1, 2},
                OrderSheet.clampAll(RamenStyles.JIRO, new int[]{99, -2, 1, 5}));
        assertArrayEquals(new int[]{2, 4, 0, 2, 2},
                OrderSheet.clampAll(RamenStyles.ICHIRAN, new int[]{9, 9, -9, 9, 2}));
        assertArrayEquals(new int[0], OrderSheet.clampAll("unknown", new int[]{3}));
    }

    @Test
    void dataClampsAndRoundTrips() {
        RamenOrderData data = RamenOrderData.of("", RamenStyles.JIRO, new int[]{9, -1, 2, 0});
        assertArrayEquals(new int[]{2, 0, 2, 0}, data.values());
        var json = RamenOrderData.CODEC.encodeStart(JsonOps.INSTANCE, data).result().orElseThrow();
        assertEquals(data, RamenOrderData.CODEC.parse(JsonOps.INSTANCE, json).result().orElseThrow());
    }
}
